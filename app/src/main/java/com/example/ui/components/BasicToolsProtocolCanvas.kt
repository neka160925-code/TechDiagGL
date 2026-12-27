package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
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
import com.example.model.MeterScaleType
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.CoralError
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.EmeraldAccent
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * FASE 1 CANVAS (En Frío · Sin Cargador):
 * - Placa PCB desconectada con ícono tachado de enchufe (SIN ENERGÍA)
 * - Bobinas (PL) y condensadores cerámicos (PC) con puntas animadas Negra (GND) y Roja (VΩ)
 * - Multímetro gráfico vectorial con perilla en Diodo (->|-) o Continuidad (🔊) y LCD en vivo
 */
@Composable
fun PhaseOneColdBoardCanvas(
    useDiodeScale: Boolean,
    isFaultReading: Boolean,
    lcdValue: String,
    modifier: Modifier = Modifier
) {
    val textMeasurer = rememberTextMeasurer()
    val scale = if (useDiodeScale) MeterScaleType.DIODE else MeterScaleType.CONTINUITY
    val dialAngle by animateFloatAsState(
        targetValue = scale.dialAngleDeg,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "p1Dial"
    )
    val statusColor by animateColorAsState(
        targetValue = if (isFaultReading) CoralError else EmeraldAccent,
        animationSpec = tween(220),
        label = "p1StatusColor"
    )
    val infinite = rememberInfiniteTransition(label = "p1Anim")
    val pulse by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(900, easing = LinearEasing), RepeatMode.Restart),
        label = "p1Pulse"
    )

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(220.dp)
            .clip(RoundedCornerShape(12.dp))
            .semantics {
                contentDescription = "Diagrama Fase 1 en frío sin cargador, multímetro en ${scale.standardLabel} marcando $lcdValue"
            }
            .testTag("protocol_phase1_canvas")
    ) {
        val w = size.width
        val h = size.height

        // Background lab dark frame
        drawRoundRect(Color(0xFF0A101D), Offset.Zero, size, CornerRadius(18f, 18f))

        // Left 62%: Disconnected Green Motherboard PCB
        val pcbLeft = 12f
        val pcbTop = 44f
        val pcbW = w * 0.59f
        val pcbH = h - 56f
        drawRoundRect(Color(0xFF0D3326), Offset(pcbLeft, pcbTop), Size(pcbW, pcbH), CornerRadius(14f, 14f))
        drawRoundRect(Color(0xFF1F6B4E), Offset(pcbLeft, pcbTop), Size(pcbW, pcbH), CornerRadius(14f, 14f), style = Stroke(2f))

        // Subtle copper traces
        drawLine(
            color = Color(0xFF1A573F),
            start = Offset(pcbLeft + 18f, pcbTop + pcbH * 0.44f),
            end = Offset(pcbLeft + pcbW - 18f, pcbTop + pcbH * 0.44f),
            strokeWidth = 3f
        )
        drawLine(
            color = Color(0xFF1A573F),
            start = Offset(pcbLeft + 18f, pcbTop + pcbH * 0.72f),
            end = Offset(pcbLeft + pcbW - 18f, pcbTop + pcbH * 0.72f),
            strokeWidth = 3f
        )

        // Top-left Crossed-Out Plug Icon ("SIN CARGADOR")
        val plugBadgeW = pcbW
        drawRoundRect(
            color = Color(0xFF28131A),
            topLeft = Offset(pcbLeft, 8f),
            size = Size(plugBadgeW, 28f),
            cornerRadius = CornerRadius(10f, 10f)
        )
        drawRoundRect(
            color = CoralError.copy(alpha = 0.75f),
            topLeft = Offset(pcbLeft, 8f),
            size = Size(plugBadgeW, 28f),
            cornerRadius = CornerRadius(10f, 10f),
            style = Stroke(1.6f)
        )
        // Drawn plug body + prongs + red slash
        val plugCx = pcbLeft + 22f
        val plugCy = 22f
        drawRect(Color(0xFFCBD5E1), Offset(plugCx - 6f, plugCy - 5f), Size(8f, 10f))
        drawLine(Color(0xFFCBD5E1), Offset(plugCx + 2f, plugCy - 3f), Offset(plugCx + 7f, plugCy - 3f), 2.2f)
        drawLine(Color(0xFFCBD5E1), Offset(plugCx + 2f, plugCy + 3f), Offset(plugCx + 7f, plugCy + 3f), 2.2f)
        drawCircle(CoralError, 10f, Offset(plugCx, plugCy), style = Stroke(2f))
        drawLine(CoralError, Offset(plugCx - 7f, plugCy + 7f), Offset(plugCx + 7f, plugCy - 7f), 2.5f)

        val noPowerTxt = textMeasurer.measure(
            text = "SIN CARGADOR NI BATERÍA",
            style = TextStyle(color = CoralError, fontSize = 8.5.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.ExtraBold)
        )
        drawText(noPowerTxt, topLeft = Offset(pcbLeft + 38f, 15f))

        // USB Metal Chassis (GND Anchor)
        val gndRectTopLeft = Offset(pcbLeft + 10f, pcbTop + 14f)
        val gndSize = Size(34f, 40f)
        drawRoundRect(Color(0xFF94A3B8), gndRectTopLeft, gndSize, CornerRadius(4f, 4f))
        drawRoundRect(Color(0xFF475569), gndRectTopLeft, gndSize, CornerRadius(4f, 4f), style = Stroke(1.8f))
        val gndLbl = textMeasurer.measure(
            text = "GND",
            style = TextStyle(color = Color(0xFF0F172A), fontSize = 8.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.ExtraBold)
        )
        drawText(gndLbl, topLeft = Offset(gndRectTopLeft.x + (gndSize.width - gndLbl.size.width) / 2f, gndRectTopLeft.y + 13f))

        // SMD Coils (PL1, PL2)
        val coil1 = Offset(pcbLeft + pcbW * 0.44f, pcbTop + pcbH * 0.36f)
        val coil2 = Offset(pcbLeft + pcbW * 0.76f, pcbTop + pcbH * 0.36f)
        listOf(coil1 to "PL3", coil2 to "PL5").forEach { (center, label) ->
            drawRoundRect(Color(0xFF334155), Offset(center.x - 18f, center.y - 16f), Size(36f, 32f), CornerRadius(6f, 6f))
            drawRoundRect(Color(0xFF64748B), Offset(center.x - 18f, center.y - 16f), Size(36f, 32f), CornerRadius(6f, 6f), style = Stroke(1.8f))
            val cTxt = textMeasurer.measure(
                text = label,
                style = TextStyle(color = Color(0xFFE2E8F0), fontSize = 8.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
            )
            drawText(cTxt, topLeft = Offset(center.x - cTxt.size.width / 2f, center.y - cTxt.size.height / 2f))
        }

        // Ceramic Capacitors (PC1, PC2)
        val cap1 = Offset(pcbLeft + pcbW * 0.44f, pcbTop + pcbH * 0.73f)
        val cap2 = Offset(pcbLeft + pcbW * 0.76f, pcbTop + pcbH * 0.73f)
        listOf(cap1 to "PC1", cap2 to "PC2").forEachIndexed { idx, (center, label) ->
            val highlightFault = isFaultReading && idx == 0
            // Silver ends + brown body
            drawRect(Color(0xFFCBD5E1), Offset(center.x - 16f, center.y - 8f), Size(6f, 16f))
            drawRect(Color(0xFFCBD5E1), Offset(center.x + 10f, center.y - 8f), Size(6f, 16f))
            drawRect(if (highlightFault) Color(0xFF991B1B) else Color(0xFF9A5B2F), Offset(center.x - 10f, center.y - 8f), Size(20f, 16f))
            val capLbl = textMeasurer.measure(
                text = label,
                style = TextStyle(
                    color = if (highlightFault) CoralError else Color(0xFFCBD5E1),
                    fontSize = 7.5.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
            )
            drawText(capLbl, topLeft = Offset(center.x - capLbl.size.width / 2f, center.y + 11f))
        }

        // Animated Probe Contacts:
        // Black probe on GND shield, Red probe on Coil PL3 (or Cap PC1 when fault)
        val gndTip = Offset(gndRectTopLeft.x + gndSize.width * 0.65f, gndRectTopLeft.y + gndSize.height * 0.65f)
        val redTarget = if (isFaultReading) Offset(cap1.x + 12f, cap1.y) else Offset(coil1.x, coil1.y - 10f)

        // Pulsing ring at red probe target
        drawCircle(
            color = statusColor.copy(alpha = (1f - pulse) * 0.7f),
            radius = 6f + pulse * 14f,
            center = redTarget,
            style = Stroke(2f)
        )
        drawProbeNeedle(
            tip = gndTip,
            handleEnd = Offset(gndTip.x - 4f, pcbTop + pcbH - 12f),
            handleColor = Color(0xFF334155),
            borderColor = Color(0xFFCBD5E1),
            badge = "COM ⚫",
            textMeasurer = textMeasurer
        )
        drawProbeNeedle(
            tip = redTarget,
            handleEnd = Offset(redTarget.x + 28f, pcbTop + pcbH - 10f),
            handleColor = CoralError,
            borderColor = Color(0xFFFCA5A5),
            badge = "VΩ 🔴",
            textMeasurer = textMeasurer
        )

        // Right 35%: Graphical Vector Multimeter
        val meterLeft = pcbLeft + pcbW + 10f
        val meterW = w - meterLeft - 10f
        drawMiniVectorMultimeter(
            topLeft = Offset(meterLeft, 10f),
            boxSize = Size(meterW, h - 20f),
            targetScale = scale,
            dialAngleDeg = dialAngle,
            lcdText = lcdValue,
            isFault = isFaultReading,
            showBeepWaves = isFaultReading,
            pulse = pulse,
            textMeasurer = textMeasurer
        )
    }
}

/**
 * FASE 2 CANVAS (En Caliente · Con Cargador):
 * - Cargador conectado al jack con flujo animado de voltaje: 19V ➔ MOSFETs ➔ 3.3V/5V ➔ Pin 8 BIOS
 * - El usuario puede tocar cualquiera de los 4 nodos para mover la Punta Roja 🔴
 * - Multímetro gráfico bloqueado en 20V⎓ mostrando el voltaje esperado (Normal vs Falla)
 */
@Composable
fun PhaseTwoHotVoltageFlowCanvas(
    selectedStageIndex: Int,
    onSelectStage: (Int) -> Unit,
    isFaultReading: Boolean,
    lcdValue: String,
    modifier: Modifier = Modifier
) {
    val textMeasurer = rememberTextMeasurer()
    val infinite = rememberInfiniteTransition(label = "p2Flow")
    val flowPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1300, easing = LinearEasing), RepeatMode.Restart),
        label = "p2Dash"
    )
    val stages = listOf(
        Triple("JACK", "19V", 0),
        Triple("MOSFET", "19V/24V", 1),
        Triple("3.3/5V", "ALW", 2),
        Triple("BIOS", "Pin 8", 3)
    )

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(225.dp)
            .clip(RoundedCornerShape(12.dp))
            .pointerInput(Unit) {
                detectTapGestures { tapOffset ->
                    val pcbW = size.width * 0.60f
                    if (tapOffset.x <= pcbW + 16f) {
                        val relX = ((tapOffset.x - 16f) / (pcbW - 12f)).coerceIn(0f, 0.99f)
                        val tappedIdx = (relX * 4f).toInt().coerceIn(0, 3)
                        onSelectStage(tappedIdx)
                    }
                }
            }
            .semantics {
                contentDescription = "Ruta animada de voltaje Fase 2 con cargador conectado, multímetro en 20V DC marcando $lcdValue"
            }
            .testTag("protocol_phase2_canvas")
    ) {
        val w = size.width
        val h = size.height

        drawRoundRect(Color(0xFF0A101D), Offset.Zero, size, CornerRadius(18f, 18f))

        val areaLeft = 10f
        val areaW = w * 0.60f

        // Top Status Banner: Charger Connected
        drawRoundRect(Color(0xFF0A261E), Offset(areaLeft, 8f), Size(areaW, 28f), CornerRadius(10f, 10f))
        drawRoundRect(EmeraldAccent.copy(alpha = 0.7f), Offset(areaLeft, 8f), Size(areaW, 28f), CornerRadius(10f, 10f), style = Stroke(1.5f))
        val hdrTxt = textMeasurer.measure(
            text = "⚡ CARGADOR 19V CONECTADO · TOCA ETAPA",
            style = TextStyle(color = EmeraldAccent, fontSize = 8.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.ExtraBold)
        )
        drawText(hdrTxt, topLeft = Offset(areaLeft + 8f, 16f))

        // Main PCB board area
        val pcbTop = 44f
        val pcbH = h - 54f
        drawRoundRect(Color(0xFF0F2038), Offset(areaLeft, pcbTop), Size(areaW, pcbH), CornerRadius(14f, 14f))
        drawRoundRect(CyanAccent.copy(alpha = 0.35f), Offset(areaLeft, pcbTop), Size(areaW, pcbH), CornerRadius(14f, 14f), style = Stroke(1.8f))

        // 4 Connected Voltage Nodes arranged in a crisp 2-row zigzag or clean horizontal rail
        val nodeCenters = listOf(
            Offset(areaLeft + areaW * 0.16f, pcbTop + pcbH * 0.34f),
            Offset(areaLeft + areaW * 0.42f, pcbTop + pcbH * 0.34f),
            Offset(areaLeft + areaW * 0.67f, pcbTop + pcbH * 0.34f),
            Offset(areaLeft + areaW * 0.89f, pcbTop + pcbH * 0.34f)
        )

        // Draw animated connecting voltage lines
        for (i in 0 until nodeCenters.lastIndex) {
            val start = nodeCenters[i]
            val end = nodeCenters[i + 1]
            val isBlocked = isFaultReading && i >= selectedStageIndex
            val lineColor = when {
                isBlocked -> CoralError.copy(alpha = 0.45f)
                i < selectedStageIndex -> EmeraldAccent
                else -> CyanAccent
            }
            drawLine(
                color = lineColor.copy(alpha = 0.32f),
                start = start,
                end = end,
                strokeWidth = 6f,
                cap = StrokeCap.Round
            )
            if (!isBlocked) {
                drawLine(
                    color = lineColor,
                    start = start,
                    end = end,
                    strokeWidth = 3f,
                    cap = StrokeCap.Round,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), phase = -flowPhase * 36f)
                )
            }
        }

        // Draw Charger plug feeding Node 0
        drawLine(
            color = EmeraldAccent,
            start = Offset(areaLeft, nodeCenters[0].y),
            end = Offset(nodeCenters[0].x - 16f, nodeCenters[0].y),
            strokeWidth = 4f
        )

        // Draw each stage block
        val boxW = areaW * 0.21f
        val boxH = 44f
        stages.forEachIndexed { idx, (title, sub, _) ->
            val center = nodeCenters[idx]
            val isSelected = idx == selectedStageIndex
            val isFaultNode = isFaultReading && isSelected
            val isDeadAfter = isFaultReading && idx > selectedStageIndex
            val borderCol = when {
                isFaultNode -> CoralError
                isDeadAfter -> Color(0xFF475569)
                isSelected -> CyanAccent
                else -> EmeraldAccent
            }
            val fillCol = when {
                isFaultNode -> Color(0xFF311219)
                isSelected -> Color(0xFF102A3A)
                else -> Color(0xFF111D30)
            }

            if (isSelected) {
                drawRoundRect(
                    color = borderCol.copy(alpha = (1f - flowPhase) * 0.45f),
                    topLeft = Offset(center.x - boxW / 2f - 4f, center.y - boxH / 2f - 4f),
                    size = Size(boxW + 8f, boxH + 8f),
                    cornerRadius = CornerRadius(11f, 11f),
                    style = Stroke(2f)
                )
            }

            drawRoundRect(
                color = fillCol,
                topLeft = Offset(center.x - boxW / 2f, center.y - boxH / 2f),
                size = Size(boxW, boxH),
                cornerRadius = CornerRadius(8f, 8f)
            )
            drawRoundRect(
                color = borderCol,
                topLeft = Offset(center.x - boxW / 2f, center.y - boxH / 2f),
                size = Size(boxW, boxH),
                cornerRadius = CornerRadius(8f, 8f),
                style = Stroke(if (isSelected) 2.4f else 1.4f)
            )

            val t1 = textMeasurer.measure(
                text = title,
                style = TextStyle(color = Color(0xFFF8FAFC), fontSize = 7.5.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.ExtraBold)
            )
            val t2 = textMeasurer.measure(
                text = if (isFaultNode) "0.00V" else sub,
                style = TextStyle(color = borderCol, fontSize = 7.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
            )
            drawText(t1, topLeft = Offset(center.x - t1.size.width / 2f, center.y - 13f))
            drawText(t2, topLeft = Offset(center.x - t2.size.width / 2f, center.y + 2f))
        }

        // GND Reference Bar at bottom of PCB + Black & Red Probes
        val gndBarTop = pcbTop + pcbH - 30f
        drawRoundRect(Color(0xFF334155), Offset(areaLeft + 10f, gndBarTop), Size(areaW - 20f, 18f), CornerRadius(5f, 5f))
        val gndTxt = textMeasurer.measure(
            text = "⚫ PUNTA NEGRA FIJA EN CHASIS / GND",
            style = TextStyle(color = Color(0xFFE2E8F0), fontSize = 7.5.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
        )
        drawText(gndTxt, topLeft = Offset(areaLeft + 18f, gndBarTop + 3f))

        // Red probe needle pointing straight to selected stage's bottom test pad
        val targetCenter = nodeCenters[selectedStageIndex]
        val redTip = Offset(targetCenter.x, targetCenter.y + boxH / 2f + 2f)
        drawProbeNeedle(
            tip = redTip,
            handleEnd = Offset((targetCenter.x + 18f).coerceAtMost(areaLeft + areaW - 14f), gndBarTop - 8f),
            handleColor = CoralError,
            borderColor = Color(0xFFFCA5A5),
            badge = "VΩ 🔴",
            textMeasurer = textMeasurer
        )

        // Right 35%: Vector Multimeter locked on 20V⎓
        val meterLeft = areaLeft + areaW + 10f
        val meterW = w - meterLeft - 10f
        drawMiniVectorMultimeter(
            topLeft = Offset(meterLeft, 10f),
            boxSize = Size(meterW, h - 20f),
            targetScale = MeterScaleType.V_DC_20V,
            dialAngleDeg = MeterScaleType.V_DC_20V.dialAngleDeg,
            lcdText = lcdValue,
            isFault = isFaultReading,
            showBeepWaves = false,
            pulse = flowPhase,
            textMeasurer = textMeasurer
        )
    }
}

