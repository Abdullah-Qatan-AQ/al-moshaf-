package com.qatan.quranoffline.studio.data

import android.content.Context
import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
import android.net.Uri
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.qatan.quranoffline.studio.AppBridge
import com.qatan.quranoffline.studio.model.AmbientSoundPreset
import com.qatan.quranoffline.studio.model.AudioReverbPreset
import com.qatan.quranoffline.studio.model.AyahBracketStyle
import com.qatan.quranoffline.studio.model.AyahGapMode
import com.qatan.quranoffline.studio.model.BackgroundMotionMode
import com.qatan.quranoffline.studio.model.BackgroundTransitionStyle
import com.qatan.quranoffline.studio.model.BrandingConfig
import com.qatan.quranoffline.studio.model.ExportQuality
import com.qatan.quranoffline.studio.model.ExportedShort
import com.qatan.quranoffline.studio.model.FrameBorderStyle
import com.qatan.quranoffline.studio.model.LogoAnimationStyle
import com.qatan.quranoffline.studio.model.LogoShape
import com.qatan.quranoffline.studio.model.ParticleStyle
import com.qatan.quranoffline.studio.model.QuranFontChoice
import com.qatan.quranoffline.studio.model.ScrimTint
import com.qatan.quranoffline.studio.model.SlideImageItem
import com.qatan.quranoffline.studio.model.SlideTimingMode
import com.qatan.quranoffline.studio.model.TextAnimationStyle
import com.qatan.quranoffline.studio.model.TextColorTheme
import com.qatan.quranoffline.studio.model.TranslationMode
import com.qatan.quranoffline.studio.model.VideoAspectRatio
import com.qatan.quranoffline.studio.model.VideoColorFilter
import com.qatan.quranoffline.studio.model.WatermarkPosition
import com.qatan.quranoffline.studio.model.WaveformStyle
import com.qatan.quranoffline.studio.model.WordHighlightMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream

private val Context.studioDataStore: DataStore<Preferences> by preferencesDataStore(name = "tilawah_studio_prefs")

data class PersistedMediaInfo(
    val filePath: String,
    val isVideo: Boolean,
    val thumbnailPath: String? = null,
    val videoDurationMs: Long = 0L
)

class BrandingPreferencesRepository(private val context: Context) {

    private object Keys {
        val CHANNEL_NAME = stringPreferencesKey("channel_name")
        val BRAND_TAGLINE = stringPreferencesKey("brand_tagline")
        val LOGO_PATH = stringPreferencesKey("logo_path")
        val WATERMARK_POS = stringPreferencesKey("watermark_pos")
        val WATERMARK_OPACITY = floatPreferencesKey("watermark_opacity")
        val WATERMARK_SIZE = floatPreferencesKey("watermark_size")
        val WATERMARK_OFFSET_X = floatPreferencesKey("watermark_offset_x")
        val WATERMARK_OFFSET_Y = floatPreferencesKey("watermark_offset_y")
        val LOGO_SHAPE = stringPreferencesKey("logo_shape")
        val LOGO_GLOW_BORDER = booleanPreferencesKey("logo_glow_border")
        val LOGO_ANIM_STYLE = stringPreferencesKey("logo_anim_style")
        val SHOW_CHANNEL_BADGE = booleanPreferencesKey("show_channel_badge")

