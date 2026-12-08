package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ui.components.CircularStepBadge
import com.example.ui.components.TechMonospaceBadge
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
import kotlin.math.ceil

@Composable
fun DiagramsAndCalculatorsSection(modifier: Modifier = Modifier) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { Atx24PinDiagramCard() }
        item { FrontPanelDiagramCard() }
        item { LaptopPowerSequenceDiagramCard() }
        item { PsuWattsCalculatorCard() }
        item { RamAndM2NotchGuideCard() }
    }
}

private data class AtxPinInfo(val number: Int, val label: String, val color: Color)

@Composable
private fun Atx24PinDiagramCard() {
    val topRow = listOf(
        AtxPinInfo(13, "+3.3V", Color(0xFFFB923C)),
        AtxPinInfo(14, "-12V", Color(0xFF60A5FA)),
        AtxPinInfo(15, "GND", Color(0xFF64748B)),
        AtxPinInfo(16, "PS_ON", EmeraldAccent),
        AtxPinInfo(17, "GND", Color(0xFF64748B)),
        AtxPinInfo(18, "GND", Color(0xFF64748B)),
        AtxPinInfo(19, "GND", Color(0xFF64748B)),
        AtxPinInfo(20, "NC", Color(0xFF334155)),
        AtxPinInfo(21, "+5V", CoralError),
        AtxPinInfo(22, "+5V", CoralError),
        AtxPinInfo(23, "+5V", CoralError),
        AtxPinInfo(24, "GND", Color(0xFF64748B))
    )
    val bottomRow = listOf(
        AtxPinInfo(1, "+3.3V", Color(0xFFFB923C)),
        AtxPinInfo(2, "+3.3V", Color(0xFFFB923C)),
        AtxPinInfo(3, "GND", Color(0xFF64748B)),
        AtxPinInfo(4, "+5V", CoralError),
        AtxPinInfo(5, "GND", Color(0xFF64748B)),
        AtxPinInfo(6, "+5V", CoralError),
        AtxPinInfo(7, "GND", Color(0xFF64748B)),
        AtxPinInfo(8, "PWR_OK", Color(0xFF94A3B8)),
        AtxPinInfo(9, "+5VSB", Color(0xFFC084FC)),
        AtxPinInfo(10, "+12V", AmberAccent),
        AtxPinInfo(11, "+12V", AmberAccent),
        AtxPinInfo(12, "+3.3V", Color(0xFFFB923C))
    )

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
            Text(
                text = "Conector ATX 24 Pines (Vista Frontal)",
                style = MaterialTheme.typography.titleMedium,
                color = CyanAccent
            )
            Text(
                text = "Para probar la fuente sin placa madre: haz puente con un clip entre Pin 16 (PS_ON# Verde) y cualquier Pin GND Negro (Pin 15 o 17).",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .background(SlateBg, RoundedCornerShape(12.dp))
                    .border(1.dp, SlateBorder, RoundedCornerShape(12.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "▲ Pestillo de seguridad arriba (Pines 13-24) · Puente prueba: [15 GND]━━[16 PS_ON]",
                    style = MaterialTheme.typography.labelSmall,
                    color = EmeraldAccent
                )
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    topRow.forEach { pin ->
                        AtxPinBox(pin = pin, highlightBridge = pin.number == 15 || pin.number == 16)
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    bottomRow.forEach { pin ->
                        AtxPinBox(pin = pin, highlightBridge = false)
                    }
                }
            }

            Text(
                text = "Voltajes clave: +5VSB (Pin 9) siempre activo en standby · PWR_OK (Pin 8) = +5V al arrancar.",
                style = MaterialTheme.typography.labelSmall,
                color = AmberAccent
            )
        }
    }
}

