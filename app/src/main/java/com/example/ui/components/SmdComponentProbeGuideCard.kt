package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.TechSkillLevel
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.CoralError
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.LabCodeBg
import com.example.ui.theme.LabCodeBorder
import com.example.ui.theme.SlateBg
import com.example.ui.theme.SlateCard
import com.example.ui.theme.SlateCardElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

enum class SmdPartType(
    val shortLabel: String,
    val codeLabel: String,
    val title: String,
    val normalScale: String
) {
    CAPACITOR("Capacitor SMD", "PC / C", "Capacitor Cerámico MLCC (PC)", "Continuidad / Diodo"),
    COIL("Bobina SMD", "PL / L", "Bobina / Inductor Blindado (PL)", "Continuidad / Ohmios"),
    RESISTOR("Resistencia SMD", "PR / R", "Resistencia Chip (PR · código 103)", "Ohmios (Ω)"),
    DIODE("Diodo con banda", "PD / D", "Diodo Rectificador / Schottky (PD)", "Modo Diodo (->|-)"),
    MOSFET_8PIN("MOSFET 8 pines", "PQ (SO-8)", "MOSFET Canal N/P 8 Pines (Pin 1 = S)", "Modo Diodo (->|-)")
}

private data class SmdGuideReading(
    val directReading: String,
    val swappedReading: String,
    val directHealthy: String,
    val directShort: String,
    val apprenticeTip: String,
    val expertTip: String
)

