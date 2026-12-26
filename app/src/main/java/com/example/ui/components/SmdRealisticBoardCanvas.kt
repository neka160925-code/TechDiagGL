package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.SmdPartId
import com.example.data.SmdProbeGuideSpec
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.CoralError
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.EmeraldAccent

/**
 * Ilustración vectorial realista (vista superior sobre placa verde o azul) de cada componente SMD,
 * con marcadores animados de Punta Roja (VΩ) y Punta Negra (COM) en los puntos exactos de medición.
 */
@Composable
fun SmdRealisticBoardCanvas(
    spec: SmdProbeGuideSpec,
    isDamaged: Boolean,
    useBlueBoard: Boolean,
    modifier: Modifier = Modifier
) {
    val textMeasurer = rememberTextMeasurer()
    val infinite = rememberInfiniteTransition(label = "smd_probe_anim_${spec.id.name}")
    val pulse by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1250, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "probe_pulse"
    )

    val isBeepNow = if (isDamaged) spec.damagedBeep else spec.healthyBeep

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(216.dp)
            .semantics {
                contentDescription = "Vista realista en placa madre de ${spec.title} con posiciones de punta roja y negra"
            }
    ) {
        val w = size.width
        val h = size.height
        val cx = w * 0.50f
        val cy = h * 0.52f

        // 1. Realistic Green or Blue PCB Solder Mask Background
        val pcbBase = if (useBlueBoard) Color(0xFF0C2752) else Color(0xFF0B3B24)
        val pcbDeep = if (useBlueBoard) Color(0xFF071B3B) else Color(0xFF072617)
        val traceColor = if (useBlueBoard) Color(0xFF1D4ED8).copy(alpha = 0.58f) else Color(0xFF15803D).copy(alpha = 0.62f)
        val viaGold = Color(0xFFD9B26F)
        val silkWhite = Color(0xFFE2E8F0).copy(alpha = 0.86f)

        drawRoundRect(
            brush = Brush.linearGradient(
                colors = listOf(pcbBase, pcbDeep),
                start = Offset.Zero,
                end = Offset(w, h)
            ),
            cornerRadius = CornerRadius(24f, 24f)
        )

        // Subtle PCB grid micro-traces and copper vias
        drawLine(traceColor, Offset(18f, cy), Offset(w - 18f, cy), strokeWidth = 10f)
        drawLine(traceColor, Offset(w * 0.14f, 18f), Offset(w * 0.14f, cy), strokeWidth = 5f)
        drawLine(traceColor, Offset(w * 0.86f, cy), Offset(w * 0.86f, h - 18f), strokeWidth = 5f)
        drawLine(traceColor, Offset(w * 0.24f, h - 22f), Offset(w * 0.72f, h - 22f), strokeWidth = 4f)

        listOf(
            Offset(w * 0.10f, h * 0.22f),
            Offset(w * 0.90f, h * 0.20f),
            Offset(w * 0.12f, h * 0.82f),
            Offset(w * 0.88f, h * 0.80f)
        ).forEach { via ->
            drawCircle(viaGold, radius = 6.5f, center = via)
            drawCircle(Color(0xFF090D16), radius = 3.2f, center = via)
        }

        // PCB Silkscreen reference label (top-left of board)
        val silkLbl = textMeasurer.measure(
            text = spec.id.silkscreenCode,
            style = TextStyle(
                color = silkWhite,
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.ExtraBold
            )
        )
        drawText(silkLbl, topLeft = Offset(16f, 12f))

        // Board type tag (top-right)
        val boardTag = textMeasurer.measure(
            text = if (useBlueBoard) "PCB AZUL" else "PCB VERDE",
            style = TextStyle(
                color = silkWhite.copy(alpha = 0.65f),
                fontSize = 9.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold
            )
        )
        drawText(boardTag, topLeft = Offset(w - boardTag.size.width - 16f, 13f))

        // 2. Draw Realistic SMD Component & Compute Exact Probe Contact Points
        val (redPoint, blackPoint, redTagText, blackTagText) = when (spec.id) {
            SmdPartId.RESISTOR -> drawRealisticResistor(cx, cy, w, h, isDamaged, textMeasurer)
            SmdPartId.CAPACITOR -> drawRealisticCapacitor(cx, cy, w, h, isDamaged, pulse, textMeasurer)
            SmdPartId.INDUCTOR -> drawRealisticInductor(cx, cy, w, h, isDamaged, pulse, textMeasurer)
            SmdPartId.DIODE -> drawRealisticDiode(cx, cy, w, h, isDamaged, pulse, textMeasurer)
            SmdPartId.MOSFET_SO8 -> drawRealisticMosfetSo8(cx, cy, w, h, isDamaged, pulse, textMeasurer)
            SmdPartId.FUSE -> drawRealisticFuse(cx, cy, w, h, isDamaged, textMeasurer)
        }

        // 3. Draw Animated Short-Circuit Spark / Beep Waves on Damaged Shorted Part
        if (isDamaged && isBeepNow) {
            drawCircle(
                color = CoralError.copy(alpha = (1f - pulse) * 0.45f),
                radius = 28f + pulse * 44f,
                center = Offset(cx, cy),
                style = Stroke(width = 3.5f)
            )
        }

        // 4. Draw Animated Red (VΩ) and Black (COM) Probe Markers touching the exact points
        drawAnimatedProbeMarker(
            target = redPoint,
            isRed = true,
            tagLabel = redTagText,
            pulse = pulse,
            handleOffset = Offset(-46f, -44f),
            textMeasurer = textMeasurer
        )
        drawAnimatedProbeMarker(
            target = blackPoint,
            isRed = false,
            tagLabel = blackTagText,
            pulse = pulse,
            handleOffset = Offset(46f, -44f),
            textMeasurer = textMeasurer
        )
    }
}

