package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val DarkTechSlateScheme = darkColorScheme(
    primary = CyanAccent,
    onPrimary = SlateBg,
    primaryContainer = CyanMuted,
    onPrimaryContainer = TextPrimary,
    secondary = EmeraldAccent,
    onSecondary = SlateBg,
    secondaryContainer = EmeraldMuted,
    onSecondaryContainer = TextPrimary,
    tertiary = AmberAccent,
    onTertiary = SlateBg,
    tertiaryContainer = AmberMuted,
    onTertiaryContainer = TextPrimary,
    background = SlateBg,
    onBackground = TextPrimary,
    surface = SlateSurface,
    onSurface = TextPrimary,
    surfaceVariant = SlateCard,
    onSurfaceVariant = TextSecondary,
    surfaceContainer = SlateCard,
    surfaceContainerHigh = SlateCardElevated,
    outline = SlateBorder,
    outlineVariant = SlateBorder.copy(alpha = 0.5f),
    error = CoralError,
    onError = TextPrimary
)

val TechDiagShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun TechDiagGLTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = DarkTechSlateScheme,
        typography = TechDiagTypography,
        shapes = TechDiagShapes,
        content = content
    )
}
