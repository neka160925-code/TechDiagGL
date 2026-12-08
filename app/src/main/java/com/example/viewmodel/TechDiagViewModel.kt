package com.example.viewmodel

import android.app.Application
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.ai.DiagnosticAiRepository
import com.example.ai.DiagnosticStreamUpdate
import com.example.data.GitHubReleaseChecker
import com.example.data.WorkshopDataStore
import com.example.model.AcademyModule
import com.example.model.AppReleaseInfo
import com.example.model.DiagnosticInput
import com.example.model.DiagnosticReport
import com.example.model.InterrogationMessage
import com.example.model.TechNote
import com.example.model.TechSkillLevel
import com.example.model.WorkshopCase
import com.example.util.PdfReportExporter
import java.io.File
import java.io.FileOutputStream
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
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

sealed interface UpdateCheckUiState {
    data object Hidden : UpdateCheckUiState
    data object Checking : UpdateCheckUiState
    data class UpToDate(val currentTag: String, val remoteTag: String) : UpdateCheckUiState
    data class UpdateAvailable(val release: AppReleaseInfo, val currentTag: String) : UpdateCheckUiState
    data class Error(val message: String, val currentTag: String) : UpdateCheckUiState
}

sealed interface AcademyPracticeUiState {
    data object Hidden : AcademyPracticeUiState
    data class GeneratingCase(val module: AcademyModule, val partialText: String) : AcademyPracticeUiState
    data class ReadyForAnswer(val module: AcademyModule, val caseText: String) : AcademyPracticeUiState
    data class Evaluating(
        val module: AcademyModule,
        val caseText: String,
        val studentAnswer: String,
        val partialEval: String
    ) : AcademyPracticeUiState
    data class Evaluated(
        val module: AcademyModule,
        val caseText: String,
        val studentAnswer: String,
        val evaluationText: String
    ) : AcademyPracticeUiState
    data class Error(val module: AcademyModule, val message: String) : AcademyPracticeUiState
}

sealed interface CustomLessonUiState {
    data object Idle : CustomLessonUiState
    data class Generating(val topic: String, val partialText: String) : CustomLessonUiState
    data class Ready(val topic: String, val lessonText: String) : CustomLessonUiState
    data class Error(val topic: String, val message: String) : CustomLessonUiState
}

sealed interface PowerSupplyAiUiState {
    data object Idle : PowerSupplyAiUiState
    data class Analyzing(val partialText: String) : PowerSupplyAiUiState
    data class Ready(val text: String) : PowerSupplyAiUiState
    data class Error(val message: String) : PowerSupplyAiUiState
}

sealed interface IcAiLookupUiState {
    data object Idle : IcAiLookupUiState
    data class Searching(val query: String, val partialText: String) : IcAiLookupUiState
    data class Ready(val query: String, val text: String) : IcAiLookupUiState
    data class Error(val query: String, val message: String) : IcAiLookupUiState
}

class TechDiagViewModel(application: Application) : AndroidViewModel(application) {

    private val dataStore = WorkshopDataStore(application.applicationContext)
    private val aiRepository = DiagnosticAiRepository()
    private val releaseChecker = GitHubReleaseChecker()

    private val _updateUiState = MutableStateFlow<UpdateCheckUiState>(UpdateCheckUiState.Hidden)
    val updateUiState: StateFlow<UpdateCheckUiState> = _updateUiState.asStateFlow()

    private val _academyPracticeState = MutableStateFlow<AcademyPracticeUiState>(AcademyPracticeUiState.Hidden)
    val academyPracticeState: StateFlow<AcademyPracticeUiState> = _academyPracticeState.asStateFlow()

    private val _customLessonState = MutableStateFlow<CustomLessonUiState>(CustomLessonUiState.Idle)
    val customLessonState: StateFlow<CustomLessonUiState> = _customLessonState.asStateFlow()

    private val _powerSupplyAiState = MutableStateFlow<PowerSupplyAiUiState>(PowerSupplyAiUiState.Idle)
    val powerSupplyAiState: StateFlow<PowerSupplyAiUiState> = _powerSupplyAiState.asStateFlow()

    private val _icAiLookupState = MutableStateFlow<IcAiLookupUiState>(IcAiLookupUiState.Idle)
    val icAiLookupState: StateFlow<IcAiLookupUiState> = _icAiLookupState.asStateFlow()

    private val _isScanningLabel = MutableStateFlow(false)
    val isScanningLabel: StateFlow<Boolean> = _isScanningLabel.asStateFlow()

    private val _isExportingPdf = MutableStateFlow(false)
    val isExportingPdf: StateFlow<Boolean> = _isExportingPdf.asStateFlow()

