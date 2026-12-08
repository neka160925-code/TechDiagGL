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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.WarningAmber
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.MultimeterAndSmdData
import com.example.data.RailMultimeterReference
import com.example.ui.components.CourseCalloutBox
import com.example.ui.components.TechMonospaceBadge
import com.example.ui.components.formatTechnicalAnnotatedString
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.CoralError
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.LabCodeBg
import com.example.ui.theme.LabCodeBorder
import com.example.ui.theme.SlateBg
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateCard
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun MultimeterAndSmdScreen(
    onCopyValue: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var smdInput by rememberSaveable { mutableStateOf("103") }
    var selectedRailId by rememberSaveable { mutableStateOf<String?>(null) }

    val decoded = remember(smdInput) {
        MultimeterAndSmdData.decodeSmdResistorCode(smdInput)
    }

    val filteredRails = remember(selectedRailId) {
        if (selectedRailId == null) MultimeterAndSmdData.multimeterReferences
        else MultimeterAndSmdData.multimeterReferences.filter { it.id == selectedRailId }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SmdResistorDecoderCard(
                code = smdInput,
                onCodeChange = { smdInput = it },
                onCopyDecoded = {
                    if (decoded.isValid) {
                        onCopyValue("${decoded.inputCode} = ${decoded.formattedValue}")
                    }
                }
            )
        }

        item {
            CourseCalloutBox(
                title = "⚠️ Corto Real vs. Baja Impedancia Normal",
                body = "Continuidad pita debajo de ~35 Ω. En bobinas de VCore (1.5–25 Ω / 0.005–0.030V en Modo Diodo) pitará SIN estar en corto. Un corto real en VCore marca 0.000V–0.001V (0.0–0.3 Ω restando la resistencia de las puntas). En líneas de 19V VIN o 3.3V ALW, < 0.030V sí es corto crítico.",
                isWarning = true
            )
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.Speed, contentDescription = null, tint = CyanAccent)
                    Text(
                        text = "Voltaje DC vs. Modo Diodo por Riel",
                        style = MaterialTheme.typography.titleMedium,
                        color = CyanAccent
                    )
                }

                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedRailId == null,
                        onClick = { selectedRailId = null },
                        label = { Text("Todos (${MultimeterAndSmdData.multimeterReferences.size})") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CyanAccent,
                            selectedLabelColor = SlateBg,
                            containerColor = SlateCard,
                            labelColor = TextSecondary
                        )
                    )
                    MultimeterAndSmdData.multimeterReferences.forEach { rail ->
                        FilterChip(
                            selected = selectedRailId == rail.id,
                            onClick = { selectedRailId = rail.id },
                            label = { Text(rail.chipLabel) },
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
        }

        items(filteredRails, key = { it.id }) { ref ->
            RailComparisonCard(
                ref = ref,
                onCopyValue = onCopyValue
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SmdResistorDecoderCard(
    code: String,
    onCodeChange: (String) -> Unit,
    onCopyDecoded: () -> Unit
) {
    val result = remember(code) { MultimeterAndSmdData.decodeSmdResistorCode(code) }
    val presets = listOf("103", "4R7", "000", "R010", "1002", "01C")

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
                        text = "Decodificador de Resistencias SMD",
                        style = MaterialTheme.typography.titleMedium,
                        color = CyanAccent
                    )
                    Text(
                        text = "Soporta 3/4 dígitos (103, 1002), notación R/K/M (4R7, R010), 000 y EIA-96 (01C).",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }

            OutlinedTextField(
                value = code,
                onValueChange = { if (it.length <= 8) onCodeChange(it) },
                label = { Text("Código SMD impreso") },
                placeholder = { Text("Ej: 103, 4R7, 000, R010, 01C") },
                singleLine = true,
                trailingIcon = {
                    if (code.isNotEmpty()) {
                        IconButton(onClick = { onCodeChange("") }) {
                            Icon(Icons.Default.Close, contentDescription = "Limpiar código", tint = TextSecondary)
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
                    .testTag("smd_code_input")
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                presets.forEach { sample ->
                    AssistChip(
                        onClick = { onCodeChange(sample) },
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
                    if (result.isValid) EmeraldAccent.copy(alpha = 0.5f) else AmberAccent.copy(alpha = 0.45f)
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
                                text = result.systemType.uppercase(),
                                fontFamily = FontFamily.Monospace,
                                fontSize = 10.sp,
                                color = TextSecondary
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = result.formattedValue,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (result.isValid) EmeraldAccent else AmberAccent
                            )
                        }
                        if (result.isValid) {
                            IconButton(
                                onClick = onCopyDecoded,
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(
                                    Icons.Default.ContentCopy,
                                    contentDescription = "Copiar valor SMD decodificado",
                                    tint = CyanAccent
                                )
                            }
                        }
                    }

                    Text(
                        text = result.formula,
                        fontFamily = FontFamily.Monospace,
                        style = MaterialTheme.typography.labelSmall,
                        color = CyanAccent
                    )
                    HorizontalDivider(color = LabCodeBorder)
                    Text(
                        text = result.workshopNote,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextPrimary
                    )
                }
            }
        }
    }
}

@Composable
private fun RailComparisonCard(
    ref: RailMultimeterReference,
    onCopyValue: (String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(
            1.dp,
            if (ref.isNaturallyLowImpedance) AmberAccent.copy(alpha = 0.5f) else SlateBorder
        ),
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
                Text(
                    text = ref.railTitle,
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                if (ref.isNaturallyLowImpedance) {
                    Spacer(Modifier.width(6.dp))
                    TechMonospaceBadge(
                        text = "BAJA IMPEDANCIA",
                        accentColor = AmberAccent,
                        showCopyIcon = false
                    )
                }
            }

            // Comparativa lado a lado: Voltaje DC vs Modo Diodo
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    modifier = Modifier.weight(1f),
                    color = LabCodeBg,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, CyanAccent.copy(alpha = 0.4f))
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Default.ElectricBolt, contentDescription = null, tint = CyanAccent, modifier = Modifier.size(14.dp))
                            Text(
                                text = "VOLTAJE DC (CON ENERGÍA)",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 9.5.sp,
                                color = CyanAccent
                            )
                        }
                        Text(
                            text = "Punta Negra a GND",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                        TechMonospaceBadge(
                            text = ref.dcVoltage,
                            accentColor = CyanAccent,
                            onCopy = { onCopyValue(ref.dcVoltage) }
                        )
                    }
                }

                Surface(
                    modifier = Modifier.weight(1f),
                    color = LabCodeBg,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, EmeraldAccent.copy(alpha = 0.4f))
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "MODO DIODO (SIN ENERGÍA)",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 9.5.sp,
                            color = EmeraldAccent
                        )
                        Text(
                            text = "Punta ROJA a GND",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                        TechMonospaceBadge(
                            text = ref.diodeDrop,
                            accentColor = EmeraldAccent,
                            onCopy = { onCopyValue(ref.diodeDrop) }
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TechMonospaceBadge(
                    text = "Ω Normal: ${ref.normalOhmsRange}",
                    accentColor = EmeraldAccent,
                    showCopyIcon = false,
                    modifier = Modifier.weight(1f)
                )
                TechMonospaceBadge(
                    text = "Corto: ${ref.realShortThreshold}",
                    accentColor = CoralError,
                    showCopyIcon = false,
                    modifier = Modifier.weight(1f)
                )
            }

            Text(
                text = formatTechnicalAnnotatedString(ref.dcCheckCondition),
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )

            Surface(
                color = LabCodeBg,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(
                    1.dp,
                    if (ref.isNaturallyLowImpedance) AmberAccent.copy(alpha = 0.45f) else LabCodeBorder
                )
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    if (ref.isNaturallyLowImpedance) {
                        Icon(
                            Icons.Default.WarningAmber,
                            contentDescription = null,
                            tint = AmberAccent,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Text(
                        text = formatTechnicalAnnotatedString(ref.clarification),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextPrimary
                    )
                }
            }
        }
    }
}
