package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ClientComponentVisualId
import com.example.data.ClientExplainerData
import com.example.data.ClientLaptopStage
import com.example.data.PreventionTopicId
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.CoralError
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.LabCodeBg
import com.example.ui.theme.LabCodeBorder
import com.example.ui.theme.SlateBg
import com.example.ui.theme.SlateCard
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Simulador Interactivo de Fallas en Vivo para mostrador (Canvas):
 * Cargador ➔ Protección de Entrada ➔ Reguladores de Voltaje ➔ Chip de Arranque/BIOS ➔ Procesador y Pantalla.
 * Flujo verde animado cuando está sano; bloqueo rojo pulsante al tocar cualquier etapa.
 */
@Composable
fun LiveCounterFaultSimulatorCanvas(
    selectedFaultIndex: Int?,
    onSelectStage: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val stages = ClientExplainerData.laptopStages
    val coords = listOf(
        0.18f to 0.25f,
        0.50f to 0.25f,
        0.82f to 0.25f,
        0.30f to 0.74f,
        0.70f to 0.74f
    )

    val transition = rememberInfiniteTransition(label = "counterSim")
    val flowPhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "counterFlow"
    )
    val faultPulse by transition.animateFloat(
        initialValue = 0.25f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(850, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "counterFaultGlow"
    )

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(250.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(SlateBg)
            .border(
                1.2.dp,
                if (selectedFaultIndex == null) EmeraldAccent.copy(alpha = 0.55f) else CoralError.copy(alpha = 0.65f),
                RoundedCornerShape(16.dp)
            )
    ) {
        val cw = maxWidth
        val ch = maxHeight

        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Subtle inner laptop motherboard outline frame
            drawRoundRect(
                color = Color(0xFF0C1628),
                topLeft = Offset(10f, 10f),
                size = Size(w - 20f, h - 20f),
                cornerRadius = CornerRadius(20f, 20f)
            )
            drawRoundRect(
                color = Color(0xFF1E293B),
                topLeft = Offset(10f, 10f),
                size = Size(w - 20f, h - 20f),
                cornerRadius = CornerRadius(20f, 20f),
                style = Stroke(width = 2f)
            )

            // Draw connecting segments 0->1, 1->2, 2->3 (bus), 3->4
            for (i in 0 until stages.lastIndex) {
                val (fx, fy) = coords[i]
                val (tx, ty) = coords[i + 1]
                val from = Offset(w * fx, h * fy)
                val to = Offset(w * tx, h * ty)

                val isFlowing = selectedFaultIndex == null || i < selectedFaultIndex
                val approachesFault = selectedFaultIndex != null && i == selectedFaultIndex - 1

                val path = Path().apply {
                    moveTo(from.x, from.y)
                    if (i == 2) {
                        val midY = h * 0.50f
                        lineTo(from.x, midY)
                        lineTo(to.x, midY)
                        lineTo(to.x, to.y)
                    } else {
                        lineTo(to.x, to.y)
                    }
                }

                if (isFlowing) {
                    val segColor = if (approachesFault) AmberAccent else EmeraldAccent
                    drawPath(
                        path = path,
                        color = segColor.copy(alpha = 0.25f),
                        style = Stroke(width = 12f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                    drawPath(
                        path = path,
                        brush = Brush.linearGradient(listOf(EmeraldAccent, segColor)),
                        style = Stroke(width = 4.5f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )

                    // Animated energy pulse dot
                    val dot = if (i == 2) {
                        val midY = h * 0.50f
                        when {
                            flowPhase < 0.25f -> Offset(from.x, from.y + (midY - from.y) * (flowPhase / 0.25f))
                            flowPhase < 0.75f -> Offset(from.x + (to.x - from.x) * ((flowPhase - 0.25f) / 0.50f), midY)
                            else -> Offset(to.x, midY + (to.y - midY) * ((flowPhase - 0.75f) / 0.25f))
                        }
                    } else {
                        Offset(from.x + (to.x - from.x) * flowPhase, from.y + (to.y - from.y) * flowPhase)
                    }
                    drawCircle(color = Color.White, radius = 5f, center = dot)
                    drawCircle(color = segColor.copy(alpha = 0.55f), radius = 10f, center = dot)
                } else {
                    drawPath(
                        path = path,
                        color = Color(0xFF334155),
                        style = Stroke(
                            width = 3.2f,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(11f, 10f), 0f)
                        )
                    )
                }
            }

            // Pulsing red warning halo around the failed stage
            if (selectedFaultIndex != null) {
                val (fx, fy) = coords[selectedFaultIndex]
                drawCircle(
                    color = CoralError.copy(alpha = faultPulse * 0.26f),
                    radius = 58f + faultPulse * 14f,
                    center = Offset(w * fx, h * fy)
                )
            }
        }

        // Interactive Tappable Stage Cards
        stages.forEachIndexed { idx, stage: ClientLaptopStage ->
            val (nx, ny) = coords[idx]
            val isFault = selectedFaultIndex == idx
            val isDownstream = selectedFaultIndex != null && idx > selectedFaultIndex

            val borderColor by animateColorAsState(
                targetValue = when {
                    isFault -> CoralError
                    isDownstream -> Color(0xFF334155)
                    else -> EmeraldAccent
                },
                animationSpec = tween(220),
                label = "stageCardBorder"
            )
            val nodeW = minOf(cw * (if (idx >= 3) 0.34f else 0.29f), 140.dp)
            val nodeH = 72.dp

            Surface(
                modifier = Modifier
                    .offset {
                        val cx = (cw.toPx() * nx).roundToInt()
                        val cy = (ch.toPx() * ny).roundToInt()
                        IntOffset(
                            cx - (nodeW.toPx() / 2f).roundToInt(),
                            cy - (nodeH.toPx() / 2f).roundToInt()
                        )
                    }
                    .size(width = nodeW, height = nodeH)
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onSelectStage(idx) }
                    .semantics { contentDescription = "Simular falla en ${stage.title}" }
                    .testTag("client_sim_stage_$idx"),
                shape = RoundedCornerShape(12.dp),
                color = when {
                    isFault -> CoralError.copy(alpha = 0.22f)
                    isDownstream -> SlateCard.copy(alpha = 0.55f)
                    else -> LabCodeBg
                },
                border = BorderStroke(if (isFault) 2.2.dp else 1.2.dp, borderColor)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 6.dp, vertical = 5.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "${stage.number}. ${stage.shortLabel}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (isDownstream) TextSecondary.copy(alpha = 0.6f) else TextPrimary,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = when {
                            isFault -> "✕ FALLA AQUÍ"
                            isDownstream -> "SIN PASO"
                            else -> "● FLUJO OK"
                        },
                        fontFamily = FontFamily.Monospace,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = when {
                            isFault -> CoralError
                            isDownstream -> TextSecondary.copy(alpha = 0.55f)
                            else -> EmeraldAccent
                        },
                        maxLines = 1
                    )
                }
            }
        }
    }
}

