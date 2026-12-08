package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.OfflineChecklistsData
import com.example.model.ChecklistStep
import com.example.ui.components.formatTechnicalAnnotatedString
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.LabCodeBg
import com.example.ui.theme.SlateBg
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateCard
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun ChecklistsScreen(
    progress: Map<String, Boolean>,
    onToggleStep: (String, Boolean) -> Unit,
    onResetGuide: (List<String>) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedGuideIndex by rememberSaveable { mutableIntStateOf(0) }
    val guides = OfflineChecklistsData.guides
    val activeGuide = guides[selectedGuideIndex.coerceIn(0, guides.lastIndex)]
    val completedCount = activeGuide.steps.count { progress[it.id] == true }
    val totalCount = activeGuide.steps.size.coerceAtLeast(1)
    val ratio = completedCount.toFloat() / totalCount.toFloat()

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Checklists de Mesa",
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = "5 protocolos guiados paso a paso con explicación práctica de cómo probar cada etapa.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    guides.forEachIndexed { idx, guide ->
                        val shortLabel = when (idx) {
                            0 -> "No Enciende"
                            1 -> "Sin Video"
                            2 -> "Sobrecalentamiento"
                            3 -> "Bucle Windows"
                            else -> "Preventivo"
                        }
                        FilterChip(
                            selected = selectedGuideIndex == idx,
                            onClick = { selectedGuideIndex = idx },
                            label = { Text(shortLabel) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CyanAccent,
                                selectedLabelColor = SlateBg,
                                containerColor = SlateCard,
                                labelColor = TextSecondary
                            )
                        )
                    }
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, CyanAccent.copy(alpha = 0.5f)),
                    colors = CardDefaults.cardColors(containerColor = SlateCard)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = activeGuide.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = CyanAccent
                                )
                                Text(
                                    text = "${activeGuide.subtitle} · Est. ${activeGuide.estimatedTime}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                            TextButton(
                                onClick = {
                                    onResetGuide(activeGuide.steps.map { it.id })
                                }
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = "Reiniciar checklist", tint = TextSecondary)
                                Text("Reiniciar", color = TextSecondary)
                            }
                        }

                        LinearProgressIndicator(
                            progress = { ratio },
                            modifier = Modifier.fillMaxWidth(),
                            color = EmeraldAccent,
                            trackColor = SlateBg
                        )
                        Text(
                            text = "Progreso: $completedCount de ${activeGuide.steps.size} comprobaciones completadas",
                            style = MaterialTheme.typography.labelMedium,
                            color = EmeraldAccent
                        )
                    }
                }
            }

            items(activeGuide.steps, key = { it.id }) { step ->
                ChecklistStepCard(
                    step = step,
                    checked = progress[step.id] == true,
                    onCheckedChange = { isChecked -> onToggleStep(step.id, isChecked) }
                )
            }
        }
    }
}

@Composable
private fun ChecklistStepCard(
    step: ChecklistStep,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) },
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(
            1.dp,
            if (checked) EmeraldAccent.copy(alpha = 0.6f) else SlateBorder
        ),
        colors = CardDefaults.cardColors(
            containerColor = if (checked) SlateCard.copy(alpha = 0.75f) else SlateCard
        )
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Checkbox(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = CheckboxDefaults.colors(
                    checkedColor = EmeraldAccent,
                    uncheckedColor = CyanAccent,
                    checkmarkColor = SlateBg
                )
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = step.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = if (checked) EmeraldAccent else TextPrimary,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = formatTechnicalAnnotatedString(step.explanation),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                Surface(
                    color = LabCodeBg,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, EmeraldAccent.copy(alpha = 0.35f))
                ) {
                    Text(
                        text = formatTechnicalAnnotatedString("Resultado esperado: ${step.expectedResult}"),
                        style = MaterialTheme.typography.labelSmall,
                        color = EmeraldAccent,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                    )
                }
            }
        }
    }
}
