package com.qatan.quranoffline.studio.model

import androidx.annotation.DrawableRes
import androidx.annotation.FontRes
import com.qatan.quranoffline.R
import java.io.File

data class SurahInfo(
    val number: Int,
    val arabicName: String,
    val englishName: String,
    val ayahsCount: Int,
    val isMeccan: Boolean
)

data class Reciter(
    val id: String,
    val arabicName: String,
    val styleLabel: String,
    /** AlQuran.cloud / Islamic Network audio edition, e.g. "ar.alafasy". Unique per reciter. */
    val alQuranCloudSlug: String,
    val latinName: String = ""
)

data class QuickClipPreset(
    val id: String,
    val titleAr: String,
    val subtitleAr: String,
    val surahNumber: Int,
    val startAyah: Int,
    val endAyah: Int
)

data class AyahContent(
    val numberInSurah: Int,
    val globalNumber: Int,
    val arabicText: String,
    val tafsirArabic: String? = null,
    val englishTranslation: String? = null,
    val frenchTranslation: String? = null,
    val indonesianTranslation: String? = null,
    val audioFile: File? = null,
    val durationMs: Long = 0L
)

data class BackgroundPreset(
    val id: String,
    val titleAr: String,
    @DrawableRes val drawableResId: Int? = null,
    val gradientTopColor: Long = 0xFF0A1417,
    val gradientBottomColor: Long = 0xFF142A24
)

data class SlideImageItem(
    val id: String,
    val titleAr: String,
    @DrawableRes val drawableResId: Int? = null,
    val customFilePath: String? = null,
    val isVideo: Boolean = false,
    val thumbnailPath: String? = null,
    val videoDurationMs: Long = 0L
)

enum class BackgroundTransitionStyle(val labelAr: String) {
    CROSSFADE("تلاشي متداخل ناعم"),
    ZOOM_FADE("تقريب سينمائي وتلاشي"),
    SLIDE_LEFT("انزلاق لليسار"),
    SLIDE_RIGHT("انزلاق لليمين"),
    WIPE_VERTICAL("مسح عمودي"),
    RANDOM_MIX("تنويع تلقائي بين الانتقالات")
}

enum class SlideTimingMode(val labelAr: String) {
    SYNC_PER_AYAH("تبديل مع كل آية"),
    EVERY_4_SECONDS("كل ٤ ثوانٍ"),
    EVERY_6_SECONDS("كل ٦ ثوانٍ")
}

enum class WatermarkPosition(val labelAr: String) {
    TOP_START("أعلى اليمين"),
    TOP_CENTER("أعلى الوسط"),
    TOP_END("أعلى اليسار"),
    CENTER("الوسط"),
    BOTTOM_START("أسفل اليمين"),
    BOTTOM_CENTER("أسفل الوسط"),
    BOTTOM_END("أسفل اليسار")
}

enum class LogoAnimationStyle(val labelAr: String) {
    GLIDE_TO_OUTRO_CENTER("انتقال انسيابي لوسط الخاتمة"),
    PULSE_GLOW("نبض وإضاءة هادئة"),
    FLOAT_SMOOTH("طفو ناعم مستمر"),
    STATIC("ثابت بدون حركة")
}

enum class LogoShape(val labelAr: String) {
    ROUNDED("حواف دائرية"),
    CIRCLE("دائري كامل"),
    ORIGINAL("الشكل الأصلي")
}

enum class TranslationMode(val labelAr: String) {
    NONE("بدون ترجمة"),
    ARABIC_TAFSIR("التفسير المختصر (عربي)"),
    ENGLISH_PICKTHALL("English — Pickthall"),
    DUAL_ARABIC_ENGLISH("التفسير المختصر + Pickthall"),
    INDONESIAN("Bahasa Indonesia — Kemenag")
}

enum class WordHighlightMode(val labelAr: String) {
    WORD_BY_WORD_GOLD("تمييز الكلمات المتلوة بالذهبي"),
    ACTIVE_WORD_SPOTLIGHT("إضاءة الكلمة الحالية"),
    NONE("نص موحد بدون تمييز")
}

enum class AudioReverbPreset(val labelAr: String) {
    NONE("صوت نقي مباشر"),
    SOFT_MOSQUE("صدى مسجد هادئ"),
    GRAND_HALL("صدى الحرم الواسع")
}

enum class VideoColorFilter(val labelAr: String) {
    NATURAL("ألوان طبيعية"),
    GOLDEN_WARM("دفء ذهبي سينمائي"),
    CINEMATIC_MOODY("تباين درامي عميق"),
    EMERALD_SERENITY("لمسة زمردية هادئة"),
    MONOCHROME_NOIR("كلاسيكي أبيض وأسود")
}

enum class BackgroundMotionMode(val labelAr: String) {
    KEN_BURNS_ZOOM("تقريب بطيء (Ken Burns)"),
    SLOW_PAN("تحريك أفقي ناعم"),
    STATIC("خلفية ثابتة")
}