@Composable
fun SmdComponentProbeGuideCard(
    skillLevel: TechSkillLevel = TechSkillLevel.APPRENTICE,
    modifier: Modifier = Modifier
) {
    var selectedPart by rememberSaveable { mutableStateOf(SmdPartType.DIODE) }
    var swapProbes by rememberSaveable { mutableStateOf(false) }
    val textMeasurer = rememberTextMeasurer()

    val reading = remember(selectedPart) { guideReadingFor(selectedPart) }
    val displayedReading = if (swapProbes) reading.swappedReading else reading.directReading

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, AmberAccent.copy(alpha = 0.45f)),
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
                    Icon(
                        imageVector = Icons.Default.Memory,
                        contentDescription = null,
                        tint = AmberAccent
                    )
                    Column {
                        Text(
                            text = "Guía Gráfica de Componentes SMD (Canvas)",
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Observa dónde colocar exactamente la punta ROJA (+) y NEGRA (-).",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
                TechMonospaceBadge(
                    text = selectedPart.codeLabel,
                    accentColor = AmberAccent,
                    showCopyIcon = false
                )
            }

            // Selector chips for all 5 components
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SmdPartType.entries.forEach { part ->
                    val selected = selectedPart == part
                    FilterChip(
                        selected = selected,
                        onClick = { selectedPart = part },
                        label = {
                            Text(
                                text = part.shortLabel,
                                fontSize = 12.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AmberAccent.copy(alpha = 0.2f),
                            selectedLabelColor = AmberAccent,
                            containerColor = LabCodeBg,
                            labelColor = TextSecondary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = LabCodeBorder,
                            selectedBorderColor = AmberAccent
                        ),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("smd_guide_${part.name.lowercase()}")
                    )
                }
            }

            // Canvas diagram
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(215.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(SlateBg)
                    .border(1.dp, LabCodeBorder, RoundedCornerShape(14.dp))
            ) {
                when (selectedPart) {
                    SmdPartType.CAPACITOR -> drawSmdCapacitor(swapProbes, textMeasurer)
                    SmdPartType.COIL -> drawSmdCoil(swapProbes, textMeasurer)
                    SmdPartType.RESISTOR -> drawSmdResistor(swapProbes, textMeasurer)
                    SmdPartType.DIODE -> drawSmdDiode(swapProbes, textMeasurer)
                    SmdPartType.MOSFET_8PIN -> drawSmdMosfet8Pin(swapProbes, textMeasurer)
                }
            }

            // Reading bar + Swap Probes button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TechMonospaceBadge(
                    text = "Lectura: $displayedReading",
                    accentColor = if (displayedReading.startsWith("OL")) CyanAccent else EmeraldAccent,
                    showCopyIcon = false
                )
                OutlinedButton(
                    onClick = { swapProbes = !swapProbes },
                    border = BorderStroke(1.dp, CyanAccent.copy(alpha = 0.7f)),
                    colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(contentColor = CyanAccent),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("smd_swap_probes_button")
                ) {
                    Icon(Icons.Default.SwapHoriz, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Invertir Puntas", fontSize = 12.sp)
                }
            }

            // Reading breakdown & skill-adapted tip
            Surface(
                color = SlateCardElevated,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, LabCodeBorder)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = "${selectedPart.title} · Escala: ${selectedPart.normalScale}",
                        style = MaterialTheme.typography.labelLarge,
                        color = AmberAccent,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "✅ Sano: ${reading.directHealthy}",
                        fontFamily = FontFamily.Monospace,
                        style = MaterialTheme.typography.labelSmall,
                        color = EmeraldAccent
                    )
                    Text(
                        text = "❌ Dañado / Corto: ${reading.directShort}",
                        fontFamily = FontFamily.Monospace,
                        style = MaterialTheme.typography.labelSmall,
                        color = CoralError
                    )
                    Text(
                        text = if (skillLevel == TechSkillLevel.APPRENTICE) {
                            reading.apprenticeTip
                        } else {
                            reading.expertTip
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = TextPrimary
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawSmdCapacitor(swap: Boolean, tm: TextMeasurer) {
    val cx = size.width / 2f
    val cy = size.height * 0.52f
    val capW = size.width * 0.34f
    val capH = size.height * 0.25f

    // Solder pads left and right
    val leftPad = Offset(cx - capW * 0.56f, cy)
    val rightPad = Offset(cx + capW * 0.56f, cy)
    drawSolderPads(leftPad, rightPad, capH)

    // Silver end caps + ochre ceramic MLCC body
    drawRoundRect(
        color = Color(0xFFCBD5E1),
        topLeft = Offset(cx - capW / 2f, cy - capH / 2f),
        size = Size(capW, capH),
        cornerRadius = CornerRadius(10f, 10f)
    )
    drawRoundRect(
        color = Color(0xFFB46927),
        topLeft = Offset(cx - capW * 0.34f, cy - capH / 2f),
        size = Size(capW * 0.68f, capH),
        cornerRadius = CornerRadius(4f, 4f)
    )

    drawCenterCaption("PC / Capacitor MLCC (Sin polaridad)", cx, size.height * 0.12f, tm)
    drawNodeLabel("Lado 1", leftPad.x - 16f, cy + capH * 0.72f, tm)
    drawNodeLabel("Lado 2 (ej. GND)", rightPad.x - 38f, cy + capH * 0.72f, tm)

    val redTip = if (swap) Offset(rightPad.x, cy - capH * 0.25f) else Offset(leftPad.x, cy - capH * 0.25f)
    val blackTip = if (swap) Offset(leftPad.x, cy - capH * 0.25f) else Offset(rightPad.x, cy - capH * 0.25f)
    drawProbeArrow(from = Offset(redTip.x - 42f, cy - capH * 1.1f), to = redTip, color = Color(0xFFEF4444), label = "ROJA (+)", tm = tm)
    drawProbeArrow(from = Offset(blackTip.x + 42f, cy - capH * 1.1f), to = blackTip, color = Color(0xFF94A3B8), label = "NEGRA (-)", tm = tm)
}

private fun DrawScope.drawSmdCoil(swap: Boolean, tm: TextMeasurer) {
    val cx = size.width / 2f
    val cy = size.height * 0.52f
    val coilW = size.width * 0.36f
    val coilH = size.height * 0.34f

    val leftPad = Offset(cx - coilW * 0.56f, cy)
    val rightPad = Offset(cx + coilW * 0.56f, cy)
    drawSolderPads(leftPad, rightPad, coilH * 0.8f)

    // Shielded dark ferrite inductor
    drawRoundRect(
        color = Color(0xFF334155),
        topLeft = Offset(cx - coilW / 2f, cy - coilH / 2f),
        size = Size(coilW, coilH),
        cornerRadius = CornerRadius(14f, 14f)
    )
    drawRoundRect(
        color = Color(0xFF64748B),
        topLeft = Offset(cx - coilW / 2f, cy - coilH / 2f),
        size = Size(coilW, coilH),
        cornerRadius = CornerRadius(14f, 14f),
        style = Stroke(width = 3f)
    )
    val code = tm.measure(
        text = "1R0",
        style = TextStyle(color = Color(0xFFE2E8F0), fontSize = 18.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
    )
    drawText(code, topLeft = Offset(cx - code.size.width / 2f, cy - code.size.height / 2f))

    drawCenterCaption("PL / Bobina SMD (Alambre interno continuo)", cx, size.height * 0.12f, tm)
    drawNodeLabel("Pin A (PWM)", leftPad.x - 28f, cy + coilH * 0.72f, tm)
    drawNodeLabel("Pin B (Carga)", rightPad.x - 34f, cy + coilH * 0.72f, tm)

    val redTip = if (swap) Offset(rightPad.x, cy - coilH * 0.2f) else Offset(leftPad.x, cy - coilH * 0.2f)
    val blackTip = if (swap) Offset(leftPad.x, cy - coilH * 0.2f) else Offset(rightPad.x, cy - coilH * 0.2f)
    drawProbeArrow(from = Offset(redTip.x - 36f, cy - coilH * 1.0f), to = redTip, color = Color(0xFFEF4444), label = "ROJA (+)", tm = tm)
    drawProbeArrow(from = Offset(blackTip.x + 36f, cy - coilH * 1.0f), to = blackTip, color = Color(0xFF94A3B8), label = "NEGRA (-)", tm = tm)
}

private fun DrawScope.drawSmdResistor(swap: Boolean, tm: TextMeasurer) {
    val cx = size.width / 2f
    val cy = size.height * 0.52f
    val resW = size.width * 0.36f
    val resH = size.height * 0.23f

    val leftPad = Offset(cx - resW * 0.56f, cy)
    val rightPad = Offset(cx + resW * 0.56f, cy)
    drawSolderPads(leftPad, rightPad, resH)

    // Silver terminations + dark epoxy resistor body + 103 label
    drawRoundRect(
        color = Color(0xFFCBD5E1),
        topLeft = Offset(cx - resW / 2f, cy - resH / 2f),
        size = Size(resW, resH),
        cornerRadius = CornerRadius(8f, 8f)
    )
    drawRoundRect(
        color = Color(0xFF0F172A),
        topLeft = Offset(cx - resW * 0.36f, cy - resH / 2f),
        size = Size(resW * 0.72f, resH),
        cornerRadius = CornerRadius(4f, 4f)
    )
    val code = tm.measure(
        text = "103",
        style = TextStyle(color = Color(0xFFF8FAFC), fontSize = 17.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
    )
    drawText(code, topLeft = Offset(cx - code.size.width / 2f, cy - code.size.height / 2f))

    drawCenterCaption("PR / Resistencia 103 = 10 × 10³ = 10 kΩ", cx, size.height * 0.12f, tm)
    drawNodeLabel("Terminal 1", leftPad.x - 24f, cy + resH * 0.78f, tm)
    drawNodeLabel("Terminal 2", rightPad.x - 28f, cy + resH * 0.78f, tm)

    val redTip = if (swap) Offset(rightPad.x, cy - resH * 0.25f) else Offset(leftPad.x, cy - resH * 0.25f)
    val blackTip = if (swap) Offset(leftPad.x, cy - resH * 0.25f) else Offset(rightPad.x, cy - resH * 0.25f)
    drawProbeArrow(from = Offset(redTip.x - 38f, cy - resH * 1.25f), to = redTip, color = Color(0xFFEF4444), label = "ROJA (+)", tm = tm)
    drawProbeArrow(from = Offset(blackTip.x + 38f, cy - resH * 1.25f), to = blackTip, color = Color(0xFF94A3B8), label = "NEGRA (-)", tm = tm)
}

private fun DrawScope.drawSmdDiode(swap: Boolean, tm: TextMeasurer) {
    val cx = size.width / 2f
    val cy = size.height * 0.52f
    val bodyW = size.width * 0.38f
    val bodyH = size.height * 0.28f

    val leftPad = Offset(cx - bodyW * 0.58f, cy)
    val rightPad = Offset(cx + bodyW * 0.58f, cy)
    drawSolderPads(leftPad, rightPad, bodyH * 0.85f)

    // Black diode package + cathode stripe on the RIGHT side
    drawRoundRect(
        color = Color(0xFF111827),
        topLeft = Offset(cx - bodyW / 2f, cy - bodyH / 2f),
        size = Size(bodyW, bodyH),
        cornerRadius = CornerRadius(10f, 10f)
    )
    drawRoundRect(
        color = Color(0xFF475569),
        topLeft = Offset(cx - bodyW / 2f, cy - bodyH / 2f),
        size = Size(bodyW, bodyH),
        cornerRadius = CornerRadius(10f, 10f),
        style = Stroke(width = 2.5f)
    )

    // Prominent Cathode Band on Right
    val bandLeft = cx + bodyW * 0.23f
    drawRect(
        color = Color(0xFFE2E8F0),
        topLeft = Offset(bandLeft, cy - bodyH / 2f + 3f),
        size = Size(bodyW * 0.14f, bodyH - 6f)
    )

    drawCenterCaption("PD / Diodo SMD (Banda = Cátodo -)", cx, size.height * 0.12f, tm)
    drawNodeLabel("ÁNODO (+)", leftPad.x - 24f, cy + bodyH * 0.72f, tm)
    drawNodeLabel("CÁTODO (-) Banda", rightPad.x - 42f, cy + bodyH * 0.72f, tm)

    // Normal forward check: Red on Anode (left), Black on Cathode Band (right)
    val redTip = if (swap) Offset(rightPad.x, cy - bodyH * 0.2f) else Offset(leftPad.x, cy - bodyH * 0.2f)
    val blackTip = if (swap) Offset(leftPad.x, cy - bodyH * 0.2f) else Offset(rightPad.x, cy - bodyH * 0.2f)
    drawProbeArrow(from = Offset(redTip.x - 36f, cy - bodyH * 1.15f), to = redTip, color = Color(0xFFEF4444), label = "ROJA (+)", tm = tm)
    drawProbeArrow(from = Offset(blackTip.x + 36f, cy - bodyH * 1.15f), to = blackTip, color = Color(0xFF94A3B8), label = "NEGRA (-)", tm = tm)
}

private fun DrawScope.drawSmdMosfet8Pin(swap: Boolean, tm: TextMeasurer) {
    val cx = size.width / 2f
    val cy = size.height * 0.54f
    val pkgW = size.width * 0.30f
    val pkgH = size.height * 0.50f
    val leftX = cx - pkgW / 2f
    val topY = cy - pkgH / 2f

    // Draw 4 pins on LEFT (1, 2, 3 = Source; 4 = Gate) and 4 pins on RIGHT (5..8 = Drain)
    val pinW = 24f
    val pinH = pkgH * 0.14f
    val stepY = pkgH / 4f
    var pin3Y = cy
    var pin4Y = cy
    var pin6Y = cy

    for (i in 0..3) {
        val py = topY + stepY * (i + 0.5f)
        if (i == 2) pin3Y = py
        if (i == 3) pin4Y = py
        if (i == 1) pin6Y = py

        // Left pins 1..4
        val leftColor = if (i == 3) AmberAccent else CyanAccent
        drawRoundRect(
            color = leftColor.copy(alpha = 0.85f),
            topLeft = Offset(leftX - pinW, py - pinH / 2f),
            size = Size(pinW, pinH),
            cornerRadius = CornerRadius(3f, 3f)
        )
        val leftTxt = tm.measure(
            text = if (i == 3) "4 G" else "${i + 1} S",
            style = TextStyle(color = leftColor, fontSize = 9.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
        )
        drawText(leftTxt, topLeft = Offset(leftX - pinW - leftTxt.size.width - 5f, py - leftTxt.size.height / 2f))

        // Right pins 8 down to 5 (Drain)
        val rightNum = 8 - i
        drawRoundRect(
            color = EmeraldAccent.copy(alpha = 0.85f),
            topLeft = Offset(leftX + pkgW, py - pinH / 2f),
            size = Size(pinW, pinH),
            cornerRadius = CornerRadius(3f, 3f)
        )
        val rightTxt = tm.measure(
            text = "$rightNum D",
            style = TextStyle(color = EmeraldAccent, fontSize = 9.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
        )
        drawText(rightTxt, topLeft = Offset(leftX + pkgW + pinW + 5f, py - rightTxt.size.height / 2f))
    }

    // Main SO-8 black IC package
    drawRoundRect(
        color = Color(0xFF111827),
        topLeft = Offset(leftX, topY),
        size = Size(pkgW, pkgH),
        cornerRadius = CornerRadius(10f, 10f)
    )
    drawRoundRect(
        color = Color(0xFF475569),
        topLeft = Offset(leftX, topY),
        size = Size(pkgW, pkgH),
        cornerRadius = CornerRadius(10f, 10f),
        style = Stroke(width = 2.5f)
    )

    // Pin 1 Dot Marker (top-left corner inside IC)
    drawCircle(
        color = CyanAccent,
        radius = 7.5f,
        center = Offset(leftX + 18f, topY + 18f)
    )
    val pin1Lbl = tm.measure(
        text = "Pin 1",
        style = TextStyle(color = CyanAccent, fontSize = 9.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
    )
    drawText(pin1Lbl, topLeft = Offset(leftX + 30f, topY + 11f))

    val pqLbl = tm.measure(
        text = "MOSFET\nSO-8",
        style = TextStyle(color = TextSecondary, fontSize = 10.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
    )
    drawText(pqLbl, topLeft = Offset(cx - pqLbl.size.width / 2f, cy - pqLbl.size.height / 2f + 6f))

    drawCenterCaption("MOSFET 8 Pines: S (1-3) · G (4) · D (5-8)", cx, size.height * 0.08f, tm)

    // Probe arrows testing Drain <-> Source diode body check
    val sourcePoint = Offset(leftX - pinW * 0.6f, pin3Y)
    val drainPoint = Offset(leftX + pkgW + pinW * 0.6f, pin6Y)
    val redTarget = if (swap) drainPoint else sourcePoint
    val blackTarget = if (swap) sourcePoint else drainPoint

    drawProbeArrow(
        from = Offset(if (swap) size.width * 0.84f else size.width * 0.12f, cy - 35f),
        to = redTarget,
        color = Color(0xFFEF4444),
        label = "ROJA (+)",
        tm = tm
    )
    drawProbeArrow(
        from = Offset(if (swap) size.width * 0.12f else size.width * 0.84f, cy - 35f),
        to = blackTarget,
        color = Color(0xFF94A3B8),
        label = "NEGRA (-)",
        tm = tm
    )

    // Gate warning hint at bottom
    val gateHint = tm.measure(
        text = "Pin 4 (Gate) nunca debe pitar contra Drain/Source",
        style = TextStyle(color = AmberAccent, fontSize = 9.5.sp, fontFamily = FontFamily.Monospace)
    )
    drawText(gateHint, topLeft = Offset(cx - gateHint.size.width / 2f, size.height * 0.87f))
}

private fun DrawScope.drawSolderPads(left: Offset, right: Offset, h: Float) {
    val padW = 28f
    val padH = h * 1.15f
    listOf(left, right).forEach { p ->
        drawRoundRect(
            color = Color(0xFF475569),
            topLeft = Offset(p.x - padW / 2f, p.y - padH / 2f),
            size = Size(padW, padH),
            cornerRadius = CornerRadius(6f, 6f)
        )
    }
}

private fun DrawScope.drawProbeArrow(
    from: Offset,
    to: Offset,
    color: Color,
    label: String,
    tm: TextMeasurer
) {
    drawLine(
        color = color,
        start = from,
        end = to,
        strokeWidth = 5f,
        cap = StrokeCap.Round
    )
    // Arrowhead
    val angle = atan2((to.y - from.y).toDouble(), (to.x - from.x).toDouble())
    val headLen = 15.0
    val spread = 0.50
    val p1 = Offset(
        (to.x - headLen * cos(angle - spread)).toFloat(),
        (to.y - headLen * sin(angle - spread)).toFloat()
    )
    val p2 = Offset(
        (to.x - headLen * cos(angle + spread)).toFloat(),
        (to.y - headLen * sin(angle + spread)).toFloat()
    )
    val path = Path().apply {
        moveTo(to.x, to.y)
        lineTo(p1.x, p1.y)
        lineTo(p2.x, p2.y)
        close()
    }
    drawPath(path = path, color = color)

    val lbl = tm.measure(
        text = label,
        style = TextStyle(
            color = color,
            fontSize = 10.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.ExtraBold
        )
    )
    drawText(
        textLayoutResult = lbl,
        topLeft = Offset(
            (from.x - lbl.size.width / 2f).coerceIn(8f, size.width - lbl.size.width - 8f),
            (from.y - lbl.size.height - 4f).coerceAtLeast(8f)
        )
    )
}

private fun DrawScope.drawCenterCaption(text: String, cx: Float, y: Float, tm: TextMeasurer) {
    val layout = tm.measure(
        text = text,
        style = TextStyle(
            color = CyanAccent,
            fontSize = 11.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold
        )
    )
    drawText(layout, topLeft = Offset(cx - layout.size.width / 2f, y))
}

private fun DrawScope.drawNodeLabel(text: String, x: Float, y: Float, tm: TextMeasurer) {
    val layout = tm.measure(
        text = text,
        style = TextStyle(
            color = TextSecondary,
            fontSize = 9.5.sp,
            fontFamily = FontFamily.Monospace
        )
    )
    drawText(
        textLayoutResult = layout,
        topLeft = Offset(x.coerceIn(8f, size.width - layout.size.width - 8f), y)
    )
}

private fun guideReadingFor(part: SmdPartType): SmdGuideReading = when (part) {
    SmdPartType.CAPACITOR -> SmdGuideReading(
        directReading = "OL / > 0.300 V",
        swappedReading = "OL / > 0.300 V",
        directHealthy = "Sin pitido (OL en continuidad); en placa con energía filtra voltaje estable.",
        directShort = "000.2 Ω / Pitido en ambos sentidos = capacitor perforado (causa #1 de cortos).",
        apprenticeTip = "Un capacitor sano funciona como un pequeño tanque: NO deja pasar corriente directa de un lado al otro. Si pita entre sus dos puntas (y no está junto al CPU), está dañado.",
        expertTip = "MLCC en riel 19V VIN o 3.3V ALW debe medir > 0.250V en diodo a GND. En VCore/GPU baja impedancia (2–25 Ω) puede pitar en continuidad sin estar en corto; confirma en Ω."
    )

    SmdPartType.COIL -> SmdGuideReading(
        directReading = "000.2 Ω 🔊",
        swappedReading = "000.2 Ω 🔊",
        directHealthy = "Pitido continuo (~0.0–0.4 Ω) entre sus dos extremos propios.",
        directShort = "Si marca OL entre sus extremos está cortada/abierta; si pita contra GND fuera de VCore, la línea está en corto.",
        apprenticeTip = "Por dentro es solo un cable enrollado: siempre debe pitar de un lado al otro de la misma bobina. Además sirve como 'puente' que puedes levantar para dividir la placa en dos.",
        expertTip = "Inductor Buck (PL): ~0.0 Ω pin-a-pin. Para aislar si un corto viene del IC PWM o de la carga, desolda un pin de PL o abre el jumper PJ y mide ambos pads en modo diodo a GND."
    )

    SmdPartType.RESISTOR -> SmdGuideReading(
        directReading = "10.0 kΩ",
        swappedReading = "10.0 kΩ",
        directHealthy = "Valor cercano a la matrícula (103 = 10 kΩ; R010 = 0.010 Ω shunt).",
        directShort = "Valor muy superior o OL (resistencia abierta) tras un pico de voltaje o sulfatación.",
        apprenticeTip = "Los 2 primeros dígitos son el número y el 3ro es cuántos ceros agregar (10 + 000 = 10,000 Ω = 10 kΩ). En placa puede marcar menos por estar conectada en paralelo.",
        expertTip = "Shunts CLR (R010/R020) deben medir ~0.0 Ω; divisores resistivos en ACDET/FB suelen abrirse o desvalorizarse por humedad, alterando umbrales de encendido."
    )

    SmdPartType.DIODE -> SmdGuideReading(
        directReading = "0.24V – 0.55V",
        swappedReading = "OL (Bloqueado)",
        directHealthy = "Conduce en un solo sentido (ROJA en Ánodo, NEGRA en banda Cátodo) y marca OL al invertir.",
        directShort = "0.000 V + pitido en AMBOS sentidos (cruzado) u OL en ambos sentidos (abierto).",
        apprenticeTip = "Funciona como una válvula de un solo sentido. La rayita blanca/plateada es el Cátodo (-). Si deja pasar corriente hacia ambos lados, está en corto.",
        expertTip = "Schottky = 0.150V–0.350V; Silicio = 0.500V–0.700V en directo, OL en inverso. En diodos TVS de entrada 19V, un corto franco manda B+ directo a tierra."
    )

    SmdPartType.MOSFET_8PIN -> SmdGuideReading(
        directReading = "0.480 V (Diodo)",
        swappedReading = "OL (Bloqueado)",
        directHealthy = "Entre Source (1-3) y Drain (5-8) conduce solo en un sentido (~0.45–0.60V); Gate (Pin 4) aislado (> 0.4V).",
        directShort = "Pita en ambos sentidos Drain-Source o Gate (4) marca 0 Ω contra Source/Drain.",
        apprenticeTip = "El punto grabado marca el Pin 1. Pines 1-2-3 son Source, Pin 4 es Gate (la llave de control) y Pines 5-6-7-8 son Drain. Nunca debe haber corto hacia el Pin 4.",
        expertTip = "En N-Channel: ROJA a Source (1-3), NEGRA a Drain (5-8) -> diodo cuerpo ~0.48V; invertido -> OL. En P-Channel la polaridad se invierte. Si Gate-Source = 0 Ω, revisa también el PWM driver."
    )
}
