package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val AtcDarkColorScheme = darkColorScheme(
    primary = PhosphorMint,
    onPrimary = RadarObsidian,
    primaryContainer = PhosphorMintDim,
    onPrimaryContainer = PhosphorMint,
    secondary = TelemetryCyan,
    onSecondary = RadarObsidian,
    secondaryContainer = TelemetryCyanDim,
    onSecondaryContainer = TelemetryCyan,
    tertiary = CautionAmber,
    onTertiary = RadarObsidian,
    tertiaryContainer = CautionAmberDim,
    onTertiaryContainer = CautionAmber,
    error = ConflictRed,
    onError = TextPrimary,
    errorContainer = ConflictRedDim,
    onErrorContainer = ConflictRed,
    background = RadarObsidian,
    onBackground = TextPrimary,
    surface = RadarSurface,
    onSurface = TextPrimary,
    surfaceVariant = RadarSurfaceHigh,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = RadarObsidian,
    surfaceContainerLow = RadarSurface,
    surfaceContainer = RadarSurfaceHigh,
    surfaceContainerHigh = RadarSurfaceHighest,
    outline = RadarOutline,
    outlineVariant = RadarOutline
)

val AtcShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun AtcTurgenTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = AtcDarkColorScheme,
        typography = AppTypography,
        shapes = AtcShapes,
        content = content
    )
}