@Composable
private fun AtxPinBox(pin: AtxPinInfo, highlightBridge: Boolean) {
    Column(
        modifier = Modifier
            .width(48.dp)
            .background(
                if (highlightBridge) EmeraldAccent.copy(alpha = 0.18f) else SlateCard,
                RoundedCornerShape(6.dp)
            )
            .border(
                width = if (highlightBridge) 1.5.dp else 1.dp,
                color = if (highlightBridge) EmeraldAccent else pin.color.copy(alpha = 0.65f),
                shape = RoundedCornerShape(6.dp)
            )
            .padding(vertical = 5.dp, horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "${pin.number}",
            fontFamily = FontFamily.Monospace,
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary
        )
        Box(
            modifier = Modifier
                .padding(vertical = 2.dp)
                .size(10.dp)
                .background(pin.color, RoundedCornerShape(2.dp))
        )
        Text(
            text = pin.label,
            fontFamily = FontFamily.Monospace,
            style = MaterialTheme.typography.labelSmall,
            color = TextPrimary,
            maxLines = 1
        )
    }
}

@Composable
private fun FrontPanelDiagramCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, SlateBorder),
        colors = CardDefaults.cardColors(containerColor = SlateCard)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Panel Frontal F_PANEL (Estándar Intel 9 Pines)",
                style = MaterialTheme.typography.titleMedium,
                color = EmeraldAccent
            )
            Text(
                text = "Los botones PWR_SW y RST_SW no tienen polaridad. Los LEDs sí requieren respetar (+) y (-). Toca los pines 6 y 8 con un destornillador para encender sin botón.",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SlateBg, RoundedCornerShape(12.dp))
                    .border(1.dp, SlateBorder, RoundedCornerShape(12.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FPanelPinCell("2: P_LED+", EmeraldAccent, Modifier.weight(1f))
                    FPanelPinCell("4: P_LED-", EmeraldAccent.copy(alpha = 0.7f), Modifier.weight(1f))
                    FPanelPinCell("6: PWR_SW", CyanAccent, Modifier.weight(1f))
                    FPanelPinCell("8: PWR_SW", CyanAccent, Modifier.weight(1f))
                    FPanelPinCell("10: VACÍO", Color(0xFF334155), Modifier.weight(1f))
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FPanelPinCell("1: HDD+", AmberAccent, Modifier.weight(1f))
                    FPanelPinCell("3: HDD-", AmberAccent.copy(alpha = 0.7f), Modifier.weight(1f))
                    FPanelPinCell("5: RST_SW", Color(0xFFA78BFA), Modifier.weight(1f))
                    FPanelPinCell("7: RST_SW", Color(0xFFA78BFA), Modifier.weight(1f))
                    FPanelPinCell("9: +5V/NC", TextSecondary, Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun FPanelPinCell(label: String, color: Color, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        color = LabCodeBg,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, color.copy(alpha = 0.65f))
    ) {
        Text(
            text = label,
            fontFamily = FontFamily.Monospace,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 2.dp)
        )
    }
}

@Composable
private fun LaptopPowerSequenceDiagramCard() {
    val stages = listOf(
        Triple("G3 / Entrada", "19V VIN / B+", "Cargador -> 2 MOSFETs entrada -> Resistencia CLR"),
        Triple("S5 Standby", "+3.3V_ALW / +5V_ALW", "IC Buck primario alimenta EC (KBC) y Pin 8 BIOS"),
        Triple("Disparo EC", "PWRBTN# -> RSMRST#", "Botón Power cae 3.3V->0V; EC despierta PCH/SoC"),
        Triple("Estado S3", "PM_SLP_S4# -> RAM", "Enciende VDDQ (1.35V DDR3L / 1.2V DDR4 / 1.1V DDR5)"),
        Triple("Estado S0", "PM_SLP_S3# -> VCore", "VR_ON habilita PWM CPU/GPU -> ALL_SYS_PWRGD -> POST")
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, AmberAccent.copy(alpha = 0.5f)),
        colors = CardDefaults.cardColors(containerColor = SlateCard)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Default.Bolt, contentDescription = null, tint = AmberAccent)
                Text(
                    text = "Secuencia de Encendido en Laptop",
                    style = MaterialTheme.typography.titleMedium,
                    color = AmberAccent
                )
            }
            stages.forEachIndexed { idx, (stage, signal, detail) ->
                Surface(
                    color = LabCodeBg,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, LabCodeBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        CircularStepBadge(number = idx + 1, accentColor = CyanAccent)
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(stage, style = MaterialTheme.typography.labelLarge, color = CyanAccent)
                                TechMonospaceBadge(
                                    text = signal,
                                    accentColor = EmeraldAccent,
                                    showCopyIcon = false
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(detail, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                    }
                }
                if (idx < stages.lastIndex) {
                    Text(
                        text = "▼",
                        fontFamily = FontFamily.Monospace,
                        style = MaterialTheme.typography.labelSmall,
                        color = CyanAccent,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                }
            }
        }
    }
}

