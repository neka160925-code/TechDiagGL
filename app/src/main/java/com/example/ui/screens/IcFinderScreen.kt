package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.OfflineIcCatalog
import com.example.model.IcComponentEntry
import com.example.model.TechSkillLevel
import com.example.ui.components.TechMonospaceBadge
import com.example.ui.components.TechnicalRichContent
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.CoralError
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.LabCodeBg
import com.example.ui.theme.LabCodeBorder
import com.example.ui.theme.SlateBg
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateCard
import com.example.ui.theme.SlateCardElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.IcAiLookupUiState

@Composable
fun IcFinderScreen(
    skillLevel: TechSkillLevel,
    aiLookupState: IcAiLookupUiState,
    onLookupWithAi: (String) -> Unit,
    onClearAiLookup: () -> Unit,
    onShowToast: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var query by rememberSaveable { mutableStateOf("") }
    var selectedCategory by rememberSaveable { mutableStateOf("Todos") }
    val clipboard = LocalClipboardManager.current

    val filtered = remember(query, selectedCategory) {
        OfflineIcCatalog.search(query, selectedCategory)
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
                            text = "Buscador de ICs y Reemplazos",
                            style = MaterialTheme.typography.headlineSmall,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        TechMonospaceBadge(
                            text = "${OfflineIcCatalog.entries.size} FICHAS",
                            accentColor = CyanAccent,
                            showCopyIcon = false
                        )
                    }
                    Text(
                        text = "Consulta la función, pines críticos de medición y reemplazos compatibles en placas de deshuese (ej. BQ24780S, AO4407A, TPS51225).",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }

            item {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Escribe matrícula: BQ24780S, AO4407A, TPS51225, CD3217...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = CyanAccent) },
                    trailingIcon = {
                        if (query.isNotBlank()) {
                            IconButton(
                                onClick = { query = "" },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(Icons.Default.Close, contentDescription = "Limpiar matrícula", tint = TextSecondary)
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
                        .testTag("ic_finder_search_input")
                )
            }

            // Quick chips + categories
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("BQ24780S", "AO4407A", "AO4406A", "TPS51225", "ISL95858", "W25Q64FW").forEach { quick ->
                            AssistChip(
                                onClick = { query = quick },
                                label = { Text(quick, fontFamily = FontFamily.Monospace, fontSize = 11.5.sp) },
                                colors = AssistChipDefaults.assistChipColors(
                                    containerColor = LabCodeBg,
                                    labelColor = AmberAccent
                                )
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OfflineIcCatalog.categories.forEach { cat ->
                            val selected = selectedCategory == cat
                            FilterChip(
                                selected = selected,
                                onClick = { selectedCategory = cat },
                                label = { Text(cat, fontSize = 12.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = CyanAccent.copy(alpha = 0.2f),
                                    selectedLabelColor = CyanAccent,
                                    containerColor = SlateCard,
                                    labelColor = TextSecondary
                                )
                            )
                        }
                    }
                }
            }

            // AI lookup button when user typed a specific part number
            if (query.trim().length >= 3) {
                item {
                    val isSearching = aiLookupState is IcAiLookupUiState.Searching
                    Button(
                        onClick = { onLookupWithAi(query) },
                        enabled = !isSearching,
                        colors = ButtonDefaults.buttonColors(containerColor = AmberAccent, contentColor = SlateBg),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("ic_lookup_ai_button")
                    ) {
                        if (isSearching) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), color = SlateBg, strokeWidth = 2.dp)
                            Spacer(Modifier.width(8.dp))
                            Text("Consultando matrícula '$query'...", fontWeight = FontWeight.Bold)
                        } else {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Consultar '$query' y reemplazos con IA", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            if (aiLookupState !is IcAiLookupUiState.Idle) {
                item {
                    IcAiLookupResultCard(
                        state = aiLookupState,
                        onClose = onClearAiLookup,
                        onCopyToken = { value, toast ->
                            clipboard.setText(AnnotatedString(value))
                            onShowToast(toast)
                        }
                    )
                }
            }

            if (filtered.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, SlateBorder),
                        colors = CardDefaults.cardColors(containerColor = SlateCard)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Sin coincidencia en el catálogo offline para \"$query\"",
                                style = MaterialTheme.typography.titleSmall,
                                color = AmberAccent
                            )
                            Text(
                                text = "Pulsa el botón superior 'Consultar \"$query\" y reemplazos con IA' para buscar función, pines críticos y compatibles.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                }
            } else {
                items(filtered, key = { it.id }) { entry ->
                    IcEntryCard(
                        entry = entry,
                        skillLevel = skillLevel,
                        onCopy = { value, msg ->
                            clipboard.setText(AnnotatedString(value))
                            onShowToast(msg)
                        }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun IcEntryCard(
    entry: IcComponentEntry,
    skillLevel: TechSkillLevel,
    onCopy: (String, String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, SlateBorder),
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Memory, contentDescription = null, tint = CyanAccent)
                    Column {
                        Text(
                            text = entry.partNumber,
                            fontFamily = FontFamily.Monospace,
                            style = MaterialTheme.typography.titleMedium,
                            color = CyanAccent,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "${entry.category} · ${entry.packageType}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                }
                IconButton(
                    onClick = { onCopy(entry.partNumber, "Matrícula ${entry.partNumber} copiada") },
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(Icons.Default.ContentCopy, contentDescription = "Copiar matrícula", tint = TextSecondary, modifier = Modifier.size(18.dp))
                }
            }

            Text(
                text = if (skillLevel == TechSkillLevel.APPRENTICE) {
                    entry.apprenticeSummary
                } else {
                    entry.expertSummary
                },
                style = MaterialTheme.typography.bodySmall,
                color = TextPrimary
            )

            HorizontalDivider(color = LabCodeBorder)

            Text(
                text = "📌 Pines críticos de medición:",
                style = MaterialTheme.typography.labelMedium,
                color = EmeraldAccent,
                fontWeight = FontWeight.Bold
            )
            entry.criticalPins.forEach { (pinName, expected) ->
                Surface(
                    color = LabCodeBg,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, LabCodeBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onCopy("$pinName: $expected", "Pin $pinName copiado") }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = pinName,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = CyanAccent
                        )
                        Text(
                            text = expected,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextPrimary,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Default.SwapHoriz, contentDescription = null, tint = AmberAccent, modifier = Modifier.size(16.dp))
                Text(
                    text = "Reemplazos compatibles:",
                    style = MaterialTheme.typography.labelMedium,
                    color = AmberAccent,
                    fontWeight = FontWeight.Bold
                )
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                entry.compatibleReplacements.forEach { rep ->
                    TechMonospaceBadge(
                        text = rep,
                        accentColor = if (rep.contains("NO", ignoreCase = false) || rep.contains("NUNCA", ignoreCase = true)) {
                            CoralError
                        } else {
                            EmeraldAccent
                        },
                        onCopy = { onCopy(rep, "Equivalente $rep copiado") }
                    )
                }
            }

            Surface(
                color = SlateCardElevated,
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, AmberAccent.copy(alpha = 0.45f))
            ) {
                Text(
                    text = "⚠️ Nota en mesa: ${entry.replacementNotes}",
                    style = MaterialTheme.typography.bodySmall,
                    color = AmberAccent,
                    modifier = Modifier.padding(10.dp)
                )
            }
        }
    }
}

