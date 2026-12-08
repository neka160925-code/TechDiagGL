package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Science
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.ChecklistsScreen
import com.example.ui.screens.DiagnosticLabScreen
import com.example.ui.screens.EncyclopediaScreen
import com.example.ui.screens.HistoryAndWorkshopScreen
import com.example.ui.screens.WorkshopManualScreen
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.SlateBg
import com.example.ui.theme.SlateCard
import com.example.ui.theme.TechDiagGLTheme
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.TechDiagViewModel
import kotlinx.coroutines.launch

private enum class MainTab(
    val label: String,
    val icon: ImageVector,
    val testTag: String
) {
    DIAGNOSTIC("Diagnóstico", Icons.Default.Science, "tab_diagnostic"),
    ENCYCLOPEDIA("Códigos", Icons.Default.Memory, "tab_encyclopedia"),
    MANUAL("Manual", Icons.Default.MenuBook, "tab_manual"),
    CHECKLISTS("Checklists", Icons.Default.Checklist, "tab_checklists"),
    HISTORY("Historial", Icons.Default.History, "tab_history")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configurar FirebaseApp y App Check antes de inicializar UI o ViewModels
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        setContent {
            TechDiagGLTheme {
                TechDiagApp()
            }
        }
    }
}

@Composable
fun TechDiagApp(
    viewModel: TechDiagViewModel = viewModel()
) {
    var selectedTabIndex by rememberSaveable { mutableIntStateOf(0) }
    val tabs = MainTab.entries

    val input by viewModel.input.collectAsStateWithLifecycle()
    val attachedImageUri by viewModel.attachedImageUri.collectAsStateWithLifecycle()
    val aiUiState by viewModel.aiUiState.collectAsStateWithLifecycle()
    val interrogationMessages by viewModel.interrogationMessages.collectAsStateWithLifecycle()
    val interrogationStreamingText by viewModel.interrogationStreamingText.collectAsStateWithLifecycle()
    val isInterrogating by viewModel.isInterrogating.collectAsStateWithLifecycle()
    val interrogationError by viewModel.interrogationError.collectAsStateWithLifecycle()
    val workshopFeedback by viewModel.workshopFeedback.collectAsStateWithLifecycle()
    val historyReports by viewModel.historyReports.collectAsStateWithLifecycle()
    val workshopCases by viewModel.workshopCases.collectAsStateWithLifecycle()
    val checklistProgress by viewModel.checklistProgress.collectAsStateWithLifecycle()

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

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = SlateBg,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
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
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (tabs[selectedTabIndex]) {
                MainTab.DIAGNOSTIC -> DiagnosticLabScreen(
                    input = input,
                    attachedImageUri = attachedImageUri,
                    uiState = aiUiState,
                    workshopCasesCount = workshopCases.size,
                    interrogationMessages = interrogationMessages,
                    interrogationStreamingText = interrogationStreamingText,
                    isInterrogating = isInterrogating,
                    interrogationError = interrogationError,
                    workshopFeedback = workshopFeedback,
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
                    onRunDiagnosis = viewModel::runDiagnosis,
                    onSendInterrogation = viewModel::sendInterrogationMessage,
                    onSaveWorkshopCase = viewModel::saveWorkshopCase,
                    onShowToast = showToast,
                    onClearFeedback = viewModel::clearFeedback
                )

                MainTab.ENCYCLOPEDIA -> EncyclopediaScreen(
                    onShowToast = showToast
                )

                MainTab.MANUAL -> WorkshopManualScreen(
                    onShowToast = showToast
                )

                MainTab.CHECKLISTS -> ChecklistsScreen(
                    progress = checklistProgress,
                    onToggleStep = viewModel::toggleChecklistStep,
                    onResetGuide = viewModel::resetChecklist
                )

                MainTab.HISTORY -> HistoryAndWorkshopScreen(
                    historyReports = historyReports,
                    workshopCases = workshopCases,
                    onOpenReport = { report ->
                        viewModel.openHistoryReport(report)
                        selectedTabIndex = 0
                    },
                    onDeleteReport = viewModel::deleteHistoryReport,
                    onClearHistory = viewModel::clearAllHistory,
                    onSaveWorkshopCase = viewModel::saveWorkshopCase,
                    onDeleteWorkshopCase = viewModel::deleteWorkshopCase
                )
            }
        }
    }
}
