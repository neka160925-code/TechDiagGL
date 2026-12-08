package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.LabCodeBg
import com.example.ui.theme.LabCodeBorder
import com.example.ui.theme.SlateBg
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateCard
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.launch

@Composable
fun PrecisionLabSplashScreen(
    modifier: Modifier = Modifier
) {
    val contentAlpha = remember { Animatable(0f) }
    val traceProgress = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        launch {
            contentAlpha.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing)
            )
        }
        launch {
            traceProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 950, easing = LinearEasing)
            )
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(SlateBg),
        contentAlignment = Alignment.Center
    ) {
        // Grilla sutil de osciloscopio en fondo
        Canvas(modifier = Modifier.fillMaxSize()) {
            val step = 36.dp.toPx()
            var x = 0f
            while (x < size.width) {
                drawLine(
                    color = SlateBorder.copy(alpha = 0.25f),
                    start = Offset(x, 0f),
                    end = Offset(x, size.height),
                    strokeWidth = 1f
                )
                x += step
            }
            var y = 0f
            while (y < size.height) {
                drawLine(
                    color = SlateBorder.copy(alpha = 0.25f),
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1f
                )
                y += step
            }
        }

        Column(
            modifier = Modifier
                .alpha(contentAlpha.value)
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Emblema vectorial microchip + trazo de osciloscopio
            Canvas(modifier = Modifier.size(104.dp)) {
                val w = size.width
                val h = size.height
                val pinLen = w * 0.11f
                val pinW = w * 0.055f
                val bodyLeft = w * 0.22f
                val bodyTop = h * 0.22f
                val bodySize = w * 0.56f

                // Pines en los 4 lados
                val offsets = listOf(0.32f, 0.44f, 0.56f, 0.68f)
                offsets.forEach { r ->
                    val cx = w * r
                    val cy = h * r
                    // Top & Bottom
                    drawRect(CyanAccent, Offset(cx - pinW / 2, bodyTop - pinLen), Size(pinW, pinLen))
                    drawRect(CyanAccent, Offset(cx - pinW / 2, bodyTop + bodySize), Size(pinW, pinLen))
                    // Left & Right
                    drawRect(CyanAccent, Offset(bodyLeft - pinLen, cy - pinW / 2), Size(pinLen, pinW))
                    drawRect(CyanAccent, Offset(bodyLeft + bodySize, cy - pinW / 2), Size(pinLen, pinW))
                }

                // Cuerpo del integrado
                drawRoundRect(
                    color = SlateCard,
                    topLeft = Offset(bodyLeft, bodyTop),
                    size = Size(bodySize, bodySize),
                    cornerRadius = CornerRadius(12f, 12f)
                )
                drawRoundRect(
                    color = CyanAccent,
                    topLeft = Offset(bodyLeft, bodyTop),
                    size = Size(bodySize, bodySize),
                    cornerRadius = CornerRadius(12f, 12f),
                    style = Stroke(width = 3.5f)
                )

                // Cavidad interna
                val diePad = w * 0.07f
                val dieLeft = bodyLeft + diePad
                val dieTop = bodyTop + diePad
                val dieSize = bodySize - diePad * 2
                drawRoundRect(
                    color = SlateBg,
                    topLeft = Offset(dieLeft, dieTop),
                    size = Size(dieSize, dieSize),
                    cornerRadius = CornerRadius(8f, 8f)
                )

                // Pin 1 marker
                drawCircle(
                    color = AmberAccent,
                    radius = 3.2f,
                    center = Offset(dieLeft + 10f, dieTop + 10f)
                )

                // Trazo animado de osciloscopio
                val midY = h * 0.52f
                val fullPath = Path().apply {
                    moveTo(dieLeft + dieSize * 0.05f, midY)
                    lineTo(dieLeft + dieSize * 0.22f, midY)
                    lineTo(dieLeft + dieSize * 0.30f, midY + dieSize * 0.14f)
                    lineTo(dieLeft + dieSize * 0.44f, midY - dieSize * 0.30f)
                    lineTo(dieLeft + dieSize * 0.56f, midY + dieSize * 0.24f)
                    lineTo(dieLeft + dieSize * 0.67f, midY - dieSize * 0.14f)
                    lineTo(dieLeft + dieSize * 0.75f, midY)
                    lineTo(dieLeft + dieSize * 0.95f, midY)
                }
                val measure = PathMeasure()
                measure.setPath(fullPath, false)
                val animatedPath = Path()
                measure.getSegment(0f, measure.length * traceProgress.value, animatedPath, true)
                drawPath(
                    path = animatedPath,
                    color = EmeraldAccent,
                    style = Stroke(width = 4.8f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }

            Spacer(Modifier.height(20.dp))

            Text(
                text = "TechDiagGL",
                style = MaterialTheme.typography.displaySmall,
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(6.dp))

            Surface(
                color = LabCodeBg,
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, LabCodeBorder)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "PRECISION HARDWARE LAB",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = CyanAccent,
                        letterSpacing = 1.1.sp
                    )
                    Text(
                        text = "•",
                        color = EmeraldAccent,
                        fontSize = 11.sp
                    )
                    Text(
                        text = "AI + OFFLINE",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        color = EmeraldAccent
                    )
                }
            }

            Spacer(Modifier.height(22.dp))

            LinearProgressIndicator(
                progress = { traceProgress.value },
                modifier = Modifier
                    .width(190.dp)
                    .height(3.dp),
                color = CyanAccent,
                trackColor = SlateCard
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = "Inicializando instrumentos...",
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
                color = TextSecondary
            )
        }
    }
}