        val RECITER_ID = stringPreferencesKey("reciter_id")
        val BG_PRESET_ID = stringPreferencesKey("bg_preset_id")
        val CUSTOM_BG_PATH = stringPreferencesKey("custom_bg_path")
        val CUSTOM_BG_IS_VIDEO = booleanPreferencesKey("custom_bg_is_video")
        val SLIDESHOW_JSON = stringPreferencesKey("slideshow_json")
        val TRANSITION_STYLE = stringPreferencesKey("transition_style")
        val SLIDE_TIMING_MODE = stringPreferencesKey("slide_timing_mode")
        val TRANSITION_DURATION_MS = longPreferencesKey("transition_duration_ms")
        val VIDEO_COLOR_FILTER = stringPreferencesKey("video_color_filter")
        val BACKGROUND_MOTION = stringPreferencesKey("background_motion")
        val VIDEO_SLIDE_SPEED = floatPreferencesKey("video_slide_speed")
        val OVERLAY_DARKNESS = floatPreferencesKey("overlay_darkness")
        val SCRIM_TINT = stringPreferencesKey("scrim_tint")
        val FONT_SCALE = floatPreferencesKey("font_scale")
        val LINE_SPACING = floatPreferencesKey("line_spacing")
        val TEXT_VERTICAL_OFFSET = floatPreferencesKey("text_vertical_offset")
        val TEXT_GLOW_INTENSITY = floatPreferencesKey("text_glow_intensity")
        val TEXT_BOX_BACKDROP_ALPHA = floatPreferencesKey("text_box_backdrop_alpha")
        val AYAH_BRACKET_STYLE = stringPreferencesKey("ayah_bracket_style")
        val WORD_HIGHLIGHT_MODE = stringPreferencesKey("word_highlight_mode")
        val SHOW_SURAH_HEADER = booleanPreferencesKey("show_surah_header")
        val CUSTOM_TOP_TAG = stringPreferencesKey("custom_top_tag")
        val SHOW_BASMALA = booleanPreferencesKey("show_basmala")
        val TRANSLATION_MODE = stringPreferencesKey("translation_mode")
        val ANIMATION_STYLE = stringPreferencesKey("animation_style")
        val ASPECT_RATIO = stringPreferencesKey("aspect_ratio")
        val EXPORT_QUALITY = stringPreferencesKey("export_quality")
        val EXPORT_FPS = intPreferencesKey("export_fps")
        val FONT_CHOICE = stringPreferencesKey("font_choice")
        val COLOR_THEME = stringPreferencesKey("color_theme")
        val WAVEFORM_STYLE = stringPreferencesKey("waveform_style")
        val FRAME_STYLE = stringPreferencesKey("frame_style")
        val PARTICLE_STYLE = stringPreferencesKey("particle_style")
        val AMBIENT_SOUND = stringPreferencesKey("ambient_sound")
        val AMBIENT_VOLUME = floatPreferencesKey("ambient_volume")
        val AUDIO_REVERB = stringPreferencesKey("audio_reverb")
        val AYAH_GAP_MODE = stringPreferencesKey("ayah_gap_mode")
        val INCLUDE_INTRO = booleanPreferencesKey("include_intro")
        val INCLUDE_OUTRO = booleanPreferencesKey("include_outro")
        val SHOW_OUTRO_SADAQA = booleanPreferencesKey("show_outro_sadaqa")
        val ANIMATE_LOGO_TO_OUTRO = booleanPreferencesKey("animate_logo_to_outro")
        val OUTRO_LOGO_POSITION = stringPreferencesKey("outro_logo_position")
        val OUTRO_SADAQA_POSITION = stringPreferencesKey("outro_sadaqa_position")
        val OUTRO_LOGO_ANIMATION = stringPreferencesKey("outro_logo_animation")
        val OUTRO_CTA = stringPreferencesKey("outro_cta")
    }

    val brandingFlow: Flow<BrandingConfig> = context.studioDataStore.data.map { prefs ->
        BrandingConfig(
            channelName = prefs[Keys.CHANNEL_NAME] ?: "",
            brandTagline = prefs[Keys.BRAND_TAGLINE] ?: "",
            logoPath = prefs[Keys.LOGO_PATH]?.takeIf { File(it).exists() },
            watermarkPosition = prefs[Keys.WATERMARK_POS]?.let {
                runCatching { WatermarkPosition.valueOf(it) }.getOrNull()
            } ?: WatermarkPosition.BOTTOM_CENTER,
            watermarkOpacity = prefs[Keys.WATERMARK_OPACITY] ?: 0.90f,
            watermarkSizeRatio = prefs[Keys.WATERMARK_SIZE] ?: 0.16f,
            watermarkOffsetX = prefs[Keys.WATERMARK_OFFSET_X] ?: 0f,
            watermarkOffsetY = prefs[Keys.WATERMARK_OFFSET_Y] ?: 0f,
            logoShape = prefs[Keys.LOGO_SHAPE]?.let {
                runCatching { LogoShape.valueOf(it) }.getOrNull()
            } ?: LogoShape.ROUNDED,
            logoGlowBorder = prefs[Keys.LOGO_GLOW_BORDER] ?: true,
            logoAnimationStyle = prefs[Keys.LOGO_ANIM_STYLE]?.let {
                runCatching { LogoAnimationStyle.valueOf(it) }.getOrNull()
            } ?: LogoAnimationStyle.GLIDE_TO_OUTRO_CENTER,
            showChannelBadge = prefs[Keys.SHOW_CHANNEL_BADGE] ?: true
        )
    }

