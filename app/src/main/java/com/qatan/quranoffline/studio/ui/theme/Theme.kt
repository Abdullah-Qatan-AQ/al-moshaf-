package com.qatan.quranoffline.studio.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

private val StudioColorScheme = darkColorScheme(
    primary = BurnishedGold,
    onPrimary = ObsidianNight,
    primaryContainer = GoldContainer,
    onPrimaryContainer = BurnishedGold,
    secondary = SanctuaryEmerald,
    onSecondary = ObsidianNight,
    secondaryContainer = EmeraldContainer,
    onSecondaryContainer = SanctuaryEmerald,
    tertiary = DeepGold,
    onTertiary = WarmIvory,
    background = ObsidianNight,
    onBackground = WarmIvory,
    surface = MidnightSlate,
    onSurface = WarmIvory,
    surfaceVariant = ElevatedCard,
    onSurfaceVariant = MutedSand,
    surfaceContainerLow = MidnightSlate,
    surfaceContainer = ElevatedCard,
    surfaceContainerHigh = ElevatedCardHigh,
    outline = HairlineBorder,
    outlineVariant = HairlineBorder.copy(alpha = 0.6f),
    error = SoftError,
    onError = ObsidianNight,
    errorContainer = ErrorContainerDark,
    onErrorContainer = SoftError
)

private val StudioShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun TilawahShortsTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = StudioColorScheme,
        typography = AppTypography,
        shapes = StudioShapes,
        content = content
    )
}