enum class TextAnimationStyle(val labelAr: String) {
    FADE_GLOW("تلاشي وإضاءة ذهبية"),
    SLIDE_UP("صعود هادئ"),
    SCALE_REVEAL("تكبير ناعم"),
    STEADY_CALLIGRAPHY("ثابت كلاسيكي")
}

enum class VideoAspectRatio(
    val labelAr: String,
    val shortLabel: String,
    val width720: Int,
    val height720: Int,
    val width1080: Int,
    val height1080: Int,
    val previewRatio: Float
) {
    VERTICAL_9_16("شورتس / ريلز (9:16)", "9:16", 720, 1280, 1080, 1920, 9f / 16f),
    SQUARE_1_1("مربع إنستغرام (1:1)", "1:1", 720, 720, 1080, 1080, 1f),
    LANDSCAPE_16_9("يوتيوب عريض (16:9)", "16:9", 1280, 720, 1920, 1080, 16f / 9f)
}

enum class ExportQuality(val labelAr: String, val bitrateBps: Int, val is1080p: Boolean) {
    HD_720("HD 720p (سريع)", 4_000_000, false),
    FULL_HD_1080("Full HD 1080p (فائق)", 7_200_000, true)
}

enum class QuranFontChoice(val labelAr: String, @FontRes val fontResId: Int) {
    AMIRI("الأميري (نسخ)", R.font.amiri),
    SCHEHERAZADE("شهرزاد (مصحفي)", R.font.scheherazade_new),
    REEM_KUFI("ريم كوفي", R.font.reem_kufi),
    CAIRO("القاهرة (عصري)", R.font.cairo)
}

enum class TextColorTheme(
    val labelAr: String,
    val primaryArgb: Int,
    val accentArgb: Int,
    val secondaryArgb: Int
) {
    IVORY_GOLD("عاجي وذهبي", 0xFFFAF6EE.toInt(), 0xFFE5C158.toInt(), 0xFFDADEE0.toInt()),
    PURE_GOLD("ذهبي ملكي", 0xFFF7DF94.toInt(), 0xFFFFEBA8.toInt(), 0xFFE5D8B8.toInt()),
    EMERALD_PEARL("لؤلؤي وزمردي", 0xFFF4FAF7.toInt(), 0xFF3FD1A0.toInt(), 0xFFCDE3DA.toInt()),
    MOONLIGHT_SILVER("فضي ليلي", 0xFFF2F6FA.toInt(), 0xFF9AC8F5.toInt(), 0xFFCBD6E2.toInt()),
    ROSE_AMBER("وردي دافئ", 0xFFFCF3F0.toInt(), 0xFFF2A78D.toInt(), 0xFFE2D3CE.toInt()),
    CRISP_WHITE("أبيض ناصع", 0xFFFFFFFF.toInt(), 0xFFE2E8EC.toInt(), 0xFFD0D7DC.toInt())
}

enum class ScrimTint(val labelAr: String, val rgbColor: Int) {
    OBSIDIAN("أسود عميق", 0x060B0E),
    EMERALD_DARK("زمردي داكن", 0x061913),
    MIDNIGHT_BLUE("كحلي ليلي", 0x070E1D),
    WARM_SEPIA("بني دافئ", 0x171009)
}

enum class ParticleStyle(val labelAr: String) {
    GOLDEN_DUST("ذرات نورانية"),
    SOFT_BOKEH("دوائر بوكيه"),
    TWINKLE_STARS("نجوم متلألئة"),
    NONE("بدون جزيئات")
}

enum class WaveformStyle(val labelAr: String) {
    CLASSIC_BARS("أعمدة متناغمة"),
    CIRCULAR_HALO("هالة ذهبية"),
    MINIMAL_LINE("شريط تقدم فقط"),
    NONE("إخفاء")
}

enum class FrameBorderStyle(val labelAr: String) {
    GOLD_CORNERS("زخرفة زوايا مذهبة"),
    DOUBLE_ROYAL("إطار مزدوج فاخر"),
    THIN_LINE("إطار رفيع"),
    NONE("بدون إطار")
}

enum class AmbientSoundPreset(val labelAr: String) {
    NONE("بدون مؤثرات"),
    SOFT_RAIN("مطر هادئ"),
    NIGHT_BREEZE("نسيم الليل"),
    OCEAN_WAVES("أمواج هادئة"),
    FLOWING_RIVER("خرير نهر هادئ")
}

enum class AyahGapMode(val labelAr: String, val gapMs: Long, val crossfadeMs: Long) {
    SEAMLESS("تلاوة متصلة (بدون تقطيع)", 35L, 75L),
    NATURAL("تنفس طبيعي قصير", 140L, 45L),
    REFLECTIVE("وقفة تدبر واضحة", 380L, 30L)
}

enum class AyahBracketStyle(val labelAr: String) {
    ORNATE("زخرفية ﴿١﴾"),
    SIMPLE("بسيطة (١)"),
    HIDDEN("بدون رقم")
}

data class StudioStyleTemplate(
    val id: String,
    val titleAr: String,
    val subtitleAr: String,
    val fontChoice: QuranFontChoice,
    val colorTheme: TextColorTheme,
    val scrimTint: ScrimTint,
    val frameStyle: FrameBorderStyle,
    val particleStyle: ParticleStyle,
    val waveformStyle: WaveformStyle,
    val ambientSound: AmbientSoundPreset,
    val backgroundPresetId: String
)