private data class ProbePlacementResult(
    val redPoint: Offset,
    val blackPoint: Offset,
    val redLabel: String,
    val blackLabel: String
)

private fun DrawScope.drawSolderPad(left: Float, top: Float, width: Float, height: Float) {
    drawRoundRect(
        brush = Brush.verticalGradient(
            listOf(Color(0xFFE2E8F0), Color(0xFF94A3B8), Color(0xFFCBD5E1))
        ),
        topLeft = Offset(left, top),
        size = Size(width, height),
        cornerRadius = CornerRadius(6f, 6f)
    )
    drawRoundRect(
        color = Color(0xFF475569),
        topLeft = Offset(left, top),
        size = Size(width, height),
        cornerRadius = CornerRadius(6f, 6f),
        style = Stroke(width = 1.5f)
    )
}

private fun DrawScope.drawRealisticResistor(
    cx: Float,
    cy: Float,
    w: Float,
    h: Float,
    isDamaged: Boolean,
    tm: TextMeasurer
): ProbePlacementResult {
    val bw = (w * 0.44f).coerceIn(130f, 210f)
    val bh = (h * 0.30f).coerceIn(54f, 70f)
    val left = cx - bw / 2f
    val top = cy - bh / 2f
    val capW = bw * 0.19f

    // Solder fillet pads extending slightly beyond end caps
    drawSolderPad(left - 12f, top - 4f, capW + 14f, bh + 8f)
    drawSolderPad(left + bw - capW - 2f, top - 4f, capW + 14f, bh + 8f)

    // Flat matte black resistor body
    drawRect(
        brush = Brush.verticalGradient(listOf(Color(0xFF202733), Color(0xFF0E131B))),
        topLeft = Offset(left + capW, top),
        size = Size(bw - capW * 2f, bh)
    )
    drawRect(
        color = Color(0xFF475569),
        topLeft = Offset(left + capW, top),
        size = Size(bw - capW * 2f, bh),
        style = Stroke(width = 1.8f)
    )

    // Crisp white code "103" (10kΩ)
    val codeRes = tm.measure(
        text = "103",
        style = TextStyle(
            color = if (isDamaged) Color(0xFFFCA5A5) else Color(0xFFF8FAFC),
            fontSize = 18.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.ExtraBold
        )
    )
    drawText(codeRes, topLeft = Offset(cx - codeRes.size.width / 2f, cy - codeRes.size.height / 2f))

    // If damaged (open/burned), draw subtle charred crack line
    if (isDamaged) {
        val crack = Path().apply {
            moveTo(cx - 8f, top + 4f)
            lineTo(cx + 5f, cy)
            lineTo(cx - 4f, top + bh - 4f)
        }
        drawPath(crack, CoralError, style = Stroke(width = 3f, cap = StrokeCap.Round))
    }

    // Bottom helper caption on PCB
    val sub = tm.measure(
        text = "Código blanco (ej. 103 o R010) · Sin polaridad",
        style = TextStyle(color = Color(0xFFCBD5E1), fontSize = 9.sp, fontFamily = FontFamily.Monospace)
    )
    drawText(sub, topLeft = Offset(cx - sub.size.width / 2f, top + bh + 16f))

    return ProbePlacementResult(
        redPoint = Offset(left + capW * 0.42f, cy),
        blackPoint = Offset(left + bw - capW * 0.42f, cy),
        redLabel = "🔴 VΩ",
        blackLabel = "⚫ COM"
    )
}

