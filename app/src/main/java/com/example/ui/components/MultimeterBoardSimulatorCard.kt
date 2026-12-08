package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.ElectricMeter
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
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
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

enum class SimMultimeterScale(
    val label: String,
    val dialCode: String,
    val dialAngleDeg: Float,
    val requiresPowerOff: Boolean
) {
    V_DC("V DC", "V⎓", -135f, false),
    CONTINUITY("Continuidad 🔊", "🔊", -90f, true),
    DIODE("Modo Diodo", "->|-", -45f, true),
    OHMS("Ohmios Ω", "Ω", 0f, true)
}

enum class SimProbePoint(
    val shortLabel: String,
    val fullName: String,
    val padCode: String,
    val normX: Float,
    val normY: Float
) {
    JACK_19V("Jack 19V", "DC Jack 19V VIN", "VIN", 0.22f, 0.24f),
    COIL_3V3("Bobina 3.3V ALW", "Bobina +3.3V_ALW (PL301)", "PL301", 0.74f, 0.24f),
    SHORTED_CAP("Capacitor en Corto", "Capacitor PC104 en Corto", "PC104", 0.26f, 0.74f),
    GND("GND", "Plano de Tierra (GND)", "GND", 0.74f, 0.74f)
}

private data class SimMeasurementResult(
    val lcdReading: String,
    val unitLabel: String,
    val statusBadge: String,
    val isBeep: Boolean,
    val isFaultOrAlert: Boolean,
    val accentColor: Color,
    val probePlacementNote: String,
    val explanation: String
)

