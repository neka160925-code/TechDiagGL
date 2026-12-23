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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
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
import com.example.model.CircuitFlowStage
import com.example.model.CircuitNodeStatus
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
import kotlin.math.roundToInt

/**
 * Diagrama Esquemático Interactivo con Canvas (Bloque 2):
 * - Flujo de corriente animado entre etapas conectadas
 * - Puntos de prueba tocables (TP1, TP2, CLR, PL301, etc.)
 * - Al tocar un punto, ilumina las puntas Negra (GND) y Roja directamente sobre el diagrama
 *   y muestra el diagnóstico visual de lo que ocurre si ese punto falla.
 */
@Composable
fun InteractiveSchematicFlowCanvas(
    title: String,
    summary: String,
    stages: List<CircuitFlowStage>,
    onAcronymClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    if (stages.isEmpty()) return

    val defaultIndex = remember(stages) {
        val faultIdx = stages.indexOfFirst { it.status == CircuitNodeStatus.FAULT_STOP }
        val checkIdx = stages.indexOfFirst { it.status == CircuitNodeStatus.CHECK_POINT }
        when {
            faultIdx >= 0 -> faultIdx
            checkIdx >= 0 -> checkIdx
            else -> 0
        }
    }
    var selectedIdx by remember(stages) { mutableIntStateOf(defaultIndex) }
    val safeSelected = selectedIdx.coerceIn(0, stages.lastIndex)
    val selectedStage = stages[safeSelected]

    val infiniteTransition = rememberInfiniteTransition(label = "schematicFlow")
    val flowProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "currentPulse"
    )
    val probePulse by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "probeGlow"
    )

    val textMeasurer = rememberTextMeasurer()

    // Compute normalized coordinates for 3 to 6 stages cleanly on 2 rows
    val nodeCoords: List<Pair<Float, Float>> = remember(stages.size) {
        when (stages.size) {
            1 -> listOf(0.50f to 0.46f)
            2 -> listOf(0.28f to 0.46f, 0.72f to 0.46f)
            3 -> listOf(0.18f to 0.46f, 0.50f to 0.46f, 0.82f to 0.46f)
            4 -> listOf(
                0.24f to 0.25f, 0.76f to 0.25f,
                0.24f to 0.68f, 0.76f to 0.68f
            )
            5 -> listOf(
                0.18f to 0.24f, 0.50f to 0.24f, 0.82f to 0.24f,
                0.30f to 0.67f, 0.72f to 0.67f
            )
            else -> listOf(
                0.18f to 0.24f, 0.50f to 0.24f, 0.82f to 0.24f,
                0.18f to 0.67f, 0.50f to 0.67f, 0.82f to 0.67f
            ).take(stages.size)
        }
    }

    val canvasHeightDp = if (stages.size <= 3) 186.dp else 248.dp

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = CyanAccent,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            Surface(
                color = CyanAccent.copy(alpha = 0.12f),
                shape = RoundedCornerShape(6.dp),
                border = BorderStroke(1.dp, CyanAccent.copy(alpha = 0.35f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.TouchApp,
                        contentDescription = null,
                        tint = CyanAccent,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = "Toca un TP",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        color = CyanAccent,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        TappableTechnicalText(
            text = summary,
            onAcronymClick = onAcronymClick,
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )

        // Interactive Schematic Canvas
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(canvasHeightDp)
                .clip(RoundedCornerShape(14.dp))
                .background(SlateBg)
                .border(1.dp, LabCodeBorder, RoundedCornerShape(14.dp))
        ) {
            val canvasW = maxWidth
            val canvasH = maxHeight

            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                // Subtle lab oscilloscope grid
                val gridStep = 28f
                var gx = gridStep
                while (gx < w) {
                    drawLine(
                        color = Color(0xFF1E293B).copy(alpha = 0.35f),
                        start = Offset(gx, 0f),
                        end = Offset(gx, h),
                        strokeWidth = 1f
                    )
                    gx += gridStep
                }
                var gy = gridStep
                while (gy < h) {
                    drawLine(
                        color = Color(0xFF1E293B).copy(alpha = 0.35f),
                        start = Offset(0f, gy),
                        end = Offset(w, gy),
                        strokeWidth = 1f
                    )
                    gy += gridStep
                }

                // Draw connected traces between consecutive stages
                for (i in 0 until stages.lastIndex) {
                    val fromStage = stages[i]
                    val toStage = stages[i + 1]
                    val (fx, fy) = nodeCoords[i]
                    val (tx, ty) = nodeCoords[i + 1]
                    val fromPt = Offset(w * fx, h * fy)
                    val toPt = Offset(w * tx, h * ty)

                    val isPoweredTrace = fromStage.status != CircuitNodeStatus.NO_POWER &&
                        fromStage.status != CircuitNodeStatus.FAULT_STOP &&
                        toStage.status != CircuitNodeStatus.NO_POWER

                    val stopsAtFault = toStage.status == CircuitNodeStatus.FAULT_STOP ||
                        fromStage.status == CircuitNodeStatus.FAULT_STOP

                    val isRowJump = kotlin.math.abs(fy - ty) > 0.15f
                    val midY = h * ((fy + ty) / 2f)

                    val tracePath = Path().apply {
                        moveTo(fromPt.x, fromPt.y)
                        if (isRowJump) {
                            lineTo(fromPt.x, midY)
                            lineTo(toPt.x, midY)
                            lineTo(toPt.x, toPt.y)
                        } else {
                            lineTo(toPt.x, toPt.y)
                        }
                    }

                    if (isPoweredTrace) {
                        val lineTint = if (stopsAtFault) AmberAccent else CyanAccent
                        drawPath(
                            path = tracePath,
                            color = lineTint.copy(alpha = 0.22f),
                            style = Stroke(width = 10f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                        )
                        drawPath(
                            path = tracePath,
                            brush = Brush.linearGradient(listOf(EmeraldAccent, lineTint)),
                            style = Stroke(width = 3.6f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                        )

                        // Animated current electron dot
                        val dotPos = if (isRowJump) {
                            when {
                                flowProgress < 0.25f -> {
                                    val t = flowProgress / 0.25f
                                    Offset(fromPt.x, fromPt.y + (midY - fromPt.y) * t)
                                }
                                flowProgress < 0.75f -> {
                                    val t = (flowProgress - 0.25f) / 0.50f
                                    Offset(fromPt.x + (toPt.x - fromPt.x) * t, midY)
                                }
                                else -> {
                                    val t = (flowProgress - 0.75f) / 0.25f
                                    Offset(toPt.x, midY + (toPt.y - midY) * t)
                                }
                            }
                        } else {
                            Offset(
                                fromPt.x + (toPt.x - fromPt.x) * flowProgress,
                                fromPt.y + (toPt.y - fromPt.y) * flowProgress
                            )
                        }
                        drawCircle(color = Color.White, radius = 4.2f, center = dotPos)
                        drawCircle(color = lineTint.copy(alpha = 0.5f), radius = 8.5f, center = dotPos)
                    } else {
                        drawPath(
                            path = tracePath,
                            color = if (stopsAtFault) CoralError.copy(alpha = 0.45f) else Color(0xFF334155),
                            style = Stroke(
                                width = 2.8f,
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(9f, 8f), 0f)
                            )
                        )
                    }
                }

                // Draw dedicated GND copper pad on bottom-left corner with Black Probe (COM)
                val gndCenter = Offset(w * 0.14f, h * 0.90f)
                drawRoundRect(
                    color = Color(0xFF1E293B),
                    topLeft = Offset(gndCenter.x - 32f, gndCenter.y - 12f),
                    size = Size(64f, 24f),
                    cornerRadius = CornerRadius(6f, 6f)
                )
                drawRoundRect(
                    color = Color(0xFF94A3B8),
                    topLeft = Offset(gndCenter.x - 32f, gndCenter.y - 12f),
                    size = Size(64f, 24f),
                    cornerRadius = CornerRadius(6f, 6f),
                    style = Stroke(width = 1.6f)
                )
                val gndLbl = textMeasurer.measure(
                    text = "⚫ GND",
                    style = TextStyle(
                        color = Color(0xFFE2E8F0),
                        fontSize = 8.5.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                )
                drawText(
                    gndLbl,
                    topLeft = Offset(gndCenter.x - gndLbl.size.width / 2f, gndCenter.y - gndLbl.size.height / 2f)
                )

                // Illuminated Black Probe indicator touching GND pad
                drawCircle(
                    color = Color(0xFF94A3B8).copy(alpha = probePulse * 0.45f),
                    radius = 12f,
                    center = Offset(gndCenter.x + 28f, gndCenter.y)
                )

                // Illuminated Red Probe indicator pointing directly at the selected Test Point!
                val (sx, sy) = nodeCoords[safeSelected]
                val targetTp = Offset(w * sx, h * sy - 30f)
                val probeOrigin = Offset((w * sx + 34f).coerceAtMost(w - 14f), (h * sy - 50f).coerceAtLeast(10f))

                // Glowing halo on selected test point
                drawCircle(
                    color = CoralError.copy(alpha = probePulse * 0.45f),
                    radius = 12f,
                    center = targetTp
                )
                drawCircle(
                    color = CoralError,
                    radius = 4.5f,
                    center = targetTp
                )
                drawLine(
                    color = CoralError,
                    start = probeOrigin,
                    end = targetTp,
                    strokeWidth = 3.5f,
                    cap = StrokeCap.Round
                )

                // Bottom-right legend for Red Probe
                val redLegend = textMeasurer.measure(
                    text = "🔴 Punta Roja -> ${selectedStage.testPointCode}",
                    style = TextStyle(
                        color = CoralError,
                        fontSize = 9.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                )
                drawText(
                    redLegend,
                    topLeft = Offset(w - redLegend.size.width - 12f, h * 0.90f - redLegend.size.height / 2f)
                )
            }

            // Tappable Component + Test Point Nodes overlaid accurately over coordinates
            stages.forEachIndexed { idx, stage ->
                val (nx, ny) = nodeCoords[idx]
                val isSelected = idx == safeSelected
                val statusColor = when (stage.status) {
                    CircuitNodeStatus.ENERGIZED -> EmeraldAccent
                    CircuitNodeStatus.CHECK_POINT -> CyanAccent
                    CircuitNodeStatus.FAULT_STOP -> CoralError
                    CircuitNodeStatus.NO_POWER -> Color(0xFF475569)
                }
                val animatedBorder by animateColorAsState(
                    targetValue = if (isSelected) CoralError else statusColor,
                    animationSpec = tween(200),
                    label = "tpNodeBorder"
                )
                val nodeW = minOf(canvasW * (if (stages.size == 4) 0.38f else 0.29f), 138.dp)
                val nodeH = 66.dp

                Surface(
                    modifier = Modifier
                        .offset {
                            val cx = (canvasW.toPx() * nx).roundToInt()
                            val cy = (canvasH.toPx() * ny).roundToInt()
                            IntOffset(
                                cx - (nodeW.toPx() / 2f).roundToInt(),
                                cy - (nodeH.toPx() / 2f).roundToInt()
                            )
                        }
                        .size(width = nodeW, height = nodeH)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { selectedIdx = idx }
                        .semantics {
                            contentDescription = "Punto de prueba ${stage.testPointCode}: ${stage.label}"
                        }
                        .testTag("schematic_tp_node_$idx"),
                    shape = RoundedCornerShape(10.dp),
                    color = when {
                        isSelected -> CoralError.copy(alpha = 0.16f)
                        stage.status == CircuitNodeStatus.FAULT_STOP -> CoralError.copy(alpha = 0.14f)
                        stage.status == CircuitNodeStatus.NO_POWER -> SlateCard.copy(alpha = 0.6f)
                        else -> LabCodeBg
                    },
                    border = BorderStroke(if (isSelected) 2.dp else 1.1.dp, animatedBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 5.dp, vertical = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = stage.testPointCode,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (isSelected) CoralError else CyanAccent,
                            maxLines = 1
                        )
                        Text(
                            text = stage.label,
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 10.sp,
                            color = if (stage.status == CircuitNodeStatus.NO_POWER) TextSecondary else TextPrimary,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = stage.voltageTag,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = statusColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Visual Probe Placement + Fault Diagnosis Card for the Tapped Test Point
        val selectedAccent = when (selectedStage.status) {
            CircuitNodeStatus.FAULT_STOP -> CoralError
            CircuitNodeStatus.CHECK_POINT -> CyanAccent
            CircuitNodeStatus.ENERGIZED -> EmeraldAccent
            CircuitNodeStatus.NO_POWER -> AmberAccent
        }
        Surface(
            color = SlateCardElevated,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, selectedAccent.copy(alpha = 0.55f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ElectricBolt,
                            contentDescription = null,
                            tint = selectedAccent,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "${selectedStage.testPointCode} · ${selectedStage.label}",
                            style = MaterialTheme.typography.labelLarge,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    TechMonospaceBadge(
                        text = selectedStage.voltageTag,
                        accentColor = selectedAccent,
                        showCopyIcon = false
                    )
                }

                // Exact Black + Red probe placement pills
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        modifier = Modifier.weight(1f),
                        color = LabCodeBg,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, LabCodeBorder)
                    ) {
                        Column(modifier = Modifier.padding(8.dp)) {
                            Text(
                                text = "⚫ PUNTA NEGRA",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextSecondary
                            )
                            Text(
                                text = selectedStage.blackProbeLocation,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextPrimary,
                                fontSize = 11.5.sp
                            )
                        }
                    }
                    Surface(
                        modifier = Modifier.weight(1f),
                        color = CoralError.copy(alpha = 0.10f),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, CoralError.copy(alpha = 0.45f))
                    ) {
                        Column(modifier = Modifier.padding(8.dp)) {
                            Text(
                                text = "🔴 PUNTA ROJA",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = CoralError
                            )
                            Text(
                                text = selectedStage.redProbeLocation,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextPrimary,
                                fontSize = 11.5.sp
                            )
                        }
                    }
                }

                // What happens if this point fails
                Surface(
                    color = LabCodeBg,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, AmberAccent.copy(alpha = 0.4f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Default.WarningAmber,
                            contentDescription = null,
                            tint = AmberAccent,
                            modifier = Modifier.size(16.dp)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "Si este punto falla:",
                                style = MaterialTheme.typography.labelSmall,
                                color = AmberAccent,
                                fontWeight = FontWeight.Bold
                            )
                            TappableTechnicalText(
                                text = selectedStage.faultDiagnosis,
                                onAcronymClick = onAcronymClick,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextPrimary
                            )
                        }
                    }
                }
            }
        }
    }
}