private fun DrawScope.drawRealisticCapacitor(
    cx: Float,
    cy: Float,
    w: Float,
    h: Float,
    isDamaged: Boolean,
    pulse: Float,
    tm: TextMeasurer
): ProbePlacementResult {
    val bw = (w * 0.42f).coerceIn(124f, 198f)
    val bh = (h * 0.30f).coerceIn(54f, 68f)
    val left = cx - bw / 2f
    val top = cy - bh / 2f
    val capW = bw * 0.21f

    // Metallic silver end caps
    drawSolderPad(left - 10f, top - 3f, capW + 12f, bh + 6f)
    drawSolderPad(left + bw - capW - 2f, top - 3f, capW + 12f, bh + 6f)

    // Smooth brown/caramel ceramic body WITHOUT any letters
    drawRect(
        brush = Brush.verticalGradient(
            listOf(Color(0xFFC27A3B), Color(0xFF9A5520), Color(0xFF7C3F14))
        ),
        topLeft = Offset(left + capW, top),
        size = Size(bw - capW * 2f, bh)
    )
    // Glossy ceramic specular reflection band
    drawRect(
        color = Color.White.copy(alpha = 0.16f),
        topLeft = Offset(left + capW + 4f, top + 6f),
        size = Size(bw - capW * 2f - 8f, bh * 0.22f)
    )
    drawRect(
        color = if (isDamaged) CoralError else Color(0xFF5C2D0C),
        topLeft = Offset(left + capW, top),
        size = Size(bw - capW * 2f, bh),
        style = Stroke(width = if (isDamaged) 3f else 1.8f)
    )

    if (isDamaged) {
        drawCircle(
            color = CoralError.copy(alpha = 0.25f + (1f - pulse) * 0.25f),
            radius = bh * 0.55f,
            center = Offset(cx, cy)
        )
    }

    // Silkscreen polarity/rail context
    val leftTxt = tm.measure("Línea (+)", TextStyle(color = AmberAccent, fontSize = 9.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold))
    val rightTxt = tm.measure("Tierra (GND)", TextStyle(color = Color(0xFFCBD5E1), fontSize = 9.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold))
    drawText(leftTxt, topLeft = Offset(left - 18f, top + bh + 12f))
    drawText(rightTxt, topLeft = Offset(left + bw - rightTxt.size.width + 18f, top + bh + 12f))

    return ProbePlacementResult(
        redPoint = Offset(left + capW * 0.4f, cy),
        blackPoint = Offset(left + bw - capW * 0.4f, cy),
        redLabel = "🔴 VΩ",
        blackLabel = "⚫ COM"
    )
}

