package com.qatan.quranoffline.studio

import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import com.qatan.quranoffline.studio.model.TranslationMode
import com.qatan.quranoffline.studio.ui.theme.StudioTheme
import java.util.Locale

/**
 * Hand-over from the Al-Moshaf web app to the native studio: interface language, colour theme and an
 * optional deep link (surah / ayah range / section). Values are also persisted so that the studio
 * keeps the right language and colours if Android recreates the process while it is open.
 */
object AppBridge {
    const val EXTRA_LANG = "lang"
    const val EXTRA_THEME = "theme"
    const val EXTRA_SURAH = "surah"
    const val EXTRA_FROM_AYAH = "fromAyah"
    const val EXTRA_TO_AYAH = "toAyah"
    const val EXTRA_SECTION = "section"
    private const val PREFS = "studio_bridge"

    @Volatile var lang: String = "ar"
        private set
    @Volatile var themeName: String = "gold"
        private set
    @Volatile var startSurah: Int = 0
        private set
    @Volatile var startFromAyah: Int = 0
        private set
    @Volatile var startToAyah: Int = 0
        private set
    @Volatile var startSection: String? = null
        private set

    /** Arabic UI is right-to-left; English and Indonesian are left-to-right. */
    /** The studio's own interface text is Arabic-only for now, so its layout is always right-to-left;
     *  the app language still drives the default translation layer and number/locale formatting. */
    val isRtl: Boolean get() = true

    private fun cleanLang(value: String?): String = when (value?.trim()?.lowercase()) {
        "en" -> "en"
        "id", "in" -> "id"
        else -> "ar"
    }

    /** Called by the Capacitor plugin right before the studio Activity is started. */
    fun remember(context: Context, intent: Intent) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString(EXTRA_LANG, cleanLang(intent.getStringExtra(EXTRA_LANG)))
            .putString(EXTRA_THEME, intent.getStringExtra(EXTRA_THEME) ?: "gold")
            .apply()
    }

    /** Reads language/theme (intent first, then the persisted copy) and activates the palette. */
    fun configure(context: Context, intent: Intent?) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        lang = cleanLang(intent?.getStringExtra(EXTRA_LANG) ?: prefs.getString(EXTRA_LANG, "ar"))
        themeName = intent?.getStringExtra(EXTRA_THEME) ?: prefs.getString(EXTRA_THEME, "gold") ?: "gold"
        startSurah = intent?.getIntExtra(EXTRA_SURAH, 0) ?: 0
        startFromAyah = intent?.getIntExtra(EXTRA_FROM_AYAH, 0) ?: 0
        startToAyah = intent?.getIntExtra(EXTRA_TO_AYAH, 0) ?: 0
        startSection = intent?.getStringExtra(EXTRA_SECTION)
        StudioTheme.apply(themeName)
    }

    /** Wraps the Activity context so Android resources follow the app language, not the phone's. */
    fun localized(base: Context): Context {
        val saved = base.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(EXTRA_LANG, "ar")
        val locale = Locale(cleanLang(saved))
        Locale.setDefault(locale)
        val config = Configuration(base.resources.configuration)
        config.setLocale(locale)
        config.setLayoutDirection(locale)
        return base.createConfigurationContext(config)
    }

    fun initialRoute(): String = when (startSection) {
        "branding" -> "branding"
        "library" -> "library"
        "licenses" -> "licenses"
        else -> "studio"
    }

    /** Default text under the Arabic verse when the user has not chosen one yet. */
    fun defaultTranslationMode(): TranslationMode = when (lang) {
        "en" -> TranslationMode.ENGLISH_PICKTHALL
        "id" -> TranslationMode.INDONESIAN
        else -> TranslationMode.ARABIC_TAFSIR
    }
}
