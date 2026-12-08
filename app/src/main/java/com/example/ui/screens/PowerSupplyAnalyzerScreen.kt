package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.WarningAmber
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
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.OfflinePowerSupplyAnalyzer
import com.example.model.TechSkillLevel
import com.example.ui.components.CircularStepBadge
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
import com.example.viewmodel.PowerSupplyAiUiState

@Composable
fun PowerSupplyAnalyzerScreen(
    skillLevel: TechSkillLevel,
    aiState: PowerSupplyAiUiState,
    onAnalyzeWithAi: (standbyText: String, powerPressText: String, voltageText: String, notesText: String) -> Unit,
    onClearAi: () -> Unit,
    onShowToast: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var standbyInput by rememberSaveable { mutableStateOf("0.015") }
    var powerPressInput by rememberSaveable { mutableStateOf("0.350") }
    var useMilliamps by rememberSaveable { mutableStateOf(false) }
    var isShortCc by rememberSaveable { mutableStateOf(false) }
    var isBounceLoop by rememberSaveable { mutableStateOf(false) }
    var voltageSelected by rememberSaveable { mutableStateOf("19.0V") }
    var extraNotes by rememberSaveable { mutableStateOf("") }

    val clipboard = LocalClipboardManager.current

    val standbyAmps = remember(standbyInput, useMilliamps) {
        OfflinePowerSupplyAnalyzer.parseToAmps(standbyInput, useMilliamps)
    }
    val powerPressAmps = remember(powerPressInput, useMilliamps) {
        OfflinePowerSupplyAnalyzer.parseToAmps(powerPressInput, useMilliamps)
    }
    val appliedVolts = remember(voltageSelected) {
        voltageSelected.replace("V", "").trim().toDoubleOrNull() ?: 19.0
    }

    val diagnosis = remember(standbyAmps, powerPressAmps, isShortCc, isBounceLoop, appliedVolts) {
        OfflinePowerSupplyAnalyzer.analyze(
            standbyAmps = standbyAmps,
            powerPressAmps = powerPressAmps,
            isTotalShortCC = isShortCc,
            isBounceLoop = isBounceLoop,
            appliedVolts = appliedVolts
        )
    }

    val stageLabels = listOf("VIN", "FETs", "ALW", "EC", "RAM", "VCore", "POST")
    val stageColor = when {
        diagnosis.stageIndex <= 2 -> CoralError
        diagnosis.stageIndex in 3..5 -> AmberAccent
        else -> EmeraldAccent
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
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, CyanAccent.copy(alpha = 0.5f)),
                    colors = CardDefaults.cardColors(containerColor = SlateCard)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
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
                                Icon(Icons.Default.Bolt, contentDescription = null, tint = CyanAccent)
                                Column {
                                    Text(
                                        text = "Analizador de Fuente de Laboratorio",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = TextPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "Ingresa el amperaje en reposo y al presionar Power para ubicar en qué etapa se detuvo la placa.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                            }
                            TechMonospaceBadge(
                                text = skillLevel.shortLabel,
                                accentColor = if (skillLevel == TechSkillLevel.APPRENTICE) EmeraldAccent else AmberAccent,
                                showCopyIcon = false
                            )
                        }

                        // Quick presets
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OfflinePowerSupplyAnalyzer.presets.forEach { preset ->
                                AssistChip(
                                    onClick = {
                                        useMilliamps = false
                                        standbyInput = preset.standbyAmps
                                        powerPressInput = preset.powerPressAmps
                                        isShortCc = preset.label.contains("Corto", ignoreCase = true)
                                        isBounceLoop = preset.label.contains("loop", ignoreCase = true)
                                    },
                                    label = {
                                        Text(
                                            text = preset.label,
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = 11.5.sp
                                        )
                                    },
                                    colors = AssistChipDefaults.assistChipColors(
                                        containerColor = LabCodeBg,
                                        labelColor = CyanAccent
                                    ),
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                )
                            }
                        }

                        // Voltage & unit selector
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf("19.0V", "20.0V", "12.0V").forEach { v ->
                                    val selected = voltageSelected == v
                                    FilterChip(
                                        selected = selected,
                                        onClick = { voltageSelected = v },
                                        label = {
                                            Text(
                                                text = v,
                                                fontFamily = FontFamily.Monospace,
                                                fontSize = 11.5.sp
                                            )
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = CyanAccent.copy(alpha = 0.2f),
                                            selectedLabelColor = CyanAccent,
                                            containerColor = LabCodeBg,
                                            labelColor = TextSecondary
                                        )
                                    )
                                }
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = if (useMilliamps) "Unidad: mA" else "Unidad: A",
                                    fontFamily = FontFamily.Monospace,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EmeraldAccent
                                )
                                Switch(
                                    checked = useMilliamps,
                                    onCheckedChange = { toMa ->
                                        val curSb = OfflinePowerSupplyAnalyzer.parseToAmps(standbyInput, useMilliamps)
                                        val curPp = OfflinePowerSupplyAnalyzer.parseToAmps(powerPressInput, useMilliamps)
                                        useMilliamps = toMa
                                        if (curSb != null) {
                                            standbyInput = if (toMa) (curSb * 1000).toInt().toString()
                                            else String.format("%.3f", curSb)
                                        }
                                        if (curPp != null) {
                                            powerPressInput = if (toMa) (curPp * 1000).toInt().toString()
                                            else String.format("%.3f", curPp)
                                        }
                                    },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = SlateBg,
                                        checkedTrackColor = EmeraldAccent,
                                        uncheckedThumbColor = CyanAccent,
                                        uncheckedTrackColor = SlateBg
                                    )
                                )
                            }
                        }

                        // Standby & Power press fields
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(
                                value = standbyInput,
                                onValueChange = {
                                    standbyInput = it
                                    isShortCc = false
                                    isBounceLoop = false
                                },
                                label = { Text("Reposo (${if (useMilliamps) "mA" else "A"})") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = CyanAccent,
                                    unfocusedBorderColor = SlateBorder,
                                    focusedTextColor = TextPrimary,
                                    unfocusedTextColor = TextPrimary
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("psu_standby_input")
                            )

                            OutlinedTextField(
                                value = powerPressInput,
                                onValueChange = {
                                    powerPressInput = it
                                    isShortCc = false
                                    isBounceLoop = false
                                },
                                label = { Text("Al encender (${if (useMilliamps) "mA" else "A"})") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = EmeraldAccent,
                                    unfocusedBorderColor = SlateBorder,
                                    focusedTextColor = TextPrimary,
                                    unfocusedTextColor = TextPrimary
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("psu_power_input")
                            )
                        }

                        // Special behavior switches
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = isShortCc,
                                onClick = {
                                    isShortCc = !isShortCc
                                    if (isShortCc) isBounceLoop = false
                                },
                                label = { Text("Corto / CC activo") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = CoralError.copy(alpha = 0.2f),
                                    selectedLabelColor = CoralError,
                                    containerColor = LabCodeBg,
                                    labelColor = TextSecondary
                                ),
                                modifier = Modifier.minimumInteractiveComponentSize()
                            )
                            FilterChip(
                                selected = isBounceLoop,
                                onClick = {
                                    isBounceLoop = !isBounceLoop
                                    if (isBounceLoop) isShortCc = false
                                },
                                label = { Text("Sube y cae (loop)") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = AmberAccent.copy(alpha = 0.2f),
                                    selectedLabelColor = AmberAccent,
                                    containerColor = LabCodeBg,
                                    labelColor = TextSecondary
                                ),
                                modifier = Modifier.minimumInteractiveComponentSize()
                            )
                        }
                    }
                }
            }

            // Offline instant result card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, stageColor.copy(alpha = 0.6f)),
                    colors = CardDefaults.cardColors(containerColor = SlateCardElevated)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = diagnosis.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = stageColor,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                            TechMonospaceBadge(
                                text = diagnosis.severityLabel,
                                accentColor = stageColor,
                                showCopyIcon = false
                            )
                        }

                        // Power sequence stage indicator bar
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            stageLabels.forEachIndexed { idx, lbl ->
                                val passed = idx < diagnosis.stageIndex
                                val isHere = idx == diagnosis.stageIndex
                                val chipColor = when {
                                    isHere -> stageColor
                                    passed -> EmeraldAccent
                                    else -> TextSecondary.copy(alpha = 0.35f)
                                }
                                Surface(
                                    color = if (isHere) chipColor.copy(alpha = 0.22f) else LabCodeBg,
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.dp, chipColor)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        if (passed) {
                                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = EmeraldAccent, modifier = Modifier.size(12.dp))
                                        } else if (isHere) {
                                            Icon(Icons.Default.WarningAmber, contentDescription = null, tint = stageColor, modifier = Modifier.size(12.dp))
                                        }
                                        Text(
                                            text = lbl,
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = 10.5.sp,
                                            fontWeight = if (isHere) FontWeight.Bold else FontWeight.Medium,
                                            color = chipColor
                                        )
                                    }
                                }
                            }
                        }

                        Text(
                            text = "Etapa aislada: ${diagnosis.haltedStage}",
                            fontFamily = FontFamily.Monospace,
                            style = MaterialTheme.typography.labelMedium,
                            color = CyanAccent
                        )

                        Text(
                            text = if (skillLevel == TechSkillLevel.APPRENTICE) {
                                diagnosis.apprenticeExplanation
                            } else {
                                diagnosis.expertExplanation
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = TextPrimary
                        )

                        HorizontalDivider(color = LabCodeBorder)

                        Text(
                            text = "Mediciones críticas a comprobar:",
                            style = MaterialTheme.typography.labelMedium,
                            color = EmeraldAccent,
                            fontWeight = FontWeight.Bold
                        )
                        diagnosis.criticalMeasurements.forEach { m ->
                            TechMonospaceBadge(
                                text = m,
                                accentColor = CyanAccent,
                                onCopy = {
                                    clipboard.setText(AnnotatedString(m))
                                    onShowToast("Medición copiada")
                                }
                            )
                        }

                        Text(
                            text = "Pasos sugeridos en mesa:",
                            style = MaterialTheme.typography.labelMedium,
                            color = AmberAccent,
                            fontWeight = FontWeight.Bold
                        )
                        diagnosis.nextChecks.forEachIndexed { idx, step ->
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                CircularStepBadge(number = idx + 1, accentColor = stageColor)
                                Text(
                                    text = step,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextPrimary,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            // Optional AI deep analysis card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, AmberAccent.copy(alpha = 0.45f)),
                    colors = CardDefaults.cardColors(containerColor = SlateCard)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "🤖 Análisis Profundo con IA (Opcional)",
                            style = MaterialTheme.typography.titleSmall,
                            color = AmberAccent,
                            fontWeight = FontWeight.Bold
                        )
                        OutlinedTextField(
                            value = extraNotes,
                            onValueChange = { extraNotes = it },
                            label = { Text("Modelo de laptop / comportamiento extra") },
                            placeholder = { Text("Ej: Lenovo IdeaPad 3 NM-D471, parpadea LED carga y baja a 0.015A...") },
                            minLines = 2,
                            maxLines = 3,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = AmberAccent,
                                unfocusedBorderColor = SlateBorder,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        val isBusy = aiState is PowerSupplyAiUiState.Analyzing
                        Button(
                            onClick = {
                                val unit = if (useMilliamps) "mA" else "A"
                                val sbText = if (isShortCc) "Corto total / Protección CC activa" else "$standbyInput $unit"
                                val ppText = when {
                                    isShortCc -> "Corto total / Protección CC"
                                    isBounceLoop -> "$powerPressInput $unit (sube y cae a standby)"
                                    else -> "$powerPressInput $unit"
                                }
                                onAnalyzeWithAi(sbText, ppText, voltageSelected, extraNotes)
                            },
                            enabled = !isBusy,
                            colors = ButtonDefaults.buttonColors(containerColor = AmberAccent, contentColor = SlateBg),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("psu_analyze_ai_button")
                        ) {
                            if (isBusy) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), color = SlateBg, strokeWidth = 2.dp)
                                Spacer(Modifier.width(8.dp))
                                Text("Analizando secuencia de encendido...", fontWeight = FontWeight.Bold)
                            } else {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Profundizar consumo con IA (${skillLevel.shortLabel})", fontWeight = FontWeight.Bold)
                            }
                        }

                        when (aiState) {
                            is PowerSupplyAiUiState.Idle -> Unit
                            is PowerSupplyAiUiState.Analyzing -> {
                                if (aiState.partialText.isNotBlank()) {
                                    Surface(
                                        color = LabCodeBg,
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(1.dp, AmberAccent.copy(alpha = 0.4f))
                                    ) {
                                        Text(
                                            text = aiState.partialText,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextPrimary,
                                            modifier = Modifier.padding(12.dp)
                                        )
                                    }
                                }
                            }
                            is PowerSupplyAiUiState.Ready -> {
                                Surface(
                                    color = LabCodeBg,
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, CyanAccent.copy(alpha = 0.5f))
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text("Resultado IA de Fuente Lab", style = MaterialTheme.typography.labelLarge, color = CyanAccent)
                                            IconButton(onClick = onClearAi, modifier = Modifier.minimumInteractiveComponentSize()) {
                                                Icon(Icons.Default.Close, contentDescription = "Cerrar análisis IA", tint = TextSecondary)
                                            }
                                        }
                                        TechnicalRichContent(
                                            text = aiState.text,
                                            accentColor = CyanAccent,
                                            showProbabilityBars = false,
                                            showQuickCopyTokens = true,
                                            onCopyText = { value, msg ->
                                                clipboard.setText(AnnotatedString(value))
                                                onShowToast(msg)
                                            }
                                        )
                                    }
                                }
                            }
                            is PowerSupplyAiUiState.Error -> {
                                Text(aiState.message, style = MaterialTheme.typography.bodySmall, color = CoralError)
                            }
                        }
                    }
                }
            }
        }
    }
}