private fun DrawScope.drawRealisticInductor(
    cx: Float,
    cy: Float,
    w: Float,
    h: Float,
    isDamaged: Boolean,
    pulse: Float,
    tm: TextMeasurer
): ProbePlacementResult {
    val side = minOf(w * 0.34f, h * 0.50f).coerceIn(88f, 114f)
    val left = cx - side / 2f + 16f
    val top = cy - side / 2f

    // Heavy metallic side pads
    drawSolderPad(left - 16f, cy - side * 0.34f, 18f, side * 0.68f)
    drawSolderPad(left + side - 2f, cy - side * 0.34f, 18f, side * 0.68f)

    // Robust dark-gray ferrite square block with beveled edge
    drawRoundRect(
        brush = Brush.linearGradient(
            listOf(Color(0xFF475569), Color(0xFF1E293B), Color(0xFF0F172A)),
            start = Offset(left, top),
            end = Offset(left + side, top + side)
        ),
        topLeft = Offset(left, top),
        size = Size(side, side),
        cornerRadius = CornerRadius(14f, 14f)
    )
    // Inner molded ferrite top face
    drawRoundRect(
        color = Color(0xFF334155),
        topLeft = Offset(left + 7f, top + 7f),
        size = Size(side - 14f, side - 14f),
        cornerRadius = CornerRadius(9f, 9f),
        style = Stroke(width = 2.2f)
    )
    drawRoundRect(
        color = if (isDamaged) CoralError else Color(0xFF64748B),
        topLeft = Offset(left, top),
        size = Size(side, side),
        cornerRadius = CornerRadius(14f, 14f),
        style = Stroke(width = if (isDamaged) 3f else 2f)
    )

    // Crisp marking "2R2"
    val code = tm.measure(
        text = "2R2",
        style = TextStyle(
            color = Color(0xFFF1F5F9),
            fontSize = 20.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.ExtraBold
        )
    )
    drawText(code, topLeft = Offset(left + (side - code.size.width) / 2f, top + (side - code.size.height) / 2f))

    // Realistic Gold Chassis GND Screw Pad on the left side of the PCB!
    val gndCenter = Offset(w * 0.19f, cy + 8f)
    drawCircle(Color(0xFFEAB308), radius = 22f, center = gndCenter)
    drawCircle(Color(0xFFFDE047), radius = 22f, center = gndCenter, style = Stroke(width = 2f))
    drawCircle(Color(0xFF090D16), radius = 10f, center = gndCenter)
    val gndLbl = tm.measure(
        text = "Tierra / Chasis\n(GND)",
        style = TextStyle(color = AmberAccent, fontSize = 8.5.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
    )
    drawText(gndLbl, topLeft = Offset(gndCenter.x - gndLbl.size.width / 2f, gndCenter.y + 26f))

    if (isDamaged) {
        drawCircle(
            color = CoralError.copy(alpha = 0.25f + (1f - pulse) * 0.2f),
            radius = side * 0.42f,
            center = Offset(left + side / 2f, top + side / 2f)
        )
    }

    val sub = tm.measure(
        text = "Bloque gris (2R2 / 1R0) · Prueba a Tierra",
        style = TextStyle(color = Color(0xFFCBD5E1), fontSize = 8.5.sp, fontFamily = FontFamily.Monospace)
    )
    drawText(sub, topLeft = Offset(left + side / 2f - sub.size.width / 2f, top + side + 12f))

    return ProbePlacementResult(
        redPoint = Offset(gndCenter.x, gndCenter.y - 14f),
        blackPoint = Offset(left + side + 7f, cy),
        redLabel = "🔴 VΩ (GND)",
        blackLabel = "⚫ COM (PL)"
    )
}

private fun DrawScope.drawRealisticDiode(
    cx: Float,
    cy: Float,
    w: Float,
    h: Float,
    isDamaged: Boolean,
    pulse: Float,
    tm: TextMeasurer
): ProbePlacementResult {
    val bw = (w * 0.46f).coerceIn(136f, 214f)
    val bh = (h * 0.34f).coerceIn(60f, 76f)
    val left = cx - bw / 2f
    val top = cy - bh / 2f

    // Metallic protruding silver leads
    drawSolderPad(left - 22f, cy - bh * 0.24f, 24f, bh * 0.48f)
    drawSolderPad(left + bw - 2f, cy - bh * 0.24f, 24f, bh * 0.48f)

    // Molded black diode body
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(Color(0xFF27303F), Color(0xFF0F141D))),
        topLeft = Offset(left, top),
        size = Size(bw, bh),
        cornerRadius = CornerRadius(9f, 9f)
    )
    drawRoundRect(
        color = if (isDamaged) CoralError else Color(0xFF475569),
        topLeft = Offset(left, top),
        size = Size(bw, bh),
        cornerRadius = CornerRadius(9f, 9f),
        style = Stroke(width = if (isDamaged) 3f else 2f)
    )

    // Prominent WHITE/GRAY Cathode polarity band on the right side
    val bandW = bw * 0.15f
    drawRect(
        brush = Brush.verticalGradient(listOf(Color(0xFFF8FAFC), Color(0xFFCBD5E1))),
        topLeft = Offset(left + bw * 0.74f, top + 3f),
        size = Size(bandW, bh - 6f)
    )

    // SMD marking on black body
    val mark = tm.measure(
        text = "SS34",
        style = TextStyle(color = Color(0xFF94A3B8), fontSize = 11.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
    )
    drawText(mark, topLeft = Offset(left + bw * 0.16f, cy - mark.size.height / 2f))

    // Silkscreen Anode (+) and Cathode (-) callouts
    val anodeTxt = tm.measure("Ánodo (+)", TextStyle(color = EmeraldAccent, fontSize = 9.5.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold))
    val cathodeTxt = tm.measure("Franja = Cátodo (-)", TextStyle(color = Color(0xFFF8FAFC), fontSize = 9.5.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold))
    drawText(anodeTxt, topLeft = Offset(left - 22f, top + bh + 12f))
    drawText(cathodeTxt, topLeft = Offset(left + bw * 0.44f, top + bh + 12f))

    if (isDamaged) {
        drawCircle(
            color = CoralError.copy(alpha = 0.22f + (1f - pulse) * 0.22f),
            radius = bh * 0.6f,
            center = Offset(cx, cy)
        )
    }

    return ProbePlacementResult(
        redPoint = Offset(left - 10f, cy),
        blackPoint = Offset(left + bw + 10f, cy),
        redLabel = "🔴 VΩ (A+)",
        blackLabel = "⚫ COM (K-)"
    )
}