/**
 * FASE 3 CANVAS (Aislamiento Seguro de Cortos):
 * - Zona Superior: Comparación gráfica de resistencia en 200 Ω entre 3 capacitores (el más bajo = culpable)
 * - Zona Inferior: Esquema visual de seguridad del módulo Step-Down (1.2V / 1.2A):
 *   • Puntos verdes (🟢) en rieles seguros (B+, 3.3V, 5V)
 *   • Cruces rojas (❌) bloqueando líneas sensibles de CPU y RAM
 * - Derecha: Multímetro gráfico en 200 Ω con LCD en vivo
 */
@Composable
fun PhaseThreeShortIsolationCanvas(
    isFaultReading: Boolean,
    lcdValue: String,
    modifier: Modifier = Modifier
) {
    val textMeasurer = rememberTextMeasurer()
    val infinite = rememberInfiniteTransition(label = "p3Pulse")
    val pulse by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(950, easing = LinearEasing), RepeatMode.Restart),
        label = "p3Glow"
    )

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(255.dp)
            .clip(RoundedCornerShape(12.dp))
            .semantics {
                contentDescription = "Diagrama Fase 3 aislamiento seguro de cortos en 200 Ohmios y esquema Step-Down 1.2V 1.2A con cruz roja en CPU y RAM"
            }
            .testTag("protocol_phase3_canvas")
    ) {
        val w = size.width
        val h = size.height

        drawRoundRect(Color(0xFF0A101D), Offset.Zero, size, CornerRadius(18f, 18f))

        val leftX = 10f
        val leftW = w * 0.60f

        // ============================================================
        // ZONE 1 (Top Half): 200 Ω Resistance Comparison Across 3 Caps
        // ============================================================
        val z1Top = 8f
        val z1H = h * 0.45f
        drawRoundRect(Color(0xFF0E2326), Offset(leftX, z1Top), Size(leftW, z1H), CornerRadius(12f, 12f))
        drawRoundRect(CyanAccent.copy(alpha = 0.5f), Offset(leftX, z1Top), Size(leftW, z1H), CornerRadius(12f, 12f), style = Stroke(1.5f))

        val z1Title = textMeasurer.measure(
            text = "1) COMPARAR EN 200 Ω (MENOR Ω = CORTO)",
            style = TextStyle(color = CyanAccent, fontSize = 7.5.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.ExtraBold)
        )
        drawText(z1Title, topLeft = Offset(leftX + 8f, z1Top + 6f))

        // Trace connecting 3 capacitors
        val capY = z1Top + z1H * 0.56f
        val capXs = listOf(leftX + leftW * 0.20f, leftX + leftW * 0.50f, leftX + leftW * 0.80f)
        drawLine(Color(0xFF334155), Offset(capXs.first(), capY), Offset(capXs.last(), capY), strokeWidth = 3f)

        val capSpecs = if (isFaultReading) {
            listOf(Triple("PC1", "0.9 Ω", false), Triple("PC2", "0.6 Ω", false), Triple("PC3 🔥", "0.3 Ω", true))
        } else {
            listOf(Triple("PC1", ">50 Ω", false), Triple("PC2", ">50 Ω", false), Triple("PC3", ">50 Ω", false))
        }

        capSpecs.forEachIndexed { idx, (name, ohmTxt, isCulprit) ->
            val cx = capXs[idx]
            if (isCulprit) {
                drawCircle(
                    color = CoralError.copy(alpha = (1f - pulse) * 0.65f),
                    radius = 12f + pulse * 12f,
                    center = Offset(cx, capY),
                    style = Stroke(2.2f)
                )
            }
            // Ceramic cap
            drawRect(Color(0xFFCBD5E1), Offset(cx - 14f, capY - 8f), Size(5f, 16f))
            drawRect(Color(0xFFCBD5E1), Offset(cx + 9f, capY - 8f), Size(5f, 16f))
            drawRect(if (isCulprit) CoralError else Color(0xFF9A5B2F), Offset(cx - 9f, capY - 8f), Size(18f, 16f))

            val nRes = textMeasurer.measure(
                text = name,
                style = TextStyle(color = if (isCulprit) CoralError else Color(0xFFE2E8F0), fontSize = 7.5.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
            )
            val oRes = textMeasurer.measure(
                text = ohmTxt,
                style = TextStyle(color = if (isCulprit) AmberAccent else EmeraldAccent, fontSize = 8.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.ExtraBold)
            )
            drawText(nRes, topLeft = Offset(cx - nRes.size.width / 2f, capY - 22f))
            drawText(oRes, topLeft = Offset(cx - oRes.size.width / 2f, capY + 12f))
        }

        // ============================================================
        // ZONE 2 (Bottom Half): Step-Down 1.2V / 1.2A Safety Schematic
        // ============================================================
        val z2Top = z1Top + z1H + 8f
        val z2H = h - z2Top - 8f
        drawRoundRect(Color(0xFF1A1522), Offset(leftX, z2Top), Size(leftW, z2H), CornerRadius(12f, 12f))
        drawRoundRect(AmberAccent.copy(alpha = 0.55f), Offset(leftX, z2Top), Size(leftW, z2H), CornerRadius(12f, 12f), style = Stroke(1.5f))

        val z2Title = textMeasurer.measure(
            text = "2) STEP-DOWN REGULADO · SEGURIDAD",
            style = TextStyle(color = AmberAccent, fontSize = 7.5.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.ExtraBold)
        )
        drawText(z2Title, topLeft = Offset(leftX + 8f, z2Top + 6f))

        // Step-Down Module Box on left side of Zone 2
        val modRect = Offset(leftX + 8f, z2Top + 26f)
        val modSize = Size(leftW * 0.34f, z2H - 36f)
        drawRoundRect(Color(0xFF0F2942), modRect, modSize, CornerRadius(8f, 8f))
        drawRoundRect(AmberAccent, modRect, modSize, CornerRadius(8f, 8f), style = Stroke(1.8f))
        val mLine1 = textMeasurer.measure(
            text = "STEP-DOWN",
            style = TextStyle(color = Color(0xFFF8FAFC), fontSize = 7.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.ExtraBold)
        )
        val mLine2 = textMeasurer.measure(
            text = "1.2V MAX",
            style = TextStyle(color = EmeraldAccent, fontSize = 8.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.ExtraBold)
        )
        val mLine3 = textMeasurer.measure(
            text = "1.2A MAX",
            style = TextStyle(color = AmberAccent, fontSize = 7.5.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
        )
        drawText(mLine1, topLeft = Offset(modRect.x + (modSize.width - mLine1.size.width) / 2f, modRect.y + 8f))
        drawText(mLine2, topLeft = Offset(modRect.x + (modSize.width - mLine2.size.width) / 2f, modRect.y + 24f))
        drawText(mLine3, topLeft = Offset(modRect.x + (modSize.width - mLine3.size.width) / 2f, modRect.y + 39f))

        // Right side of Zone 2: Safe Green Dots (B+, 3.3V/5V) vs Forbidden Red X (CPU / RAM)
        val targetsX = modRect.x + modSize.width + 18f
        val targetW = leftX + leftW - targetsX - 8f
        val safeY = z2Top + 34f
        val dangerY = z2Top + z2H - 34f

        // Green wire from Step-Down to Safe Rails
        drawLine(
            color = EmeraldAccent,
            start = Offset(modRect.x + modSize.width, safeY + 8f),
            end = Offset(targetsX, safeY + 8f),
            strokeWidth = 2.6f
        )
        drawRoundRect(Color(0xFF0A291F), Offset(targetsX, safeY - 4f), Size(targetW, 24f), CornerRadius(7f, 7f))
        drawRoundRect(EmeraldAccent, Offset(targetsX, safeY - 4f), Size(targetW, 24f), CornerRadius(7f, 7f), style = Stroke(1.4f))
        // Green Dot
        drawCircle(EmeraldAccent, 5.5f, Offset(targetsX + 12f, safeY + 8f))
        val safeTxt = textMeasurer.measure(
            text = "SÍ: B+ / 3.3V / 5V",
            style = TextStyle(color = EmeraldAccent, fontSize = 7.5.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.ExtraBold)
        )
        drawText(safeTxt, topLeft = Offset(targetsX + 22f, safeY + 2f))

        // Blocked dashed line + Red X for CPU / RAM
        drawLine(
            color = CoralError.copy(alpha = 0.7f),
            start = Offset(modRect.x + modSize.width, dangerY + 8f),
            end = Offset(targetsX, dangerY + 8f),
            strokeWidth = 2.2f,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(5f, 4f))
        )
        drawRoundRect(Color(0xFF2D1218), Offset(targetsX, dangerY - 4f), Size(targetW, 24f), CornerRadius(7f, 7f))
        drawRoundRect(CoralError, Offset(targetsX, dangerY - 4f), Size(targetW, 24f), CornerRadius(7f, 7f), style = Stroke(1.6f))
        // Bold Red X
        val xCx = targetsX + 12f
        val xCy = dangerY + 8f
        drawLine(CoralError, Offset(xCx - 5f, xCy - 5f), Offset(xCx + 5f, xCy + 5f), strokeWidth = 2.8f, cap = StrokeCap.Round)
        drawLine(CoralError, Offset(xCx + 5f, xCy - 5f), Offset(xCx - 5f, xCy + 5f), strokeWidth = 2.8f, cap = StrokeCap.Round)
        val dangerTxt = textMeasurer.measure(
            text = "NO 19V/5V: CPU/RAM",
            style = TextStyle(color = CoralError, fontSize = 7.2.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.ExtraBold)
        )
        drawText(dangerTxt, topLeft = Offset(targetsX + 22f, dangerY + 2f))

        // ============================================================
        // RIGHT PANEL: Vector Multimeter locked on 200 Ω
        // ============================================================
        val meterLeft = leftX + leftW + 10f
        val meterW = w - meterLeft - 10f
        drawMiniVectorMultimeter(
            topLeft = Offset(meterLeft, 10f),
            boxSize = Size(meterW, h - 20f),
            targetScale = MeterScaleType.OHMS,
            dialAngleDeg = MeterScaleType.OHMS.dialAngleDeg,
            lcdText = lcdValue,
            isFault = isFaultReading,
            showBeepWaves = isFaultReading,
            pulse = pulse,
            textMeasurer = textMeasurer
        )
    }
}

