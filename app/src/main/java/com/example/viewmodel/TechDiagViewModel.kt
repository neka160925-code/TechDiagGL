package com.example.viewmodel

import android.app.Application
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.DiagnosticAiRepository
import com.example.ai.DiagnosticStreamUpdate
import com.example.data.WorkshopDataStore
import com.example.model.DiagnosticInput
import com.example.model.DiagnosticReport
import com.example.model.InterrogationMessage
import com.example.model.WorkshopCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

private const val TAG = "TechDiagViewModel"

sealed interface DiagnosticUiState {
    data object Idle : DiagnosticUiState
    data object Loading : DiagnosticUiState
    data class Streaming(val update: DiagnosticStreamUpdate) : DiagnosticUiState
    data class Success(val report: DiagnosticReport) : DiagnosticUiState
    data class Error(val message: String) : DiagnosticUiState
}

class TechDiagViewModel(application: Application) : AndroidViewModel(application) {

    private val dataStore = WorkshopDataStore(application.applicationContext)
    private val aiRepository = DiagnosticAiRepository()

    private val _input = MutableStateFlow(DiagnosticInput())
    val input: StateFlow<DiagnosticInput> = _input.asStateFlow()

    private val _attachedImageUri = MutableStateFlow<Uri?>(null)
    val attachedImageUri: StateFlow<Uri?> = _attachedImageUri.asStateFlow()

    private val _aiUiState = MutableStateFlow<DiagnosticUiState>(DiagnosticUiState.Idle)
    val aiUiState: StateFlow<DiagnosticUiState> = _aiUiState.asStateFlow()

    private val _interrogationMessages = MutableStateFlow<List<InterrogationMessage>>(emptyList())
    val interrogationMessages: StateFlow<List<InterrogationMessage>> = _interrogationMessages.asStateFlow()

    private val _interrogationStreamingText = MutableStateFlow<String?>(null)
    val interrogationStreamingText: StateFlow<String?> = _interrogationStreamingText.asStateFlow()

    private val _isInterrogating = MutableStateFlow(false)
    val isInterrogating: StateFlow<Boolean> = _isInterrogating.asStateFlow()

    private val _interrogationError = MutableStateFlow<String?>(null)
    val interrogationError: StateFlow<String?> = _interrogationError.asStateFlow()

    private val _workshopFeedback = MutableStateFlow<String?>(null)
    val workshopFeedback: StateFlow<String?> = _workshopFeedback.asStateFlow()