private fun DrawScope.drawRealisticMosfetSo8(
    cx: Float,
    cy: Float,
    w: Float,
    h: Float,
    isDamaged: Boolean,
    pulse: Float,
    tm: TextMeasurer
): ProbePlacementResult {
    val bw = (w * 0.34f).coerceIn(106f, 152f)
    val bh = (h * 0.60f).coerceIn(114f, 134f)
    val left = cx - bw / 2f
    val top = cy - bh / 2f + 4f

    val pinYs = List(4) { idx -> top + bh * (0.14f + idx * 0.24f) }
    val legLen = 20f
    val legH = 11f

    // Draw 4 Left Legs (Pins 1-3 Source, Pin 4 Gate) & 4 Right Legs (Pins 5-8 Drain)
    pinYs.forEachIndexed { idx, py ->
        val leftPinNum = idx + 1
        val rightPinNum = 8 - idx

        // Left metallic leg
        drawSolderPad(left - legLen, py - legH / 2f, legLen + 2f, legH)
        // Right metallic leg
        drawSolderPad(left + bw - 2f, py - legH / 2f, legLen + 2f, legH)

        // Pin numbers next to legs
        val lColor = if (leftPinNum == 4) AmberAccent else EmeraldAccent
        val lNum = tm.measure("$leftPinNum", TextStyle(color = lColor, fontSize = 8.5.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.ExtraBold))
        drawText(lNum, topLeft = Offset(left - legLen - lNum.size.width - 5f, py - lNum.size.height / 2f))

        val rNum = tm.measure("$rightPinNum", TextStyle(color = CyanAccent, fontSize = 8.5.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.ExtraBold))
        drawText(rNum, topLeft = Offset(left + bw + legLen + 5f, py - rNum.size.height / 2f))
    }

    // Color-coded pin group brackets: Source (1-3), Gate (4), Drain (5-8)
    val srcBracketX = left - legLen - 22f
    drawLine(EmeraldAccent, Offset(srcBracketX, pinYs[0] - 4f), Offset(srcBracketX, pinYs[2] + 4f), strokeWidth = 2.6f, cap = StrokeCap.Round)
    val srcLbl = tm.measure("S\n(1-3)", TextStyle(color = EmeraldAccent, fontSize = 8.5.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold))
    drawText(srcLbl, topLeft = Offset(srcBracketX - srcLbl.size.width - 5f, (pinYs[0] + pinYs[2]) / 2f - srcLbl.size.height / 2f))

    val gateLbl = tm.measure("G (4)", TextStyle(color = AmberAccent, fontSize = 8.5.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.ExtraBold))
    drawText(gateLbl, topLeft = Offset(srcBracketX - gateLbl.size.width - 2f, pinYs[3] - gateLbl.size.height / 2f))

    val drnBracketX = left + bw + legLen + 22f
    drawLine(CyanAccent, Offset(drnBracketX, pinYs[0] - 4f), Offset(drnBracketX, pinYs[3] + 4f), strokeWidth = 2.6f, cap = StrokeCap.Round)
    val drnLbl = tm.measure("D\n(5-8)", TextStyle(color = CyanAccent, fontSize = 8.5.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold))
    drawText(drnLbl, topLeft = Offset(drnBracketX + 6f, (pinYs[0] + pinYs[3]) / 2f - drnLbl.size.height / 2f))

    // SOIC-8 Molded Black Package
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(Color(0xFF252D3B), Color(0xFF0E131A))),
        topLeft = Offset(left, top),
        size = Size(bw, bh),
        cornerRadius = CornerRadius(10f, 10f)
    )
    drawRoundRect(
        color = if (isDamaged) CoralError else Color(0xFF64748B),
        topLeft = Offset(left, top),
        size = Size(bw, bh),
        cornerRadius = CornerRadius(10f, 10f),
        style = Stroke(width = if (isDamaged) 3f else 2f)
    )

    // Pin 1 dimple/dot clearly highlighted at top-left corner of IC
    val pin1DotCenter = Offset(left + 16f, top + 16f)
    drawCircle(CoralError.copy(alpha = 0.35f), radius = 11f, center = pin1DotCenter)
    drawCircle(Color(0xFFF8FAFC), radius = 5.5f, center = pin1DotCenter)
    drawCircle(CoralError, radius = 5.5f, center = pin1DotCenter, style = Stroke(width = 2f))

    val pin1Callout = tm.measure(
        text = "● Pin 1",
        style = TextStyle(color = CoralError, fontSize = 8.5.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.ExtraBold)
    )
    drawText(pin1Callout, topLeft = Offset(left + 26f, top + 10f))

    // Laser-etched IC part number
    val icCode = tm.measure(
        text = "AON7410\nSOIC-8",
        style = TextStyle(color = Color(0xFFCBD5E1), fontSize = 10.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
    )
    drawText(icCode, topLeft = Offset(cx - icCode.size.width / 2f, cy - icCode.size.height / 2f + 10f))

    if (isDamaged) {
        drawCircle(
            color = CoralError.copy(alpha = 0.22f + (1f - pulse) * 0.22f),
            radius = bw * 0.45f,
            center = Offset(cx, cy + 4f)
        )
    }

    return ProbePlacementResult(
        redPoint = Offset(left - legLen * 0.55f, pinYs[1]),
        blackPoint = Offset(left + bw + legLen * 0.55f, pinYs[1]),
        redLabel = "🔴 VΩ (S)",
        blackLabel = "⚫ COM (D)"
    )
}