/**
 * Comparativa gráfica lado a lado "Sano (verde) vs. Dañado (rojo)" para el Diccionario Gráfico del Cliente.
 */
@Composable
fun ClientComponentHealthyVsDamagedCanvas(
    componentId: ClientComponentVisualId,
    healthyLabel: String,
    damagedLabel: String,
    modifier: Modifier = Modifier
) {
    val textMeasurer = rememberTextMeasurer()

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // SANO
        Surface(
            modifier = Modifier.weight(1f),
            color = Color(0xFF0A211A),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, EmeraldAccent.copy(alpha = 0.55f))
        ) {
            Column(
                modifier = Modifier.padding(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "✅ SANO",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = EmeraldAccent
                )
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(86.dp)
                ) {
                    drawClientComponentVisual(componentId, damaged = false, tm = textMeasurer)
                }
                Text(
                    text = healthyLabel,
                    style = MaterialTheme.typography.bodySmall,
                    fontSize = 11.sp,
                    color = TextPrimary,
                    lineHeight = 15.sp,
                    textAlign = TextAlign.Center
                )
            }
        }

        // DAÑADO
        Surface(
            modifier = Modifier.weight(1f),
            color = Color(0xFF281014),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, CoralError.copy(alpha = 0.55f))
        ) {
            Column(
                modifier = Modifier.padding(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "❌ DAÑADO",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = CoralError
                )
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(86.dp)
                ) {
                    drawClientComponentVisual(componentId, damaged = true, tm = textMeasurer)
                }
                Text(
                    text = damagedLabel,
                    style = MaterialTheme.typography.bodySmall,
                    fontSize = 11.sp,
                    color = TextPrimary,
                    lineHeight = 15.sp,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

private fun DrawScope.drawClientComponentVisual(
    id: ClientComponentVisualId,
    damaged: Boolean,
    tm: TextMeasurer
) {
    val cx = size.width / 2f
    val cy = size.height / 2f
    val accent = if (damaged) CoralError else EmeraldAccent
    val silver = Color(0xFFCBD5E1)

    when (id) {
        ClientComponentVisualId.MOSFET, ClientComponentVisualId.BIOS_CHIP -> {
            val bw = size.width * 0.44f
            val bh = size.height * 0.56f
            val left = cx - bw / 2f
            val top = cy - bh / 2f
            for (i in 0..3) {
                val py = top + bh * (0.14f + i * 0.24f)
                drawRect(silver, Offset(left - 11f, py - 3f), Size(11f, 6f))
                drawRect(silver, Offset(left + bw, py - 3f), Size(11f, 6f))
            }
            drawRoundRect(Color(0xFF1E293B), Offset(left, top), Size(bw, bh), CornerRadius(6f, 6f))
            drawRoundRect(accent, Offset(left, top), Size(bw, bh), CornerRadius(6f, 6f), style = Stroke(2.2f))
            drawCircle(if (damaged) CoralError else CyanAccent, 4.5f, Offset(left + 9f, top + 9f))

            if (damaged) {
                // Burn crater / crack across chip
                drawCircle(CoralError.copy(alpha = 0.45f), 14f, Offset(cx + 4f, cy))
                drawLine(AmberAccent, Offset(cx - 8f, cy - 10f), Offset(cx + 10f, cy + 10f), strokeWidth = 2.6f)
                drawLine(AmberAccent, Offset(cx + 10f, cy - 8f), Offset(cx - 6f, cy + 8f), strokeWidth = 2.6f)
            } else {
                val lbl = tm.measure(
                    if (id == ClientComponentVisualId.MOSFET) "OK" else "BIOS",
                    TextStyle(color = EmeraldAccent, fontSize = 9.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                )
                drawText(lbl, topLeft = Offset(cx - lbl.size.width / 2f, cy - lbl.size.height / 2f))
            }
        }

        ClientComponentVisualId.CAPACITOR -> {
            val bw = size.width * 0.52f
            val bh = size.height * 0.42f
            val left = cx - bw / 2f
            val top = cy - bh / 2f
            drawRect(silver, Offset(left, top), Size(bw * 0.22f, bh))
            drawRect(silver, Offset(left + bw * 0.78f, top), Size(bw * 0.22f, bh))
            drawRect(if (damaged) Color(0xFF7C2D12) else Color(0xFFD97706), Offset(left + bw * 0.22f, top), Size(bw * 0.56f, bh))
            if (damaged) {
                // Crack lightning bolt in center
                val crack = Path().apply {
                    moveTo(cx - 4f, top)
                    lineTo(cx + 5f, cy)
                    lineTo(cx - 5f, top + bh)
                }
                drawPath(crack, CoralError, style = Stroke(3.2f, cap = StrokeCap.Round))
                drawCircle(CoralError.copy(alpha = 0.32f), 16f, Offset(cx, cy))
            } else {
                drawRoundRect(EmeraldAccent, Offset(left, top), Size(bw, bh), CornerRadius(3f, 3f), style = Stroke(1.8f))
            }
        }

        ClientComponentVisualId.COIL -> {
            val side = minOf(size.width * 0.42f, size.height * 0.64f)
            val left = cx - side / 2f
            val top = cy - side / 2f
            drawRect(silver, Offset(left - 9f, cy - 8f), Size(9f, 16f))
            drawRect(silver, Offset(left + side, cy - 8f), Size(9f, 16f))
            drawRoundRect(Color(0xFF334155), Offset(left, top), Size(side, side), CornerRadius(8f, 8f))
            drawRoundRect(accent, Offset(left, top), Size(side, side), CornerRadius(8f, 8f), style = Stroke(2.2f))
            if (damaged) {
                drawLine(CoralError, Offset(left + 6f, top + 6f), Offset(left + side - 6f, top + side - 6f), strokeWidth = 3f)
            } else {
                val txt = tm.measure("2R2", TextStyle(color = EmeraldAccent, fontSize = 10.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold))
                drawText(txt, topLeft = Offset(cx - txt.size.width / 2f, cy - txt.size.height / 2f))
            }
        }

        ClientComponentVisualId.CHARGE_PORT -> {
            val bw = size.width * 0.56f
            val bh = size.height * 0.48f
            val left = cx - bw / 2f
            val top = cy - bh / 2f
            drawRoundRect(Color(0xFF94A3B8), Offset(left, top), Size(bw, bh), CornerRadius(10f, 10f))
            drawRoundRect(Color(0xFF0F172A), Offset(left + 6f, top + 6f), Size(bw - 12f, bh - 12f), CornerRadius(6f, 6f))
            // Tongue / pins inside port
            val tongueColor = if (damaged) CoralError else EmeraldAccent
            drawRect(
                color = tongueColor,
                topLeft = Offset(left + 12f, if (damaged) cy + 2f else cy - 3f),
                size = Size(bw - 24f, 6f)
            )
            if (damaged) {
                // Bent pins / spark
                drawLine(AmberAccent, Offset(cx - 10f, top + 8f), Offset(cx + 12f, top + bh - 8f), strokeWidth = 2.6f)
            }
        }

        ClientComponentVisualId.THERMAL_SYSTEM -> {
            val radius = minOf(size.width, size.height) * 0.34f
            // Fan housing
            drawCircle(Color(0xFF1E293B), radius, Offset(cx - 14f, cy))
            drawCircle(accent, radius, Offset(cx - 14f, cy), style = Stroke(2.2f))
            // Fan blades
            for (b in 0 until 6) {
                val rad = b * 60.0 * (PI / 180.0)
                drawLine(
                    color = if (damaged) Color(0xFF64748B) else CyanAccent,
                    start = Offset(cx - 14f, cy),
                    end = Offset(cx - 14f + (radius - 4f) * cos(rad).toFloat(), cy + (radius - 4f) * sin(rad).toFloat()),
                    strokeWidth = 3f,
                    cap = StrokeCap.Round
                )
            }
            // Exhaust fins on right
            val finX = cx + radius - 4f
            if (damaged) {
                // Dust carpet blocking exhaust + hot red heat waves
                drawRoundRect(Color(0xFF92400E), Offset(finX, cy - 22f), Size(14f, 44f), CornerRadius(4f, 4f))
                drawCircle(CoralError.copy(alpha = 0.45f), 14f, Offset(finX + 22f, cy))
            } else {
                // Cool cyan/emerald airflow arrows
                for (row in -1..1) {
                    val ay = cy + row * 12f
                    drawLine(EmeraldAccent, Offset(finX + 2f, ay), Offset(finX + 28f, ay), strokeWidth = 2.8f, cap = StrokeCap.Round)
                }
            }
        }
    }
}

/**
 * Ilustración vectorial Canvas para cada tarjeta de "Causas Comunes y Prevención".
 */
@Composable
fun PreventionTopicVisualCanvas(
    topicId: PreventionTopicId,
    modifier: Modifier = Modifier
) {
    val textMeasurer = rememberTextMeasurer()

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(112.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(SlateBg)
            .border(1.dp, LabCodeBorder, RoundedCornerShape(12.dp))
    ) {
        val w = size.width
        val h = size.height
        val cy = h / 2f

        when (topicId) {
            PreventionTopicId.MOISTURE_CORROSION -> {
                // Copper traces on PCB
                for (i in 0..3) {
                    val ty = h * (0.24f + i * 0.18f)
                    drawLine(Color(0xFF15803D), Offset(22f, ty), Offset(w - 22f, ty), strokeWidth = 5f, cap = StrokeCap.Round)
                }
                // Water droplet falling on left
                val dropX = w * 0.25f
                val drop = Path().apply {
                    moveTo(dropX, h * 0.16f)
                    quadraticTo(dropX + 26f, h * 0.62f, dropX, h * 0.80f)
                    quadraticTo(dropX - 26f, h * 0.62f, dropX, h * 0.16f)
                    close()
                }
                drawPath(drop, CyanAccent.copy(alpha = 0.78f))
                // Green/white sulfation corrosion cloud spreading on right
                val corrX = w * 0.66f
                drawCircle(EmeraldAccent.copy(alpha = 0.35f), 34f, Offset(corrX, cy))
                drawCircle(Color(0xFFD9F99D).copy(alpha = 0.45f), 20f, Offset(corrX + 16f, cy - 8f))
                drawCircle(CoralError.copy(alpha = 0.55f), 12f, Offset(corrX - 10f, cy + 8f))
                val lbl = textMeasurer.measure(
                    "Líquido + Corriente = Óxido Verde",
                    TextStyle(color = AmberAccent, fontSize = 10.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                )
                drawText(lbl, topLeft = Offset((w - lbl.size.width) / 2f, h - 22f))
            }

            PreventionTopicId.DUST_OVERHEATING -> {
                // Fan on left
                val fx = w * 0.24f
                drawCircle(Color(0xFF1E293B), 30f, Offset(fx, cy - 6f))
                drawCircle(CyanAccent, 30f, Offset(fx, cy - 6f), style = Stroke(2.4f))
                for (b in 0 until 6) {
                    val rad = b * 60.0 * (PI / 180.0)
                    drawLine(CyanAccent, Offset(fx, cy - 6f), Offset(fx + 24f * cos(rad).toFloat(), cy - 6f + 24f * sin(rad).toFloat()), strokeWidth = 3f)
                }
                // Dust wall blocking exhaust
                val wallX = w * 0.52f
                drawRoundRect(Color(0xFF92400E), Offset(wallX, 16f), Size(24f, h - 42f), CornerRadius(8f, 8f))
                drawRoundRect(AmberAccent, Offset(wallX, 16f), Size(24f, h - 42f), CornerRadius(8f, 8f), style = Stroke(2f))
                // Hot trapped arrows bouncing back
                drawCircle(CoralError.copy(alpha = 0.35f), 26f, Offset(w * 0.78f, cy - 6f))
                val tempLbl = textMeasurer.measure("95°C+", TextStyle(color = CoralError, fontSize = 13.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.ExtraBold))
                drawText(tempLbl, topLeft = Offset(w * 0.78f - tempLbl.size.width / 2f, cy - 16f))
                val lbl = textMeasurer.measure(
                    "Tapón de Polvo = Calor Atrapado",
                    TextStyle(color = CoralError, fontSize = 10.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                )
                drawText(lbl, topLeft = Offset((w - lbl.size.width) / 2f, h - 22f))
            }

            PreventionTopicId.VOLTAGE_SURGES -> {
                // Baseline
                drawLine(Color(0xFF334155), Offset(20f, cy), Offset(w - 20f, cy), strokeWidth = 2f)
                // Jagged red voltage surge on left half
                val surge = Path().apply {
                    moveTo(24f, cy)
                    lineTo(w * 0.14f, cy)
                    lineTo(w * 0.20f, 14f)
                    lineTo(w * 0.27f, h - 28f)
                    lineTo(w * 0.34f, 18f)
                    lineTo(w * 0.42f, cy)
                }
                drawPath(surge, CoralError, style = Stroke(3.6f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                // Regulator shield in center
                val sx = w * 0.50f
                drawRoundRect(CyanAccent.copy(alpha = 0.2f), Offset(sx - 22f, 18f), Size(44f, h - 46f), CornerRadius(10f, 10f))
                drawRoundRect(CyanAccent, Offset(sx - 22f, 18f), Size(44f, h - 46f), CornerRadius(10f, 10f), style = Stroke(2.2f))
                // Smooth green regulated line on right half
                drawLine(EmeraldAccent, Offset(sx + 26f, cy), Offset(w - 24f, cy), strokeWidth = 4.2f, cap = StrokeCap.Round)
                val lbl = textMeasurer.measure(
                    "Pico Peligroso  ➔  Regulador  ➔  Energía Estable",
                    TextStyle(color = EmeraldAccent, fontSize = 9.5.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                )
                drawText(lbl, topLeft = Offset((w - lbl.size.width) / 2f, h - 22f))
            }
        }
    }
}
