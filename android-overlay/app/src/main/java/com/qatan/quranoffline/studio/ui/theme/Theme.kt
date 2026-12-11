package com.qatan.quranoffline.studio.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val StudioShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

/** Builds the Material colour scheme from the palette chosen in the Al-Moshaf app. */
@Composable
fun TilawahShortsTheme(
    content: @Composable () -> Unit
) {
    val p = StudioTheme.palette
    val onPrimaryColor = if (p.dark) p.bg else Color.White
    val scheme = if (p.dark) {
        darkColorScheme(
            primary = p.primary, onPrimary = onPrimaryColor,
            primaryContainer = p.primaryContainer, onPrimaryContainer = p.primary,
            secondary = p.accent, onSecondary = p.bg,
            secondaryContainer = p.accentContainer, onSecondaryContainer = p.accent,
            tertiary = p.primaryDeep, onTertiary = p.text,
            background = p.bg, onBackground = p.text,
            surface = p.surface, onSurface = p.text,
            surfaceVariant = p.card, onSurfaceVariant = p.muted,
            surfaceContainerLow = p.surface, surfaceContainer = p.card, surfaceContainerHigh = p.cardHigh,
            outline = p.border, outlineVariant = p.border.copy(alpha = 0.6f),
            error = p.error, onError = p.bg, errorContainer = p.errorContainer, onErrorContainer = p.error
        )
    } else {
        lightColorScheme(
            primary = p.primary, onPrimary = onPrimaryColor,
            primaryContainer = p.primaryContainer, onPrimaryContainer = p.primaryDeep,
            secondary = p.accent, onSecondary = p.text,
            secondaryContainer = p.accentContainer, onSecondaryContainer = p.text,
            tertiary = p.primaryDeep, onTertiary = Color.White,
            background = p.bg, onBackground = p.text,
            surface = p.surface, onSurface = p.text,
            surfaceVariant = p.card, onSurfaceVariant = p.muted,
            surfaceContainerLow = p.surface, surfaceContainer = p.card, surfaceContainerHigh = p.cardHigh,
            outline = p.border, outlineVariant = p.border.copy(alpha = 0.6f),
            error = p.error, onError = Color.White, errorContainer = p.errorContainer, onErrorContainer = p.error
        )
    }
    MaterialTheme(
        colorScheme = scheme,
        typography = AppTypography,
        shapes = StudioShapes,
        content = content
    )
}
