package com.example.ui.components

import android.media.AudioManager
import android.media.ToneGenerator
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
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Biotech
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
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
import com.example.data.SmdIdentifierData
import com.example.data.SmdPartId
import com.example.data.SmdProbeGuideSpec
import com.example.model.MeterScaleType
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
import kotlin.math.sin

/**
 * Apartado visual interactivo "🔬 Identificar Piezas SMD y Dónde Medir":
 * Permite a un principiante reconocer físicamente cada pieza sobre placa verde/azul,
 * ver exactamente dónde apoyar las puntas Roja (VΩ) y Negra (COM), y simular en vivo
 * "✅ Pieza Sana vs. ❌ Pieza Dañada" en un multímetro gráfico con alerta de pitido.
 */
@Composable
fun SmdIdentifierHeaderControls(
    selectedFilter: SmdPartId?,
    onSelectFilter: (SmdPartId?) -> Unit,
    useBlueBoard: Boolean,
    onBoardColorChange: (Boolean) -> Unit,
    soundEnabled: Boolean,
    onToggleSound: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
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
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(Icons.Default.Biotech, contentDescription = null, tint = CyanAccent)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "🔬 Identificar Piezas SMD y Dónde Medir",
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Reconoce cada pieza real vista desde arriba y alterna Sana vs. Dañada para ver la lectura exacta del multímetro.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }

            // Board color toggle (Green vs Blue PCB) + Sound Beep toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = !useBlueBoard,
                    onClick = { onBoardColorChange(false) },
                    label = { Text("🟢 Placa Verde", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = EmeraldAccent,
                        selectedLabelColor = SlateBg,
                        containerColor = LabCodeBg,
                        labelColor = TextSecondary
                    ),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("smd_board_green_chip")
                )
                FilterChip(
                    selected = useBlueBoard,
                    onClick = { onBoardColorChange(true) },
                    label = { Text("🔵 Placa Azul", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = CyanAccent,
                        selectedLabelColor = SlateBg,
                        containerColor = LabCodeBg,
                        labelColor = TextSecondary
                    ),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("smd_board_blue_chip")
                )
                Spacer(Modifier.weight(1f))
                FilterChip(
                    selected = soundEnabled,
                    onClick = onToggleSound,
                    leadingIcon = {
                        Icon(
                            imageVector = if (soundEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                            contentDescription = if (soundEnabled) "Silenciar pitido de corto" else "Activar pitido de corto",
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    label = { Text(if (soundEnabled) "Pitido" else "Mudo", fontSize = 11.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = AmberAccent,
                        selectedLabelColor = SlateBg,
                        containerColor = LabCodeBg,
                        labelColor = TextSecondary
                    ),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("smd_sound_toggle_chip")
                )
            }

            // Quick Component Filter Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilterChip(
                    selected = selectedFilter == null,
                    onClick = { onSelectFilter(null) },
                    label = { Text("Todas (6)", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = CyanAccent,
                        selectedLabelColor = SlateBg,
                        containerColor = SlateBg,
                        labelColor = TextSecondary
                    ),
                    modifier = Modifier.minimumInteractiveComponentSize()
                )
                SmdPartId.entries.forEach { part ->
                    FilterChip(
                        selected = selectedFilter == part,
                        onClick = { onSelectFilter(if (selectedFilter == part) null else part) },
                        label = { Text(part.shortChipLabel, fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AmberAccent,
                            selectedLabelColor = SlateBg,
                            containerColor = SlateBg,
                            labelColor = TextSecondary
                        ),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("smd_filter_${part.name.lowercase()}")
                    )
                }
            }
        }
    }
}

@Composable
fun rememberSafeContinuityBeeper(): () -> Unit {
    val generator = remember {
        runCatching { ToneGenerator(AudioManager.STREAM_NOTIFICATION, 55) }.getOrNull()
    }
    DisposableEffect(generator) {
        onDispose {
            runCatching { generator?.release() }
        }
    }
    return remember(generator) {
        {
            runCatching {
                generator?.startTone(ToneGenerator.TONE_PROP_BEEP, 180)
            }
        }
    }
}

/**
 * Tarjeta visual interactiva individual de un componente SMD con:
 * 1. Dibujo realista en Canvas sobre placa verde/azul + puntas animadas Roja 🔴 y Negra ⚫
 * 2. Guía exacta de ubicación de puntas
 * 3. Selector "✅ Pieza Sana vs. ❌ Pieza Dañada" conectado en vivo al Multímetro Gráfico
 */
@Composable
fun SmdComponentInteractiveCard(
    spec: SmdProbeGuideSpec,
    useBlueBoard: Boolean,
    isDamaged: Boolean,
    onStateChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val statusAccent by animateColorAsState(
        targetValue = if (isDamaged) CoralError else EmeraldAccent,
        animationSpec = tween(220),
        label = "smd_card_accent"
    )

    val activeReading = if (isDamaged) spec.damagedReading else spec.healthyReading
    val activeBadge = if (isDamaged) spec.damagedBadge else spec.healthyBadge
    val activeExplanation = if (isDamaged) spec.damagedExplanation else spec.healthyExplanation
    val activeBeep = if (isDamaged) spec.damagedBeep else spec.healthyBeep

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("smd_part_card_${spec.id.name.lowercase()}"),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.2.dp, statusAccent.copy(alpha = 0.55f)),
        colors = CardDefaults.cardColors(containerColor = SlateCard)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Card Header: Component Name + Silkscreen Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = spec.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = spec.pcbReference,
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = FontFamily.Monospace,
                        color = CyanAccent
                    )
                }
                TechMonospaceBadge(
                    text = spec.markingSample,
                    accentColor = AmberAccent,
                    showCopyIcon = false
                )
            }

            // Physical visual recognition description
            Text(
                text = spec.physicalLookSummary,
                style = MaterialTheme.typography.bodySmall,
                color = TextPrimary
            )

            // 1. Realistic Top-Down PCB Canvas with Animated Red & Black Probe Markers
            SmdRealisticBoardCanvas(
                spec = spec,
                isDamaged = isDamaged,
                useBlueBoard = useBlueBoard,
                modifier = Modifier.clip(RoundedCornerShape(12.dp))
            )

            // 2. Exact Probe Placement Box (Red VΩ + Black COM)
            Surface(
                color = LabCodeBg,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, LabCodeBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "📍 DÓNDE APOYAR LAS PUNTAS (${spec.meterScale.label})",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = CyanAccent
                    )
                    Text(
                        text = "🔴 Punta Roja (VΩ): ${spec.redProbeInstruction}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextPrimary
                    )
                    Text(
                        text = "⚫ Punta Negra (COM): ${spec.blackProbeInstruction}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextPrimary
                    )
                    Text(
                        text = "⚠️ ${spec.powerWarning}",
                        style = MaterialTheme.typography.labelSmall,
                        color = AmberAccent,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            // 3. Live Toggle: "✅ Pieza Sana" vs "❌ Pieza Dañada"
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val healthySelected = !isDamaged
                val damagedSelected = isDamaged

                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onStateChange(false) }
                        .testTag("smd_healthy_btn_${spec.id.name.lowercase()}"),
                    shape = RoundedCornerShape(12.dp),
                    color = if (healthySelected) EmeraldAccent.copy(alpha = 0.22f) else SlateCardElevated,
                    border = BorderStroke(
                        width = if (healthySelected) 1.8.dp else 1.dp,
                        color = if (healthySelected) EmeraldAccent else SlateBorder
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = if (healthySelected) EmeraldAccent else TextSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "✅ Pieza Sana",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (healthySelected) EmeraldAccent else TextSecondary
                        )
                    }
                }

                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onStateChange(true) }
                        .testTag("smd_damaged_btn_${spec.id.name.lowercase()}"),
                    shape = RoundedCornerShape(12.dp),
                    color = if (damagedSelected) CoralError.copy(alpha = 0.22f) else SlateCardElevated,
                    border = BorderStroke(
                        width = if (damagedSelected) 1.8.dp else 1.dp,
                        color = if (damagedSelected) CoralError else SlateBorder
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = null,
                            tint = if (damagedSelected) CoralError else TextSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "❌ Pieza Dañada",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (damagedSelected) CoralError else TextSecondary
                        )
                    }
                }
            }

            // 4. Live Graphical Multimeter Synced Directly to Sana vs Dañada State
            LiveSmdProbeMultimeterBox(
                scale = spec.meterScale,
                reading = activeReading,
                statusBadge = activeBadge,
                explanation = activeExplanation,
                isDamagedState = isDamaged,
                isBeepActive = activeBeep
            )

            // 5. Beginner Visual Tip Footer
            HorizontalDivider(color = SlateBorder)
            Text(
                text = "💡 Truco visual para principiantes: ${spec.beginnerRecognitionTip}",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }
    }
}

