package com.example.viewmodel

import android.app.Application
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.util.Log
import androidx.exifinterface.media.ExifInterface
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.ai.DiagnosticAiRepository
import com.example.ai.DiagnosticStreamUpdate
import com.example.ai.GeminiApiException
import com.example.ai.GeminiRestClient
import com.example.data.GitHubReleaseChecker
import com.example.data.OfflineAcademyData
import com.example.data.OfflineAcademyPracticeCases
import com.example.data.WorkshopDataStore
import com.example.model.AcademyModule
import com.example.model.AppReleaseInfo
import com.example.model.DiagnosticInput
import com.example.model.DiagnosticReport
import com.example.model.InterrogationMessage
import com.example.model.LabelScanSource
import com.example.model.PracticeEvaluationResult
import com.example.model.SavedPracticeCase
import com.example.model.ScannedDeviceInfo
import com.example.model.TechEquipmentMode
import com.example.model.TechNote
import com.example.model.TechSkillLevel
import com.example.model.WorkshopCase
import com.example.util.OfflineLabelOcrParser
import com.example.util.PdfReportExporter
import java.io.File
import java.io.FileOutputStream
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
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
    data class Downloading(
        val release: AppReleaseInfo,
        val currentTag: String,
        val downloadProgress: Float,
        val downloadedBytes: Long,
        val totalBytes: Long
    ) : UpdateCheckUiState
    data class ReadyToInstall(
        val release: AppReleaseInfo,
        val currentTag: String,
        val apkPath: String
    ) : UpdateCheckUiState
    data class Error(val message: String, val currentTag: String) : UpdateCheckUiState
}

sealed interface AcademyPracticeUiState {
    data object Hidden : AcademyPracticeUiState
    data class GeneratingCase(val module: AcademyModule) : AcademyPracticeUiState
    data class ReadyForAnswer(
        val module: AcademyModule,
        val practiceCase: SavedPracticeCase,
        val loadedFromCache: Boolean = false
    ) : AcademyPracticeUiState
    data class Evaluating(
        val module: AcademyModule,
        val practiceCase: SavedPracticeCase,
        val studentAnswer: String
    ) : AcademyPracticeUiState
    data class Evaluated(
        val module: AcademyModule,
        val practiceCase: SavedPracticeCase,
        val studentAnswer: String,
        val evaluation: PracticeEvaluationResult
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

sealed interface SchematicAiUiState {
    data object Idle : SchematicAiUiState
    data class Analyzing(
        val pageNumber: Int,
        val isCroppedRegion: Boolean,
        val partialText: String
    ) : SchematicAiUiState
    data class Ready(
        val pageNumber: Int,
        val isCroppedRegion: Boolean,
        val explanationText: String
    ) : SchematicAiUiState
    data class Error(val message: String) : SchematicAiUiState
}

class TechDiagViewModel(application: Application) : AndroidViewModel(application) {

    private val dataStore = WorkshopDataStore(application.applicationContext)

    val userGeminiApiKey: StateFlow<String> = dataStore.userGeminiApiKeyFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = ""
    )

    private val aiRepository = DiagnosticAiRepository(
        userApiKeyProvider = { userGeminiApiKey.value }
    )
    private val releaseChecker = GitHubReleaseChecker()

    init {
        viewModelScope.launch {
            dataStore.preloadOfflinePracticeCacheIfEmpty(OfflineAcademyData.modules.map { it.id })
        }
    }

    private val _updateUiState = MutableStateFlow<UpdateCheckUiState>(UpdateCheckUiState.Hidden)
    val updateUiState: StateFlow<UpdateCheckUiState> = _updateUiState.asStateFlow()

    private var updateDownloadJob: Job? = null

    private val _academyPracticeState = MutableStateFlow<AcademyPracticeUiState>(AcademyPracticeUiState.Hidden)
    val academyPracticeState: StateFlow<AcademyPracticeUiState> = _academyPracticeState.asStateFlow()

    private val localFallbackCaseIndexByModule = mutableMapOf<String, Int>()

    private val _customLessonState = MutableStateFlow<CustomLessonUiState>(CustomLessonUiState.Idle)
    val customLessonState: StateFlow<CustomLessonUiState> = _customLessonState.asStateFlow()

    private val _powerSupplyAiState = MutableStateFlow<PowerSupplyAiUiState>(PowerSupplyAiUiState.Idle)
    val powerSupplyAiState: StateFlow<PowerSupplyAiUiState> = _powerSupplyAiState.asStateFlow()

    private val _icAiLookupState = MutableStateFlow<IcAiLookupUiState>(IcAiLookupUiState.Idle)
    val icAiLookupState: StateFlow<IcAiLookupUiState> = _icAiLookupState.asStateFlow()

    private val _schematicAiState = MutableStateFlow<SchematicAiUiState>(SchematicAiUiState.Idle)
    val schematicAiState: StateFlow<SchematicAiUiState> = _schematicAiState.asStateFlow()

    private val _isScanningLabel = MutableStateFlow(false)
    val isScanningLabel: StateFlow<Boolean> = _isScanningLabel.asStateFlow()

    private val _lastScannedLabel = MutableStateFlow<ScannedDeviceInfo?>(null)
    val lastScannedLabel: StateFlow<ScannedDeviceInfo?> = _lastScannedLabel.asStateFlow()

    fun dismissLastScannedLabel() {
        _lastScannedLabel.value = null
    }

    private val _isExportingPdf = MutableStateFlow(false)
    val isExportingPdf: StateFlow<Boolean> = _isExportingPdf.asStateFlow()

    val skillLevel: StateFlow<TechSkillLevel> = dataStore.techSkillLevelFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TechSkillLevel.APPRENTICE
    )