private fun DrawScope.drawRealisticFuse(
    cx: Float,
    cy: Float,
    w: Float,
    h: Float,
    isDamaged: Boolean,
    tm: TextMeasurer
): ProbePlacementResult {
    val bw = (w * 0.44f).coerceIn(130f, 206f)
    val bh = (h * 0.29f).coerceIn(52f, 66f)
    val left = cx - bw / 2f
    val top = cy - bh / 2f
    val capW = bw * 0.21f

    // Metallic silver end caps
    drawSolderPad(left - 12f, top - 4f, capW + 14f, bh + 8f)
    drawSolderPad(left + bw - capW - 2f, top - 4f, capW + 14f, bh + 8f)

    // Bright ceramic white/pale-mint SMD fuse body
    drawRect(
        brush = Brush.verticalGradient(
            listOf(Color(0xFFF8FAFC), Color(0xFFE2E8F0), Color(0xFFCBD5E1))
        ),
        topLeft = Offset(left + capW, top),
        size = Size(bw - capW * 2f, bh)
    )
    drawRect(
        color = if (isDamaged) CoralError else Color(0xFF10B981),
        topLeft = Offset(left + capW, top),
        size = Size(bw - capW * 2f, bh),
        style = Stroke(width = 2.2f)
    )

    // Bold letter "P" in the center
    val letter = tm.measure(
        text = "P",
        style = TextStyle(
            color = if (isDamaged) Color(0xFF991B1B) else Color(0xFF0F172A),
            fontSize = 20.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.ExtraBold
        )
    )
    drawText(letter, topLeft = Offset(cx - letter.size.width / 2f, cy - letter.size.height / 2f))

    if (isDamaged) {
        // Burned open fuse mark
        val burn = Path().apply {
            moveTo(cx - 10f, top + 4f)
            lineTo(cx + 8f, top + bh - 4f)
        }
        drawPath(burn, CoralError, style = Stroke(width = 3.5f, cap = StrokeCap.Round))
    }

    val sub = tm.measure(
        text = "Cuerpo blanco/verde con letra P o F",
        style = TextStyle(color = Color(0xFFCBD5E1), fontSize = 9.sp, fontFamily = FontFamily.Monospace)
    )
    drawText(sub, topLeft = Offset(cx - sub.size.width / 2f, top + bh + 15f))

    return ProbePlacementResult(
        redPoint = Offset(left + capW * 0.42f, cy),
        blackPoint = Offset(left + bw - capW * 0.42f, cy),
        redLabel = "🔴 VΩ",
        blackLabel = "⚫ COM"
    )
}