@Composable
private fun PsuWattsCalculatorCard() {
    val cpuOptions = listOf("Oficina (65W)" to 65, "Gaming Medio (125W)" to 125, "Workstation / i9 (220W)" to 220)
    val gpuOptions = listOf("Integrada (0W)" to 0, "Media RTX 4060 (130W)" to 130, "Alta RTX 4070Ti (285W)" to 285, "Tope 4090 (450W)" to 450)

    var cpuIdx by rememberSaveable { mutableIntStateOf(1) }
    var gpuIdx by rememberSaveable { mutableIntStateOf(1) }
    var ramCount by rememberSaveable { mutableIntStateOf(2) }
    var storageCount by rememberSaveable { mutableIntStateOf(1) }
    var fanCount by rememberSaveable { mutableIntStateOf(4) }

    val baseWatts = cpuOptions[cpuIdx].second +
        gpuOptions[gpuIdx].second +
        (ramCount * 5) +
        (storageCount * 8) +
        (fanCount * 4) +
        35 // Placa madre + USB
    val withSafetyMargin = ceil(baseWatts * 1.30).toInt()
    val recommendedPsu = when {
        withSafetyMargin <= 450 -> 500
        withSafetyMargin <= 550 -> 550
        withSafetyMargin <= 650 -> 650
        withSafetyMargin <= 750 -> 750
        withSafetyMargin <= 850 -> 850
        else -> 1000
    }
    val amps12v = (baseWatts / 12.0)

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
                Icon(Icons.Default.Calculate, contentDescription = null, tint = EmeraldAccent)
                Text(
                    text = "Calculadora Rápida de Watts (PSU)",
                    style = MaterialTheme.typography.titleMedium,
                    color = EmeraldAccent
                )
            }

            Text("Procesador (CPU):", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                cpuOptions.forEachIndexed { idx, (label, _) ->
                    FilterChip(
                        selected = cpuIdx == idx,
                        onClick = { cpuIdx = idx },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CyanAccent,
                            selectedLabelColor = SlateBg,
                            containerColor = SlateBg,
                            labelColor = TextSecondary
                        )
                    )
                }
            }

            Text("Tarjeta Gráfica (GPU):", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                gpuOptions.forEachIndexed { idx, (label, _) ->
                    FilterChip(
                        selected = gpuIdx == idx,
                        onClick = { gpuIdx = idx },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CyanAccent,
                            selectedLabelColor = SlateBg,
                            containerColor = SlateBg,
                            labelColor = TextSecondary
                        )
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CounterChip("Módulos RAM", ramCount, { if (ramCount > 1) ramCount-- }, { if (ramCount < 8) ramCount++ }, Modifier.weight(1f))
                CounterChip("SSD/HDD", storageCount, { if (storageCount > 1) storageCount-- }, { if (storageCount < 8) storageCount++ }, Modifier.weight(1f))
                CounterChip("Fans/AIO", fanCount, { if (fanCount > 1) fanCount-- }, { if (fanCount < 12) fanCount++ }, Modifier.weight(1f))
            }

            HorizontalDivider(color = SlateBorder)

            Surface(
                color = SlateBg,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, EmeraldAccent.copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Carga pico estimada: $baseWatts W", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        Text(
                            text = "Corriente en +12V: ${String.format("%.1f", amps12v)} A",
                            style = MaterialTheme.typography.labelMedium,
                            color = CyanAccent
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Fuente recomendada", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        Text(
                            text = "$recommendedPsu W",
                            style = MaterialTheme.typography.headlineSmall,
                            color = EmeraldAccent,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CounterChip(
    label: String,
    value: Int,
    onDec: () -> Unit,
    onInc: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = SlateBg,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, SlateBorder)
    ) {
        Column(
            modifier = Modifier.padding(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondary, maxLines = 1)
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onDec, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Default.Remove, contentDescription = "Menos $label", tint = CyanAccent, modifier = Modifier.size(16.dp))
                }
                Text("$value", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                IconButton(onClick = onInc, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Default.Add, contentDescription = "Más $label", tint = CyanAccent, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

@Composable
private fun RamAndM2NotchGuideCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, SlateBorder),
        colors = CardDefaults.cardColors(containerColor = SlateCard)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Default.Memory, contentDescription = null, tint = CyanAccent)
                Text(
                    text = "Guía Visual de Muescas (DDR y M.2)",
                    style = MaterialTheme.typography.titleMedium,
                    color = CyanAccent
                )
            }

            NotchBarItem(
                title = "DDR3 / DDR3L (240p DIMM / 204p SO-DIMM) · 1.5V / 1.35V",
                subtitle = "Muesca desplazada ligeramente a la izquierda (~40% desde la izquierda)",
                notchPositions = listOf(0.41f),
                barColor = AmberAccent
            )
            NotchBarItem(
                title = "DDR4 (288p DIMM / 260p SO-DIMM) · 1.20V",
                subtitle = "Muesca casi al centro (~54%), pines ligeramente curvos en los bordes",
                notchPositions = listOf(0.54f),
                barColor = CyanAccent
            )
            NotchBarItem(
                title = "DDR5 (288p DIMM / 262p SO-DIMM) · 1.10V + PMIC integrado",
                subtitle = "Muesca desplazada respecto a DDR4 (~48%) — incompatible físicamente con DDR4",
                notchPositions = listOf(0.47f),
                barColor = EmeraldAccent
            )

            HorizontalDivider(color = SlateBorder)

            NotchBarItem(
                title = "M.2 SATA (B+M Key) · Hasta 550 MB/s (Protocolo AHCI/SATA)",
                subtitle = "2 muescas (izquierda y derecha). No funciona en puertos exclusivamente NVMe.",
                notchPositions = listOf(0.24f, 0.78f),
                barColor = AmberAccent
            )
            NotchBarItem(
                title = "M.2 NVMe PCIe (M Key) · 3,000–7,400 MB/s (Protocolo PCIe x4)",
                subtitle = "1 sola muesca a la derecha (~78%). Mayor rendimiento y líneas PCIe directas.",
                notchPositions = listOf(0.78f),
                barColor = EmeraldAccent
            )
        }
    }
}

