package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.model.DiagnosticReport
import com.example.model.WorkshopCase
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.SlateBg
import com.example.ui.theme.SlateCard
import com.example.ui.theme.TextSecondary

@Composable
fun WorkshopHubScreen(
    checklistProgress: Map<String, Boolean>,
    historyReports: List<DiagnosticReport>,
    workshopCases: List<WorkshopCase>,
    onToggleChecklistStep: (String, Boolean) -> Unit,
    onResetChecklist: (List<String>) -> Unit,
    onOpenReport: (DiagnosticReport) -> Unit,
    onDeleteReport: (String) -> Unit,
    onClearHistory: () -> Unit,
    onSaveWorkshopCase: (String, String, String, String, String, String) -> Unit,
    onDeleteWorkshopCase: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var subMode by rememberSaveable { mutableIntStateOf(0) }

    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier
                .widthIn(max = 840.dp)
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = subMode == 0,
                onClick = { subMode = 0 },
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
                selected = subMode == 1,
                onClick = { subMode = 1 },
                label = { Text("Historial y Taller (${historyReports.size + workshopCases.size})") },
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
            if (subMode == 0) {
                ChecklistsScreen(
                    progress = checklistProgress,
                    onToggleStep = onToggleChecklistStep,
                    onResetGuide = onResetChecklist
                )
            } else {
                HistoryAndWorkshopScreen(
                    historyReports = historyReports,
                    workshopCases = workshopCases,
                    onOpenReport = onOpenReport,
                    onDeleteReport = onDeleteReport,
                    onClearHistory = onClearHistory,
                    onSaveWorkshopCase = onSaveWorkshopCase,
                    onDeleteWorkshopCase = onDeleteWorkshopCase
                )
            }
        }
    }
}
