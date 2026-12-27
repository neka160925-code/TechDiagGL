package com.example.ui.screens

import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.DiagnosticReport
import com.example.model.TechEquipmentMode
import com.example.model.TechNote
import com.example.model.TechSkillLevel
import com.example.model.WorkshopCase
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.SlateBg
import com.example.ui.theme.SlateCard
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.IcAiLookupUiState
import com.example.viewmodel.PowerSupplyAiUiState
import com.example.viewmodel.SchematicAiUiState

@Composable
fun WorkshopHubScreen(
    subMode: Int,
    onSubModeChange: (Int) -> Unit,
    skillLevel: TechSkillLevel,
    onSkillLevelChange: (TechSkillLevel) -> Unit,
    equipmentMode: TechEquipmentMode,
    onEquipmentModeChange: (TechEquipmentMode) -> Unit,
    suggestedBoardCode: String,
    checklistProgress: Map<String, Boolean>,
    historyReports: List<DiagnosticReport>,
    workshopCases: List<WorkshopCase>,
    techNotes: List<TechNote>,
    powerSupplyAiState: PowerSupplyAiUiState,
    icAiLookupState: IcAiLookupUiState,
    schematicAiState: SchematicAiUiState,
    onToggleChecklistStep: (String, Boolean) -> Unit,
    onResetChecklist: (List<String>) -> Unit,
    onOpenReport: (DiagnosticReport) -> Unit,
    onDeleteReport: (String) -> Unit,
    onClearHistory: () -> Unit,
    onSaveWorkshopCase: (String, String, String, String, String, String) -> Unit,
    onDeleteWorkshopCase: (String) -> Unit,
    onSaveTechNote: (motherboardModel: String, faultDescription: String, measuredVoltage: String, solutionApplied: String, photoUri: Uri?) -> Unit,
    onDeleteTechNote: (String) -> Unit,
    onAnalyzePowerWithAi: (String, String, String, String) -> Unit,
    onClearPowerAi: () -> Unit,
    onLookupIcWithAi: (String) -> Unit,
    onClearIcAiLookup: () -> Unit,
    onAnalyzeSchematicBitmap: (Bitmap, Int, Int, String, Boolean) -> Unit,
    onClearSchematicAi: () -> Unit,
    onShowToast: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier
                .widthIn(max = 840.dp)
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = subMode == 7,
                onClick = { onSubModeChange(7) },
                label = { Text("📐 Esquemas PDF") },
                leadingIcon = { Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp)) },
                modifier = Modifier.testTag("workshop_schematic_pdf_chip"),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = CyanAccent,
                    selectedLabelColor = SlateBg,
                    containerColor = SlateCard,
                    labelColor = TextSecondary
                )
            )
            FilterChip(
                selected = subMode == 6,
                onClick = { onSubModeChange(6) },
                label = { Text("🎓 Explicar al Cliente") },
                leadingIcon = { Icon(Icons.Default.RecordVoiceOver, contentDescription = null, modifier = Modifier.size(16.dp)) },
                modifier = Modifier.testTag("workshop_client_explainer_chip"),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = EmeraldAccent,
                    selectedLabelColor = SlateBg,
                    containerColor = SlateCard,
                    labelColor = TextSecondary
                )
            )
            FilterChip(
                selected = subMode == 0,
                onClick = { onSubModeChange(0) },
                label = { Text("Checklists") },
                leadingIcon = { Icon(Icons.Default.Checklist, contentDescription = null, modifier = Modifier.size(16.dp)) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = CyanAccent,
                    selectedLabelColor = SlateBg,
                    containerColor = SlateCard,
                    labelColor = TextSecondary
                )
            )
            FilterChip(
                selected = subMode == 5,
                onClick = { onSubModeChange(5) },
                label = { Text("Calculadoras") },
                leadingIcon = { Icon(Icons.Default.Calculate, contentDescription = null, modifier = Modifier.size(16.dp)) },
                modifier = Modifier.testTag("workshop_calculators_chip"),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = EmeraldAccent,
                    selectedLabelColor = SlateBg,
                    containerColor = SlateCard,
                    labelColor = TextSecondary
                )
            )
            FilterChip(
                selected = subMode == 1,
                onClick = { onSubModeChange(1) },
                label = { Text("Diagnóstico Guiado") },
                leadingIcon = { Icon(Icons.Default.AccountTree, contentDescription = null, modifier = Modifier.size(16.dp)) },
                modifier = Modifier.testTag("workshop_tree_chip"),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = AmberAccent,
                    selectedLabelColor = SlateBg,
                    containerColor = SlateCard,
                    labelColor = TextSecondary
                )
            )
            FilterChip(
                selected = subMode == 2,
                onClick = { onSubModeChange(2) },
                label = { Text("Fuente Lab") },
                leadingIcon = { Icon(Icons.Default.Bolt, contentDescription = null, modifier = Modifier.size(16.dp)) },
                modifier = Modifier.testTag("workshop_power_chip"),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = CyanAccent,
                    selectedLabelColor = SlateBg,
                    containerColor = SlateCard,
                    labelColor = TextSecondary
                )
            )
            FilterChip(
                selected = subMode == 3,
                onClick = { onSubModeChange(3) },
                label = { Text("Buscador ICs") },
                leadingIcon = { Icon(Icons.Default.Memory, contentDescription = null, modifier = Modifier.size(16.dp)) },
                modifier = Modifier.testTag("workshop_ic_finder_chip"),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = AmberAccent,
                    selectedLabelColor = SlateBg,
                    containerColor = SlateCard,
                    labelColor = TextSecondary
                )
            )
            FilterChip(
                selected = subMode == 4,
                onClick = { onSubModeChange(4) },
                label = { Text("Bitácora (${historyReports.size + workshopCases.size + techNotes.size})") },
                leadingIcon = { Icon(Icons.Default.History, contentDescription = null, modifier = Modifier.size(16.dp)) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = EmeraldAccent,
                    selectedLabelColor = SlateBg,
                    containerColor = SlateCard,
                    labelColor = TextSecondary
                )
            )
        }

        Box(modifier = Modifier.fillMaxSize()) {
            when (subMode) {
                0 -> ChecklistsScreen(
                    progress = checklistProgress,
                    onToggleStep = onToggleChecklistStep,
                    onResetGuide = onResetChecklist
                )
                1 -> OfflineDiagnosticTreeScreen(
                    skillLevel = skillLevel,
                    onSkillLevelChange = onSkillLevelChange,
                    equipmentMode = equipmentMode,
                    onEquipmentModeChange = onEquipmentModeChange,
                    onShowToast = onShowToast
                )
                2 -> PowerSupplyAnalyzerScreen(
                    skillLevel = skillLevel,
                    aiState = powerSupplyAiState,
                    onAnalyzeWithAi = onAnalyzePowerWithAi,
                    onClearAi = onClearPowerAi,
                    onShowToast = onShowToast
                )
                3 -> IcFinderScreen(
                    skillLevel = skillLevel,
                    aiLookupState = icAiLookupState,
                    onLookupWithAi = onLookupIcWithAi,
                    onClearAiLookup = onClearIcAiLookup,
                    onShowToast = onShowToast
                )
                5 -> WorkshopCalculatorsScreen(
                    onShowToast = onShowToast
                )
                6 -> ClientExplainerScreen(
                    onShowToast = onShowToast
                )
                7 -> SchematicPdfViewerScreen(
                    suggestedBoardCode = suggestedBoardCode,
                    skillLevel = skillLevel,
                    equipmentMode = equipmentMode,
                    aiState = schematicAiState,
                    onAnalyzeBitmap = onAnalyzeSchematicBitmap,
                    onClearAiAnalysis = onClearSchematicAi,
                    onShowToast = onShowToast
                )
                else -> HistoryAndWorkshopScreen(
                    historyReports = historyReports,
                    workshopCases = workshopCases,
                    techNotes = techNotes,
                    onOpenReport = onOpenReport,
                    onDeleteReport = onDeleteReport,
                    onClearHistory = onClearHistory,
                    onSaveWorkshopCase = onSaveWorkshopCase,
                    onDeleteWorkshopCase = onDeleteWorkshopCase,
                    onSaveTechNote = onSaveTechNote,
                    onDeleteTechNote = onDeleteTechNote,
                    onShowToast = onShowToast
                )
            }
        }
    }
}