@Composable
private fun NotchBarItem(
    title: String,
    subtitle: String,
    notchPositions: List<Float>,
    barColor: Color
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(title, style = MaterialTheme.typography.labelLarge, color = TextPrimary)
        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(34.dp)
        ) {
            val w = size.width
            val h = size.height
            drawRoundRect(
                color = Color(0xFF0F172A),
                topLeft = Offset(0f, 0f),
                size = Size(w, h - 8f),
                cornerRadius = CornerRadius(6f, 6f)
            )
            drawRoundRect(
                color = barColor.copy(alpha = 0.7f),
                topLeft = Offset(0f, 0f),
                size = Size(w, h - 8f),
                cornerRadius = CornerRadius(6f, 6f),
                style = Stroke(width = 2f)
            )
            // Pines dorados inferiores
            drawLine(
                color = Color(0xFFFACC15),
                start = Offset(10f, h - 6f),
                end = Offset(w - 10f, h - 6f),
                strokeWidth = 6f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(5f, 3f), 0f)
            )
            // Muescas (notches)
            notchPositions.forEach { ratio ->
                val x = w * ratio
                drawRect(
                    color = SlateBg,
                    topLeft = Offset(x - 10f, h - 18f),
                    size = Size(20f, 18f)
                )
                drawCircle(
                    color = barColor,
                    radius = 4f,
                    center = Offset(x, h - 22f)
                )
            }
        }
    }
}