    val studioDefaultsFlow: Flow<StudioDefaults> = context.studioDataStore.data.map { prefs ->
        val customPath = prefs[Keys.CUSTOM_BG_PATH]?.takeIf { File(it).exists() }
        StudioDefaults(
            reciterId = prefs[Keys.RECITER_ID] ?: "alafasy",
            bgPresetId = prefs[Keys.BG_PRESET_ID] ?: "mosque_night",
            customBackgroundPath = customPath,
            customBackgroundIsVideo = customPath != null && (prefs[Keys.CUSTOM_BG_IS_VIDEO] ?: false),
            slideshowImages = decodeSlideshowJson(prefs[Keys.SLIDESHOW_JSON]),
            transitionStyle = prefs[Keys.TRANSITION_STYLE]?.let {
                runCatching { BackgroundTransitionStyle.valueOf(it) }.getOrNull()
            } ?: BackgroundTransitionStyle.CROSSFADE,
            slideTimingMode = prefs[Keys.SLIDE_TIMING_MODE]?.let {
                runCatching { SlideTimingMode.valueOf(it) }.getOrNull()
            } ?: SlideTimingMode.SYNC_PER_AYAH,
            transitionDurationMs = prefs[Keys.TRANSITION_DURATION_MS] ?: 750L,
            videoColorFilter = prefs[Keys.VIDEO_COLOR_FILTER]?.let {
                runCatching { VideoColorFilter.valueOf(it) }.getOrNull()
            } ?: VideoColorFilter.NATURAL,
            backgroundMotion = prefs[Keys.BACKGROUND_MOTION]?.let {
                runCatching { BackgroundMotionMode.valueOf(it) }.getOrNull()
            } ?: BackgroundMotionMode.KEN_BURNS_ZOOM,
            videoSlidePlaybackSpeed = prefs[Keys.VIDEO_SLIDE_SPEED] ?: 1.0f,
            overlayDarkness = prefs[Keys.OVERLAY_DARKNESS] ?: 0.50f,
            scrimTint = prefs[Keys.SCRIM_TINT]?.let {
                runCatching { ScrimTint.valueOf(it) }.getOrNull()
            } ?: ScrimTint.OBSIDIAN,
            fontScale = prefs[Keys.FONT_SCALE] ?: 1.0f,
            lineSpacingMultiplier = prefs[Keys.LINE_SPACING] ?: 1.24f,
            textVerticalOffset = prefs[Keys.TEXT_VERTICAL_OFFSET] ?: 0f,
            textGlowIntensity = prefs[Keys.TEXT_GLOW_INTENSITY] ?: 0.70f,
            textBoxBackdropAlpha = prefs[Keys.TEXT_BOX_BACKDROP_ALPHA] ?: 0f,
            ayahBracketStyle = prefs[Keys.AYAH_BRACKET_STYLE]?.let {
                runCatching { AyahBracketStyle.valueOf(it) }.getOrNull()
            } ?: AyahBracketStyle.ORNATE,
            wordHighlightMode = prefs[Keys.WORD_HIGHLIGHT_MODE]?.let {
                runCatching { WordHighlightMode.valueOf(it) }.getOrNull()
            } ?: WordHighlightMode.WORD_BY_WORD_GOLD,
            showSurahHeader = prefs[Keys.SHOW_SURAH_HEADER] ?: true,
            customTopTag = prefs[Keys.CUSTOM_TOP_TAG] ?: "",
            showBasmala = prefs[Keys.SHOW_BASMALA] ?: true,
            translationMode = prefs[Keys.TRANSLATION_MODE]?.let {
                runCatching { TranslationMode.valueOf(it) }.getOrNull()
            } ?: AppBridge.defaultTranslationMode(),
            animationStyle = prefs[Keys.ANIMATION_STYLE]?.let {
                runCatching { TextAnimationStyle.valueOf(it) }.getOrNull()
            } ?: TextAnimationStyle.FADE_GLOW,
            aspectRatio = prefs[Keys.ASPECT_RATIO]?.let {
                runCatching { VideoAspectRatio.valueOf(it) }.getOrNull()
            } ?: VideoAspectRatio.VERTICAL_9_16,
            exportQuality = prefs[Keys.EXPORT_QUALITY]?.let {
                runCatching { ExportQuality.valueOf(it) }.getOrNull()
            } ?: ExportQuality.HD_720,
            exportFps = prefs[Keys.EXPORT_FPS] ?: 30,
            fontChoice = prefs[Keys.FONT_CHOICE]?.let {
                runCatching { QuranFontChoice.valueOf(it) }.getOrNull()
            } ?: QuranFontChoice.AMIRI,
            colorTheme = prefs[Keys.COLOR_THEME]?.let {
                runCatching { TextColorTheme.valueOf(it) }.getOrNull()
            } ?: TextColorTheme.IVORY_GOLD,
            waveformStyle = prefs[Keys.WAVEFORM_STYLE]?.let {
                runCatching { WaveformStyle.valueOf(it) }.getOrNull()
            } ?: WaveformStyle.CLASSIC_BARS,
            frameStyle = prefs[Keys.FRAME_STYLE]?.let {
                runCatching { FrameBorderStyle.valueOf(it) }.getOrNull()
            } ?: FrameBorderStyle.GOLD_CORNERS,
            particleStyle = prefs[Keys.PARTICLE_STYLE]?.let {
                runCatching { ParticleStyle.valueOf(it) }.getOrNull()
            } ?: ParticleStyle.GOLDEN_DUST,
            ambientSound = prefs[Keys.AMBIENT_SOUND]?.let {
                runCatching { AmbientSoundPreset.valueOf(it) }.getOrNull()
            } ?: AmbientSoundPreset.NONE,
            ambientVolume = prefs[Keys.AMBIENT_VOLUME] ?: 0.16f,
            audioReverb = prefs[Keys.AUDIO_REVERB]?.let {
                runCatching { AudioReverbPreset.valueOf(it) }.getOrNull()
            } ?: AudioReverbPreset.SOFT_MOSQUE,
            ayahGapMode = prefs[Keys.AYAH_GAP_MODE]?.let {
                runCatching { AyahGapMode.valueOf(it) }.getOrNull()
            } ?: AyahGapMode.SEAMLESS,
            includeIntro = prefs[Keys.INCLUDE_INTRO] ?: false,
            includeOutro = prefs[Keys.INCLUDE_OUTRO] ?: true,
            showOutroSadaqa = prefs[Keys.SHOW_OUTRO_SADAQA] ?: true,
            animateLogoToOutro = prefs[Keys.ANIMATE_LOGO_TO_OUTRO] ?: true,
            outroLogoPosition = prefs[Keys.OUTRO_LOGO_POSITION]?.let { runCatching { WatermarkPosition.valueOf(it) }.getOrNull() }
                ?: WatermarkPosition.TOP_CENTER,
            outroSadaqaPosition = prefs[Keys.OUTRO_SADAQA_POSITION]?.let { runCatching { WatermarkPosition.valueOf(it) }.getOrNull() }
                ?: WatermarkPosition.CENTER,
            outroLogoAnimation = prefs[Keys.OUTRO_LOGO_ANIMATION]?.let { runCatching { LogoAnimationStyle.valueOf(it) }.getOrNull() }
                ?: LogoAnimationStyle.GLIDE_TO_OUTRO_CENTER,
            outroCallToAction = prefs[Keys.OUTRO_CTA] ?: ""
        )
    }