private fun DrawScope.drawAnimatedProbeMarker(
    target: Offset,
    isRed: Boolean,
    tagLabel: String,
    pulse: Float,
    handleOffset: Offset,
    textMeasurer: TextMeasurer
) {
    val mainColor = if (isRed) Color(0xFFEF4444) else Color(0xFF1E293B)
    val rimColor = if (isRed) Color(0xFFFCA5A5) else Color(0xFFE2E8F0)

    // Animated pulsing target contact ring right on the metal pad
    drawCircle(
        color = rimColor.copy(alpha = (1f - pulse) * 0.85f),
        radius = 8f + pulse * 16f,
        center = target,
        style = Stroke(width = 2.4f)
    )
    drawCircle(color = mainColor, radius = 6.5f, center = target)
    drawCircle(color = rimColor, radius = 6.5f, center = target, style = Stroke(width = 2f))

    // Probe needle & handle pointing onto target pad
    val needleJoint = Offset(target.x + handleOffset.x * 0.42f, target.y + handleOffset.y * 0.42f)
    val handleEnd = Offset(
        (target.x + handleOffset.x).coerceIn(48f, size.width - 48f),
        (target.y + handleOffset.y).coerceIn(32f, size.height - 32f)
    )

    // Steel needle tip
    drawLine(
        color = Color(0xFFE2E8F0),
        start = target,
        end = needleJoint,
        strokeWidth = 3.2f,
        cap = StrokeCap.Round
    )
    // Colored insulated probe body
    drawLine(
        color = rimColor,
        start = needleJoint,
        end = handleEnd,
        strokeWidth = 9.5f,
        cap = StrokeCap.Round
    )
    drawLine(
        color = mainColor,
        start = needleJoint,
        end = handleEnd,
        strokeWidth = 6.5f,
        cap = StrokeCap.Round
    )

    // Crisp pill badge at top of probe
    val textRes = textMeasurer.measure(
        text = tagLabel,
        style = TextStyle(
            color = Color.White,
            fontSize = 9.5.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.ExtraBold
        )
    )
    val pillW = textRes.size.width + 14f
    val pillH = textRes.size.height + 8f
    val pillLeft = (handleEnd.x - pillW / 2f).coerceIn(8f, size.width - pillW - 8f)
    val pillTop = (handleEnd.y - pillH - 6f).coerceIn(8f, size.height - pillH - 8f)

    drawRoundRect(
        color = Color(0xFF090D16).copy(alpha = 0.92f),
        topLeft = Offset(pillLeft, pillTop),
        size = Size(pillW, pillH),
        cornerRadius = CornerRadius(10f, 10f)
    )
    drawRoundRect(
        color = if (isRed) CoralError else Color(0xFFCBD5E1),
        topLeft = Offset(pillLeft, pillTop),
        size = Size(pillW, pillH),
        cornerRadius = CornerRadius(10f, 10f),
        style = Stroke(width = 1.6f)
    )
    drawText(textRes, topLeft = Offset(pillLeft + 7f, pillTop + 4f))
}