data class BrandingConfig(
    val channelName: String = "",
    val brandTagline: String = "",
    val logoPath: String? = null,
    val watermarkPosition: WatermarkPosition = WatermarkPosition.BOTTOM_CENTER,
    val watermarkOpacity: Float = 0.90f,
    val watermarkSizeRatio: Float = 0.16f,
    val watermarkOffsetX: Float = 0f,
    val watermarkOffsetY: Float = 0f,
    val logoShape: LogoShape = LogoShape.ROUNDED,
    val logoGlowBorder: Boolean = true,
    val logoAnimationStyle: LogoAnimationStyle = LogoAnimationStyle.GLIDE_TO_OUTRO_CENTER,
    val showChannelBadge: Boolean = true
)

data class VideoConfig(
    val surah: SurahInfo,
    val startAyah: Int,
    val endAyah: Int,
    val reciter: Reciter,
    val backgroundPresetId: String = "mosque_night",
    val customBackgroundPath: String? = null,
    val customBackgroundIsVideo: Boolean = false,
    val slideshowImages: List<SlideImageItem> = emptyList(),
    val transitionStyle: BackgroundTransitionStyle = BackgroundTransitionStyle.CROSSFADE,
    val slideTimingMode: SlideTimingMode = SlideTimingMode.SYNC_PER_AYAH,
    val transitionDurationMs: Long = 750L,
    val videoColorFilter: VideoColorFilter = VideoColorFilter.NATURAL,
    val backgroundMotion: BackgroundMotionMode = BackgroundMotionMode.KEN_BURNS_ZOOM,
    val videoSlidePlaybackSpeed: Float = 1.0f,
    val overlayDarkness: Float = 0.50f,
    val scrimTint: ScrimTint = ScrimTint.OBSIDIAN,
    val fontScale: Float = 1.0f,
    val lineSpacingMultiplier: Float = 1.24f,
    val textVerticalOffset: Float = 0f,
    val textGlowIntensity: Float = 0.70f,
    val textBoxBackdropAlpha: Float = 0f,
    val ayahBracketStyle: AyahBracketStyle = AyahBracketStyle.ORNATE,
    val wordHighlightMode: WordHighlightMode = WordHighlightMode.WORD_BY_WORD_GOLD,
    val showSurahHeader: Boolean = true,
    val customTopTag: String = "",
    val showBasmala: Boolean = true,
    val translationMode: TranslationMode = TranslationMode.ARABIC_TAFSIR,
    val animationStyle: TextAnimationStyle = TextAnimationStyle.FADE_GLOW,
    val aspectRatio: VideoAspectRatio = VideoAspectRatio.VERTICAL_9_16,
    val exportQuality: ExportQuality = ExportQuality.HD_720,
    val exportFps: Int = 30,
    val fontChoice: QuranFontChoice = QuranFontChoice.AMIRI,
    val colorTheme: TextColorTheme = TextColorTheme.IVORY_GOLD,
    val waveformStyle: WaveformStyle = WaveformStyle.CLASSIC_BARS,
    val frameStyle: FrameBorderStyle = FrameBorderStyle.GOLD_CORNERS,
    val particleStyle: ParticleStyle = ParticleStyle.GOLDEN_DUST,
    val ambientSound: AmbientSoundPreset = AmbientSoundPreset.NONE,
    val ambientVolume: Float = 0.16f,
    val audioReverb: AudioReverbPreset = AudioReverbPreset.SOFT_MOSQUE,
    val ayahGapMode: AyahGapMode = AyahGapMode.SEAMLESS,
    val includeIntro: Boolean = false,
    val includeOutro: Boolean = true,
    val showOutroSadaqa: Boolean = true,
    val animateLogoToOutro: Boolean = true,
    val outroLogoPosition: WatermarkPosition = WatermarkPosition.TOP_CENTER,
    val outroSadaqaPosition: WatermarkPosition = WatermarkPosition.TOP_CENTER,
    val outroLogoAnimation: LogoAnimationStyle = LogoAnimationStyle.GLIDE_TO_OUTRO_CENTER,
    val outroCallToAction: String = "",
    val showSafeZonesGuide: Boolean = false
)

data class ExportedShort(
    val id: String,
    val filePath: String,
    val title: String,
    val surahName: String,
    val ayahRange: String,
    val reciterName: String,
    val durationMs: Long,
    val createdAtMs: Long,
    val fileSizeBytes: Long,
    val aspectRatioLabel: String = "9:16"
)

sealed interface ExportProgressState {
    data object Idle : ExportProgressState
    data class PreparingMedia(val stepLabel: String, val current: Int, val total: Int) : ExportProgressState
    data class RenderingVideo(val progress: Float, val currentFrame: Int, val totalFrames: Int) : ExportProgressState
    data object FinalizingMux : ExportProgressState
    data class Completed(val exportedShort: ExportedShort) : ExportProgressState
    data class Failed(val message: String) : ExportProgressState
}
