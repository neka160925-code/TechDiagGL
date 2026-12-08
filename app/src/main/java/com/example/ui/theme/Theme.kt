package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val PrecisionLabColorScheme = darkColorScheme(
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
    outlineVariant = LabCodeBorder,
    error = CoralError,
    onError = TextPrimary
)

val TechDiagShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(20.dp)
)

@Composable
fun TechDiagGLTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = PrecisionLabColorScheme,
        typography = TechDiagTypography,
        shapes = TechDiagShapes,
        content = content
    )
}