    suspend fun saveBranding(config: BrandingConfig) {
        context.studioDataStore.edit { prefs ->
            prefs[Keys.CHANNEL_NAME] = config.channelName
            prefs[Keys.BRAND_TAGLINE] = config.brandTagline
            if (config.logoPath != null) {
                prefs[Keys.LOGO_PATH] = config.logoPath
            } else {
                prefs.remove(Keys.LOGO_PATH)
            }
            prefs[Keys.WATERMARK_POS] = config.watermarkPosition.name
            prefs[Keys.WATERMARK_OPACITY] = config.watermarkOpacity
            prefs[Keys.WATERMARK_SIZE] = config.watermarkSizeRatio
            prefs[Keys.WATERMARK_OFFSET_X] = config.watermarkOffsetX
            prefs[Keys.WATERMARK_OFFSET_Y] = config.watermarkOffsetY
            prefs[Keys.LOGO_SHAPE] = config.logoShape.name
            prefs[Keys.LOGO_GLOW_BORDER] = config.logoGlowBorder
            prefs[Keys.LOGO_ANIM_STYLE] = config.logoAnimationStyle.name
            prefs[Keys.SHOW_CHANNEL_BADGE] = config.showChannelBadge
        }
    }

    suspend fun saveStudioDefaults(defaults: StudioDefaults) {
        context.studioDataStore.edit { prefs ->
            prefs[Keys.RECITER_ID] = defaults.reciterId
            prefs[Keys.BG_PRESET_ID] = defaults.bgPresetId
            if (defaults.customBackgroundPath != null) {
                prefs[Keys.CUSTOM_BG_PATH] = defaults.customBackgroundPath
                prefs[Keys.CUSTOM_BG_IS_VIDEO] = defaults.customBackgroundIsVideo
            } else {
                prefs.remove(Keys.CUSTOM_BG_PATH)
                prefs[Keys.CUSTOM_BG_IS_VIDEO] = false
            }
            prefs[Keys.SLIDESHOW_JSON] = encodeSlideshowJson(defaults.slideshowImages)
            prefs[Keys.TRANSITION_STYLE] = defaults.transitionStyle.name
            prefs[Keys.SLIDE_TIMING_MODE] = defaults.slideTimingMode.name
            prefs[Keys.TRANSITION_DURATION_MS] = defaults.transitionDurationMs
            prefs[Keys.VIDEO_COLOR_FILTER] = defaults.videoColorFilter.name
            prefs[Keys.BACKGROUND_MOTION] = defaults.backgroundMotion.name
            prefs[Keys.VIDEO_SLIDE_SPEED] = defaults.videoSlidePlaybackSpeed
            prefs[Keys.OVERLAY_DARKNESS] = defaults.overlayDarkness
            prefs[Keys.SCRIM_TINT] = defaults.scrimTint.name
            prefs[Keys.FONT_SCALE] = defaults.fontScale
            prefs[Keys.LINE_SPACING] = defaults.lineSpacingMultiplier
            prefs[Keys.TEXT_VERTICAL_OFFSET] = defaults.textVerticalOffset
            prefs[Keys.TEXT_GLOW_INTENSITY] = defaults.textGlowIntensity
            prefs[Keys.TEXT_BOX_BACKDROP_ALPHA] = defaults.textBoxBackdropAlpha
            prefs[Keys.AYAH_BRACKET_STYLE] = defaults.ayahBracketStyle.name
            prefs[Keys.WORD_HIGHLIGHT_MODE] = defaults.wordHighlightMode.name
            prefs[Keys.SHOW_SURAH_HEADER] = defaults.showSurahHeader
            prefs[Keys.CUSTOM_TOP_TAG] = defaults.customTopTag
            prefs[Keys.SHOW_BASMALA] = defaults.showBasmala
            prefs[Keys.TRANSLATION_MODE] = defaults.translationMode.name
            prefs[Keys.ANIMATION_STYLE] = defaults.animationStyle.name
            prefs[Keys.ASPECT_RATIO] = defaults.aspectRatio.name
            prefs[Keys.EXPORT_QUALITY] = defaults.exportQuality.name
            prefs[Keys.EXPORT_FPS] = defaults.exportFps
            prefs[Keys.FONT_CHOICE] = defaults.fontChoice.name
            prefs[Keys.COLOR_THEME] = defaults.colorTheme.name
            prefs[Keys.WAVEFORM_STYLE] = defaults.waveformStyle.name
            prefs[Keys.FRAME_STYLE] = defaults.frameStyle.name
            prefs[Keys.PARTICLE_STYLE] = defaults.particleStyle.name
            prefs[Keys.AMBIENT_SOUND] = defaults.ambientSound.name
            prefs[Keys.AMBIENT_VOLUME] = defaults.ambientVolume
            prefs[Keys.AUDIO_REVERB] = defaults.audioReverb.name
            prefs[Keys.AYAH_GAP_MODE] = defaults.ayahGapMode.name
            prefs[Keys.INCLUDE_INTRO] = defaults.includeIntro
            prefs[Keys.INCLUDE_OUTRO] = defaults.includeOutro
            prefs[Keys.SHOW_OUTRO_SADAQA] = defaults.showOutroSadaqa
            prefs[Keys.ANIMATE_LOGO_TO_OUTRO] = defaults.animateLogoToOutro
            prefs[Keys.OUTRO_LOGO_POSITION] = defaults.outroLogoPosition.name
            prefs[Keys.OUTRO_SADAQA_POSITION] = defaults.outroSadaqaPosition.name
            prefs[Keys.OUTRO_LOGO_ANIMATION] = defaults.outroLogoAnimation.name
            prefs[Keys.OUTRO_CTA] = defaults.outroCallToAction
        }
    }