    val historyReports: StateFlow<List<DiagnosticReport>> = dataStore.historyFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    val workshopCases: StateFlow<List<WorkshopCase>> = dataStore.workshopCasesFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    val checklistProgress: StateFlow<Map<String, Boolean>> = dataStore.checklistProgressFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyMap()
    )

    fun updateBrand(value: String) {
        _input.value = _input.value.copy(brand = value)
    }

    fun updateModel(value: String) {
        _input.value = _input.value.copy(model = value)
    }

    fun updateMotherboardRev(value: String) {
        _input.value = _input.value.copy(motherboardRev = value)
    }

    fun updateSymptoms(value: String) {
        _input.value = _input.value.copy(symptoms = value)
    }

    fun updateFanBehavior(value: String) {
        _input.value = _input.value.copy(fanBehavior = value)
    }

    fun updateLedBehavior(value: String) {
        _input.value = _input.value.copy(ledBehavior = value)
    }

    fun updateLabPowerDraw(value: String) {
        _input.value = _input.value.copy(labPowerDrawMa = value)
    }

    fun updateUseWebSearch(enabled: Boolean) {
        _input.value = _input.value.copy(useWebSearch = enabled)
    }

    fun setAttachedImage(uri: Uri?) {
        _attachedImageUri.value = uri
    }

    fun clearAttachedImage() {
        _attachedImageUri.value = null
    }

    fun clearFeedback() {
        _workshopFeedback.value = null
    }

    fun runDiagnosis() {
        val currentInput = _input.value
        val imageUri = _attachedImageUri.value
        if (currentInput.symptoms.isBlank() && imageUri == null) {
            _aiUiState.value = DiagnosticUiState.Error(
                "Describe los síntomas del equipo o adjunta una foto de la falla antes de analizar."
            )
            return
        }

        viewModelScope.launch {
            _aiUiState.value = DiagnosticUiState.Loading
            _interrogationMessages.value = emptyList()
            _interrogationStreamingText.value = null
            _interrogationError.value = null

            try {
                val bitmap = imageUri?.let { decodeScaledBitmap(it) }
                val similarCases = dataStore.findSimilarWorkshopCases(
                    brand = currentInput.brand,
                    model = currentInput.model,
                    symptoms = "${currentInput.symptoms} ${currentInput.ledBehavior} ${currentInput.fanBehavior}"
                )

                val finalUpdate = aiRepository.generateDiagnosticStream(
                    input = currentInput,
                    attachedBitmap = bitmap,
                    similarCases = similarCases,
                    onProgress = { streamUpdate ->
                        _aiUiState.value = DiagnosticUiState.Streaming(streamUpdate)
                    }
                )

                val report = DiagnosticReport(
                    id = UUID.randomUUID().toString(),
                    timestamp = System.currentTimeMillis(),
                    brand = currentInput.brand.trim(),
                    model = currentInput.model.trim(),
                    motherboardRev = currentInput.motherboardRev.trim(),
                    symptoms = currentInput.symptoms.trim().ifBlank { "Análisis visual por fotografía" },
                    sections = finalUpdate.sections,
                    rawText = finalUpdate.rawText,
                    sources = finalUpdate.sources,
                    searchSuggestionsHtml = finalUpdate.searchSuggestionsHtml,
                    usedWebSearch = finalUpdate.usedWebSearch,
                    usedWorkshopCasesCount = similarCases.size,
                    modelUsed = finalUpdate.modelUsed
                )

                dataStore.saveDiagnosticReport(report)
                _aiUiState.value = DiagnosticUiState.Success(report)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Diagnóstico excedió el tiempo límite", e)
                _aiUiState.value = DiagnosticUiState.Error(
                    "La consulta superó el tiempo de espera. Verifica tu conexión o desactiva la búsqueda web e inténtalo de nuevo."
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Error en diagnóstico IA", e)
                _aiUiState.value = DiagnosticUiState.Error(
                    e.localizedMessage ?: "Error al ejecutar el diagnóstico con IA."
                )
            }
        }
    }

    fun sendInterrogationMessage(messageText: String) {
        val trimmed = messageText.trim()
        if (trimmed.isEmpty() || _isInterrogating.value) return

        val reportText = when (val state = _aiUiState.value) {
            is DiagnosticUiState.Success -> state.report.rawText
            is DiagnosticUiState.Streaming -> state.update.rawText
            else -> _input.value.symptoms
        }

        val currentHistory = _interrogationMessages.value
        val userMsg = InterrogationMessage(
            id = UUID.randomUUID().toString(),
            isUser = true,
            text = trimmed
        )
        _interrogationMessages.value = currentHistory + userMsg
        _isInterrogating.value = true
        _interrogationStreamingText.value = ""
        _interrogationError.value = null

        viewModelScope.launch {
            try {
                val reply = aiRepository.sendInterrogationTurnStream(
                    diagnosisContext = reportText,
                    historyMessages = currentHistory,
                    userQuestionOrMeasurement = trimmed,
                    useWebSearch = _input.value.useWebSearch,
                    onChunkText = { partial ->
                        _interrogationStreamingText.value = partial
                    }
                )
                val modelMsg = InterrogationMessage(
                    id = UUID.randomUUID().toString(),
                    isUser = false,
                    text = reply
                )
                _interrogationMessages.value = _interrogationMessages.value + modelMsg
                _interrogationStreamingText.value = null
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Interrogatorio excedió el tiempo límite", e)
                _interrogationStreamingText.value = null
                _interrogationError.value = "El turno del interrogatorio tardó demasiado. Intenta enviar el dato nuevamente."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Error en interrogatorio técnico", e)
                _interrogationStreamingText.value = null
                _interrogationError.value = e.localizedMessage ?: "Error al procesar el interrogatorio."
            } finally {
                _isInterrogating.value = false
            }
        }
    }

    fun saveWorkshopCase(
        brand: String,
        model: String,
        motherboardRev: String,
        faultSummary: String,
        replacedComponent: String,
        measurementNotes: String
    ) {
        if (replacedComponent.isBlank() || faultSummary.isBlank()) return
        viewModelScope.launch {
            val newCase = WorkshopCase(
                id = UUID.randomUUID().toString(),
                brand = brand.trim(),
                model = model.trim(),
                motherboardRev = motherboardRev.trim(),
                faultSummary = faultSummary.trim(),
                replacedComponent = replacedComponent.trim(),
                measurementNotes = measurementNotes.trim()
            )
            dataStore.saveWorkshopCase(newCase)
            _workshopFeedback.value = "Solución real guardada en la memoria del taller."
        }
    }

    fun deleteWorkshopCase(caseId: String) {
        viewModelScope.launch {
            dataStore.deleteWorkshopCase(caseId)
        }
    }

    fun openHistoryReport(report: DiagnosticReport) {
        _input.value = _input.value.copy(
            brand = report.brand,
            model = report.model,
            motherboardRev = report.motherboardRev,
            symptoms = report.symptoms
        )
        _interrogationMessages.value = emptyList()
        _interrogationStreamingText.value = null
        _interrogationError.value = null
        _aiUiState.value = DiagnosticUiState.Success(report)
    }

    fun deleteHistoryReport(reportId: String) {
        viewModelScope.launch {
            dataStore.deleteDiagnosticReport(reportId)
        }
    }

    fun clearAllHistory() {
        viewModelScope.launch {
            dataStore.clearHistory()
        }
    }

    fun toggleChecklistStep(stepId: String, checked: Boolean) {
        viewModelScope.launch {
            dataStore.toggleChecklistStep(stepId, checked)
        }
    }

    fun resetChecklist(stepIds: List<String>) {
        viewModelScope.launch {
            dataStore.resetChecklistSteps(stepIds)
        }
    }

    private suspend fun decodeScaledBitmap(uri: Uri): Bitmap? = withContext(Dispatchers.IO) {
        runCatching {
            val resolver = getApplication<Application>().contentResolver
            val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            resolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, boundsOpts)
            }
            val maxDim = 1280
            var sampleSize = 1
            while (boundsOpts.outWidth / sampleSize > maxDim || boundsOpts.outHeight / sampleSize > maxDim) {
                sampleSize *= 2
            }
            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            resolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOpts)
            }
        }.getOrNull()
    }
}