@Composable
fun MultimeterBoardSimulatorCard(
    modifier: Modifier = Modifier
) {
    var selectedScale by rememberSaveable { mutableStateOf(SimMultimeterScale.CONTINUITY) }
    var selectedPoint by rememberSaveable { mutableStateOf(SimProbePoint.SHORTED_CAP) }
    var isBoardPowered by rememberSaveable { mutableStateOf(false) }

    val result = remember(selectedScale, selectedPoint, isBoardPowered) {
        computeSimMeasurement(selectedScale, selectedPoint, isBoardPowered)
    }

    val dialAngle by animateFloatAsState(
        targetValue = selectedScale.dialAngleDeg,
        animationSpec = spring(dampingRatio = 0.75f, stiffness = 360f),
        label = "dialAngle"
    )

    val statusColor by animateColorAsState(
        targetValue = result.accentColor,
        animationSpec = tween(220),
        label = "statusColor"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "beepPulse")
    val beepPulse by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 850, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "beepWave"
    )

    val textMeasurer = rememberTextMeasurer()

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, CyanAccent.copy(alpha = 0.45f)),
        colors = CardDefaults.cardColors(containerColor = SlateCard)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header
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
                        imageVector = Icons.Default.ElectricMeter,
                        contentDescription = null,
                        tint = CyanAccent
                    )
                    Column {
                        Text(
                            text = "Simulador Visual de Multímetro en Placa",
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Elige una escala y toca un punto de la mini-placa para medir en vivo.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
                TechMonospaceBadge(
                    text = "CANVAS LAB",
                    accentColor = CyanAccent,
                    showCopyIcon = false
                )
            }

            // Scale selector
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SimMultimeterScale.entries.forEach { scale ->
                    val selected = selectedScale == scale
                    FilterChip(
                        selected = selected,
                        onClick = {
                            selectedScale = scale
                            isBoardPowered = !scale.requiresPowerOff
                        },
                        label = {
                            Text(
                                text = scale.label,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 12.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CyanAccent.copy(alpha = 0.2f),
                            selectedLabelColor = CyanAccent,
                            containerColor = LabCodeBg,
                            labelColor = TextSecondary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = LabCodeBorder,
                            selectedBorderColor = CyanAccent
                        ),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("sim_scale_${scale.name.lowercase()}")
                    )
                }
            }

            // Bench power toggle
            Surface(
                color = LabCodeBg,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(
                    1.dp,
                    if (isBoardPowered && selectedScale.requiresPowerOff) CoralError.copy(alpha = 0.7f)
                    else LabCodeBorder
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Bolt,
                            contentDescription = null,
                            tint = if (isBoardPowered) AmberAccent else TextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Column {
                            Text(
                                text = if (isBoardPowered) "Cargador 19V Conectado (Placa con energía)"
                                else "Placa Sin Energía (Desconectada)",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isBoardPowered) AmberAccent else EmeraldAccent,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = if (selectedScale == SimMultimeterScale.V_DC)
                                    "Para medir Voltaje DC conecta el cargador."
                                else
                                    "Continuidad, Diodo y Ohmios requieren placa sin energía.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                    Switch(
                        checked = isBoardPowered,
                        onCheckedChange = { isBoardPowered = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = SlateBg,
                            checkedTrackColor = AmberAccent,
                            uncheckedThumbColor = EmeraldAccent,
                            uncheckedTrackColor = SlateCard
                        ),
                        modifier = Modifier.testTag("sim_board_power_switch")
                    )
                }
            }

            // Interactive Canvas: Multimeter + Mini-Motherboard
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(SlateBg)
                    .border(1.dp, LabCodeBorder, RoundedCornerShape(14.dp))
                    .padding(10.dp)
            ) {
                val isWide = maxWidth >= 540.dp
                if (isWide) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MultimeterCanvasBody(
                            scale = selectedScale,
                            dialAngleDeg = dialAngle,
                            result = result,
                            beepPulse = beepPulse,
                            textMeasurer = textMeasurer,
                            modifier = Modifier
                                .weight(0.46f)
                                .height(250.dp)
                        )
                        InteractiveMiniBoardCanvas(
                            selectedPoint = selectedPoint,
                            selectedScale = selectedScale,
                            isBoardPowered = isBoardPowered,
                            result = result,
                            beepPulse = beepPulse,
                            textMeasurer = textMeasurer,
                            onSelectPoint = { selectedPoint = it },
                            modifier = Modifier
                                .weight(0.54f)
                                .height(250.dp)
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MultimeterCanvasBody(
                            scale = selectedScale,
                            dialAngleDeg = dialAngle,
                            result = result,
                            beepPulse = beepPulse,
                            textMeasurer = textMeasurer,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(205.dp)
                        )
                        InteractiveMiniBoardCanvas(
                            selectedPoint = selectedPoint,
                            selectedScale = selectedScale,
                            isBoardPowered = isBoardPowered,
                            result = result,
                            beepPulse = beepPulse,
                            textMeasurer = textMeasurer,
                            onSelectPoint = { selectedPoint = it },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(205.dp)
                        )
                    }
                }
            }

            // Quick point selector pills for effortless accessibility & visibility
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SimProbePoint.entries.forEach { point ->
                    val active = selectedPoint == point
                    Surface(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { selectedPoint = point }
                            .testTag("sim_chip_${point.name.lowercase()}"),
                        color = if (active) statusColor.copy(alpha = 0.18f) else LabCodeBg,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, if (active) statusColor else LabCodeBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(if (active) statusColor else TextSecondary.copy(alpha = 0.45f))
                            )
                            Text(
                                text = point.shortLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (active) TextPrimary else TextSecondary,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }
            }

            // Live beep alert bar when short/continuity detected
            AnimatedVisibility(visible = result.isBeep) {
                Surface(
                    color = result.accentColor.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, result.accentColor.copy(alpha = 0.7f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = "Pitido continuo",
                            tint = result.accentColor
                        )
                        Text(
                            text = "🔊 PITIDO CONTINUO (${result.lcdReading}) — ${result.statusBadge}",
                            fontFamily = FontFamily.Monospace,
                            style = MaterialTheme.typography.labelMedium,
                            color = result.accentColor,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Reading interpretation card
            Surface(
                color = SlateCardElevated,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, statusColor.copy(alpha = 0.5f))
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = selectedPoint.fullName,
                            style = MaterialTheme.typography.labelLarge,
                            color = statusColor,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        TechMonospaceBadge(
                            text = result.statusBadge,
                            accentColor = statusColor,
                            showCopyIcon = false
                        )
                    }
                    Text(
                        text = result.probePlacementNote,
                        fontFamily = FontFamily.Monospace,
                        style = MaterialTheme.typography.labelSmall,
                        color = CyanAccent
                    )
                    Text(
                        text = result.explanation,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextPrimary
                    )
                    if (isBoardPowered && selectedScale.requiresPowerOff) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(top = 2.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.WarningAmber,
                                contentDescription = null,
                                tint = CoralError,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Precaución real: nunca midas ${selectedScale.label} con el cargador conectado.",
                                style = MaterialTheme.typography.labelSmall,
                                color = CoralError,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MultimeterCanvasBody(
    scale: SimMultimeterScale,
    dialAngleDeg: Float,
    result: SimMeasurementResult,
    beepPulse: Float,
    textMeasurer: TextMeasurer,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Rugged outer shell
        val bodyLeft = w * 0.08f
        val bodyTop = h * 0.04f
        val bodyWidth = w * 0.84f
        val bodyHeight = h * 0.92f
        drawRoundRect(
            color = Color(0xFF161E2E),
            topLeft = Offset(bodyLeft, bodyTop),
            size = Size(bodyWidth, bodyHeight),
            cornerRadius = CornerRadius(24f, 24f)
        )
        drawRoundRect(
            color = Color(0xFF334155),
            topLeft = Offset(bodyLeft, bodyTop),
            size = Size(bodyWidth, bodyHeight),
            cornerRadius = CornerRadius(24f, 24f),
            style = Stroke(width = 3f)
        )

        // Backlit LCD Screen
        val lcdLeft = bodyLeft + bodyWidth * 0.08f
        val lcdTop = bodyTop + bodyHeight * 0.07f
        val lcdWidth = bodyWidth * 0.84f
        val lcdHeight = bodyHeight * 0.34f

        val lcdBg = when {
            result.isBeep -> Color(0xFF1E1420)
            result.isFaultOrAlert -> Color(0xFF1E1810)
            else -> Color(0xFF0A1B24)
        }
        drawRoundRect(
            color = lcdBg,
            topLeft = Offset(lcdLeft, lcdTop),
            size = Size(lcdWidth, lcdHeight),
            cornerRadius = CornerRadius(12f, 12f)
        )
        drawRoundRect(
            color = result.accentColor.copy(alpha = 0.75f),
            topLeft = Offset(lcdLeft, lcdTop),
            size = Size(lcdWidth, lcdHeight),
            cornerRadius = CornerRadius(12f, 12f),
            style = Stroke(width = 2.5f)
        )

        // Mode indicator in LCD top-left
        val modeLayout = textMeasurer.measure(
            text = "${scale.dialCode}  AUTO",
            style = TextStyle(
                color = CyanAccent,
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold
            )
        )
        drawText(
            textLayoutResult = modeLayout,
            topLeft = Offset(lcdLeft + 12f, lcdTop + 8f)
        )

        // Beep arcs inside LCD when beeping
        if (result.isBeep) {
            val arcCenter = Offset(lcdLeft + lcdWidth - 26f, lcdTop + 20f)
            for (ring in 1..3) {
                val alpha = ((1f - beepPulse) * 0.85f).coerceIn(0.2f, 0.9f)
                drawCircle(
                    color = result.accentColor.copy(alpha = alpha / ring),
                    radius = 5f + ring * 5f + beepPulse * 4f,
                    center = arcCenter,
                    style = Stroke(width = 2f)
                )
            }
        }

        // Main numeric LCD readout
        val readingLayout = textMeasurer.measure(
            text = result.lcdReading,
            style = TextStyle(
                color = result.accentColor,
                fontSize = 23.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.ExtraBold
            )
        )
        drawText(
            textLayoutResult = readingLayout,
            topLeft = Offset(
                lcdLeft + lcdWidth - readingLayout.size.width - 14f,
                lcdTop + lcdHeight * 0.42f
            )
        )

        // Rotary dial
        val dialCenter = Offset(bodyLeft + bodyWidth * 0.5f, bodyTop + bodyHeight * 0.61f)
        val dialRadius = minOf(bodyWidth, bodyHeight) * 0.19f
        drawCircle(
            color = Color(0xFF0F172A),
            radius = dialRadius + 8f,
            center = dialCenter
        )
        drawCircle(
            color = Color(0xFF475569),
            radius = dialRadius + 8f,
            center = dialCenter,
            style = Stroke(width = 2f)
        )

        // Scale markers around the dial
        SimMultimeterScale.entries.forEach { s ->
            val rad = (s.dialAngleDeg * PI / 180.0)
            val markerDist = dialRadius + 24f
            val mx = dialCenter.x + (cos(rad) * markerDist).toFloat()
            val my = dialCenter.y + (sin(rad) * markerDist).toFloat()
            val active = s == scale
            val lbl = textMeasurer.measure(
                text = s.dialCode,
                style = TextStyle(
                    color = if (active) CyanAccent else TextSecondary,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = if (active) FontWeight.ExtraBold else FontWeight.Medium
                )
            )
            drawText(
                textLayoutResult = lbl,
                topLeft = Offset(mx - lbl.size.width / 2f, my - lbl.size.height / 2f)
            )
        }

        // Dial knob + rotating pointer bar
        drawCircle(
            color = Color(0xFF1E293B),
            radius = dialRadius,
            center = dialCenter
        )
        val pointerRad = (dialAngleDeg * PI / 180.0)
        val pEnd = Offset(
            dialCenter.x + (cos(pointerRad) * (dialRadius - 4f)).toFloat(),
            dialCenter.y + (sin(pointerRad) * (dialRadius - 4f)).toFloat()
        )
        val pStart = Offset(
            dialCenter.x - (cos(pointerRad) * (dialRadius * 0.45f)).toFloat(),
            dialCenter.y - (sin(pointerRad) * (dialRadius * 0.45f)).toFloat()
        )
        drawLine(
            color = CyanAccent,
            start = pStart,
            end = pEnd,
            strokeWidth = 6f,
            cap = StrokeCap.Round
        )

        // Bottom jacks: VΩmA (Red) & COM (Black)
        val jackY = bodyTop + bodyHeight * 0.87f
        val redJackCenter = Offset(bodyLeft + bodyWidth * 0.30f, jackY)
        val blackJackCenter = Offset(bodyLeft + bodyWidth * 0.70f, jackY)

        drawJackSocket(redJackCenter, Color(0xFFEF4444), "VΩ+", textMeasurer)
        drawJackSocket(blackJackCenter, Color(0xFF64748B), "COM-", textMeasurer)
    }
}

private fun DrawScope.drawJackSocket(
    center: Offset,
    ringColor: Color,
    label: String,
    textMeasurer: TextMeasurer
) {
    drawCircle(color = Color(0xFF090D16), radius = 13f, center = center)
    drawCircle(color = ringColor, radius = 13f, center = center, style = Stroke(width = 3.5f))
    drawCircle(color = ringColor.copy(alpha = 0.8f), radius = 4f, center = center)
    val t = textMeasurer.measure(
        text = label,
        style = TextStyle(
            color = TextSecondary,
            fontSize = 8.5.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold
        )
    )
    drawText(
        textLayoutResult = t,
        topLeft = Offset(center.x - t.size.width / 2f, center.y - 25f)
    )
}

@Composable
private fun InteractiveMiniBoardCanvas(
    selectedPoint: SimProbePoint,
    selectedScale: SimMultimeterScale,
    isBoardPowered: Boolean,
    result: SimMeasurementResult,
    beepPulse: Float,
    textMeasurer: TextMeasurer,
    onSelectPoint: (SimProbePoint) -> Unit,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(modifier = modifier) {
        val boxW = maxWidth
        val boxH = maxHeight

        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // PCB substrate
            drawRoundRect(
                color = Color(0xFF0B1C1B),
                topLeft = Offset(4f, 4f),
                size = Size(w - 8f, h - 8f),
                cornerRadius = CornerRadius(18f, 18f)
            )
            drawRoundRect(
                color = EmeraldAccent.copy(alpha = 0.35f),
                topLeft = Offset(4f, 4f),
                size = Size(w - 8f, h - 8f),
                cornerRadius = CornerRadius(18f, 18f),
                style = Stroke(width = 2f)
            )

            // PCB decorative copper/cyan traces & central EC/PMIC IC
            val icCenter = Offset(w * 0.5f, h * 0.5f)
            val traceColor = if (isBoardPowered) CyanAccent.copy(alpha = 0.38f) else Color(0xFF1E3A3A)
            SimProbePoint.entries.forEach { p ->
                val pOff = Offset(w * p.normX, h * p.normY)
                drawLine(
                    color = traceColor,
                    start = pOff,
                    end = icCenter,
                    strokeWidth = 4f,
                    cap = StrokeCap.Round
                )
            }

            // Central IC package
            val icSize = 48f
            drawRoundRect(
                color = Color(0xFF111827),
                topLeft = Offset(icCenter.x - icSize / 2f, icCenter.y - icSize / 2f),
                size = Size(icSize, icSize),
                cornerRadius = CornerRadius(8f, 8f)
            )
            drawRoundRect(
                color = LabCodeBorder,
                topLeft = Offset(icCenter.x - icSize / 2f, icCenter.y - icSize / 2f),
                size = Size(icSize, icSize),
                cornerRadius = CornerRadius(8f, 8f),
                style = Stroke(width = 2f)
            )
            val icText = textMeasurer.measure(
                text = "PWM\nIC",
                style = TextStyle(
                    color = TextSecondary,
                    fontSize = 8.5.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
            )
            drawText(
                textLayoutResult = icText,
                topLeft = Offset(icCenter.x - icText.size.width / 2f, icCenter.y - icText.size.height / 2f)
            )

            // Draw each component pad
            SimProbePoint.entries.forEach { point ->
                val center = Offset(w * point.normX, h * point.normY)
                val isSelected = point == selectedPoint
                val padColor = when (point) {
                    SimProbePoint.JACK_19V -> if (isBoardPowered) AmberAccent else CyanAccent
                    SimProbePoint.COIL_3V3 -> EmeraldAccent
                    SimProbePoint.SHORTED_CAP -> CoralError
                    SimProbePoint.GND -> TextSecondary
                }

                // Pulse halo on active beep or selection
                if (isSelected) {
                    val pulseR = if (result.isBeep) 24f + beepPulse * 20f else 26f
                    val pulseAlpha = if (result.isBeep) (1f - beepPulse) * 0.7f else 0.35f
                    drawCircle(
                        color = result.accentColor.copy(alpha = pulseAlpha),
                        radius = pulseR,
                        center = center,
                        style = Stroke(width = 3f)
                    )
                }

                // Pad visual
                when (point) {
                    SimProbePoint.JACK_19V -> {
                        drawRoundRect(
                            color = Color(0xFF1E293B),
                            topLeft = Offset(center.x - 24f, center.y - 16f),
                            size = Size(48f, 32f),
                            cornerRadius = CornerRadius(6f, 6f)
                        )
                        drawCircle(color = padColor, radius = 7f, center = center)
                    }
                    SimProbePoint.COIL_3V3 -> {
                        drawRoundRect(
                            color = Color(0xFF2B3544),
                            topLeft = Offset(center.x - 20f, center.y - 18f),
                            size = Size(40f, 36f),
                            cornerRadius = CornerRadius(8f, 8f)
                        )
                        drawRoundRect(
                            color = padColor,
                            topLeft = Offset(center.x - 20f, center.y - 18f),
                            size = Size(40f, 36f),
                            cornerRadius = CornerRadius(8f, 8f),
                            style = Stroke(width = 2.5f)
                        )
                    }
                    SimProbePoint.SHORTED_CAP -> {
                        drawRoundRect(
                            color = Color(0xFFB45309),
                            topLeft = Offset(center.x - 18f, center.y - 11f),
                            size = Size(36f, 22f),
                            cornerRadius = CornerRadius(4f, 4f)
                        )
                        drawLine(
                            color = CoralError,
                            start = Offset(center.x - 10f, center.y - 10f),
                            end = Offset(center.x + 10f, center.y + 10f),
                            strokeWidth = 3f
                        )
                    }
                    SimProbePoint.GND -> {
                        drawCircle(
                            color = Color(0xFF475569),
                            radius = 18f,
                            center = center
                        )
                        drawCircle(
                            color = Color(0xFF94A3B8),
                            radius = 11f,
                            center = center,
                            style = Stroke(width = 2.5f)
                        )
                    }
                }

                val lbl = textMeasurer.measure(
                    text = point.padCode,
                    style = TextStyle(
                        color = if (isSelected) TextPrimary else padColor,
                        fontSize = 9.5.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                )
                drawText(
                    textLayoutResult = lbl,
                    topLeft = Offset(center.x - lbl.size.width / 2f, center.y + 22f)
                )
            }

            // Draw simulated Red & Black test leads from bottom-left/top to GND & selected point
            val gndCenter = Offset(w * SimProbePoint.GND.normX, h * SimProbePoint.GND.normY)
            val targetCenter = Offset(w * selectedPoint.normX, h * selectedPoint.normY)

            // In Diode mode on a motherboard, technicians place RED on GND and BLACK on the target pad
            val isDiodeReverse = selectedScale == SimMultimeterScale.DIODE
            val redTip = if (isDiodeReverse) gndCenter else targetCenter
            val blackTip = if (isDiodeReverse) targetCenter else gndCenter

            drawProbeLead(
                tip = blackTip,
                anchor = Offset(w * 0.92f, h * 0.92f),
                leadColor = Color(0xFF94A3B8),
                badgeText = "-",
                textMeasurer = textMeasurer
            )
            drawProbeLead(
                tip = redTip,
                anchor = Offset(w * 0.08f, h * 0.08f),
                leadColor = Color(0xFFEF4444),
                badgeText = "+",
                textMeasurer = textMeasurer
            )
        }

        // Accessible >=48.dp touch targets layered directly over each board pad
        SimProbePoint.entries.forEach { point ->
            Box(
                modifier = Modifier
                    .offset {
                        val pxX = (boxW.toPx() * point.normX).roundToInt() - 26.dp.toPx().roundToInt()
                        val pxY = (boxH.toPx() * point.normY).roundToInt() - 26.dp.toPx().roundToInt()
                        IntOffset(pxX, pxY)
                    }
                    .size(52.dp)
                    .minimumInteractiveComponentSize()
                    .clip(CircleShape)
                    .clickable { onSelectPoint(point) }
                    .semantics { contentDescription = "Medir ${point.fullName}" }
                    .testTag("sim_pad_${point.name.lowercase()}")
            )
        }
    }
}

private fun DrawScope.drawProbeLead(
    tip: Offset,
    anchor: Offset,
    leadColor: Color,
    badgeText: String,
    textMeasurer: TextMeasurer
) {
    val control = Offset((tip.x + anchor.x) / 2f, anchor.y)
    val path = Path().apply {
        moveTo(anchor.x, anchor.y)
        quadraticTo(control.x, control.y, tip.x, tip.y)
    }
    drawPath(
        path = path,
        color = leadColor.copy(alpha = 0.85f),
        style = Stroke(width = 4f, cap = StrokeCap.Round)
    )
    drawCircle(color = leadColor, radius = 8f, center = tip)
    drawCircle(color = Color(0xFFF8FAFC), radius = 3.5f, center = tip)
    val sign = textMeasurer.measure(
        text = badgeText,
        style = TextStyle(
            color = Color(0xFFF8FAFC),
            fontSize = 9.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.ExtraBold
        )
    )
    drawText(
        textLayoutResult = sign,
        topLeft = Offset(tip.x + 8f, tip.y - 16f)
    )
}

private fun computeSimMeasurement(
    scale: SimMultimeterScale,
    point: SimProbePoint,
    isPowered: Boolean
): SimMeasurementResult {
    val reverseDiodeNote = "Puntas: ROJA (+) a GND y NEGRA (-) en ${point.padCode} (polarización inversa estándar)."
    val standardNote = "Puntas: NEGRA (-) en GND y ROJA (+) en ${point.padCode}."

    if (isPowered && scale.requiresPowerOff) {
        val hazardReading = when (scale) {
            SimMultimeterScale.CONTINUITY -> "ERR !"
            SimMultimeterScale.DIODE -> "-3.99 V"
            SimMultimeterScale.OHMS -> "ERR !!"
            SimMultimeterScale.V_DC -> "19.04 V"
        }
        return SimMeasurementResult(
            lcdReading = hazardReading,
            unitLabel = scale.dialCode,
            statusBadge = "RIESGO CON ENERGÍA",
            isBeep = false,
            isFaultOrAlert = true,
            accentColor = CoralError,
            probePlacementNote = if (scale == SimMultimeterScale.DIODE) reverseDiodeNote else standardNote,
            explanation = "La placa tiene el cargador conectado. Medir Continuidad, Diodo u Ohmios con voltaje presente altera la lectura y puede dañar el fusible interno del multímetro. Apaga el interruptor del cargador arriba."
        )
    }

    return when (point) {
        SimProbePoint.JACK_19V -> when (scale) {
            SimMultimeterScale.V_DC -> if (isPowered) {
                SimMeasurementResult(
                    lcdReading = "19.04 V",
                    unitLabel = "V DC",
                    statusBadge = "ENTRADA SANA",
                    isBeep = false,
                    isFaultOrAlert = false,
                    accentColor = EmeraldAccent,
                    probePlacementNote = standardNote,
                    explanation = "Lectura nominal del cargador en el DC Jack (19.0V ±5%). Confirma que el cable del cargador, pin central y fusible de entrada están en buen estado."
                )
            } else {
                SimMeasurementResult(
                    lcdReading = "0.00 V",
                    unitLabel = "V DC",
                    statusBadge = "SIN CARGADOR",
                    isBeep = false,
                    isFaultOrAlert = true,
                    accentColor = AmberAccent,
                    probePlacementNote = standardNote,
                    explanation = "El cargador está desconectado (0.00V). Activa el interruptor 'Cargador 19V Conectado' para probar líneas energizadas en V DC."
                )
            }
            SimMultimeterScale.CONTINUITY -> SimMeasurementResult(
                lcdReading = "OL",
                unitLabel = "🔊",
                statusBadge = "SIN CORTO",
                isBeep = false,
                isFaultOrAlert = false,
                accentColor = EmeraldAccent,
                probePlacementNote = standardNote,
                explanation = "No pita (OL = Open Loop). Significa que la línea principal de 19V VIN no está en corto directo contra tierra."
            )
            SimMultimeterScale.DIODE -> SimMeasurementResult(
                lcdReading = "0.485 V",
                unitLabel = "->|-",
                statusBadge = "IMPEDANCIA NORMAL",
                isBeep = false,
                isFaultOrAlert = false,
                accentColor = EmeraldAccent,
                probePlacementNote = reverseDiodeNote,
                explanation = "Caída de tensión saludable (> 0.350V). Indica que los MOSFETs de entrada y el diodo de protección de 19V están íntegros."
            )
            SimMultimeterScale.OHMS -> SimMeasurementResult(
                lcdReading = "128.4 kΩ",
                unitLabel = "Ω",
                statusBadge = "ALTA IMPEDANCIA",
                isBeep = false,
                isFaultOrAlert = false,
                accentColor = EmeraldAccent,
                probePlacementNote = standardNote,
                explanation = "Resistencia alta (> 10 kΩ) esperada en la línea de entrada 19V. Un corto aquí marcaría menos de 5 Ω."
            )
        }

        SimProbePoint.COIL_3V3 -> when (scale) {
            SimMultimeterScale.V_DC -> if (isPowered) {
                SimMeasurementResult(
                    lcdReading = "3.31 V",
                    unitLabel = "V DC",
                    statusBadge = "ALW ACTIVO",
                    isBeep = false,
                    isFaultOrAlert = false,
                    accentColor = EmeraldAccent,
                    probePlacementNote = standardNote,
                    explanation = "Riel +3.3V_ALW presente en standby. Alimenta al chip EC/KBC, al chip BIOS y al botón de encendido."
                )
            } else {
                SimMeasurementResult(
                    lcdReading = "0.00 V",
                    unitLabel = "V DC",
                    statusBadge = "SIN CARGADOR",
                    isBeep = false,
                    isFaultOrAlert = true,
                    accentColor = AmberAccent,
                    probePlacementNote = standardNote,
                    explanation = "0.00V porque la placa está sin energía. Conecta el cargador arriba para verificar la fuente de 3.3V Always-On."
                )
            }
            SimMultimeterScale.CONTINUITY -> SimMeasurementResult(
                lcdReading = "OL",
                unitLabel = "🔊",
                statusBadge = "LÍNEA SANA",
                isBeep = false,
                isFaultOrAlert = false,
                accentColor = EmeraldAccent,
                probePlacementNote = standardNote,
                explanation = "Sin pitido. La bobina PL301 de +3.3V_ALW no está aterrizada a GND; puedes conectar el cargador con seguridad."
            )
            SimMultimeterScale.DIODE -> SimMeasurementResult(
                lcdReading = "0.265 V",
                unitLabel = "->|-",
                statusBadge = "DIODO SALUDABLE",
                isBeep = false,
                isFaultOrAlert = false,
                accentColor = EmeraldAccent,
                probePlacementNote = reverseDiodeNote,
                explanation = "Rango sano para riel 3.3V ALW (> 0.200V). Si marcara < 0.050V sospecha de un EC o capacitor cerámico en fuga."
            )
            SimMultimeterScale.OHMS -> SimMeasurementResult(
                lcdReading = "462.0 Ω",
                unitLabel = "Ω",
                statusBadge = "IMPEDANCIA NORMAL",
                isBeep = false,
                isFaultOrAlert = false,
                accentColor = EmeraldAccent,
                probePlacementNote = standardNote,
                explanation = "462 Ω a tierra es un valor normal en fuentes Always-On de laptop (rango sano típico: 250 Ω a varios kΩ)."
            )
        }

        SimProbePoint.SHORTED_CAP -> when (scale) {
            SimMultimeterScale.V_DC -> if (isPowered) {
                SimMeasurementResult(
                    lcdReading = "0.02 V",
                    unitLabel = "V DC",
                    statusBadge = "CAÍDA POR CORTO",
                    isBeep = false,
                    isFaultOrAlert = true,
                    accentColor = CoralError,
                    probePlacementNote = standardNote,
                    explanation = "El corto derrumba el voltaje casi a 0V y dispara el consumo o protege el cargador. Desconecta de inmediato y mide en Continuidad / Diodo."
                )
            } else {
                SimMeasurementResult(
                    lcdReading = "0.00 V",
                    unitLabel = "V DC",
                    statusBadge = "SIN ENERGÍA",
                    isBeep = false,
                    isFaultOrAlert = true,
                    accentColor = AmberAccent,
                    probePlacementNote = standardNote,
                    explanation = "En V DC sin cargador siempre verás 0.00V. Cambia a Continuidad o Modo Diodo para descubrir que este capacitor está en corto."
                )
            }
            SimMultimeterScale.CONTINUITY -> SimMeasurementResult(
                lcdReading = "000.4 Ω",
                unitLabel = "🔊",
                statusBadge = "CORTO FRANCO",
                isBeep = true,
                isFaultOrAlert = true,
                accentColor = CoralError,
                probePlacementNote = standardNote,
                explanation = "¡BEEP CONTINUO con 0.4 Ω! Este capacitor PC104 conecta la línea positiva directo a GND. Se debe localizar con cámara térmica o alcohol e inyección de corriente limitada."
            )
            SimMultimeterScale.DIODE -> SimMeasurementResult(
                lcdReading = "0.001 V",
                unitLabel = "->|-",
                statusBadge = "CORTO A TIERRA",
                isBeep = true,
                isFaultOrAlert = true,
                accentColor = CoralError,
                probePlacementNote = reverseDiodeNote,
                explanation = "Caída de 0.001V (casi 0V) + pitido: confirma corto directo a tierra en PC104. Al retirarlo de la placa, la línea debe volver a > 0.350V."
            )
            SimMultimeterScale.OHMS -> SimMeasurementResult(
                lcdReading = "0.4 Ω",
                unitLabel = "Ω",
                statusBadge = "RESISTENCIA NULA",
                isBeep = false,
                isFaultOrAlert = true,
                accentColor = CoralError,
                probePlacementNote = standardNote,
                explanation = "0.4 Ω es prácticamente la resistencia de los cables del multímetro: falla física (corto franco) en el capacitor PC104."
            )
        }

        SimProbePoint.GND -> when (scale) {
            SimMultimeterScale.V_DC -> SimMeasurementResult(
                lcdReading = "0.00 V",
                unitLabel = "V DC",
                statusBadge = "REFERENCIA 0V",
                isBeep = false,
                isFaultOrAlert = false,
                accentColor = CyanAccent,
                probePlacementNote = standardNote,
                explanation = "Estás tocando el plano de tierra (GND) con ambas puntas: diferencia de potencial = 0.00V. Ideal para comprobar que tu punta negra hace buen contacto."
            )
            SimMultimeterScale.CONTINUITY -> SimMeasurementResult(
                lcdReading = "000.0 Ω",
                unitLabel = "🔊",
                statusBadge = "TIERRA COMÚN",
                isBeep = true,
                isFaultOrAlert = false,
                accentColor = CyanAccent,
                probePlacementNote = standardNote,
                explanation = "¡BEEP CONTINUO! Es completamente normal que GND pite contra GND (0.0 Ω). Sirve para confirmar que un blindaje metálico o pad sí es tierra."
            )
            SimMultimeterScale.DIODE -> SimMeasurementResult(
                lcdReading = "0.000 V",
                unitLabel = "->|-",
                statusBadge = "MISMO NODO GND",
                isBeep = true,
                isFaultOrAlert = false,
                accentColor = CyanAccent,
                probePlacementNote = reverseDiodeNote,
                explanation = "0.000V entre dos puntos de GND confirma continuidad perfecta del plano de tierra de la placa madre."
            )
            SimMultimeterScale.OHMS -> SimMeasurementResult(
                lcdReading = "0.0 Ω",
                unitLabel = "Ω",
                statusBadge = "GND VERIFICADO",
                isBeep = false,
                isFaultOrAlert = false,
                accentColor = CyanAccent,
                probePlacementNote = standardNote,
                explanation = "0.0 Ω entre carcasa metálica y plano GND. Buena práctica antes de empezar a diagnosticar."
            )
        }
    }
}