private fun DrawScope.drawProbeNeedle(
    tip: Offset,
    handleEnd: Offset,
    handleColor: Color,
    borderColor: Color,
    badge: String,
    textMeasurer: TextMeasurer
) {
    val mid = Offset(
        x = tip.x + (handleEnd.x - tip.x) * 0.35f,
        y = tip.y + (handleEnd.y - tip.y) * 0.35f
    )
    // Metallic needle tip
    drawLine(Color(0xFFE2E8F0), tip, mid, strokeWidth = 3f, cap = StrokeCap.Round)
    drawCircle(Color.White, 3.2f, tip)
    // Insulated probe handle
    drawLine(borderColor, mid, handleEnd, strokeWidth = 9f, cap = StrokeCap.Round)
    drawLine(handleColor, mid, handleEnd, strokeWidth = 6f, cap = StrokeCap.Round)

    val lbl = textMeasurer.measure(
        text = badge,
        style = TextStyle(color = Color.White, fontSize = 7.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.ExtraBold)
    )
    val bx = (handleEnd.x - lbl.size.width / 2f).coerceIn(14f, size.width - lbl.size.width - 14f)
    val by = (handleEnd.y - 16f).coerceIn(10f, size.height - 20f)
    drawRoundRect(
        color = Color(0xDD0F172A),
        topLeft = Offset(bx - 4f, by - 2f),
        size = Size(lbl.size.width + 8f, lbl.size.height + 4f),
        cornerRadius = CornerRadius(5f, 5f)
    )
    drawText(lbl, topLeft = Offset(bx, by))
}