    private fun encodeSlideshowJson(items: List<SlideImageItem>): String {
        val array = JSONArray()
        items.forEach { item ->
            val obj = JSONObject().apply {
                put("id", item.id)
                put("titleAr", item.titleAr)
                put("isVideo", item.isVideo)
                put("videoDurationMs", item.videoDurationMs)
                if (item.drawableResId != null) put("drawableResId", item.drawableResId)
                if (item.customFilePath != null) put("customFilePath", item.customFilePath)
                if (item.thumbnailPath != null) put("thumbnailPath", item.thumbnailPath)
            }
            array.put(obj)
        }
        return array.toString()
    }

    private fun decodeSlideshowJson(json: String?): List<SlideImageItem> {
        if (json.isNullOrBlank()) return emptyList()
        return runCatching {
            val array = JSONArray(json)
            val result = mutableListOf<SlideImageItem>()
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                val customPath = obj.optString("customFilePath", "").takeIf { it.isNotBlank() }
                val thumbPath = obj.optString("thumbnailPath", "").takeIf { it.isNotBlank() && File(it).exists() }
                val resId = if (obj.has("drawableResId")) obj.optInt("drawableResId") else null
                if (customPath != null && !File(customPath).exists()) continue
                if (customPath == null && resId == null) continue
                result.add(
                    SlideImageItem(
                        id = obj.getString("id"),
                        titleAr = obj.optString("titleAr", "وسيط"),
                        drawableResId = resId,
                        customFilePath = customPath,
                        isVideo = obj.optBoolean("isVideo", false),
                        thumbnailPath = thumbPath,
                        videoDurationMs = obj.optLong("videoDurationMs", 0L)
                    )
                )
            }
            result
        }.getOrDefault(emptyList())
    }

    suspend fun persistPickedAsset(uri: Uri, targetFileName: String): String? =
        withContext(Dispatchers.IO) {
            try {
                val brandingDir = File(context.filesDir, "branding")
                if (!brandingDir.exists()) brandingDir.mkdirs()
                val outFile = File(brandingDir, targetFileName)
                context.contentResolver.openInputStream(uri)?.use { input ->
                    FileOutputStream(outFile).use { output ->
                        input.copyTo(output)
                    }
                } ?: return@withContext null
                outFile.absolutePath
            } catch (_: Exception) {
                null
            }
        }

    suspend fun persistPickedMediaAsset(uri: Uri, prefix: String): PersistedMediaInfo? =
        withContext(Dispatchers.IO) {
            try {
                val mime = context.contentResolver.getType(uri) ?: ""
                val pathHint = uri.toString().lowercase()
                val isVideo = mime.startsWith("video/") ||
                    pathHint.endsWith(".mp4") || pathHint.endsWith(".mov") ||
                    pathHint.endsWith(".mkv") || pathHint.endsWith(".webm")
                val ext = if (isVideo) "mp4" else "jpg"
                val savedPath = persistPickedAsset(uri, "${prefix}.$ext") ?: return@withContext null

                if (!isVideo) {
                    return@withContext PersistedMediaInfo(
                        filePath = savedPath,
                        isVideo = false
                    )
                }

                // Extract crisp thumbnail + duration for the picked video
                val retriever = MediaMetadataRetriever()
                var thumbPath: String? = null
                var durMs = 0L
                try {
                    retriever.setDataSource(savedPath)
                    durMs = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                        ?.toLongOrNull() ?: 5000L
                    val frame = retriever.getFrameAtTime(300_000L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                        ?: retriever.getFrameAtTime(0L)
                    if (frame != null) {
                        val thumbFile = File(File(context.filesDir, "branding"), "${prefix}_thumb.jpg")
                        FileOutputStream(thumbFile).use { out ->
                            frame.compress(Bitmap.CompressFormat.JPEG, 86, out)
                        }
                        frame.recycle()
                        thumbPath = thumbFile.absolutePath
                    }
                } catch (_: Exception) {
                } finally {
                    runCatching { retriever.release() }
                }

                PersistedMediaInfo(
                    filePath = savedPath,
                    isVideo = true,
                    thumbnailPath = thumbPath,
                    videoDurationMs = durMs
                )
            } catch (_: Exception) {
                null
            }
        }

    fun getVideosDirectory(): File {
        val dir = File(context.filesDir, "videos")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    private fun getLibraryIndexFile(): File = File(getVideosDirectory(), "library_index.json")

    suspend fun loadExportedShorts(): List<ExportedShort> = withContext(Dispatchers.IO) {
        val indexFile = getLibraryIndexFile()
        if (!indexFile.exists()) return@withContext emptyList()
        try {
            val array = JSONArray(indexFile.readText())
            val list = mutableListOf<ExportedShort>()
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                val path = obj.getString("filePath")
                val file = File(path)
                if (file.exists() && file.length() > 0) {
                    list.add(
                        ExportedShort(
                            id = obj.getString("id"),
                            filePath = path,
                            title = obj.getString("title"),
                            surahName = obj.getString("surahName"),
                            ayahRange = obj.getString("ayahRange"),
                            reciterName = obj.getString("reciterName"),
                            durationMs = obj.getLong("durationMs"),
                            createdAtMs = obj.getLong("createdAtMs"),
                            fileSizeBytes = file.length(),
                            aspectRatioLabel = obj.optString("aspectRatioLabel", "9:16")
                        )
                    )
                }
            }
            list.sortedByDescending { it.createdAtMs }
        } catch (_: Exception) {
            emptyList()
        }
    }

    suspend fun saveExportedShortRecord(short: ExportedShort) = withContext(Dispatchers.IO) {
        val existing = loadExportedShorts().filterNot { it.id == short.id }.toMutableList()
        existing.add(0, short)
        writeLibraryIndex(existing)
    }

    suspend fun deleteExportedShort(id: String) = withContext(Dispatchers.IO) {
        val existing = loadExportedShorts()
        val target = existing.firstOrNull { it.id == id }
        target?.let { File(it.filePath).delete() }
        writeLibraryIndex(existing.filterNot { it.id == id })
    }

    private fun writeLibraryIndex(items: List<ExportedShort>) {
        val array = JSONArray()
        items.forEach { item ->
            val obj = JSONObject().apply {
                put("id", item.id)
                put("filePath", item.filePath)
                put("title", item.title)
                put("surahName", item.surahName)
                put("ayahRange", item.ayahRange)
                put("reciterName", item.reciterName)
                put("durationMs", item.durationMs)
                put("createdAtMs", item.createdAtMs)
                put("fileSizeBytes", item.fileSizeBytes)
                put("aspectRatioLabel", item.aspectRatioLabel)
            }
            array.put(obj)
        }
        getLibraryIndexFile().writeText(array.toString())
    }
}

data class StudioDefaults(
    val reciterId: String = "alafasy",
    val bgPresetId: String = "mosque_night",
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
    val outroCallToAction: String = ""
)