    val skillLevel: StateFlow<TechSkillLevel> = dataStore.techSkillLevelFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TechSkillLevel.APPRENTICE
    )

    val trackedVersion: StateFlow<String> = dataStore.trackedVersionFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = "v${BuildConfig.VERSION_NAME}"
    )

    val completedAcademyModules: StateFlow<Set<String>> = dataStore.completedAcademyModulesFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptySet()
    )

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

    val techNotes: StateFlow<List<TechNote>> = dataStore.techNotesFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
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

    fun setSkillLevel(level: TechSkillLevel) {
        viewModelScope.launch {
            dataStore.setSkillLevel(level)
            _workshopFeedback.value = "Nivel activo: ${level.shortLabel}"
        }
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
                    skillLevel = skillLevel.value,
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
                    skillLevel = skillLevel.value,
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

    fun saveTechNote(
        motherboardModel: String,
        title: String,
        noteText: String,
        photoUri: Uri?
    ) {
        if (motherboardModel.isBlank() || noteText.isBlank()) return
        viewModelScope.launch {
            val savedPhotoPath = photoUri?.let { persistTechNotePhoto(it) }
            val note = TechNote(
                id = UUID.randomUUID().toString(),
                motherboardModel = motherboardModel.trim(),
                title = title.trim().ifBlank { "Apunte técnico en mesa" },
                noteText = noteText.trim(),
                photoPath = savedPhotoPath
            )
            dataStore.saveTechNote(note)
            _workshopFeedback.value = "Apunte técnico guardado en Bitácora."
        }
    }

    fun deleteTechNote(noteId: String) {
        viewModelScope.launch {
            dataStore.deleteTechNote(noteId)
        }
    }

    private suspend fun persistTechNotePhoto(uri: Uri): String? = withContext(Dispatchers.IO) {
        runCatching {
            val bitmap = decodeScaledBitmap(uri) ?: return@withContext null
            val notesDir = File(getApplication<Application>().filesDir, "tech_notes").apply { mkdirs() }
            val targetFile = File(notesDir, "note_${UUID.randomUUID()}.jpg")
            FileOutputStream(targetFile).use { out ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 88, out)
            }
            targetFile.absolutePath
        }.getOrNull()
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

    fun checkForUpdates() {
        viewModelScope.launch {
            val currentTag = dataStore.trackedVersionFlow.first()
            _updateUiState.value = UpdateCheckUiState.Checking
            try {
                val latest = releaseChecker.fetchLatestRelease()
                if (releaseChecker.isNewerVersion(latest.tagName, currentTag)) {
                    _updateUiState.value = UpdateCheckUiState.UpdateAvailable(
                        release = latest,
                        currentTag = currentTag
                    )
                } else {
                    _updateUiState.value = UpdateCheckUiState.UpToDate(
                        currentTag = currentTag,
                        remoteTag = latest.tagName
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Error buscando actualizaciones en GitHub", e)
                _updateUiState.value = UpdateCheckUiState.Error(
                    message = e.localizedMessage ?: "No se pudo consultar GitHub Releases.",
                    currentTag = currentTag
                )
            }
        }
    }

    fun markVersionInstalled(tag: String) {
        viewModelScope.launch {
            dataStore.setTrackedVersion(tag)
            _workshopFeedback.value = "Versión $tag registrada en DataStore."
            _updateUiState.value = UpdateCheckUiState.Hidden
        }
    }

    fun dismissUpdateDialog() {
        _updateUiState.value = UpdateCheckUiState.Hidden
    }

    fun scanDeviceLabel(uri: Uri) {
        if (_isScanningLabel.value) return
        viewModelScope.launch {
            _isScanningLabel.value = true
            try {
                val bitmap = decodeScaledBitmap(uri)
                if (bitmap == null) {
                    _workshopFeedback.value = "No se pudo leer la imagen capturada."
                    return@launch
                }
                val info = aiRepository.extractDeviceInfoFromLabel(bitmap)
                _input.value = _input.value.copy(
                    brand = info.brand.ifBlank { _input.value.brand },
                    model = info.model.ifBlank { _input.value.model },
                    motherboardRev = info.motherboardRev.ifBlank { _input.value.motherboardRev }
                )
                val foundSummary = listOf(info.brand, info.model, info.motherboardRev)
                    .filter { it.isNotBlank() }
                    .joinToString(" · ")
                _workshopFeedback.value = if (foundSummary.isNotBlank()) {
                    "Etiqueta detectada: $foundSummary"
                } else {
                    "No se distinguió texto de modelo en la foto."
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Error escaneando etiqueta", e)
                _workshopFeedback.value = "No se pudo escanear la etiqueta: ${e.localizedMessage ?: "error de IA"}"
            } finally {
                _isScanningLabel.value = false
            }
        }
    }

    fun exportReportToPdf(report: DiagnosticReport, onReadyToShare: (Uri) -> Unit) {
        if (_isExportingPdf.value) return
        viewModelScope.launch {
            _isExportingPdf.value = true
            try {
                val pdfUri = PdfReportExporter.exportDiagnosticReport(getApplication(), report)
                onReadyToShare(pdfUri)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Error generando PDF", e)
                _workshopFeedback.value = "No se pudo generar el PDF: ${e.localizedMessage ?: "error inesperado"}"
            } finally {
                _isExportingPdf.value = false
            }
        }
    }

    fun toggleAcademyModuleCompleted(moduleId: String, completed: Boolean) {
        viewModelScope.launch {
            dataStore.setAcademyModuleCompleted(moduleId, completed)
        }
    }

    fun startAcademyPractice(module: AcademyModule) {
        viewModelScope.launch {
            _academyPracticeState.value = AcademyPracticeUiState.GeneratingCase(module, "")
            try {
                val caseText = aiRepository.generateAcademyPracticeCase(
                    module = module,
                    skillLevel = skillLevel.value
                ) { partial ->
                    _academyPracticeState.value = AcademyPracticeUiState.GeneratingCase(module, partial)
                }
                _academyPracticeState.value = AcademyPracticeUiState.ReadyForAnswer(module, caseText)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Error generando caso de práctica", e)
                _academyPracticeState.value = AcademyPracticeUiState.Error(
                    module = module,
                    message = e.localizedMessage ?: "Error al generar el caso práctico."
                )
            }
        }
    }

    fun submitAcademyAnswer(module: AcademyModule, caseText: String, studentAnswer: String) {
        val trimmed = studentAnswer.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch {
            _academyPracticeState.value = AcademyPracticeUiState.Evaluating(module, caseText, trimmed, "")
            try {
                val evalText = aiRepository.evaluateAcademyAnswer(
                    module = module,
                    casePrompt = caseText,
                    studentAnswer = trimmed,
                    skillLevel = skillLevel.value
                ) { partial ->
                    _academyPracticeState.value = AcademyPracticeUiState.Evaluating(module, caseText, trimmed, partial)
                }
                _academyPracticeState.value = AcademyPracticeUiState.Evaluated(module, caseText, trimmed, evalText)
                if (evalText.contains("CORRECTO", ignoreCase = true) && !evalText.contains("INCORRECTO", ignoreCase = true)) {
                    dataStore.setAcademyModuleCompleted(module.id, true)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Error evaluando respuesta de práctica", e)
                _academyPracticeState.value = AcademyPracticeUiState.Error(
                    module = module,
                    message = e.localizedMessage ?: "Error al evaluar tu respuesta."
                )
            }
        }
    }

    fun dismissAcademyPractice() {
        _academyPracticeState.value = AcademyPracticeUiState.Hidden
    }

    fun generateCustomLesson(topic: String) {
        val trimmed = topic.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch {
            _customLessonState.value = CustomLessonUiState.Generating(trimmed, "")
            try {
                val lessonText = aiRepository.generateCustomAcademyLesson(
                    topic = trimmed,
                    skillLevel = skillLevel.value
                ) { partial ->
                    _customLessonState.value = CustomLessonUiState.Generating(trimmed, partial)
                }
                _customLessonState.value = CustomLessonUiState.Ready(trimmed, lessonText)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Error generando clase personalizada", e)
                _customLessonState.value = CustomLessonUiState.Error(
                    topic = trimmed,
                    message = e.localizedMessage ?: "No se pudo generar la clase personalizada."
                )
            }
        }
    }

    fun clearCustomLesson() {
        _customLessonState.value = CustomLessonUiState.Idle
    }

    fun analyzeBenchPowerWithAi(
        standbyText: String,
        powerPressText: String,
        voltageText: String,
        notesText: String
    ) {
        viewModelScope.launch {
            _powerSupplyAiState.value = PowerSupplyAiUiState.Analyzing("")
            try {
                val result = aiRepository.analyzeBenchPowerConsumptionStream(
                    standbyText = standbyText,
                    powerPressText = powerPressText,
                    voltageText = voltageText,
                    notesText = notesText,
                    skillLevel = skillLevel.value
                ) { partial ->
                    _powerSupplyAiState.value = PowerSupplyAiUiState.Analyzing(partial)
                }
                _powerSupplyAiState.value = PowerSupplyAiUiState.Ready(result)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Error analizando consumo con IA", e)
                _powerSupplyAiState.value = PowerSupplyAiUiState.Error(
                    e.localizedMessage ?: "No se pudo completar el análisis con IA."
                )
            }
        }
    }

    fun clearPowerSupplyAi() {
        _powerSupplyAiState.value = PowerSupplyAiUiState.Idle
    }

    fun lookupIcWithAi(partNumber: String) {
        val trimmed = partNumber.trim()
        if (trimmed.isBlank()) return
        viewModelScope.launch {
            _icAiLookupState.value = IcAiLookupUiState.Searching(trimmed, "")
            try {
                val result = aiRepository.lookupIcComponentWithAiStream(
                    partNumberQuery = trimmed,
                    skillLevel = skillLevel.value
                ) { partial ->
                    _icAiLookupState.value = IcAiLookupUiState.Searching(trimmed, partial)
                }
                _icAiLookupState.value = IcAiLookupUiState.Ready(trimmed, result)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Error consultando matrícula IC con IA", e)
                _icAiLookupState.value = IcAiLookupUiState.Error(
                    query = trimmed,
                    message = e.localizedMessage ?: "No se pudo consultar la matrícula con IA."
                )
            }
        }
    }

    fun clearIcAiLookup() {
        _icAiLookupState.value = IcAiLookupUiState.Idle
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
