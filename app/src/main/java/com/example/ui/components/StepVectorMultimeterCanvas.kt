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
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.MeterScaleType
import com.example.model.TechEquipmentMode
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
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Multímetro digital vectorial interactivo (Canvas) integrado en cada paso de medición.
 * - Perilla animada apuntando a la escala exacta (V⎓ 20V, Continuidad 🔊, Diodo ->|-, Ohmios Ω)
 * - Entradas COM (punta negra) y VΩ (punta roja) conectadas gráficamente
 * - Pantalla LCD animada alternando Normal (verde) vs Falla/Corto (rojo) o bloqueable al toque
 */
@Composable
fun StepVectorMultimeterCanvas(
    scale: MeterScaleType,
    normalLcdValue: String,
    faultLcdValue: String,
    isFaultBeep: Boolean,
    modifier: Modifier = Modifier,
    testTagPrefix: String = "step_meter",
    equipmentMode: TechEquipmentMode = TechEquipmentMode.FULL_WORKSHOP
) {
    val isBasicMeterMode = equipmentMode == TechEquipmentMode.MULTIMETER_AND_CHARGER
    val activeScaleLabel = if (isBasicMeterMode) scale.standardLabel else scale.label
    val activeScaleCode = if (isBasicMeterMode) scale.standardDialCode else scale.shortDialCode
    // 0 = Auto-alternar, 1 = Fijo Normal, 2 = Fijo Falla
    var displayMode by remember(scale, normalLcdValue, faultLcdValue) { mutableIntStateOf(0) }
    var autoShowFault by remember(scale, normalLcdValue, faultLcdValue) { mutableStateOf(false) }

    LaunchedEffect(displayMode, scale, normalLcdValue, faultLcdValue) {
        if (displayMode == 0) {
            while (true) {
                delay(2400L)
                autoShowFault = !autoShowFault
            }
        }
    }

    val showingFault = when (displayMode) {
        1 -> false
        2 -> true
        else -> autoShowFault
    }

    val dialAngle by animateFloatAsState(
        targetValue = scale.dialAngleDeg,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "meterDialAngle"
    )
    val lcdAccent by animateColorAsState(
        targetValue = if (showingFault) CoralError else EmeraldAccent,
        animationSpec = tween(240),
        label = "meterLcdAccent"
    )
    val pulseTransition = rememberInfiniteTransition(label = "beepPulse")
    val beepPulse by pulseTransition.animateFloat(
        initialValue = 0.25f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(750, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "beepWave"
    )

    val textMeasurer = rememberTextMeasurer()
    val lcdReading = if (showingFault) faultLcdValue else normalLcdValue
    val lcdBadge = if (showingFault) {
        if (isFaultBeep) "FALLA · PITIDO 🔊" else "LECTURA FALLA"
    } else {
        "LECTURA NORMAL"
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = SlateBg,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, lcdAccent.copy(alpha = 0.48f))
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Vector Multimeter drawn in Jetpack Compose Canvas
                Canvas(
                    modifier = Modifier
                        .width(138.dp)
                        .height(176.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            displayMode = when (displayMode) {
                                0 -> 1
                                1 -> 2
                                else -> 0
                            }
                        }
                        .semantics {
                            contentDescription = "Multímetro en escala $activeScaleLabel, mostrando $lcdReading ($lcdBadge)"
                        }
                        .testTag("${testTagPrefix}_canvas")
                ) {
                    val w = size.width
                    val h = size.height

                    // 1. Outer protective rubber holster
                    drawRoundRect(
                        color = Color(0xFF1E293B),
                        topLeft = Offset(2f, 2f),
                        size = Size(w - 4f, h - 4f),
                        cornerRadius = CornerRadius(18f, 18f)
                    )
                    drawRoundRect(
                        color = Color(0xFF334155),
                        topLeft = Offset(2f, 2f),
                        size = Size(w - 4f, h - 4f),
                        cornerRadius = CornerRadius(18f, 18f),
                        style = Stroke(width = 2.5f)
                    )

                    // 2. Inner meter face
                    drawRoundRect(
                        color = Color(0xFF0F172A),
                        topLeft = Offset(10f, 10f),
                        size = Size(w - 20f, h - 20f),
                        cornerRadius = CornerRadius(12f, 12f)
                    )

                    // 3. Animated LCD Screen
                    val lcdTop = 16f
                    val lcdH = h * 0.27f
                    drawRoundRect(
                        color = if (showingFault) Color(0xFF2A1115) else Color(0xFF0A241D),
                        topLeft = Offset(16f, lcdTop),
                        size = Size(w - 32f, lcdH),
                        cornerRadius = CornerRadius(8f, 8f)
                    )
                    drawRoundRect(
                        color = lcdAccent.copy(alpha = 0.78f),
                        topLeft = Offset(16f, lcdTop),
                        size = Size(w - 32f, lcdH),
                        cornerRadius = CornerRadius(8f, 8f),
                        style = Stroke(width = 1.8f)
                    )

                    // LCD Scale tag (top-left inside LCD)
                    val modeTagResult = textMeasurer.measure(
                        text = activeScaleCode,
                        style = TextStyle(
                            color = CyanAccent,
                            fontSize = 8.5.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    drawText(
                        textLayoutResult = modeTagResult,
                        topLeft = Offset(22f, lcdTop + 4f)
                    )

                    // LCD Status badge (top-right inside LCD)
                    val statusShort = if (showingFault) "FALLA" else "OK"
                    val statusResult = textMeasurer.measure(
                        text = statusShort,
                        style = TextStyle(
                            color = lcdAccent,
                            fontSize = 8.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.ExtraBold
                        )
                    )
                    drawText(
                        textLayoutResult = statusResult,
                        topLeft = Offset(w - 22f - statusResult.size.width, lcdTop + 4f)
                    )

                    // Animated beep waves when shorted
                    if (showingFault && isFaultBeep) {
                        val waveCenter = Offset(w - 26f, lcdTop + lcdH - 12f)
                        drawCircle(
                            color = CoralError.copy(alpha = (1f - beepPulse) * 0.75f),
                            radius = 4f + beepPulse * 9f,
                            center = waveCenter,
                            style = Stroke(width = 1.6f)
                        )
                        drawCircle(
                            color = CoralError,
                            radius = 2.6f,
                            center = waveCenter
                        )
                    }

                    // Main LCD Digits
                    val digitsResult = textMeasurer.measure(
                        text = lcdReading,
                        style = TextStyle(
                            color = lcdAccent,
                            fontSize = if (lcdReading.length > 8) 12.sp else 14.5.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.ExtraBold
                        )
                    )
                    drawText(
                        textLayoutResult = digitsResult,
                        topLeft = Offset(
                            x = (w - digitsResult.size.width) / 2f,
                            y = lcdTop + lcdH - digitsResult.size.height - 6f
                        )
                    )

                    // 4. Rotary Selector Dial
                    val dialCenter = Offset(w * 0.5f, h * 0.59f)
                    val dialRadius = w * 0.19f
                    val ringRadius = dialRadius + 14f

                    // Scale ticks around dial
                    MeterScaleType.entries.forEach { entry ->
                        val rad = entry.dialAngleDeg * (PI / 180.0)
                        val isTarget = entry == scale
                        val tickStart = Offset(
                            dialCenter.x + (dialRadius + 3f) * cos(rad).toFloat(),
                            dialCenter.y + (dialRadius + 3f) * sin(rad).toFloat()
                        )
                        val tickEnd = Offset(
                            dialCenter.x + (dialRadius + 9f) * cos(rad).toFloat(),
                            dialCenter.y + (dialRadius + 9f) * sin(rad).toFloat()
                        )
                        drawLine(
                            color = if (isTarget) CyanAccent else Color(0xFF475569),
                            start = tickStart,
                            end = tickEnd,
                            strokeWidth = if (isTarget) 3.2f else 1.8f,
                            cap = StrokeCap.Round
                        )

                        val lblResult = textMeasurer.measure(
                            text = if (isBasicMeterMode) entry.standardDialCode else entry.shortDialCode,
                            style = TextStyle(
                                color = if (isTarget) CyanAccent else Color(0xFF94A3B8),
                                fontSize = if (isTarget) 8.sp else 7.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = if (isTarget) FontWeight.ExtraBold else FontWeight.Medium
                            )
                        )
                        val lx = dialCenter.x + (ringRadius + 5f) * cos(rad).toFloat() - lblResult.size.width / 2f
                        val ly = dialCenter.y + (ringRadius + 5f) * sin(rad).toFloat() - lblResult.size.height / 2f
                        drawText(textLayoutResult = lblResult, topLeft = Offset(lx, ly))
                    }

                    // Dial body
                    drawCircle(
                        color = Color(0xFF1E293B),
                        radius = dialRadius,
                        center = dialCenter
                    )
                    drawCircle(
                        color = CyanAccent.copy(alpha = 0.7f),
                        radius = dialRadius,
                        center = dialCenter,
                        style = Stroke(width = 2.2f)
                    )

                    // Animated rotary pointer needle
                    val ptrRad = dialAngle * (PI / 180.0)
                    val tip = Offset(
                        dialCenter.x + (dialRadius - 4f) * cos(ptrRad).toFloat(),
                        dialCenter.y + (dialRadius - 4f) * sin(ptrRad).toFloat()
                    )
                    val tail = Offset(
                        dialCenter.x - (dialRadius * 0.45f) * cos(ptrRad).toFloat(),
                        dialCenter.y - (dialRadius * 0.45f) * sin(ptrRad).toFloat()
                    )
                    drawLine(
                        color = CyanAccent,
                        start = tail,
                        end = tip,
                        strokeWidth = 4.5f,
                        cap = StrokeCap.Round
                    )
                    drawCircle(
                        color = Color(0xFFF8FAFC),
                        radius = 3.2f,
                        center = tip
                    )

                    // 5. Bottom Probe Jacks: 10A (unused), COM (Black plugged), VΩ (Red plugged)
                    val jackY = h * 0.855f
                    val jack10AX = w * 0.22f
                    val jackComX = w * 0.50f
                    val jackRedX = w * 0.78f

                    // Labels above jacks
                    listOf(
                        Triple("10A", jack10AX, Color(0xFF64748B)),
                        Triple("COM", jackComX, Color(0xFFCBD5E1)),
                        Triple("VΩ", jackRedX, CoralError)
                    ).forEach { (txt, jx, col) ->
                        val res = textMeasurer.measure(
                            text = txt,
                            style = TextStyle(
                                color = col,
                                fontSize = 7.5.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        drawText(res, topLeft = Offset(jx - res.size.width / 2f, jackY - 19f))
                    }

                    // 10A jack (empty)
                    drawCircle(color = Color(0xFF334155), radius = 6.5f, center = Offset(jack10AX, jackY))
                    drawCircle(color = Color(0xFF090D16), radius = 3.5f, center = Offset(jack10AX, jackY))

                    // COM jack (Black probe plugged in)
                    drawCircle(color = Color(0xFF94A3B8), radius = 7.5f, center = Offset(jackComX, jackY))
                    drawCircle(color = Color(0xFF090D16), radius = 5.2f, center = Offset(jackComX, jackY))
                    val blackCable = Path().apply {
                        moveTo(jackComX, jackY + 4f)
                        quadraticTo(jackComX - 8f, h - 4f, jackComX - 18f, h - 2f)
                    }
                    drawPath(
                        path = blackCable,
                        color = Color(0xFF64748B),
                        style = Stroke(width = 4.5f, cap = StrokeCap.Round)
                    )
                    drawPath(
                        path = blackCable,
                        color = Color(0xFF1E293B),
                        style = Stroke(width = 2.5f, cap = StrokeCap.Round)
                    )

                    // VΩ jack (Red probe plugged in)
                    drawCircle(color = CoralError, radius = 7.5f, center = Offset(jackRedX, jackY))
                    drawCircle(color = Color(0xFF7F1D1D), radius = 4.8f, center = Offset(jackRedX, jackY))
                    val redCable = Path().apply {
                        moveTo(jackRedX, jackY + 4f)
                        quadraticTo(jackRedX + 8f, h - 4f, jackRedX + 18f, h - 2f)
                    }
                    drawPath(
                        path = redCable,
                        color = CoralError,
                        style = Stroke(width = 3.8f, cap = StrokeCap.Round)
                    )
                }

                // Right-side visual legend & interactive Normal / Falla toggle
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        color = CyanAccent.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, CyanAccent.copy(alpha = 0.45f))
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "PERILLA: $activeScaleLabel",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = CyanAccent
                            )
                            if (isBasicMeterMode) {
                                Text(
                                    text = "🧰 MULTÍMETRO ESTÁNDAR",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 8.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = EmeraldAccent
                                )
                            }
                        }
                    }

                    Surface(
                        color = LabCodeBg,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, lcdAccent.copy(alpha = 0.5f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(8.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = lcdBadge,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = lcdAccent
                            )
                            Text(
                                text = lcdReading,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = lcdAccent
                            )
                        }
                    }

                    // Probe jack connection reminder
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = SlateCard,
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(1.dp, LabCodeBorder)
                        ) {
                            Text(
                                text = "⚫ COM",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 10.sp,
                                color = TextPrimary,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                            )
                        }
                        Surface(
                            color = CoralError.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(1.dp, CoralError.copy(alpha = 0.45f))
                        ) {
                            Text(
                                text = "🔴 VΩ",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 10.sp,
                                color = CoralError,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                            )
                        }
                    }

                    // Interactive Normal vs Falla comparison switcher
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val normalActive = !showingFault
                        val faultActive = showingFault
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    if (normalActive) EmeraldAccent.copy(alpha = 0.22f) else SlateCard
                                )
                                .clickable { displayMode = 1 }
                                .padding(vertical = 7.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "✅ Normal",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (normalActive) EmeraldAccent else TextSecondary
                            )
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    if (faultActive) CoralError.copy(alpha = 0.22f) else SlateCard
                                )
                                .clickable { displayMode = 2 }
                                .padding(vertical = 7.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "❌ Falla",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (faultActive) CoralError else TextSecondary
                            )
                        }
                    }
                }
            }

            if (scale.powerMustBeOff) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        color = AmberAccent.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.dp, AmberAccent.copy(alpha = 0.45f))
                    ) {
                        Text(
                            text = "⚡ PLACA SIN ENERGÍA (SIN CARGADOR NI BATERÍA)",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = AmberAccent,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                }
            }
        }
    }
}
