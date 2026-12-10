package com.qatan.quranoffline.studio.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp

/**
 * Colours that are drawn INSIDE the video frame preview. They deliberately never follow the app
 * theme, so the on-screen preview always matches the exported MP4 exactly.
 */
val VideoObsidian = Color(0xFF0A1013)
val VideoGold = Color(0xFFE5C158)
val VideoEmerald = Color(0xFF28A47B)
val VideoIvory = Color(0xFFF6F1E7)

/**
 * Palette of the studio user interface. It is filled from the theme the user picked in the
 * Al-Moshaf app (see AppBridge), mirroring the CSS variables --p/--pd/--ac/--bg/--bgc/--bgs/--tx/--tx2/--bd
 * of assets/css/app.css so the studio looks like every other section of the app.
 */
class StudioPalette(
    val dark: Boolean,
    val bg: Color,
    val surface: Color,
    val card: Color,
    val primary: Color,
    val primaryDeep: Color,
    val accent: Color,
    val text: Color,
    val muted: Color,
    val border: Color
) {
    val cardHigh: Color get() = lerp(card, border, 0.45f)
    val primaryContainer: Color get() = lerp(bg, primary, if (dark) 0.22f else 0.14f)
    val accentContainer: Color get() = lerp(bg, accent, if (dark) 0.22f else 0.18f)
    val accentDeep: Color get() = lerp(accent, Color.Black, 0.25f)
    val error: Color get() = if (dark) Color(0xFFE57373) else Color(0xFFB3261E)
    val errorContainer: Color get() = if (dark) Color(0xFF3B181A) else Color(0xFFFBE3E0)
}

object StudioTheme {
    @Volatile
    var palette: StudioPalette = forTheme("gold")
        private set

    fun apply(themeName: String?) {
        palette = forTheme(themeName)
    }

    /** Same names as `settings.theme` in the web app. Unknown names fall back to the default 'gold'. */
    fun forTheme(name: String?): StudioPalette = when ((name ?: "").trim().lowercase()) {
        "", "default", "light", "green" -> StudioPalette(
            false, Color(0xFFF0ECE4), Color(0xFFE8E2D6), Color(0xFFFFFDF7),
            Color(0xFF1A6B4A), Color(0xFF0D4A32), Color(0xFFD4A843),
            Color(0xFF1A1A2E), Color(0xFF555555), Color(0xFFD4C8B0)
        )
        "blue" -> StudioPalette(
            false, Color(0xFFEDF3FA), Color(0xFFDFEAF6), Color(0xFFFFFFFF),
            Color(0xFF2563A6), Color(0xFF163F6C), Color(0xFFD4A843),
            Color(0xFF142238), Color(0xFF506176), Color(0xFFC6D6E8)
        )
        "rose" -> StudioPalette(
            false, Color(0xFFFBF0F3), Color(0xFFF5DFE7), Color(0xFFFFFAFD),
            Color(0xFF9B4D68), Color(0xFF6F2945), Color(0xFFD4A843),
            Color(0xFF351B27), Color(0xFF735565), Color(0xFFE2C5D0)
        )
        "midnight" -> StudioPalette(
            true, Color(0xFF090D1B), Color(0xFF0E1426), Color(0xFF11182C),
            Color(0xFF647EEA), Color(0xFF29345F), Color(0xFFD4A843),
            Color(0xFFE8EDFF), Color(0xFFAEB9DC), Color(0xFF29365E)
        )
        "dark" -> StudioPalette(
            true, Color(0xFF0A0E13), Color(0xFF0D1318), Color(0xFF111820),
            Color(0xFF2D8F65), Color(0xFF1A6B4A), Color(0xFFD4A843),
            Color(0xFFE8E0D4), Color(0xFFA09888), Color(0xFF2A3544)
        )
        "sepia" -> StudioPalette(
            false, Color(0xFFF4ECD8), Color(0xFFEDE3C8), Color(0xFFFAF5E8),
            Color(0xFF8B6914), Color(0xFF6B5210), Color(0xFFC4961A),
            Color(0xFF3D3220), Color(0xFF6B5D4A), Color(0xFFD4C8A8)
        )
        else -> StudioPalette( // "gold" — the app's default theme
            false, Color(0xFFF6F0DF), Color(0xFFEEE2C2), Color(0xFFFFFAF0),
            Color(0xFF8A6518), Color(0xFF5E430D), Color(0xFFD4A843),
            Color(0xFF34270E), Color(0xFF6B5936), Color(0xFFD9C58F)
        )
    }
}

// The names below are the studio's original token names. They are now live properties that read
// the active palette, so every existing screen follows the app theme without being rewritten.
// "Gold" tokens are the primary (--p) role, "Emerald" tokens are the accent (--ac) role.
val ObsidianNight: Color get() = StudioTheme.palette.bg
val MidnightSlate: Color get() = StudioTheme.palette.surface
val ElevatedCard: Color get() = StudioTheme.palette.card
val ElevatedCardHigh: Color get() = StudioTheme.palette.cardHigh

val BurnishedGold: Color get() = StudioTheme.palette.primary
val DeepGold: Color get() = StudioTheme.palette.primaryDeep
val GoldContainer: Color get() = StudioTheme.palette.primaryContainer

val SanctuaryEmerald: Color get() = StudioTheme.palette.accent
val DeepEmerald: Color get() = StudioTheme.palette.accentDeep
val EmeraldContainer: Color get() = StudioTheme.palette.accentContainer

val WarmIvory: Color get() = StudioTheme.palette.text
val MutedSand: Color get() = StudioTheme.palette.muted
val HairlineBorder: Color get() = StudioTheme.palette.border
val SoftError: Color get() = StudioTheme.palette.error
val ErrorContainerDark: Color get() = StudioTheme.palette.errorContainer
