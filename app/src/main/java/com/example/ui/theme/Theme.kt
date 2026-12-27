package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val AureonColorScheme = darkColorScheme(
    primary = ChampagneGold,
    onPrimary = ObsidianBlack,
    primaryContainer = ChampagneGoldContainer,
    onPrimaryContainer = ChampagneGoldLight,
    secondary = IvoryMuted,
    onSecondary = ObsidianBlack,
    secondaryContainer = ObsidianElevated,
    onSecondaryContainer = WarmIvory,
    tertiary = ChampagneGoldLight,
    onTertiary = ObsidianBlack,
    background = ObsidianBlack,
    onBackground = WarmIvory,
    surface = ObsidianCharcoal,
    onSurface = WarmIvory,
    surfaceVariant = ObsidianElevated,
    onSurfaceVariant = NeutralGrey,
    surfaceContainerLowest = ObsidianBlack,
    surfaceContainerLow = ObsidianCharcoal,
    surfaceContainer = ObsidianElevated,
    surfaceContainerHigh = ObsidianSurfaceHighest,
    surfaceContainerHighest = Color(0xFF2D2D36),
    outline = HairlineBorder,
    outlineVariant = HairlineGold,
    error = StatusDanger,
    onError = ObsidianBlack,
    errorContainer = StatusDangerBg,
    onErrorContainer = StatusDanger,
)

val AureonShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

@Composable
fun AureonTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = AureonColorScheme,
        typography = AureonTypography,
        shapes = AureonShapes,
        content = content
    )
}