    val equipmentMode: StateFlow<TechEquipmentMode> = dataStore.techEquipmentModeFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TechEquipmentMode.FULL_WORKSHOP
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

    fun setEquipmentMode(mode: TechEquipmentMode) {
        viewModelScope.launch {
            dataStore.setEquipmentMode(mode)
            _workshopFeedback.value = "Equipo activo: ${mode.shortLabel}"
        }
    }

    fun saveUserGeminiApiKey(rawKey: String) {
        viewModelScope.launch {
            val cleaned = WorkshopDataStore.sanitizeApiKey(rawKey)
            dataStore.setUserGeminiApiKey(cleaned)
            _workshopFeedback.value = if (cleaned.isNotEmpty()) {
                "API Key de Gemini guardada y limpiada correctamente."
            } else {
                val hasBuildKey = GeminiRestClient.resolveEffectiveApiKey("").isConfigured
                if (hasBuildKey) {
                    "Clave personalizada borrada (usando clave preconfigurada)."
                } else {
                    "API Key eliminada. Pega una clave en Ajustes para usar la IA."
                }
            }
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
                    equipmentMode = equipmentMode.value,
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
                    equipmentMode = equipmentMode.value,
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
        faultDescription: String,
        measuredVoltage: String,
        solutionApplied: String,
        photoUri: Uri?
    ) {
        val cleanModel = motherboardModel.trim()
        val cleanFault = faultDescription.trim()
        val cleanVoltage = measuredVoltage.trim()
        val cleanSolution = solutionApplied.trim()
        if (cleanModel.isBlank() || (cleanFault.isBlank() && cleanSolution.isBlank())) return
        viewModelScope.launch {
            val savedPhotoPath = photoUri?.let { persistTechNotePhoto(it) }
            val combinedSummary = buildString {
                if (cleanFault.isNotBlank()) appendLine("Falla: $cleanFault")
                if (cleanVoltage.isNotBlank()) appendLine("Voltaje medido: $cleanVoltage")
                if (cleanSolution.isNotBlank()) append("Solución: $cleanSolution")
            }.trim()
            val note = TechNote(
                id = UUID.randomUUID().toString(),
                motherboardModel = cleanModel,
                title = cleanFault.ifBlank { "Reparación en mesa" },
                noteText = combinedSummary,
                faultDescription = cleanFault,
                measuredVoltage = cleanVoltage,
                solutionApplied = cleanSolution,
                photoPath = savedPhotoPath
            )
            dataStore.saveTechNote(note)
            _workshopFeedback.value = "Nota guardada en Bitácora Rápida offline."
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

    fun downloadAndPrepareUpdate(release: AppReleaseInfo, currentTag: String) {
        val apkUrl = release.apkDownloadUrl?.takeIf { it.isNotBlank() }
        if (apkUrl == null) {
            _updateUiState.value = UpdateCheckUiState.Error(
                message = "El release ${release.tagName} aún no tiene un archivo .apk directo en assets.",
                currentTag = currentTag
            )
            return
        }

        updateDownloadJob?.cancel()
        updateDownloadJob = viewModelScope.launch {
            _updateUiState.value = UpdateCheckUiState.Downloading(
                release = release,
                currentTag = currentTag,
                downloadProgress = 0f,
                downloadedBytes = 0L,
                totalBytes = release.apkSizeBytes
            )
            try {
                val targetFile = File(getApplication<Application>().cacheDir, "techdiag_update.apk")
                releaseChecker.downloadApkToCache(
                    apkUrl = apkUrl,
                    targetFile = targetFile,
                    expectedSizeBytes = release.apkSizeBytes,
                    onProgress = { progress, downloaded, total ->
                        _updateUiState.value = UpdateCheckUiState.Downloading(
                            release = release,
                            currentTag = currentTag,
                            downloadProgress = progress,
                            downloadedBytes = downloaded,
                            totalBytes = total
                        )
                    }
                )
                _updateUiState.value = UpdateCheckUiState.ReadyToInstall(
                    release = release,
                    currentTag = currentTag,
                    apkPath = targetFile.absolutePath
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Error descargando APK desde GitHub Releases", e)
                _updateUiState.value = UpdateCheckUiState.Error(
                    message = e.localizedMessage ?: "No se pudo descargar el archivo APK.",
                    currentTag = currentTag
                )
            }
        }
    }

    fun cancelUpdateDownload(release: AppReleaseInfo, currentTag: String) {
        updateDownloadJob?.cancel()
        updateDownloadJob = null
        _updateUiState.value = UpdateCheckUiState.UpdateAvailable(release, currentTag)
    }

    fun markVersionInstalled(tag: String) {
        viewModelScope.launch {
            dataStore.setTrackedVersion(tag)
            _workshopFeedback.value = "Versión $tag registrada en DataStore."
            _updateUiState.value = UpdateCheckUiState.Hidden
        }
    }

    fun dismissUpdateDialog() {
        updateDownloadJob?.cancel()
        updateDownloadJob = null
        _updateUiState.value = UpdateCheckUiState.Hidden
    }

    fun scanDeviceLabel(uri: Uri) {
        if (_isScanningLabel.value) return
        viewModelScope.launch {
            _isScanningLabel.value = true
            try {
                val bitmap = decodeScaledBitmap(uri, maxDim = 1280)
                if (bitmap == null) {
                    _workshopFeedback.value = "No se pudo leer la imagen capturada."
                    return@launch
                }

                var missingKeyNote = false
                val info: ScannedDeviceInfo = if (isNetworkAvailable()) {
                    try {
                        val visionResult = aiRepository.extractDeviceInfoFromLabel(bitmap)
                        if (visionResult.hasAnyField()) {
                            visionResult
                        } else {
                            Log.w(TAG, "Gemini Vision no detectó campos; probando respaldo ML Kit OCR.")
                            OfflineLabelOcrParser.extractFromBitmap(bitmap)
                        }
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        if (e is GeminiApiException && e.requiresSettingsKey) {
                            missingKeyNote = true
                        }
                        Log.w(TAG, "Gemini Vision falló (${e.message}); activando respaldo offline ML Kit OCR.", e)
                        OfflineLabelOcrParser.extractFromBitmap(bitmap)
                    }
                } else {
                    Log.i(TAG, "Sin conexión a internet; usando ML Kit Text Recognition offline.")
                    OfflineLabelOcrParser.extractFromBitmap(bitmap)
                }

                if (info.hasAnyField()) {
                    val current = _input.value
                    val updatedSymptoms = mergeChargerVoltageIntoSymptoms(
                        existingSymptoms = current.symptoms,
                        chargerVoltage = info.chargerVoltage
                    )
                    _input.value = current.copy(
                        brand = info.brand.ifBlank { current.brand },
                        model = info.model.ifBlank { current.model },
                        motherboardRev = info.motherboardRev.ifBlank { current.motherboardRev },
                        symptoms = updatedSymptoms
                    )
                    _lastScannedLabel.value = info

                    val foundParts = buildList {
                        if (info.brand.isNotBlank()) add(info.brand)
                        if (info.model.isNotBlank()) add(info.model)
                        if (info.motherboardRev.isNotBlank()) add("Placa ${info.motherboardRev}")
                        if (info.chargerVoltage.isNotBlank()) add("⚡ ${info.chargerVoltage}")
                    }
                    val sourcePrefix = when {
                        info.source == LabelScanSource.GEMINI_VISION -> "✨ Gemini Vision"
                        missingKeyNote -> "📡 ML Kit Offline (pega tu API Key en Ajustes para Gemini Vision)"
                        else -> "📡 ML Kit Offline"
                    }
                    _workshopFeedback.value = "$sourcePrefix: ${foundParts.joinToString(" · ")}"
                } else if (missingKeyNote) {
                    _workshopFeedback.value = "Falta configurar tu API Key gratuita de Gemini en Ajustes (ML Kit offline no detectó texto)."
                } else {
                    _workshopFeedback.value = "No se distinguió texto legible. Acerca el zoom, enciende la linterna o toca la pantalla para enfocar."
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Error escaneando etiqueta", e)
                _workshopFeedback.value = "No se pudo escanear la etiqueta: ${e.localizedMessage ?: "error inesperado"}"
            } finally {
                _isScanningLabel.value = false
            }
        }
    }

    private fun mergeChargerVoltageIntoSymptoms(
        existingSymptoms: String,
        chargerVoltage: String
    ): String {
        val cleanVoltage = chargerVoltage.trim()
        if (cleanVoltage.isBlank()) return existingSymptoms
        val chargerLine = "⚡ Cargador etiqueta: $cleanVoltage"
        val existingTrimmed = existingSymptoms.trim()
        if (existingTrimmed.isBlank()) return chargerLine
        val existingLines = existingTrimmed.lines().filterNot {
            it.trim().startsWith("⚡ Cargador etiqueta:")
        }
        return (listOf(chargerLine) + existingLines).joinToString("\n")
    }

    private fun isNetworkAvailable(): Boolean {
        return runCatching {
            val cm = getApplication<Application>()
                .getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
                ?: return false
            val activeNetwork = cm.activeNetwork ?: return false
            val caps = cm.getNetworkCapabilities(activeNetwork) ?: return false
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                (caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
                    caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) ||
                    caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET))
        }.getOrDefault(false)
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

    fun startAcademyPractice(module: AcademyModule, forceNewWithAi: Boolean = false) {
        viewModelScope.launch {
            if (!forceNewWithAi) {
                val cached = dataStore.getCachedPracticeCase(module.id)
                if (cached != null) {
                    _academyPracticeState.value = AcademyPracticeUiState.ReadyForAnswer(
                        module = module,
                        practiceCase = cached,
                        loadedFromCache = true
                    )
                    return@launch
                }
            }

            _academyPracticeState.value = AcademyPracticeUiState.GeneratingCase(module)
            try {
                val generated = aiRepository.generateAcademyPracticeCase(
                    module = module,
                    skillLevel = skillLevel.value,
                    equipmentMode = equipmentMode.value
                )
                dataStore.saveCachedPracticeCase(generated)
                _academyPracticeState.value = AcademyPracticeUiState.ReadyForAnswer(
                    module = module,
                    practiceCase = generated,
                    loadedFromCache = false
                )
            } catch (e: TimeoutCancellationException) {
                Log.w(TAG, "Timeout (8s) generando caso de práctica; activando Modo rápido local", e)
                val localCase = nextLocalPracticeCase(module.id)
                _academyPracticeState.value = AcademyPracticeUiState.ReadyForAnswer(
                    module = module,
                    practiceCase = localCase,
                    loadedFromCache = false
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (aiRepository.isTimeoutOrQuotaFailure(e)) {
                    Log.w(TAG, "Cuota/429 o error transitorio en práctica IA; activando Modo rápido local", e)
                    val localCase = nextLocalPracticeCase(module.id)
                    _academyPracticeState.value = AcademyPracticeUiState.ReadyForAnswer(
                        module = module,
                        practiceCase = localCase,
                        loadedFromCache = false
                    )
                } else {
                    Log.e(TAG, "Error generando caso de práctica", e)
                    _academyPracticeState.value = AcademyPracticeUiState.Error(
                        module = module,
                        message = e.localizedMessage ?: "Error al generar el caso práctico."
                    )
                }
            }
        }
    }

    private fun nextLocalPracticeCase(moduleId: String): SavedPracticeCase {
        val currentIdx = localFallbackCaseIndexByModule[moduleId] ?: 0
        val poolSize = OfflineAcademyPracticeCases.getPoolSize(moduleId).coerceAtLeast(1)
        localFallbackCaseIndexByModule[moduleId] = (currentIdx + 1) % poolSize
        return OfflineAcademyPracticeCases.getLocalCase(moduleId, currentIdx)
    }

    fun submitAcademyAnswer(
        module: AcademyModule,
        practiceCase: SavedPracticeCase,
        studentAnswer: String
    ) {
        val trimmed = studentAnswer.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch {
            if (practiceCase.isLocalFastMode) {
                val localEval = OfflineAcademyPracticeCases.evaluateLocally(practiceCase, trimmed)
                _academyPracticeState.value = AcademyPracticeUiState.Evaluated(
                    module = module,
                    practiceCase = practiceCase,
                    studentAnswer = trimmed,
                    evaluation = localEval
                )
                if (localEval.verdict.equals("CORRECTO", ignoreCase = true) && !module.id.startsWith("custom_")) {
                    dataStore.setAcademyModuleCompleted(module.id, true)
                }
                return@launch
            }

            _academyPracticeState.value = AcademyPracticeUiState.Evaluating(module, practiceCase, trimmed)
            try {
                val eval = aiRepository.evaluateAcademyAnswer(
                    module = module,
                    practiceCase = practiceCase,
                    studentAnswer = trimmed,
                    skillLevel = skillLevel.value,
                    equipmentMode = equipmentMode.value
                )
                _academyPracticeState.value = AcademyPracticeUiState.Evaluated(
                    module = module,
                    practiceCase = practiceCase,
                    studentAnswer = trimmed,
                    evaluation = eval
                )
                if (eval.verdict.equals("CORRECTO", ignoreCase = true) && !module.id.startsWith("custom_")) {
                    dataStore.setAcademyModuleCompleted(module.id, true)
                }
            } catch (e: TimeoutCancellationException) {
                Log.w(TAG, "Timeout (8s) evaluando práctica; usando evaluación local", e)
                val localEval = OfflineAcademyPracticeCases.evaluateLocally(practiceCase, trimmed)
                _academyPracticeState.value = AcademyPracticeUiState.Evaluated(
                    module = module,
                    practiceCase = practiceCase,
                    studentAnswer = trimmed,
                    evaluation = localEval
                )
                if (localEval.verdict.equals("CORRECTO", ignoreCase = true) && !module.id.startsWith("custom_")) {
                    dataStore.setAcademyModuleCompleted(module.id, true)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (aiRepository.isTimeoutOrQuotaFailure(e)) {
                    Log.w(TAG, "Error 429/cuota evaluando práctica; usando evaluación local", e)
                    val localEval = OfflineAcademyPracticeCases.evaluateLocally(practiceCase, trimmed)
                    _academyPracticeState.value = AcademyPracticeUiState.Evaluated(
                        module = module,
                        practiceCase = practiceCase,
                        studentAnswer = trimmed,
                        evaluation = localEval
                    )
                    if (localEval.verdict.equals("CORRECTO", ignoreCase = true) && !module.id.startsWith("custom_")) {
                        dataStore.setAcademyModuleCompleted(module.id, true)
                    }
                } else {
                    Log.e(TAG, "Error evaluando respuesta de práctica", e)
                    _academyPracticeState.value = AcademyPracticeUiState.Error(
                        module = module,
                        message = e.localizedMessage ?: "Error al evaluar tu respuesta."
                    )
                }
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
                    skillLevel = skillLevel.value,
                    equipmentMode = equipmentMode.value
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

    fun analyzeSchematicPageWithAi(
        bitmap: Bitmap,
        pageNumber: Int,
        totalPages: Int,
        documentName: String,
        isCroppedRegion: Boolean
    ) {
        viewModelScope.launch {
            _schematicAiState.value = SchematicAiUiState.Analyzing(
                pageNumber = pageNumber,
                isCroppedRegion = isCroppedRegion,
                partialText = ""
            )
            try {
                val optimizedBitmap = withContext(Dispatchers.IO) {
                    val maxDim = 1280
                    val longest = maxOf(bitmap.width, bitmap.height)
                    if (longest > maxDim) {
                        val scale = maxDim.toFloat() / longest.toFloat()
                        Bitmap.createScaledBitmap(
                            bitmap,
                            (bitmap.width * scale).toInt().coerceAtLeast(1),
                            (bitmap.height * scale).toInt().coerceAtLeast(1),
                            true
                        )
                    } else {
                        bitmap
                    }
                }
                val result = aiRepository.explainSchematicPageStream(
                    bitmap = optimizedBitmap,
                    pageNumber = pageNumber,
                    totalPages = totalPages,
                    documentName = documentName,
                    isCroppedRegion = isCroppedRegion,
                    skillLevel = skillLevel.value,
                    equipmentMode = equipmentMode.value
                ) { partial ->
                    _schematicAiState.value = SchematicAiUiState.Analyzing(
                        pageNumber = pageNumber,
                        isCroppedRegion = isCroppedRegion,
                        partialText = partial
                    )
                }
                _schematicAiState.value = SchematicAiUiState.Ready(
                    pageNumber = pageNumber,
                    isCroppedRegion = isCroppedRegion,
                    explanationText = result
                )
            } catch (e: TimeoutCancellationException) {
                Log.w(TAG, "Timeout analizando esquemático PDF con Gemini Vision", e)
                _schematicAiState.value = SchematicAiUiState.Error(
                    "El análisis superó el tiempo límite. Haz zoom sobre un bloque más pequeño e inténtalo de nuevo."
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Error analizando página de esquemático PDF", e)
                _schematicAiState.value = SchematicAiUiState.Error(
                    e.localizedMessage ?: "No se pudo analizar esta página del esquemático con Gemini Vision."
                )
            }
        }
    }

    fun clearSchematicAiAnalysis() {
        _schematicAiState.value = SchematicAiUiState.Idle
    }

    private suspend fun decodeScaledBitmap(uri: Uri, maxDim: Int = 1280): Bitmap? = withContext(Dispatchers.IO) {
        runCatching {
            val resolver = getApplication<Application>().contentResolver
            val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            resolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, boundsOpts)
            }
            if (boundsOpts.outWidth <= 0 || boundsOpts.outHeight <= 0) return@withContext null

            var sampleSize = 1
            while (boundsOpts.outWidth / (sampleSize * 2) >= maxDim &&
                boundsOpts.outHeight / (sampleSize * 2) >= maxDim
            ) {
                sampleSize *= 2
            }

            val decodeOpts = BitmapFactory.Options().apply {
                inSampleSize = sampleSize
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            val rawBitmap = resolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOpts)
            } ?: return@withContext null

            // Respect EXIF orientation so rotated photos from camera or gallery are upright for Vision & OCR
            val rotationDegrees = runCatching {
                resolver.openInputStream(uri)?.use { exifStream ->
                    when (ExifInterface(exifStream).getAttributeInt(
                        ExifInterface.TAG_ORIENTATION,
                        ExifInterface.ORIENTATION_NORMAL
                    )) {
                        ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                        ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                        ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                        else -> 0f
                    }
                } ?: 0f
            }.getOrDefault(0f)

            val orientedBitmap = if (rotationDegrees != 0f) {
                val matrix = Matrix().apply { postRotate(rotationDegrees) }
                val rotated = Bitmap.createBitmap(
                    rawBitmap,
                    0,
                    0,
                    rawBitmap.width,
                    rawBitmap.height,
                    matrix,
                    true
                )
                if (rotated !== rawBitmap) rawBitmap.recycle()
                rotated
            } else {
                rawBitmap
            }

            // Exact downscale to maximum 1280 px on longest side to optimize upload speed while preserving tiny label sharpness
            val longest = maxOf(orientedBitmap.width, orientedBitmap.height)
            if (longest > maxDim) {
                val scale = maxDim.toFloat() / longest.toFloat()
                val targetW = (orientedBitmap.width * scale).toInt().coerceAtLeast(1)
                val targetH = (orientedBitmap.height * scale).toInt().coerceAtLeast(1)
                val scaled = Bitmap.createScaledBitmap(orientedBitmap, targetW, targetH, true)
                if (scaled !== orientedBitmap) orientedBitmap.recycle()
                scaled
            } else {
                orientedBitmap
            }
        }.getOrNull()
    }
}