@Composable
private fun LiveSmdProbeMultimeterBox(
    scale: MeterScaleType,
    reading: String,
    statusBadge: String,
    explanation: String,
    isDamagedState: Boolean,
    isBeepActive: Boolean
) {
    val accent by animateColorAsState(
        targetValue = if (isDamagedState) CoralError else EmeraldAccent,
        animationSpec = tween(220),
        label = "live_smd_meter_accent"
    )
    val dialAngle by animateFloatAsState(
        targetValue = scale.dialAngleDeg,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "live_smd_dial"
    )
    val beepAnim = rememberInfiniteTransition(label = "live_smd_beep")
    val beepWave by beepAnim.animateFloat(
        initialValue = 0.2f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(720, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "beep_wave"
    )
    val textMeasurer = rememberTextMeasurer()

    Surface(
        color = SlateBg,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.2.dp, accent.copy(alpha = 0.55f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Graphical Digital Multimeter (Canvas)
            Canvas(
                modifier = Modifier
                    .width(124.dp)
                    .height(154.dp)
                    .semantics {
                        contentDescription = "Multímetro en ${scale.label} marcando $reading ($statusBadge)"
                    }
            ) {
                val w = size.width
                val h = size.height

                // Outer body
                drawRoundRect(Color(0xFF1E293B), Offset(2f, 2f), Size(w - 4f, h - 4f), CornerRadius(16f, 16f))
                drawRoundRect(Color(0xFF334155), Offset(2f, 2f), Size(w - 4f, h - 4f), CornerRadius(16f, 16f), style = Stroke(2f))
                drawRoundRect(Color(0xFF0F172A), Offset(8f, 8f), Size(w - 16f, h - 16f), CornerRadius(10f, 10f))

                // LCD Screen
                val lcdTop = 14f
                val lcdH = h * 0.30f
                drawRoundRect(
                    color = if (isDamagedState) Color(0xFF2A1115) else Color(0xFF0A241D),
                    topLeft = Offset(14f, lcdTop),
                    size = Size(w - 28f, lcdH),
                    cornerRadius = CornerRadius(7f, 7f)
                )
                drawRoundRect(
                    color = accent.copy(alpha = 0.8f),
                    topLeft = Offset(14f, lcdTop),
                    size = Size(w - 28f, lcdH),
                    cornerRadius = CornerRadius(7f, 7f),
                    style = Stroke(1.6f)
                )

                val scaleTag = textMeasurer.measure(
                    text = scale.shortDialCode,
                    style = TextStyle(color = CyanAccent, fontSize = 8.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                )
                drawText(scaleTag, topLeft = Offset(19f, lcdTop + 4f))

                if (isBeepActive) {
                    val wc = Offset(w - 24f, lcdTop + 11f)
                    drawCircle(
                        color = accent.copy(alpha = (1f - beepWave) * 0.85f),
                        radius = 3.5f + beepWave * 8.5f,
                        center = wc,
                        style = Stroke(1.5f)
                    )
                    drawCircle(color = accent, radius = 2.4f, center = wc)
                }

                val digitRes = textMeasurer.measure(
                    text = reading,
                    style = TextStyle(
                        color = accent,
                        fontSize = if (reading.length > 7) 12.sp else 14.5.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.ExtraBold
                    )
                )
                drawText(
                    digitRes,
                    topLeft = Offset((w - digitRes.size.width) / 2f, lcdTop + lcdH - digitRes.size.height - 6f)
                )

                // Rotary Dial pointing to exact scale
                val dialCenter = Offset(w * 0.5f, h * 0.62f)
                val dialR = w * 0.19f
                MeterScaleType.entries.forEach { entry ->
                    val rad = entry.dialAngleDeg * (PI / 180.0)
                    val isSelected = entry == scale
                    val p1 = Offset(dialCenter.x + (dialR + 2f) * cos(rad).toFloat(), dialCenter.y + (dialR + 2f) * sin(rad).toFloat())
                    val p2 = Offset(dialCenter.x + (dialR + 8f) * cos(rad).toFloat(), dialCenter.y + (dialR + 8f) * sin(rad).toFloat())
                    drawLine(
                        color = if (isSelected) CyanAccent else Color(0xFF475569),
                        start = p1,
                        end = p2,
                        strokeWidth = if (isSelected) 3f else 1.6f,
                        cap = StrokeCap.Round
                    )
                }
                drawCircle(Color(0xFF1E293B), dialR, dialCenter)
                drawCircle(CyanAccent.copy(alpha = 0.7f), dialR, dialCenter, style = Stroke(2f))
                val ptrRad = dialAngle * (PI / 180.0)
                val tip = Offset(dialCenter.x + (dialR - 3f) * cos(ptrRad).toFloat(), dialCenter.y + (dialR - 3f) * sin(ptrRad).toFloat())
                val tail = Offset(dialCenter.x - (dialR * 0.4f) * cos(ptrRad).toFloat(), dialCenter.y - (dialR * 0.4f) * sin(ptrRad).toFloat())
                drawLine(CyanAccent, tail, tip, strokeWidth = 4f, cap = StrokeCap.Round)
                drawCircle(Color.White, 2.8f, tip)

                // Bottom COM (Black) and VΩ (Red) probe jacks
                val jy = h * 0.875f
                val comX = w * 0.36f
                val redX = w * 0.68f
                drawCircle(Color(0xFF94A3B8), 6f, Offset(comX, jy))
                drawCircle(Color(0xFF090D16), 3.6f, Offset(comX, jy))
                drawCircle(CoralError, 6f, Offset(redX, jy))
                drawCircle(Color(0xFF7F1D1D), 3.4f, Offset(redX, jy))
                val cPath = Path().apply {
                    moveTo(comX, jy + 4f)
                    lineTo(comX - 8f, h - 2f)
                }
                val rPath = Path().apply {
                    moveTo(redX, jy + 4f)
                    lineTo(redX + 8f, h - 2f)
                }
                drawPath(cPath, Color(0xFF64748B), style = Stroke(3.2f, cap = StrokeCap.Round))
                drawPath(rPath, CoralError, style = Stroke(3.2f, cap = StrokeCap.Round))
            }

            // Live Interpretation Panel
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    color = accent.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.6f))
                ) {
                    Text(
                        text = statusBadge,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = accent,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = reading,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = accent
                    )
                    if (isBeepActive) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(accent.copy(alpha = 0.22f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "🔊 BEEP",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = accent
                            )
                        }
                    }
                }

                Text(
                    text = "Escala: ${scale.label}",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 10.sp,
                    color = CyanAccent,
                    fontWeight = FontWeight.SemiBold
                )

                Text(
                    text = explanation,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextPrimary,
                    lineHeight = 16.sp
                )
            }
        }
    }
}

@Composable
fun rememberSmdDamagedStateMap() = remember {
    mutableStateMapOf<SmdPartId, Boolean>().apply {
        SmdIdentifierData.allParts.forEach { put(it.id, false) }
    }
}