private fun DrawScope.drawMiniVectorMultimeter(
    topLeft: Offset,
    boxSize: Size,
    targetScale: MeterScaleType,
    dialAngleDeg: Float,
    lcdText: String,
    isFault: Boolean,
    showBeepWaves: Boolean,
    pulse: Float,
    textMeasurer: TextMeasurer
) {
    val x = topLeft.x
    val y = topLeft.y
    val w = boxSize.width
    val h = boxSize.height
    val accent = if (isFault) CoralError else EmeraldAccent

    // Outer rubber holster
    drawRoundRect(Color(0xFF1E293B), Offset(x, y), Size(w, h), CornerRadius(14f, 14f))
    drawRoundRect(accent.copy(alpha = 0.65f), Offset(x, y), Size(w, h), CornerRadius(14f, 14f), style = Stroke(2f))
    drawRoundRect(Color(0xFF0F172A), Offset(x + 6f, y + 6f), Size(w - 12f, h - 12f), CornerRadius(10f, 10f))

    // LCD Screen
    val lcdTop = y + 12f
    val lcdH = h * 0.28f
    drawRoundRect(
        color = if (isFault) Color(0xFF2B1117) else Color(0xFF0B241D),
        topLeft = Offset(x + 11f, lcdTop),
        size = Size(w - 22f, lcdH),
        cornerRadius = CornerRadius(7f, 7f)
    )
    drawRoundRect(
        color = accent,
        topLeft = Offset(x + 11f, lcdTop),
        size = Size(w - 22f, lcdH),
        cornerRadius = CornerRadius(7f, 7f),
        style = Stroke(1.6f)
    )

    val scaleLbl = textMeasurer.measure(
        text = targetScale.standardDialCode,
        style = TextStyle(color = CyanAccent, fontSize = 7.5.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
    )
    drawText(scaleLbl, topLeft = Offset(x + 15f, lcdTop + 3f))

    if (showBeepWaves) {
        val bc = Offset(x + w - 20f, lcdTop + 10f)
        drawCircle(CoralError.copy(alpha = (1f - pulse) * 0.8f), 3f + pulse * 7f, bc, style = Stroke(1.4f))
        drawCircle(CoralError, 2.2f, bc)
    }

    val digitRes = textMeasurer.measure(
        text = lcdText,
        style = TextStyle(
            color = accent,
            fontSize = if (lcdText.length > 7) 10.5.sp else 13.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.ExtraBold
        )
    )
    drawText(
        digitRes,
        topLeft = Offset(x + (w - digitRes.size.width) / 2f, lcdTop + lcdH - digitRes.size.height - 5f)
    )

    // Rotary Dial
    val dialCenter = Offset(x + w * 0.5f, y + h * 0.60f)
    val dialR = (w * 0.22f).coerceAtMost(h * 0.14f)
    MeterScaleType.entries.forEach { entry ->
        val rad = entry.dialAngleDeg * (PI / 180.0)
        val isActive = entry == targetScale
        val p1 = Offset(dialCenter.x + (dialR + 2f) * cos(rad).toFloat(), dialCenter.y + (dialR + 2f) * sin(rad).toFloat())
        val p2 = Offset(dialCenter.x + (dialR + 7f) * cos(rad).toFloat(), dialCenter.y + (dialR + 7f) * sin(rad).toFloat())
        drawLine(
            color = if (isActive) CyanAccent else Color(0xFF475569),
            start = p1,
            end = p2,
            strokeWidth = if (isActive) 3f else 1.5f,
            cap = StrokeCap.Round
        )
    }
    drawCircle(Color(0xFF1E293B), dialR, dialCenter)
    drawCircle(CyanAccent.copy(alpha = 0.75f), dialR, dialCenter, style = Stroke(2f))

    val ptrRad = dialAngleDeg * (PI / 180.0)
    val tip = Offset(dialCenter.x + (dialR - 3f) * cos(ptrRad).toFloat(), dialCenter.y + (dialR - 3f) * sin(ptrRad).toFloat())
    val tail = Offset(dialCenter.x - (dialR * 0.4f) * cos(ptrRad).toFloat(), dialCenter.y - (dialR * 0.4f) * sin(ptrRad).toFloat())
    drawLine(CyanAccent, tail, tip, strokeWidth = 3.8f, cap = StrokeCap.Round)
    drawCircle(Color.White, 2.5f, tip)

    // Bottom Jacks (COM & VΩ)
    val jy = y + h * 0.87f
    val comX = x + w * 0.34f
    val redX = x + w * 0.68f
    drawCircle(Color(0xFF94A3B8), 5.5f, Offset(comX, jy))
    drawCircle(Color(0xFF090D16), 3.2f, Offset(comX, jy))
    drawCircle(CoralError, 5.5f, Offset(redX, jy))
    drawCircle(Color(0xFF7F1D1D), 3.2f, Offset(redX, jy))

    val jackLblStyle = TextStyle(fontSize = 6.5.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
    val comTxt = textMeasurer.measure("COM", jackLblStyle.copy(color = Color(0xFFCBD5E1)))
    val redTxt = textMeasurer.measure("VΩ", jackLblStyle.copy(color = CoralError))
    drawText(comTxt, topLeft = Offset(comX - comTxt.size.width / 2f, jy - 16f))
    drawText(redTxt, topLeft = Offset(redX - redTxt.size.width / 2f, jy - 16f))

    // Probe cables exiting bottom
    val blackLead = Path().apply {
        moveTo(comX, jy + 4f)
        lineTo(comX - 8f, y + h - 2f)
    }
    val redLead = Path().apply {
        moveTo(redX, jy + 4f)
        lineTo(redX + 8f, y + h - 2f)
    }
    drawPath(blackLead, Color(0xFF64748B), style = Stroke(3f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    drawPath(redLead, CoralError, style = Stroke(3f, cap = StrokeCap.Round, join = StrokeJoin.Round))
}
