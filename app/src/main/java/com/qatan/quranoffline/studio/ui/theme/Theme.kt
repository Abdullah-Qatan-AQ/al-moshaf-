package com.qatan.quranoffline.studio.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val MushafColorScheme = lightColorScheme(
    primary = SanctuaryEmerald,
    onPrimary = WarmIvory,
    primaryContainer = EmeraldContainer,
    onPrimaryContainer = DeepEmerald,
    secondary = BurnishedGold,
    onSecondary = WarmIvory,
    secondaryContainer = GoldContainer,
    onSecondaryContainer = DeepGold,
    tertiary = DeepGold,
    onTertiary = WarmIvory,
    background = MushafBackground,
    onBackground = MushafText,
    surface = MidnightSlate,
    onSurface = MushafText,
    surfaceVariant = ElevatedCardHigh,
    onSurfaceVariant = MutedSand,
    surfaceContainerLow = MidnightSlate,
    surfaceContainer = ElevatedCard,
    surfaceContainerHigh = ElevatedCardHigh,
    outline = HairlineBorder,
    outlineVariant = HairlineBorder.copy(alpha = 0.6f),
    error = SoftError,
    onError = WarmIvory,
    errorContainer = ErrorContainerDark,
    onErrorContainer = SoftError
)

private val MushafShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(26.dp)
)

@Composable
fun TilawahShortsTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = MushafColorScheme,
        typography = AppTypography,
        shapes = MushafShapes,
        content = content
    )
}
