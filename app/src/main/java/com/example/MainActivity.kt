package com.example

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.content.FileProvider
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.InstallMobile
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import java.io.File
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ai.GeminiRestClient
import com.example.data.GitHubReleaseChecker
import com.example.ui.components.ApiKeySettingsDialog
import com.example.ui.components.LocalOpenApiKeySettings
import com.example.ui.screens.AcademyScreen
import com.example.ui.screens.DiagnosticLabScreen
import com.example.ui.screens.EncyclopediaScreen
import com.example.ui.screens.PrecisionLabSplashScreen
import com.example.ui.screens.SmdMagnifierDialog
import com.example.ui.screens.WorkshopHubScreen
import com.example.ui.screens.WorkshopManualScreen
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.CoralError
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.LabCodeBg
import com.example.ui.theme.LabCodeBorder
import com.example.ui.theme.SlateBg
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateCard
import com.example.ui.theme.TechDiagGLTheme
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.TechDiagViewModel
import com.example.viewmodel.UpdateCheckUiState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private enum class MainTab(
    val label: String,
    val icon: ImageVector,
    val testTag: String
) {
    DIAGNOSTIC("Test", Icons.Default.Science, "tab_diagnostic"),
    ENCYCLOPEDIA("Códigos", Icons.Default.Memory, "tab_encyclopedia"),
    MANUAL("Manual", Icons.Default.MenuBook, "tab_manual"),
    ACADEMY("Curso", Icons.Default.School, "tab_academy"),
    WORKSHOP("Taller", Icons.Default.Build, "tab_workshop")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configurar FirebaseApp y App Check antes de inicializar UI o ViewModels
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        setContent {
            TechDiagGLTheme {
                var showSplash by rememberSaveable { mutableStateOf(true) }

                LaunchedEffect(Unit) {
                    if (showSplash) {
                        delay(1200L)
                        showSplash = false
                    }
                }

                Box(modifier = Modifier.fillMaxSize()) {
                    TechDiagApp()
                    AnimatedVisibility(
                        visible = showSplash,
                        enter = fadeIn(animationSpec = tween(150)),
                        exit = fadeOut(animationSpec = tween(260))
                    ) {
                        PrecisionLabSplashScreen()
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TechDiagApp(
    viewModel: TechDiagViewModel = viewModel()
) {
    var selectedTabIndex by rememberSaveable { mutableIntStateOf(0) }
    var workshopSubMode by rememberSaveable { mutableIntStateOf(0) }
    val tabs = MainTab.entries
    val context = LocalContext.current

    val input by viewModel.input.collectAsStateWithLifecycle()
    val skillLevel by viewModel.skillLevel.collectAsStateWithLifecycle()
    val equipmentMode by viewModel.equipmentMode.collectAsStateWithLifecycle()
    val attachedImageUri by viewModel.attachedImageUri.collectAsStateWithLifecycle()
    val aiUiState by viewModel.aiUiState.collectAsStateWithLifecycle()
    val interrogationMessages by viewModel.interrogationMessages.collectAsStateWithLifecycle()
    val interrogationStreamingText by viewModel.interrogationStreamingText.collectAsStateWithLifecycle()
    val isInterrogating by viewModel.isInterrogating.collectAsStateWithLifecycle()
    val interrogationError by viewModel.interrogationError.collectAsStateWithLifecycle()
    val workshopFeedback by viewModel.workshopFeedback.collectAsStateWithLifecycle()
    val historyReports by viewModel.historyReports.collectAsStateWithLifecycle()
    val workshopCases by viewModel.workshopCases.collectAsStateWithLifecycle()
    val techNotes by viewModel.techNotes.collectAsStateWithLifecycle()
    val checklistProgress by viewModel.checklistProgress.collectAsStateWithLifecycle()
    val trackedVersion by viewModel.trackedVersion.collectAsStateWithLifecycle()
    val updateUiState by viewModel.updateUiState.collectAsStateWithLifecycle()
    val completedAcademyModules by viewModel.completedAcademyModules.collectAsStateWithLifecycle()
    val academyPracticeState by viewModel.academyPracticeState.collectAsStateWithLifecycle()
    val customLessonState by viewModel.customLessonState.collectAsStateWithLifecycle()
    val powerSupplyAiState by viewModel.powerSupplyAiState.collectAsStateWithLifecycle()
    val icAiLookupState by viewModel.icAiLookupState.collectAsStateWithLifecycle()
    val schematicAiState by viewModel.schematicAiState.collectAsStateWithLifecycle()
    val isScanningLabel by viewModel.isScanningLabel.collectAsStateWithLifecycle()
    val lastScannedLabel by viewModel.lastScannedLabel.collectAsStateWithLifecycle()
    val isExportingPdf by viewModel.isExportingPdf.collectAsStateWithLifecycle()
    val userGeminiApiKey by viewModel.userGeminiApiKey.collectAsStateWithLifecycle()
    val hasConfiguredApiKey = remember(userGeminiApiKey) {
        GeminiRestClient.resolveEffectiveApiKey(userGeminiApiKey).isConfigured
    }

    var showSmdMagnifier by remember { mutableStateOf(false) }
    var showApiKeySettings by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    val showToast: (String) -> Unit = remember {
        { message ->
            coroutineScope.launch {
                snackbarHostState.currentSnackbarData?.dismiss()
                snackbarHostState.showSnackbar(message)
            }
        }
    }

    if (selectedTabIndex != 0) {
        BackHandler {
            selectedTabIndex = 0
        }
    }

    CompositionLocalProvider(
        LocalOpenApiKeySettings provides { showApiKeySettings = true }
    ) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = SlateBg,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = SlateBg,
                    titleContentColor = TextPrimary
                ),
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "TechDiagGL",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Surface(
                            color = LabCodeBg,
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(1.dp, LabCodeBorder)
                        ) {
                            Text(
                                text = trackedVersion,
                                fontFamily = FontFamily.Monospace,
                                style = MaterialTheme.typography.labelSmall,
                                color = CyanAccent,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                },
                actions = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.padding(end = 4.dp)
                    ) {
                        OutlinedButton(
                            onClick = { showSmdMagnifier = true },
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, EmeraldAccent.copy(alpha = 0.65f)),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = LabCodeBg,
                                contentColor = EmeraldAccent
                            ),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("open_smd_magnifier_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.ZoomIn,
                                contentDescription = "Abrir Lupa SMD con linterna",
                                tint = EmeraldAccent,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "Lupa SMD",
                                style = MaterialTheme.typography.labelMedium,
                                color = EmeraldAccent,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                        IconButton(
                            onClick = { showApiKeySettings = true },
                            modifier = Modifier.testTag("open_api_key_settings_button")
                        ) {
                            Icon(
                                Icons.Default.Settings,
                                contentDescription = "Ajustes de API Key de Gemini",
                                tint = if (hasConfiguredApiKey) CyanAccent else AmberAccent
                            )
                        }
                        IconButton(
                            onClick = viewModel::checkForUpdates,
                            modifier = Modifier.testTag("check_updates_button")
                        ) {
                            Icon(
                                Icons.Default.SystemUpdate,
                                contentDescription = "Buscar actualizaciones",
                                tint = CyanAccent
                            )
                        }
                    }
                }
            )
        },
        bottomBar = {
            Column {
                HorizontalDivider(thickness = 1.dp, color = SlateBorder)
                NavigationBar(
                    containerColor = SlateCard,
                    contentColor = TextPrimary,
                    windowInsets = WindowInsets.navigationBars
                ) {
                    tabs.forEachIndexed { index, tab ->
                        NavigationBarItem(
                            selected = selectedTabIndex == index,
                            onClick = { selectedTabIndex = index },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = {
                                Text(
                                    text = tab.label,
                                    fontSize = 11.sp,
                                    softWrap = false,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            modifier = Modifier.testTag(tab.testTag),
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = SlateBg,
                                selectedTextColor = CyanAccent,
                                indicatorColor = CyanAccent,
                                unselectedIconColor = TextSecondary,
                                unselectedTextColor = TextSecondary
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (tabs[selectedTabIndex]) {
                MainTab.DIAGNOSTIC -> DiagnosticLabScreen(
                    input = input,
                    skillLevel = skillLevel,
                    equipmentMode = equipmentMode,
                    attachedImageUri = attachedImageUri,
                    uiState = aiUiState,
                    workshopCasesCount = workshopCases.size,
                    interrogationMessages = interrogationMessages,
                    interrogationStreamingText = interrogationStreamingText,
                    isInterrogating = isInterrogating,
                    interrogationError = interrogationError,
                    workshopFeedback = workshopFeedback,
                    isScanningLabel = isScanningLabel,
                    lastScannedLabel = lastScannedLabel,
                    isExportingPdf = isExportingPdf,
                    onSkillLevelChange = viewModel::setSkillLevel,
                    onEquipmentModeChange = viewModel::setEquipmentMode,
                    onOpenPowerAnalyzer = {
                        workshopSubMode = 2
                        selectedTabIndex = MainTab.WORKSHOP.ordinal
                    },
                    onOpenIcFinder = {
                        workshopSubMode = 3
                        selectedTabIndex = MainTab.WORKSHOP.ordinal
                    },
                    onOpenSchematicViewer = {
                        workshopSubMode = 7
                        selectedTabIndex = MainTab.WORKSHOP.ordinal
                    },
                    onBrandChange = viewModel::updateBrand,
                    onModelChange = viewModel::updateModel,
                    onMotherboardChange = viewModel::updateMotherboardRev,
                    onSymptomsChange = viewModel::updateSymptoms,
                    onFanChange = viewModel::updateFanBehavior,
                    onLedChange = viewModel::updateLedBehavior,
                    onPowerDrawChange = viewModel::updateLabPowerDraw,
                    onWebSearchToggle = viewModel::updateUseWebSearch,
                    onImageSelected = viewModel::setAttachedImage,
                    onClearImage = viewModel::clearAttachedImage,
                    onScanModelLabel = viewModel::scanDeviceLabel,
                    onDismissScannedLabel = viewModel::dismissLastScannedLabel,
                    onExportPdf = { report ->
                        viewModel.exportReportToPdf(report) { pdfUri ->
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "application/pdf"
                                putExtra(Intent.EXTRA_STREAM, pdfUri)
                                putExtra(
                                    Intent.EXTRA_SUBJECT,
                                    "Informe Técnico TechDiagGL - ${report.brand} ${report.model}".trim()
                                )
                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            }
                            runCatching {
                                context.startActivity(
                                    Intent.createChooser(shareIntent, "Compartir Informe PDF por WhatsApp o correo")
                                )
                            }.onFailure {
                                showToast("PDF generado en caché, pero no hay app disponible para compartir.")
                            }
                        }
                    },
                    onRunDiagnosis = viewModel::runDiagnosis,
                    onSendInterrogation = viewModel::sendInterrogationMessage,
                    onSaveWorkshopCase = viewModel::saveWorkshopCase,
                    onShowToast = showToast,
                    onClearFeedback = viewModel::clearFeedback
                )

                MainTab.ENCYCLOPEDIA -> EncyclopediaScreen(
                    skillLevel = skillLevel,
                    onShowToast = showToast
                )

                MainTab.MANUAL -> WorkshopManualScreen(
                    onShowToast = showToast
                )

                MainTab.ACADEMY -> AcademyScreen(
                    completedModules = completedAcademyModules,
                    checklistProgress = checklistProgress,
                    skillLevel = skillLevel,
                    onSkillLevelChange = viewModel::setSkillLevel,
                    equipmentMode = equipmentMode,
                    onEquipmentModeChange = viewModel::setEquipmentMode,
                    practiceState = academyPracticeState,
                    customLessonState = customLessonState,
                    onToggleModuleCompleted = viewModel::toggleAcademyModuleCompleted,
                    onToggleChecklistStep = viewModel::toggleChecklistStep,
                    onStartPractice = viewModel::startAcademyPractice,
                    onSubmitAnswer = viewModel::submitAcademyAnswer,
                    onDismissPractice = viewModel::dismissAcademyPractice,
                    onGenerateCustomLesson = viewModel::generateCustomLesson,
                    onClearCustomLesson = viewModel::clearCustomLesson,
                    onShowToast = showToast
                )

                MainTab.WORKSHOP -> WorkshopHubScreen(
                    subMode = workshopSubMode,
                    onSubModeChange = { workshopSubMode = it },
                    skillLevel = skillLevel,
                    onSkillLevelChange = viewModel::setSkillLevel,
                    equipmentMode = equipmentMode,
                    onEquipmentModeChange = viewModel::setEquipmentMode,
                    suggestedBoardCode = input.motherboardRev.trim()
                        .ifBlank { "${input.brand.trim()} ${input.model.trim()}".trim() },
                    checklistProgress = checklistProgress,
                    historyReports = historyReports,
                    workshopCases = workshopCases,
                    techNotes = techNotes,
                    powerSupplyAiState = powerSupplyAiState,
                    icAiLookupState = icAiLookupState,
                    schematicAiState = schematicAiState,
                    onToggleChecklistStep = viewModel::toggleChecklistStep,
                    onResetChecklist = viewModel::resetChecklist,
                    onOpenReport = { report ->
                        viewModel.openHistoryReport(report)
                        selectedTabIndex = 0
                    },
                    onDeleteReport = viewModel::deleteHistoryReport,
                    onClearHistory = viewModel::clearAllHistory,
                    onSaveWorkshopCase = viewModel::saveWorkshopCase,
                    onDeleteWorkshopCase = viewModel::deleteWorkshopCase,
                    onSaveTechNote = viewModel::saveTechNote,
                    onDeleteTechNote = viewModel::deleteTechNote,
                    onAnalyzePowerWithAi = viewModel::analyzeBenchPowerWithAi,
                    onClearPowerAi = viewModel::clearPowerSupplyAi,
                    onLookupIcWithAi = viewModel::lookupIcWithAi,
                    onClearIcAiLookup = viewModel::clearIcAiLookup,
                    onAnalyzeSchematicBitmap = viewModel::analyzeSchematicPageWithAi,
                    onClearSchematicAi = viewModel::clearSchematicAiAnalysis,
                    onShowToast = showToast
                )
            }
        }
    }

    if (showSmdMagnifier) {
        SmdMagnifierDialog(
            onDismiss = { showSmdMagnifier = false },
            onShowToast = showToast
        )
    }

    if (showApiKeySettings) {
        ApiKeySettingsDialog(
            savedUserKey = userGeminiApiKey,
            onSaveApiKey = viewModel::saveUserGeminiApiKey,
            onDismiss = { showApiKeySettings = false },
            onShowToast = showToast
        )
    }

    if (updateUiState !is UpdateCheckUiState.Hidden) {
        GitHubUpdateDialog(
            state = updateUiState,
            onDismiss = viewModel::dismissUpdateDialog,
            onStartDirectDownload = viewModel::downloadAndPrepareUpdate,
            onCancelDownload = viewModel::cancelUpdateDownload,
            onRetryCheck = viewModel::checkForUpdates,
            onMarkInstalled = viewModel::markVersionInstalled,
            onShowToast = showToast
        )
    }
    }
}

@Composable
private fun GitHubUpdateDialog(
    state: UpdateCheckUiState,
    onDismiss: () -> Unit,
    onStartDirectDownload: (com.example.model.AppReleaseInfo, String) -> Unit,
    onCancelDownload: (com.example.model.AppReleaseInfo, String) -> Unit,
    onRetryCheck: () -> Unit,
    onMarkInstalled: (String) -> Unit,
    onShowToast: (String) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var pendingPermissionInstallPath by remember { mutableStateOf<String?>(null) }

    // Dispara la instalación automáticamente apenas termina la descarga al 100%
    LaunchedEffect(state) {
        if (state is UpdateCheckUiState.ReadyToInstall) {
            val launchedSettings = launchApkInstaller(context, File(state.apkPath), onShowToast)
            if (launchedSettings) {
                pendingPermissionInstallPath = state.apkPath
            }
        }
    }

    // Si el usuario fue a Ajustes a conceder "Instalar apps desconocidas", reintenta automáticamente al volver
    DisposableEffect(lifecycleOwner, pendingPermissionInstallPath) {
        val observer = LifecycleEventObserver { _, event ->
            val path = pendingPermissionInstallPath
            if (event == Lifecycle.Event.ON_RESUME && path != null) {
                val canInstall = Build.VERSION.SDK_INT < Build.VERSION_CODES.O ||
                    context.packageManager.canRequestPackageInstalls()
                if (canInstall) {
                    pendingPermissionInstallPath = null
                    launchApkInstaller(context, File(path), onShowToast)
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    AlertDialog(
        onDismissRequest = {
            if (state !is UpdateCheckUiState.Downloading) onDismiss()
        },
        containerColor = SlateCard,
        titleContentColor = TextPrimary,
        textContentColor = TextPrimary,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    Icons.Default.SystemUpdate,
                    contentDescription = null,
                    tint = CyanAccent
                )
                Text("Actualizaciones GitHub")
            }
        },
        text = {
            when (state) {
                is UpdateCheckUiState.Hidden -> Unit
                is UpdateCheckUiState.Checking -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(vertical = 8.dp)
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = CyanAccent,
                            strokeWidth = 2.5.dp
                        )
                        Text(
                            text = "Consultando GitHub Releases de neka160925-code/TechDiagGL...",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }

                is UpdateCheckUiState.UpToDate -> {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = EmeraldAccent)
                            Text(
                                text = "Tu aplicación está al día",
                                style = MaterialTheme.typography.titleSmall,
                                color = EmeraldAccent
                            )
                        }
                        Text(
                            text = "Versión actual en DataStore: ${state.currentTag}\nÚltimo release publicado: ${state.remoteTag}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }

                is UpdateCheckUiState.UpdateAvailable -> {
                    val release = state.release
                    val sizeMb = if (release.apkSizeBytes > 0) {
                        String.format("%.1f MB", release.apkSizeBytes / (1024.0 * 1024.0))
                    } else null

                    Column(
                        modifier = Modifier.verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            color = EmeraldAccent.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, EmeraldAccent.copy(alpha = 0.5f))
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = "Nueva versión disponible: ${release.tagName}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = EmeraldAccent,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Instalada: ${state.currentTag}${if (sizeMb != null) " · APK: $sizeMb" else ""}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary
                                )
                            }
                        }

                        Text(
                            text = release.changelog,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextPrimary
                        )

                        if (release.apkDownloadUrl != null) {
                            Button(
                                onClick = { onStartDirectDownload(release, state.currentTag) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("update_now_button"),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = EmeraldAccent,
                                    contentColor = SlateBg
                                )
                            ) {
                                Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Actualizar Ahora", fontWeight = FontWeight.Bold)
                            }
                        } else {
                            Surface(
                                color = AmberAccent.copy(alpha = 0.12f),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, AmberAccent.copy(alpha = 0.5f))
                            ) {
                                Text(
                                    text = "El release ${release.tagName} todavía no incluye un archivo .apk en assets para descarga directa.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = AmberAccent,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }

                        OutlinedButton(
                            onClick = { onMarkInstalled(release.tagName) },
                            modifier = Modifier.fillMaxWidth(),
                            border = BorderStroke(1.dp, CyanAccent.copy(alpha = 0.6f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = CyanAccent)
                        ) {
                            Text("Marcar ${release.tagName} como instalada")
                        }
                    }
                }

                is UpdateCheckUiState.Downloading -> {
                    val pct = (state.downloadProgress * 100).toInt().coerceIn(0, 100)
                    val downloadedMb = state.downloadedBytes / (1024.0 * 1024.0)
                    val totalText = if (state.totalBytes > 0L) {
                        String.format("%.1f / %.1f MB", downloadedMb, state.totalBytes / (1024.0 * 1024.0))
                    } else {
                        String.format("%.1f MB descargados", downloadedMb)
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "Descargando ${state.release.tagName} dentro de la app...",
                            style = MaterialTheme.typography.titleSmall,
                            color = CyanAccent,
                            fontWeight = FontWeight.Bold
                        )
                        LinearProgressIndicator(
                            progress = { state.downloadProgress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .testTag("update_download_progress"),
                            color = EmeraldAccent,
                            trackColor = SlateBg
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = totalText,
                                fontFamily = FontFamily.Monospace,
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                            Text(
                                text = "$pct%",
                                fontFamily = FontFamily.Monospace,
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldAccent,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        OutlinedButton(
                            onClick = { onCancelDownload(state.release, state.currentTag) },
                            modifier = Modifier.fillMaxWidth(),
                            border = BorderStroke(1.dp, CoralError.copy(alpha = 0.6f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = CoralError)
                        ) {
                            Text("Cancelar descarga")
                        }
                    }
                }

                is UpdateCheckUiState.ReadyToInstall -> {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = EmeraldAccent)
                            Text(
                                text = "APK ${state.release.tagName} descargado (100%)",
                                style = MaterialTheme.typography.titleSmall,
                                color = EmeraldAccent,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = "Si el instalador de Android no abrió automáticamente o acabas de conceder el permiso de instalación, pulsa abajo.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        Button(
                            onClick = {
                                val openedSettings = launchApkInstaller(context, File(state.apkPath), onShowToast)
                                if (openedSettings) {
                                    pendingPermissionInstallPath = state.apkPath
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("install_downloaded_apk_button"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CyanAccent,
                                contentColor = SlateBg
                            )
                        ) {
                            Icon(Icons.Default.InstallMobile, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Instalar APK ahora", fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = { onMarkInstalled(state.release.tagName) },
                            modifier = Modifier.fillMaxWidth(),
                            border = BorderStroke(1.dp, EmeraldAccent.copy(alpha = 0.6f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = EmeraldAccent)
                        ) {
                            Text("Marcar ${state.release.tagName} como instalada")
                        }
                    }
                }

                is UpdateCheckUiState.Error -> {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.Warning, contentDescription = null, tint = CoralError)
                            Text(
                                text = "Error de actualización",
                                style = MaterialTheme.typography.titleSmall,
                                color = CoralError
                            )
                        }
                        Text(
                            text = state.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextPrimary
                        )
                        Text(
                            text = "Versión registrada: ${state.currentTag}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                        Button(
                            onClick = onRetryCheck,
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CyanAccent,
                                contentColor = SlateBg
                            )
                        ) {
                            Text("Reintentar comprobación", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (state !is UpdateCheckUiState.Checking && state !is UpdateCheckUiState.Downloading) {
                TextButton(onClick = onDismiss) {
                    Text("Cerrar", color = AmberAccent)
                }
            }
        }
    )
}

/**
 * Devuelve true si abrió Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES para pedir permiso de instalación.
 */
private fun launchApkInstaller(
    context: Context,
    apkFile: File,
    onShowToast: (String) -> Unit
): Boolean {
    if (!apkFile.exists()) {
        onShowToast("No se encontró el archivo APK descargado en caché.")
        return false
    }
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
        !context.packageManager.canRequestPackageInstalls()
    ) {
        return runCatching {
            val settingsIntent = Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}")
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(settingsIntent)
            onShowToast("Activa 'Permitir desde esta fuente' y vuelve para instalar.")
            true
        }.getOrElse {
            onShowToast("No se pudo abrir la configuración de permisos de instalación.")
            false
        }
    }

    runCatching {
        val uriFileProvider = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            apkFile
        )
        val installIntent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uriFileProvider, "application/vnd.android.package-archive")
            flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK
        }
        context.startActivity(installIntent)
    }.onFailure { err ->
        onShowToast("No se pudo abrir el instalador: ${err.localizedMessage ?: "error de FileProvider"}")
    }
    return false
}
