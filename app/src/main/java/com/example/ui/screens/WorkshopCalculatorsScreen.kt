package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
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
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.MultimeterAndSmdData
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.LabCodeBg
import com.example.ui.theme.LabCodeBorder
import com.example.ui.theme.SlateBg
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateCard
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.util.Locale

private enum class OhmTarget(val label: String, val formula: String) {
    VOLTAGE("Voltaje (V)", "V = I × R"),
    CURRENT("Corriente (I)", "I = V / R"),
    RESISTANCE("Resistencia (R)", "R = V / I")
}

@Composable
fun WorkshopCalculatorsScreen(
    onShowToast: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val clipboard = LocalClipboardManager.current
    val copyAndToast: (String) -> Unit = { value ->
        clipboard.setText(AnnotatedString(value))
        onShowToast("Copiado: $value")
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.Calculate, contentDescription = null, tint = CyanAccent)
                        Text(
                            text = "Calculadoras de Taller (100% Offline)",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = "Decodificador instantáneo de resistencias SMD y Ley de Ohm sin consumir cuota ni internet.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }

            item {
                WorkshopSmdResistorCalculatorCard(onCopy = copyAndToast)
            }

            item {
                OhmsLawCalculatorCard(onCopy = copyAndToast)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WorkshopSmdResistorCalculatorCard(
    onCopy: (String) -> Unit
) {
    var code by rememberSaveable { mutableStateOf("103") }
    val decoded = remember(code) { MultimeterAndSmdData.decodeSmdResistorCode(code) }
    val presets = listOf("103", "4R7", "000", "R010", "472", "1002", "01C")

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, CyanAccent.copy(alpha = 0.55f)),
        colors = CardDefaults.cardColors(containerColor = SlateCard)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Default.Memory, contentDescription = null, tint = CyanAccent)
                Column {
                    Text(
                        text = "Calculadora de Resistencias SMD",
                        style = MaterialTheme.typography.titleMedium,
                        color = CyanAccent,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Convierte códigos 3/4 dígitos (103, 1002), R/K/M (4R7, R010), 000 y EIA-96 (01C).",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }

            OutlinedTextField(
                value = code,
                onValueChange = { if (it.length <= 8) code = it },
                label = { Text("Código SMD impreso") },
                placeholder = { Text("Ej: 103, 4R7, 000, R010") },
                singleLine = true,
                trailingIcon = {
                    if (code.isNotEmpty()) {
                        IconButton(onClick = { code = "" }) {
                            Icon(Icons.Default.Close, contentDescription = "Limpiar código SMD", tint = TextSecondary)
                        }
                    }
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CyanAccent,
                    unfocusedBorderColor = SlateBorder,
                    focusedLabelColor = CyanAccent,
                    unfocusedLabelColor = TextSecondary,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("workshop_smd_code_input")
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                presets.forEach { sample ->
                    AssistChip(
                        onClick = { code = sample },
                        label = {
                            Text(
                                text = sample,
                                fontFamily = FontFamily.Monospace,
                                style = MaterialTheme.typography.labelSmall
                            )
                        },
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = LabCodeBg,
                            labelColor = CyanAccent
                        )
                    )
                }
            }

            Surface(
                color = LabCodeBg,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(
                    1.dp,
                    if (decoded.isValid) EmeraldAccent.copy(alpha = 0.5f) else AmberAccent.copy(alpha = 0.45f)
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = decoded.systemType.uppercase(),
                                fontFamily = FontFamily.Monospace,
                                fontSize = 10.sp,
                                color = TextSecondary
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = decoded.formattedValue,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (decoded.isValid) EmeraldAccent else AmberAccent
                            )
                        }
                        if (decoded.isValid) {
                            IconButton(
                                onClick = { onCopy("${decoded.inputCode} = ${decoded.formattedValue}") },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(
                                    Icons.Default.ContentCopy,
                                    contentDescription = "Copiar resistencia decodificada",
                                    tint = CyanAccent
                                )
                            }
                        }
                    }

                    Text(
                        text = decoded.formula,
                        fontFamily = FontFamily.Monospace,
                        style = MaterialTheme.typography.labelSmall,
                        color = CyanAccent
                    )
                    HorizontalDivider(color = LabCodeBorder)
                    Text(
                        text = decoded.workshopNote,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextPrimary
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OhmsLawCalculatorCard(
    onCopy: (String) -> Unit
) {
    var targetIdx by rememberSaveable { mutableIntStateOf(1) } // Default: calcular Corriente (I)
    var voltageText by rememberSaveable { mutableStateOf("3.3") }
    var currentText by rememberSaveable { mutableStateOf("0.33") }
    var resistanceText by rememberSaveable { mutableStateOf("10") }
    var currentInMa by rememberSaveable { mutableStateOf(false) }
    var resistanceInKOhm by rememberSaveable { mutableStateOf(false) }

    val target = OhmTarget.entries[targetIdx.coerceIn(0, OhmTarget.entries.lastIndex)]

    val parsedV = parseDecimal(voltageText)
    val parsedIRaw = parseDecimal(currentText)
    val parsedRRaw = parseDecimal(resistanceText)
    val currentAmps = parsedIRaw?.let { if (currentInMa) it / 1000.0 else it }
    val resistanceOhms = parsedRRaw?.let { if (resistanceInKOhm) it * 1000.0 else it }

    data class OhmResult(
        val valid: Boolean,
        val primaryLabel: String,
        val primaryValue: String,
        val secondaryValue: String,
        val powerWatts: Double?,
        val formulaDetail: String,
        val workshopTip: String
    )

    val result = remember(target, parsedV, currentAmps, resistanceOhms) {
        when (target) {
            OhmTarget.VOLTAGE -> {
                if (currentAmps != null && resistanceOhms != null && currentAmps >= 0.0 && resistanceOhms >= 0.0) {
                    val v = currentAmps * resistanceOhms
                    val p = v * currentAmps
                    OhmResult(
                        valid = true,
                        primaryLabel = "VOLTAJE CALCULADO (V)",
                        primaryValue = formatVoltage(v),
                        secondaryValue = "Potencia disipada: ${formatPower(p)}",
                        powerWatts = p,
                        formulaDetail = "V = ${formatCurrent(currentAmps)} × ${formatOhms(resistanceOhms)}",
                        workshopTip = buildPowerTip(p)
                    )
                } else {
                    OhmResult(
                        valid = false,
                        primaryLabel = "VOLTAJE (V = I × R)",
                        primaryValue = "Ingresa I y R",
                        secondaryValue = "",
                        powerWatts = null,
                        formulaDetail = "Escribe valores numéricos positivos en Corriente y Resistencia.",
                        workshopTip = "Útil para calcular caída de voltaje en resistencias shunt (CLR) o divisores."
                    )
                }
            }

            OhmTarget.CURRENT -> {
                if (parsedV != null && resistanceOhms != null && parsedV >= 0.0 && resistanceOhms > 0.0) {
                    val i = parsedV / resistanceOhms
                    val p = parsedV * i
                    OhmResult(
                        valid = true,
                        primaryLabel = "CORRIENTE CALCULADA (I)",
                        primaryValue = formatCurrent(i),
                        secondaryValue = "Potencia disipada: ${formatPower(p)}",
                        powerWatts = p,
                        formulaDetail = "I = ${formatVoltage(parsedV)} / ${formatOhms(resistanceOhms)}",
                        workshopTip = buildPowerTip(p)
                    )
                } else {
                    OhmResult(
                        valid = false,
                        primaryLabel = "CORRIENTE (I = V / R)",
                        primaryValue = "Ingresa V y R > 0",
                        secondaryValue = "",
                        powerWatts = null,
                        formulaDetail = "Escribe Voltaje y Resistencia mayor que 0.",
                        workshopTip = "Útil para saber cuánto amperaje consumirá una línea con baja resistencia o fuga."
                    )
                }
            }

            OhmTarget.RESISTANCE -> {
                if (parsedV != null && currentAmps != null && parsedV >= 0.0 && currentAmps > 0.0) {
                    val r = parsedV / currentAmps
                    val p = parsedV * currentAmps
                    OhmResult(
                        valid = true,
                        primaryLabel = "RESISTENCIA CALCULADA (R)",
                        primaryValue = formatOhms(r),
                        secondaryValue = "Potencia disipada: ${formatPower(p)}",
                        powerWatts = p,
                        formulaDetail = "R = ${formatVoltage(parsedV)} / ${formatCurrent(currentAmps)}",
                        workshopTip = buildPowerTip(p)
                    )
                } else {
                    OhmResult(
                        valid = false,
                        primaryLabel = "RESISTENCIA (R = V / I)",
                        primaryValue = "Ingresa V e I > 0",
                        secondaryValue = "",
                        powerWatts = null,
                        formulaDetail = "Escribe Voltaje y Corriente mayor que 0.",
                        workshopTip = "Útil para estimar la resistencia de una falla a partir de la fuente de laboratorio."
                    )
                }
            }
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, EmeraldAccent.copy(alpha = 0.55f)),
        colors = CardDefaults.cardColors(containerColor = SlateCard)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Default.Bolt, contentDescription = null, tint = EmeraldAccent)
                Column {
                    Text(
                        text = "Calculadora de Ley de Ohm (V · I · R)",
                        style = MaterialTheme.typography.titleMedium,
                        color = EmeraldAccent,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Elige la magnitud a calcular; también estima potencia P = V × I en Watts.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OhmTarget.entries.forEachIndexed { idx, item ->
                    FilterChip(
                        selected = targetIdx == idx,
                        onClick = { targetIdx = idx },
                        label = {
                            Text(
                                text = item.label,
                                fontWeight = FontWeight.SemiBold
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = EmeraldAccent,
                            selectedLabelColor = SlateBg,
                            containerColor = LabCodeBg,
                            labelColor = TextSecondary
                        ),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("ohm_target_$idx")
                    )
                }
            }

            // Quick real bench presets
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                AssistChip(
                    onClick = {
                        targetIdx = OhmTarget.CURRENT.ordinal
                        voltageText = "3.3"
                        resistanceText = "10"
                        resistanceInKOhm = false
                    },
                    label = { Text("Fuga 3.3V / 10Ω", style = MaterialTheme.typography.labelSmall) },
                    colors = AssistChipDefaults.assistChipColors(containerColor = LabCodeBg, labelColor = CyanAccent)
                )
                AssistChip(
                    onClick = {
                        targetIdx = OhmTarget.RESISTANCE.ordinal
                        voltageText = "1.0"
                        currentText = "1.5"
                        currentInMa = false
                    },
                    label = { Text("Inyección 1V · 1.5A", style = MaterialTheme.typography.labelSmall) },
                    colors = AssistChipDefaults.assistChipColors(containerColor = LabCodeBg, labelColor = CyanAccent)
                )
                AssistChip(
                    onClick = {
                        targetIdx = OhmTarget.VOLTAGE.ordinal
                        currentText = "3.0"
                        currentInMa = false
                        resistanceText = "0.01"
                        resistanceInKOhm = false
                    },
                    label = { Text("Shunt 10mΩ · 3A", style = MaterialTheme.typography.labelSmall) },
                    colors = AssistChipDefaults.assistChipColors(containerColor = LabCodeBg, labelColor = CyanAccent)
                )
            }

            if (target != OhmTarget.VOLTAGE) {
                OutlinedTextField(
                    value = voltageText,
                    onValueChange = { voltageText = filterNumericInput(it) },
                    label = { Text("Voltaje (V)") },
                    placeholder = { Text("Ej: 19, 3.3, 1.0") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = EmeraldAccent,
                        unfocusedBorderColor = SlateBorder,
                        focusedLabelColor = EmeraldAccent,
                        unfocusedLabelColor = TextSecondary,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("ohm_voltage_input")
                )
            }

            if (target != OhmTarget.CURRENT) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = currentText,
                        onValueChange = { currentText = filterNumericInput(it) },
                        label = { Text(if (currentInMa) "Corriente (mA)" else "Corriente (A)") },
                        placeholder = { Text(if (currentInMa) "Ej: 350" else "Ej: 1.5") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = EmeraldAccent,
                            unfocusedBorderColor = SlateBorder,
                            focusedLabelColor = EmeraldAccent,
                            unfocusedLabelColor = TextSecondary,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("ohm_current_input")
                    )
                    FilterChip(
                        selected = !currentInMa,
                        onClick = { currentInMa = false },
                        label = { Text("A", fontFamily = FontFamily.Monospace) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CyanAccent,
                            selectedLabelColor = SlateBg,
                            containerColor = LabCodeBg,
                            labelColor = TextSecondary
                        ),
                        modifier = Modifier.minimumInteractiveComponentSize()
                    )
                    FilterChip(
                        selected = currentInMa,
                        onClick = { currentInMa = true },
                        label = { Text("mA", fontFamily = FontFamily.Monospace) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CyanAccent,
                            selectedLabelColor = SlateBg,
                            containerColor = LabCodeBg,
                            labelColor = TextSecondary
                        ),
                        modifier = Modifier.minimumInteractiveComponentSize()
                    )
                }
            }

            if (target != OhmTarget.RESISTANCE) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = resistanceText,
                        onValueChange = { resistanceText = filterNumericInput(it) },
                        label = { Text(if (resistanceInKOhm) "Resistencia (kΩ)" else "Resistencia (Ω)") },
                        placeholder = { Text(if (resistanceInKOhm) "Ej: 10" else "Ej: 4.7") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = EmeraldAccent,
                            unfocusedBorderColor = SlateBorder,
                            focusedLabelColor = EmeraldAccent,
                            unfocusedLabelColor = TextSecondary,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("ohm_resistance_input")
                    )
                    FilterChip(
                        selected = !resistanceInKOhm,
                        onClick = { resistanceInKOhm = false },
                        label = { Text("Ω", fontFamily = FontFamily.Monospace) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CyanAccent,
                            selectedLabelColor = SlateBg,
                            containerColor = LabCodeBg,
                            labelColor = TextSecondary
                        ),
                        modifier = Modifier.minimumInteractiveComponentSize()
                    )
                    FilterChip(
                        selected = resistanceInKOhm,
                        onClick = { resistanceInKOhm = true },
                        label = { Text("kΩ", fontFamily = FontFamily.Monospace) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CyanAccent,
                            selectedLabelColor = SlateBg,
                            containerColor = LabCodeBg,
                            labelColor = TextSecondary
                        ),
                        modifier = Modifier.minimumInteractiveComponentSize()
                    )
                }
            }

            Surface(
                color = LabCodeBg,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(
                    1.dp,
                    if (result.valid) EmeraldAccent.copy(alpha = 0.55f) else SlateBorder
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = result.primaryLabel,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 10.sp,
                                color = TextSecondary
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = result.primaryValue,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (result.valid) EmeraldAccent else AmberAccent,
                                modifier = Modifier.testTag("ohm_result_value")
                            )
                            if (result.secondaryValue.isNotBlank()) {
                                Text(
                                    text = result.secondaryValue,
                                    fontFamily = FontFamily.Monospace,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AmberAccent
                                )
                            }
                        }
                        if (result.valid) {
                            IconButton(
                                onClick = {
                                    onCopy("${result.primaryValue} (${result.formulaDetail}; ${result.secondaryValue})")
                                },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(
                                    Icons.Default.ContentCopy,
                                    contentDescription = "Copiar resultado Ley de Ohm",
                                    tint = CyanAccent
                                )
                            }
                        }
                    }

                    Text(
                        text = result.formulaDetail,
                        fontFamily = FontFamily.Monospace,
                        style = MaterialTheme.typography.labelSmall,
                        color = CyanAccent
                    )
                    HorizontalDivider(color = LabCodeBorder)
                    Text(
                        text = result.workshopTip,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextPrimary
                    )
                }
            }
        }
    }
}

