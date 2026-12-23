package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.SmdVisualType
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
import kotlin.math.roundToInt

/**
 * Guía Visual de Identificación Física SMD:
 * Muestra lado a lado en Canvas el dibujo físico real en placa madre (con Pin 1 / polaridad en ROJO)
 * y su símbolo electrónico de esquemático.
 */
@Composable
fun SmdPhysicalVsSymbolCard(
    initialComponent: SmdVisualType,
    modifier: Modifier = Modifier
) {
    var activePart by remember(initialComponent) { mutableStateOf(initialComponent) }
    val textMeasurer = rememberTextMeasurer()

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = SlateCardElevated,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, AmberAccent.copy(alpha = 0.48f))
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Default.Memory, contentDescription = null, tint = AmberAccent, modifier = Modifier.size(18.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Identificación Física SMD vs. Símbolo",
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Marca roja = Pin 1 o Polaridad en placa madre",
                        style = MaterialTheme.typography.labelSmall,
                        color = CoralError
                    )
                }
                TechMonospaceBadge(text = activePart.pcbCode, accentColor = AmberAccent, showCopyIcon = false)
            }

            // Quick component selector chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                SmdVisualType.entries.forEach { part ->
                    FilterChip(
                        selected = activePart == part,
                        onClick = { activePart = part },
                        label = { Text(part.shortLabel, fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AmberAccent,
                            selectedLabelColor = SlateBg,
                            containerColor = SlateBg,
                            labelColor = TextSecondary
                        ),
                        modifier = Modifier.minimumInteractiveComponentSize()
                    )
                }
            }

            // Side-by-Side Canvas: Physical Board View (left) vs Electronic Schematic Symbol (right)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // LEFT: Physical PCB Component (Pin 1 / Polarity in RED)
                Surface(
                    modifier = Modifier.weight(1f),
                    color = Color(0xFF0A1F18),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, EmeraldAccent.copy(alpha = 0.45f))
                ) {
                    Column(
                        modifier = Modifier.padding(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "EN PLACA MADRE (FÍSICO)",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = EmeraldAccent
                        )
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(106.dp)
                        ) {
                            drawPhysicalSmdPart(activePart, textMeasurer)
                        }
                        Text(
                            text = activePart.pin1Rule,
                            style = MaterialTheme.typography.bodySmall,
                            fontSize = 11.sp,
                            color = TextPrimary,
                            lineHeight = 15.sp
                        )
                    }
                }

                // RIGHT: Schematic Symbol
                Surface(
                    modifier = Modifier.weight(1f),
                    color = LabCodeBg,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, CyanAccent.copy(alpha = 0.45f))
                ) {
                    Column(
                        modifier = Modifier.padding(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "SÍMBOLO EN ESQUEMÁTICO",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = CyanAccent
                        )
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(106.dp)
                        ) {
                            drawElectronicSymbol(activePart, textMeasurer)
                        }
                        Text(
                            text = activePart.symbolRule,
                            style = MaterialTheme.typography.bodySmall,
                            fontSize = 11.sp,
                            color = TextPrimary,
                            lineHeight = 15.sp
                        )
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawPhysicalSmdPart(type: SmdVisualType, tm: TextMeasurer) {
    val cx = size.width / 2f
    val cy = size.height / 2f
    val silver = Color(0xFFCBD5E1)
    val darkBody = Color(0xFF1E293B)

    // Subtle PCB copper trace behind part
    drawLine(
        color = Color(0xFF14532D),
        start = Offset(8f, cy),
        end = Offset(size.width - 8f, cy),
        strokeWidth = 6f
    )

    when (type) {
        SmdVisualType.MOSFET_SO8, SmdVisualType.BIOS_SPI_8PIN -> {
            val bw = size.width * 0.48f
            val bh = size.height * 0.56f
            val left = cx - bw / 2f
            val top = cy - bh / 2f
            // 4 left pins & 4 right pins
            for (i in 0..3) {
                val py = top + bh * (0.14f + i * 0.24f)
                drawRect(silver, topLeft = Offset(left - 14f, py - 4f), size = Size(14f, 8f))
                drawRect(silver, topLeft = Offset(left + bw, py - 4f), size = Size(14f, 8f))
            }
            // IC Black body
            drawRoundRect(darkBody, Offset(left, top), Size(bw, bh), CornerRadius(6f, 6f))
            drawRoundRect(Color(0xFF475569), Offset(left, top), Size(bw, bh), CornerRadius(6f, 6f), style = Stroke(2f))
            // PIN 1 RED DOT!
            drawCircle(CoralError, radius = 6.5f, center = Offset(left + 12f, top + 12f))
            val p1 = tm.measure(
                "Pin 1",
                TextStyle(color = CoralError, fontSize = 8.5.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.ExtraBold)
            )
            drawText(p1, topLeft = Offset(4f, top - 16f))
            val lbl = tm.measure(
                if (type == SmdVisualType.MOSFET_SO8) "PQ101" else "25Q64",
                TextStyle(color = Color(0xFFE2E8F0), fontSize = 9.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
            )
            drawText(lbl, topLeft = Offset(cx - lbl.size.width / 2f, cy - lbl.size.height / 2f + 4f))
        }

        SmdVisualType.CAPACITOR_MLCC -> {
            val bw = size.width * 0.52f
            val bh = size.height * 0.38f
            val left = cx - bw / 2f
            val top = cy - bh / 2f
            // Silver end caps
            drawRoundRect(silver, Offset(left, top), Size(bw * 0.22f, bh), CornerRadius(4f, 4f))
            drawRoundRect(silver, Offset(left + bw * 0.78f, top), Size(bw * 0.22f, bh), CornerRadius(4f, 4f))
            // Ceramic brown body
            drawRect(Color(0xFFB45309), Offset(left + bw * 0.20f, top), Size(bw * 0.60f, bh))
            // Red highlight on rail side
            drawCircle(CoralError, radius = 5.5f, center = Offset(left + 6f, top - 8f))
            val lbl = tm.measure("B+ / Línea", TextStyle(color = CoralError, fontSize = 8.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold))
            drawText(lbl, topLeft = Offset(left - 6f, top - 22f))
            val gnd = tm.measure("GND", TextStyle(color = Color(0xFF94A3B8), fontSize = 8.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold))
            drawText(gnd, topLeft = Offset(left + bw - 22f, top + bh + 4f))
        }

        SmdVisualType.DIODE_SCHOTTKY -> {
            val bw = size.width * 0.56f
            val bh = size.height * 0.42f
            val left = cx - bw / 2f
            val top = cy - bh / 2f
            drawRect(silver, Offset(left - 12f, cy - 8f), Size(12f, 16f))
            drawRect(silver, Offset(left + bw, cy - 8f), Size(12f, 16f))
            drawRoundRect(darkBody, Offset(left, top), Size(bw, bh), CornerRadius(5f, 5f))
            // RED Cathode polarity band!
            drawRect(CoralError, Offset(left + bw * 0.74f, top + 2f), Size(bw * 0.14f, bh - 4f))
            val cat = tm.measure("Cátodo (-)", TextStyle(color = CoralError, fontSize = 8.5.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold))
            drawText(cat, topLeft = Offset(left + bw * 0.32f, top - 16f))
        }

        SmdVisualType.COIL_INDUCTOR -> {
            val side = minOf(size.width * 0.48f, size.height * 0.64f)
            val left = cx - side / 2f
            val top = cy - side / 2f
            drawRect(silver, Offset(left - 10f, cy - 10f), Size(10f, 20f))
            drawRect(silver, Offset(left + side, cy - 10f), Size(10f, 20f))
            drawRoundRect(Color(0xFF334155), Offset(left, top), Size(side, side), CornerRadius(8f, 8f))
            drawRoundRect(Color(0xFF64748B), Offset(left, top), Size(side, side), CornerRadius(8f, 8f), style = Stroke(2f))
            drawCircle(CoralError, radius = 5f, center = Offset(left + 10f, top + 10f))
            val txt = tm.measure("2R2", TextStyle(color = Color.White, fontSize = 11.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.ExtraBold))
            drawText(txt, topLeft = Offset(cx - txt.size.width / 2f, cy - txt.size.height / 2f))
        }

        SmdVisualType.RESISTOR_CLR -> {
            val bw = size.width * 0.60f
            val bh = size.height * 0.42f
            val left = cx - bw / 2f
            val top = cy - bh / 2f
            drawRect(silver, Offset(left, top), Size(bw * 0.20f, bh))
            drawRect(silver, Offset(left + bw * 0.80f, top), Size(bw * 0.20f, bh))
            drawRect(Color(0xFF0F172A), Offset(left + bw * 0.20f, top), Size(bw * 0.60f, bh))
            drawCircle(CoralError, radius = 5f, center = Offset(left + 8f, top - 8f))
            val txt = tm.measure("R010", TextStyle(color = EmeraldAccent, fontSize = 10.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold))
            drawText(txt, topLeft = Offset(cx - txt.size.width / 2f, cy - txt.size.height / 2f))
        }

        SmdVisualType.EDP_FUSE -> {
            val bw = size.width * 0.50f
            val bh = size.height * 0.34f
            val left = cx - bw / 2f
            val top = cy - bh / 2f
            drawRect(silver, Offset(left, top), Size(bw * 0.22f, bh))
            drawRect(silver, Offset(left + bw * 0.78f, top), Size(bw * 0.22f, bh))
            drawRect(Color(0xFFE2E8F0), Offset(left + bw * 0.22f, top), Size(bw * 0.56f, bh))
            drawCircle(CoralError, radius = 5f, center = Offset(left + 4f, top - 8f))
            val txt = tm.measure("F1", TextStyle(color = Color(0xFF090D16), fontSize = 10.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.ExtraBold))
            drawText(txt, topLeft = Offset(cx - txt.size.width / 2f, cy - txt.size.height / 2f))
        }

        SmdVisualType.USBC_PORT -> {
            val bw = size.width * 0.60f
            val bh = size.height * 0.48f
            val left = cx - bw / 2f
            val top = cy - bh / 2f
            drawRoundRect(Color(0xFF94A3B8), Offset(left, top), Size(bw, bh), CornerRadius(8f, 8f))
            drawRoundRect(Color(0xFF1E293B), Offset(left + 6f, top + 6f), Size(bw - 12f, bh - 12f), CornerRadius(5f, 5f))
            // Row of SMD pins at back edge
            for (i in 0..7) {
                val px = left + 8f + i * ((bw - 16f) / 7f)
                drawRect(
                    color = if (i == 0) CoralError else AmberAccent,
                    topLeft = Offset(px - 2f, top + bh),
                    size = Size(4f, 10f)
                )
            }
            val a1 = tm.measure("A1/VBUS", TextStyle(color = CoralError, fontSize = 8.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold))
            drawText(a1, topLeft = Offset(left, top - 15f))
        }
    }
}

private fun DrawScope.drawElectronicSymbol(type: SmdVisualType, tm: TextMeasurer) {
    val cx = size.width / 2f
    val cy = size.height / 2f
    val strokeColor = CyanAccent
    val accent = EmeraldAccent

    when (type) {
        SmdVisualType.MOSFET_SO8 -> {
            // Gate line + vertical channel + Drain/Source
            drawLine(strokeColor, Offset(cx - 34f, cy + 8f), Offset(cx - 12f, cy + 8f), strokeWidth = 3f)
            drawLine(strokeColor, Offset(cx - 12f, cy - 16f), Offset(cx - 12f, cy + 16f), strokeWidth = 3f)
            // Channel segments
            drawLine(strokeColor, Offset(cx - 4f, cy - 18f), Offset(cx - 4f, cy - 6f), strokeWidth = 3f)
            drawLine(strokeColor, Offset(cx - 4f, cy - 2f), Offset(cx - 4f, cy + 6f), strokeWidth = 3f)
            drawLine(strokeColor, Offset(cx - 4f, cy + 10f), Offset(cx - 4f, cy + 20f), strokeWidth = 3f)
            // Drain (top) and Source (bottom)
            drawLine(strokeColor, Offset(cx - 4f, cy - 14f), Offset(cx + 18f, cy - 14f), strokeWidth = 3f)
            drawLine(strokeColor, Offset(cx + 18f, cy - 14f), Offset(cx + 18f, cy - 32f), strokeWidth = 3f)
            drawLine(strokeColor, Offset(cx - 4f, cy + 14f), Offset(cx + 18f, cy + 14f), strokeWidth = 3f)
            drawLine(strokeColor, Offset(cx + 18f, cy + 14f), Offset(cx + 18f, cy + 32f), strokeWidth = 3f)
            // Body diode indicator
            val diode = Path().apply {
                moveTo(cx + 18f, cy - 6f)
                lineTo(cx + 10f, cy + 6f)
                lineTo(cx + 26f, cy + 6f)
                close()
            }
            drawPath(diode, accent, style = Stroke(2f))
            listOf(
                Triple("G", cx - 38f, cy - 8f),
                Triple("D", cx + 24f, cy - 34f),
                Triple("S", cx + 24f, cy + 20f)
            ).forEach { (l, x, y) ->
                drawText(tm.measure(l, TextStyle(color = AmberAccent, fontSize = 9.5.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)), topLeft = Offset(x, y))
            }
        }

        SmdVisualType.CAPACITOR_MLCC -> {
            drawLine(strokeColor, Offset(cx - 38f, cy), Offset(cx - 8f, cy), strokeWidth = 3f)
            drawLine(strokeColor, Offset(cx + 8f, cy), Offset(cx + 38f, cy), strokeWidth = 3f)
            drawLine(accent, Offset(cx - 8f, cy - 22f), Offset(cx - 8f, cy + 22f), strokeWidth = 4f)
            drawLine(accent, Offset(cx + 8f, cy - 22f), Offset(cx + 8f, cy + 22f), strokeWidth = 4f)
            drawText(tm.measure("PC", TextStyle(color = AmberAccent, fontSize = 10.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)), topLeft = Offset(cx - 8f, cy - 38f))
        }

        SmdVisualType.DIODE_SCHOTTKY -> {
            drawLine(strokeColor, Offset(cx - 38f, cy), Offset(cx - 12f, cy), strokeWidth = 3f)
            drawLine(strokeColor, Offset(cx + 12f, cy), Offset(cx + 38f, cy), strokeWidth = 3f)
            val tri = Path().apply {
                moveTo(cx - 12f, cy - 16f)
                lineTo(cx - 12f, cy + 16f)
                lineTo(cx + 12f, cy)
                close()
            }
            drawPath(tri, strokeColor, style = Stroke(3f))
            // Cathode bar in RED
            drawLine(CoralError, Offset(cx + 12f, cy - 18f), Offset(cx + 12f, cy + 18f), strokeWidth = 3.5f)
            drawLine(CoralError, Offset(cx + 12f, cy - 18f), Offset(cx + 18f, cy - 18f), strokeWidth = 2.5f)
            drawLine(CoralError, Offset(cx + 12f, cy + 18f), Offset(cx + 6f, cy + 18f), strokeWidth = 2.5f)
            drawText(tm.measure("A (+)", TextStyle(color = accent, fontSize = 8.5.sp, fontFamily = FontFamily.Monospace)), topLeft = Offset(cx - 42f, cy + 16f))
            drawText(tm.measure("K (-)", TextStyle(color = CoralError, fontSize = 8.5.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)), topLeft = Offset(cx + 14f, cy + 16f))
        }

        SmdVisualType.COIL_INDUCTOR -> {
            drawLine(strokeColor, Offset(cx - 42f, cy + 6f), Offset(cx - 27f, cy + 6f), strokeWidth = 3f)
            for (i in 0..2) {
                val ax = cx - 27f + i * 18f
                drawArc(
                    color = accent,
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(ax, cy - 10f),
                    size = Size(18f, 32f),
                    style = Stroke(width = 3f, cap = StrokeCap.Round)
                )
            }
            drawLine(strokeColor, Offset(cx + 27f, cy + 6f), Offset(cx + 42f, cy + 6f), strokeWidth = 3f)
            drawLine(AmberAccent, Offset(cx - 26f, cy - 16f), Offset(cx + 26f, cy - 16f), strokeWidth = 2.5f)
            drawText(tm.measure("PL", TextStyle(color = AmberAccent, fontSize = 10.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)), topLeft = Offset(cx - 8f, cy - 34f))
        }

        SmdVisualType.RESISTOR_CLR -> {
            drawLine(strokeColor, Offset(cx - 42f, cy), Offset(cx - 24f, cy), strokeWidth = 3f)
            drawRect(accent, Offset(cx - 24f, cy - 10f), Size(48f, 20f), style = Stroke(3f))
            drawLine(strokeColor, Offset(cx + 24f, cy), Offset(cx + 42f, cy), strokeWidth = 3f)
            // Sense taps
            drawLine(AmberAccent, Offset(cx - 16f, cy + 10f), Offset(cx - 16f, cy + 26f), strokeWidth = 2f)
            drawLine(AmberAccent, Offset(cx + 16f, cy + 10f), Offset(cx + 16f, cy + 26f), strokeWidth = 2f)
            drawText(tm.measure("0.01Ω", TextStyle(color = accent, fontSize = 9.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)), topLeft = Offset(cx - 16f, cy - 28f))
        }

        SmdVisualType.BIOS_SPI_8PIN -> {
            drawRect(strokeColor, Offset(cx - 28f, cy - 26f), Size(56f, 52f), style = Stroke(2.5f))
            listOf(
                Triple("1 CS#", cx - 24f, cy - 22f),
                Triple("4 GND", cx - 24f, cy + 10f),
                Triple("8 VCC", cx + 2f, cy - 22f),
                Triple("6 CLK", cx + 2f, cy + 10f)
            ).forEach { (l, x, y) ->
                drawText(
                    tm.measure(l, TextStyle(color = if (l.startsWith("1") || l.startsWith("8")) CoralError else accent, fontSize = 7.5.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)),
                    topLeft = Offset(x, y)
                )
            }
        }

        SmdVisualType.EDP_FUSE -> {
            drawLine(strokeColor, Offset(cx - 42f, cy), Offset(cx - 22f, cy), strokeWidth = 3f)
            drawRect(AmberAccent, Offset(cx - 22f, cy - 12f), Size(44f, 24f), style = Stroke(2.5f))
            val sPath = Path().apply {
                moveTo(cx - 22f, cy)
                cubicTo(cx - 8f, cy - 18f, cx + 8f, cy + 18f, cx + 22f, cy)
            }
            drawPath(sPath, CoralError, style = Stroke(2.8f))
            drawLine(strokeColor, Offset(cx + 22f, cy), Offset(cx + 42f, cy), strokeWidth = 3f)
            drawText(tm.measure("FUSE 19V", TextStyle(color = CoralError, fontSize = 8.5.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)), topLeft = Offset(cx - 24f, cy - 28f))
        }

        SmdVisualType.USBC_PORT -> {
            drawRoundRect(strokeColor, Offset(cx - 28f, cy - 26f), Size(56f, 52f), CornerRadius(6f, 6f), style = Stroke(2.5f))
            listOf("VBUS", "CC1/CC2", "D+/D-").forEachIndexed { idx, lineTxt ->
                val ly = cy - 16f + idx * 16f
                drawLine(if (idx == 0) CoralError else accent, Offset(cx + 28f, ly), Offset(cx + 44f, ly), strokeWidth = 2.5f)
                drawText(tm.measure(lineTxt, TextStyle(color = if (idx == 0) CoralError else TextPrimary, fontSize = 8.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)), topLeft = Offset(cx - 22f, ly - 6f))
            }
        }
    }
}

private data class HuntCircuitNode(
    val id: String,
    val tpLabel: String,
    val componentName: String,
    val healthyDiode: String,
    val normX: Float,
    val normY: Float
)

private val SHORT_HUNT_NODES = listOf(
    HuntCircuitNode("pq", "TP1 · PQ101", "MOSFET Entrada", "0.512 V", 0.20f, 0.30f),
    HuntCircuitNode("clr", "TP2 · CLR", "Sensor R010", "0.468 V", 0.50f, 0.30f),
    HuntCircuitNode("pc", "TP3 · PC102", "Capacitor B+", "0.445 V", 0.80f, 0.30f),
    HuntCircuitNode("pl", "TP4 · PL301", "Bobina 3.3V", "0.318 V", 0.34f, 0.75f),
    HuntCircuitNode("ec", "TP5 · U_EC", "Chip EC/KBC", "0.295 V", 0.70f, 0.75f)
)

/**
 * Mini-Simulador Interactivo de Falla en Corto (Canvas):
 * El alumno toca puntos de prueba en la placa madre con el multímetro en pantalla
 * hasta localizar cuál componente está en corto (0.001 V 🔊).
 */
@Composable
fun InteractiveShortCircuitHuntCard(
    modifier: Modifier = Modifier
) {
    var faultIndex by remember { mutableIntStateOf(2) } // Inicia en PC102 (causa #1 real)
    var probedIndex by remember { mutableIntStateOf(0) }
    var solved by remember { mutableStateOf(false) }
    var wrongGuessMessage by remember { mutableStateOf<String?>(null) }

    val probedNode = SHORT_HUNT_NODES[probedIndex]
    val isShortFoundAtProbe = probedIndex == faultIndex
    val liveReading = if (isShortFoundAtProbe) "0.001 V 🔊" else probedNode.healthyDiode
    val meterColor by animateColorAsState(
        targetValue = if (isShortFoundAtProbe) CoralError else EmeraldAccent,
        animationSpec = tween(220),
        label = "huntMeterColor"
    )

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = SlateCard,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, CyanAccent.copy(alpha = 0.5f))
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
                    Icon(Icons.Default.Search, contentDescription = null, tint = CyanAccent)
                    Column {
                        Text(
                            text = "Mini-Simulador: Encuentra el Componente en Corto",
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Toca cada TP con la punta roja (placa apagada, Modo Diodo ->|-).",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
                OutlinedButton(
                    onClick = {
                        faultIndex = (faultIndex + 1) % SHORT_HUNT_NODES.size
                        probedIndex = 0
                        solved = false
                        wrongGuessMessage = null
                    },
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, CyanAccent.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("short_hunt_reset_button")
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = "Nuevo corto", tint = CyanAccent, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Nuevo", fontSize = 11.sp, color = CyanAccent)
                }
            }

            // Live Compact Digital LCD Banner
            Surface(
                color = if (isShortFoundAtProbe) Color(0xFF2A1115) else Color(0xFF0A241D),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.5.dp, meterColor)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "MULTÍMETRO · MODO DIODO (->|-) · ⚫ GND",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 9.5.sp,
                            color = TextSecondary
                        )
                        Text(
                            text = "🔴 Midiendo: ${probedNode.tpLabel} (${probedNode.componentName})",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = liveReading,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = meterColor
                    )
                }
            }

            // Interactive PCB Canvas with tappable Test Points
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(172.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF081B16))
                    .border(1.dp, EmeraldAccent.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
            ) {
                val cw = maxWidth
                val ch = maxHeight

                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    // PCB copper traces connecting the 5 components
                    val pts = SHORT_HUNT_NODES.map { Offset(w * it.normX, h * it.normY) }
                    for (i in 0 until pts.lastIndex) {
                        drawLine(
                            color = Color(0xFF15803D).copy(alpha = 0.65f),
                            start = pts[i],
                            end = pts[i + 1],
                            strokeWidth = 5f,
                            cap = StrokeCap.Round
                        )
                    }
                    // Red probe line landing on probed node
                    val target = pts[probedIndex]
                    drawCircle(color = meterColor.copy(alpha = 0.32f), radius = 26f, center = target)
                    drawLine(
                        color = CoralError,
                        start = Offset(w * 0.94f, h * 0.92f),
                        end = target,
                        strokeWidth = 3f,
                        cap = StrokeCap.Round
                    )
                }

                SHORT_HUNT_NODES.forEachIndexed { idx, node ->
                    val isCurrent = idx == probedIndex
                    val nodeBorder = when {
                        isCurrent && isShortFoundAtProbe -> CoralError
                        isCurrent -> CyanAccent
                        else -> SlateBorder
                    }
                    val nw = minOf(cw * 0.29f, 114.dp)
                    val nh = 54.dp

                    Surface(
                        modifier = Modifier
                            .offset {
                                val cx = (cw.toPx() * node.normX).roundToInt()
                                val cy = (ch.toPx() * node.normY).roundToInt()
                                IntOffset(
                                    cx - (nw.toPx() / 2f).roundToInt(),
                                    cy - (nh.toPx() / 2f).roundToInt()
                                )
                            }
                            .size(width = nw, height = nh)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(9.dp))
                            .clickable {
                                probedIndex = idx
                                wrongGuessMessage = null
                            }
                            .testTag("short_hunt_tp_$idx"),
                        shape = RoundedCornerShape(9.dp),
                        color = if (isCurrent) LabCodeBg else SlateCard,
                        border = BorderStroke(if (isCurrent) 2.dp else 1.dp, nodeBorder)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = node.tpLabel,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isCurrent) nodeBorder else CyanAccent,
                                maxLines = 1
                            )
                            Text(
                                text = node.componentName,
                                fontSize = 10.sp,
                                color = TextPrimary,
                                textAlign = TextAlign.Center,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            if (solved) {
                Surface(
                    color = EmeraldAccent.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, EmeraldAccent.copy(alpha = 0.6f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = EmeraldAccent)
                        Text(
                            text = "¡Excelente! Localizaste el corto real en ${SHORT_HUNT_NODES[faultIndex].componentName} (${SHORT_HUNT_NODES[faultIndex].tpLabel}) con 0.001 V en Modo Diodo.",
                            style = MaterialTheme.typography.bodySmall,
                            color = EmeraldAccent,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            } else {
                wrongGuessMessage?.let { msg ->
                    Text(text = msg, style = MaterialTheme.typography.bodySmall, color = AmberAccent)
                }
                Button(
                    onClick = {
                        if (probedIndex == faultIndex) {
                            solved = true
                            wrongGuessMessage = null
                        } else {
                            wrongGuessMessage = "${probedNode.componentName} marca ${probedNode.healthyDiode} (sano). Sigue tocando otros TP hasta oír 0.001 V 🔊."
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("short_hunt_confirm_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isShortFoundAtProbe) CoralError else CyanAccent,
                        contentColor = SlateBg
                    ),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = "Marcar ${probedNode.componentName} como Componente en Corto",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