@Composable
private fun IcAiLookupResultCard(
    state: IcAiLookupUiState,
    onClose: () -> Unit,
    onCopyToken: (String, String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, AmberAccent.copy(alpha = 0.6f)),
        colors = CardDefaults.cardColors(containerColor = LabCodeBg)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            when (state) {
                is IcAiLookupUiState.Idle -> Unit
                is IcAiLookupUiState.Searching -> {
                    Text(
                        text = "Consultando matrícula ${state.query} con IA...",
                        style = MaterialTheme.typography.labelLarge,
                        color = AmberAccent
                    )
                    if (state.partialText.isNotBlank()) {
                        Text(state.partialText, style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                    }
                }
                is IcAiLookupUiState.Ready -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Ficha IA: ${state.query}",
                            style = MaterialTheme.typography.labelLarge,
                            color = CyanAccent,
                            fontWeight = FontWeight.Bold
                        )
                        IconButton(onClick = onClose, modifier = Modifier.minimumInteractiveComponentSize()) {
                            Icon(Icons.Default.Close, contentDescription = "Cerrar resultado IC", tint = TextSecondary)
                        }
                    }
                    TechnicalRichContent(
                        text = state.text,
                        accentColor = CyanAccent,
                        showProbabilityBars = false,
                        showQuickCopyTokens = true,
                        onCopyText = onCopyToken
                    )
                }
                is IcAiLookupUiState.Error -> {
                    Text(state.message, style = MaterialTheme.typography.bodySmall, color = CoralError)
                }
            }
        }
    }
}