private fun filterNumericInput(raw: String): String =
    raw.replace(',', '.').filter { it.isDigit() || it == '.' }.take(10)

private fun parseDecimal(raw: String): Double? =
    raw.replace(',', '.').trim().toDoubleOrNull()

private fun formatVoltage(v: Double): String = when {
    v == 0.0 -> "0.00 V"
    v < 1.0 -> String.format(Locale.US, "%.3f V (%.1f mV)", v, v * 1000.0)
    else -> String.format(Locale.US, "%.2f V", v)
}

private fun formatCurrent(amps: Double): String = when {
    amps == 0.0 -> "0.000 A"
    amps < 1.0 -> String.format(Locale.US, "%.3f A (%.1f mA)", amps, amps * 1000.0)
    else -> String.format(Locale.US, "%.2f A", amps)
}

private fun formatOhms(ohms: Double): String = when {
    ohms >= 1_000_000.0 -> String.format(Locale.US, "%.2f MΩ", ohms / 1_000_000.0)
    ohms >= 1_000.0 -> String.format(Locale.US, "%.2f kΩ", ohms / 1_000.0)
    ohms < 1.0 -> String.format(Locale.US, "%.3f Ω", ohms)
    else -> String.format(Locale.US, "%.2f Ω", ohms)
}

private fun formatPower(watts: Double): String = when {
    watts < 1.0 -> String.format(Locale.US, "%.2f W (%.0f mW)", watts, watts * 1000.0)
    else -> String.format(Locale.US, "%.2f W", watts)
}

private fun buildPowerTip(watts: Double): String = when {
    watts >= 2.0 -> "Disipación alta (${formatPower(watts)}): un componente SMD en corto calentará intensamente y evaporará alcohol isopropílico al instante."
    watts >= 0.4 -> "Disipación moderada (${formatPower(watts)}): suficiente para notar calor en un capacitor/IC SMD con cámara térmica o alcohol."
    else -> "Disipación baja (${formatPower(watts)}): dentro de rango seguro para resistencias SMD estándar (1/10W–1/4W)."
}
