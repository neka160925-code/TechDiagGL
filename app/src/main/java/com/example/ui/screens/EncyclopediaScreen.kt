package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.OfflineBeepAndLedData
import com.example.data.TechnicalGlossaryData
import com.example.model.EncyclopediaCategory
import com.example.model.EncyclopediaItem
import com.example.model.GuidedSolutionStep
import com.example.model.SeverityLevel
import com.example.model.TechSkillLevel
import com.example.ui.components.GuidedStepCard
import com.example.ui.components.TechMonospaceBadge
import com.example.ui.components.TechnicalGlossaryAccordion
import com.example.ui.components.formatTechnicalAnnotatedString
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.CoralError
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.LabCodeBg
import com.example.ui.theme.SlateBg
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateCard
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun EncyclopediaScreen(
    skillLevel: TechSkillLevel,
    onShowToast: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var query by rememberSaveable { mutableStateOf("") }
    var selectedCategory by rememberSaveable { mutableStateOf<EncyclopediaCategory?>(null) }
    val expandedIds = remember { mutableStateMapOf<String, Boolean>() }
    val clipboard = LocalClipboardManager.current

    val filtered = remember(query, selectedCategory) {
        OfflineBeepAndLedData.allItems.filter { item ->
            val matchesCat = selectedCategory == null || item.category == selectedCategory
            val q = query.trim().lowercase()
            val matchesQuery = q.isEmpty() ||
                item.code.lowercase().contains(q) ||
                item.title.lowercase().contains(q) ||
                item.vendor.lowercase().contains(q) ||
                item.meaning.lowercase().contains(q) ||
                item.failingComponent.lowercase().contains(q)
            matchesCat && matchesQuery
        }
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Enciclopedia Offline",
                            style = MaterialTheme.typography.headlineMedium,
                            color = TextPrimary
                        )
                        TechMonospaceBadge(
                            text = skillLevel.shortLabel,
                            accentColor = if (skillLevel == TechSkillLevel.APPRENTICE) EmeraldAccent else AmberAccent,
                            showCopyIcon = false
                        )
                    }
                    Text(
                        text = if (skillLevel == TechSkillLevel.APPRENTICE) {
                            "30 códigos BSOD, pitidos BIOS y LEDs explicados en lenguaje cotidiano, paso a paso y con glosario incluido."
                        } else {
                            "30 códigos BSOD, pitidos BIOS y LEDs orientados a hardware, subsistema afectado y diagnóstico directo."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }

            item {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Buscar ej: 0x0000007B, VIDEO_TDR, AMI 5, Dell 2 ámbar...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = CyanAccent) },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { query = "" }) {
                                Icon(Icons.Default.Close, contentDescription = "Limpiar búsqueda", tint = TextSecondary)
                            }
                        }
                    },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyanAccent,
                        unfocusedBorderColor = SlateBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("encyclopedia_search_input")
                )
            }

            item {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedCategory == null,
                        onClick = { selectedCategory = null },
                        label = { Text("Todos (${OfflineBeepAndLedData.allItems.size})") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CyanAccent,
                            selectedLabelColor = SlateBg,
                            containerColor = SlateCard,
                            labelColor = TextSecondary
                        )
                    )
                    EncyclopediaCategory.entries.forEach { cat ->
                        val count = OfflineBeepAndLedData.allItems.count { it.category == cat }
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text("${cat.label} ($count)") },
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

            items(filtered, key = { it.id }) { item ->
                EncyclopediaCard(
                    item = item,
                    skillLevel = skillLevel,
                    expanded = expandedIds[item.id] ?: false,
                    onToggle = { expandedIds[item.id] = !(expandedIds[item.id] ?: false) },
                    onCopyCode = {
                        clipboard.setText(AnnotatedString(item.code))
                        onShowToast("Código copiado: ${item.code}")
                    },
                    onCopyCommand = { cmd ->
                        clipboard.setText(AnnotatedString(cmd))
                        onShowToast("Comando copiado: $cmd")
                    },
                    onCopy = {
                        val summary = buildString {
                            appendLine("${item.code} - ${item.title} (${item.vendor})")
                            appendLine("Qué significa: ${item.meaning}")
                            appendLine("Componente sospechoso: ${item.failingComponent}")
                            appendLine("Solución paso a paso:")
                            val steps = item.guidedSteps.ifEmpty {
                                item.solutionSteps.mapIndexed { idx, s ->
                                    GuidedSolutionStep("Paso ${idx + 1}: $s", emptyList())
                                }
                            }
                            steps.forEach { step ->
                                appendLine("- ${step.title}")
                                step.instructions.forEach { sub -> appendLine("  * $sub") }
                                if (!step.command.isNullOrBlank()) {
                                    appendLine("  Comando: ${step.command}")
                                }
                            }
                        }
                        clipboard.setText(AnnotatedString(summary))
                        onShowToast("Ficha ${item.code} copiada")
                    }
                )
            }

            if (filtered.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = SlateCard),
                        border = BorderStroke(1.dp, SlateBorder)
                    ) {
                        Text(
                            text = "No hay coincidencias para \"$query\". Prueba buscando el código hexadecimal, marca o síntoma.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EncyclopediaCard(
    item: EncyclopediaItem,
    skillLevel: TechSkillLevel,
    expanded: Boolean,
    onToggle: () -> Unit,
    onCopyCode: () -> Unit,
    onCopyCommand: (String) -> Unit,
    onCopy: () -> Unit
) {
    val severityColor = when (item.severity) {
        SeverityLevel.ALTA -> CoralError
        SeverityLevel.MEDIA -> AmberAccent
        SeverityLevel.BAJA -> EmeraldAccent
    }

    val stepsToShow = remember(item) {
        item.guidedSteps.ifEmpty {
            item.solutionSteps.mapIndexed { idx, s ->
                GuidedSolutionStep(title = "Paso ${idx + 1}: $s", instructions = emptyList())
            }
        }
    }

    val glossaryEntries = remember(item) {
        val allText = buildString {
            appendLine(item.title)
            appendLine(item.meaning)
            appendLine(item.failingComponent)
            stepsToShow.forEach { step ->
                appendLine(step.title)
                step.instructions.forEach { appendLine(it) }
                step.command?.let { appendLine(it) }
            }
        }
        TechnicalGlossaryData.extractFromText(
            allText,
            explicitEntries = item.glossaryTerms,
            maxEntries = 10
        )
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, if (expanded) CyanAccent.copy(alpha = 0.6f) else SlateBorder),
        colors = CardDefaults.cardColors(containerColor = SlateCard)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    TechMonospaceBadge(
                        text = item.code,
                        accentColor = CyanAccent,
                        onCopy = onCopyCode
                    )
                    Surface(
                        color = LabCodeBg,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, severityColor.copy(alpha = 0.45f))
                    ) {
                        Text(
                            text = item.severity.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = severityColor,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onCopy,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            Icons.Default.ContentCopy,
                            contentDescription = "Copiar ficha ${item.code}",
                            tint = TextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Icon(
                        if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = if (expanded) "Contraer" else "Expandir",
                        tint = CyanAccent
                    )
                }
            }

            Spacer(Modifier.height(6.dp))
            Text(
                text = item.title,
                style = MaterialTheme.typography.titleSmall,
                color = TextPrimary,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "${item.category.label} · ${item.vendor}",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )

            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier.padding(top = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HorizontalDivider(color = SlateBorder)
                    if (skillLevel == TechSkillLevel.EXPERT) {
                        Text(
                            text = "Subsistema / etapa crítica afectada:",
                            style = MaterialTheme.typography.labelLarge,
                            color = AmberAccent
                        )
                        Text(
                            text = formatTechnicalAnnotatedString(item.failingComponent),
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = "Diagnóstico técnico:",
                            style = MaterialTheme.typography.labelLarge,
                            color = CyanAccent
                        )
                        Text(
                            text = formatTechnicalAnnotatedString(item.meaning),
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary
                        )
                    } else {
                        Text(
                            text = "Qué ocurrió (en palabras sencillas):",
                            style = MaterialTheme.typography.labelLarge,
                            color = CyanAccent
                        )
                        Text(
                            text = formatTechnicalAnnotatedString(item.meaning),
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = "Qué componente suele estar fallando:",
                            style = MaterialTheme.typography.labelLarge,
                            color = AmberAccent
                        )
                        Text(
                            text = formatTechnicalAnnotatedString(item.failingComponent),
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary
                        )
                    }

                    Text(
                        text = if (skillLevel == TechSkillLevel.APPRENTICE) {
                            "Cómo solucionarlo paso a paso (guía detallada):"
                        } else {
                            "Protocolo de resolución directa:"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = EmeraldAccent
                    )
                    stepsToShow.forEachIndexed { idx, step ->
                        GuidedStepCard(
                            stepNumber = idx + 1,
                            step = step,
                            accentColor = EmeraldAccent,
                            onCopyCommand = onCopyCommand
                        )
                    }

                    if (glossaryEntries.isNotEmpty()) {
                        TechnicalGlossaryAccordion(
                            entries = glossaryEntries,
                            initiallyExpanded = skillLevel == TechSkillLevel.APPRENTICE
                        )
                    }
                }
            }
        }
    }
}
