package com.qatan.quranoffline.studio.ui

import com.qatan.quranoffline.studio.studioText
import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.qatan.quranoffline.studio.AppBridge
import com.qatan.quranoffline.studio.data.BrandingPreferencesRepository
import com.qatan.quranoffline.studio.data.QuranCatalog
import com.qatan.quranoffline.studio.data.QuranRepository
import com.qatan.quranoffline.studio.data.StudioDefaults
import com.qatan.quranoffline.studio.model.AmbientSoundPreset
import com.qatan.quranoffline.studio.model.AudioReverbPreset
import com.qatan.quranoffline.studio.model.AyahBracketStyle
import com.qatan.quranoffline.studio.model.AyahContent
import com.qatan.quranoffline.studio.model.AyahGapMode
import com.qatan.quranoffline.studio.model.BackgroundMotionMode
import com.qatan.quranoffline.studio.model.BackgroundPreset
import com.qatan.quranoffline.studio.model.BackgroundTransitionStyle
import com.qatan.quranoffline.studio.model.BrandingConfig
import com.qatan.quranoffline.studio.model.ExportProgressState
import com.qatan.quranoffline.studio.model.ExportQuality
import com.qatan.quranoffline.studio.model.ExportedShort
import com.qatan.quranoffline.studio.model.FrameBorderStyle
import com.qatan.quranoffline.studio.model.LogoAnimationStyle
import com.qatan.quranoffline.studio.model.LogoShape
import com.qatan.quranoffline.studio.model.ParticleStyle
import com.qatan.quranoffline.studio.model.QuickClipPreset
import com.qatan.quranoffline.studio.model.QuranFontChoice
import com.qatan.quranoffline.studio.model.Reciter
import com.qatan.quranoffline.studio.model.ScrimTint
import com.qatan.quranoffline.studio.model.SlideImageItem
import com.qatan.quranoffline.studio.model.SlideTimingMode
import com.qatan.quranoffline.studio.model.StudioStyleTemplate
import com.qatan.quranoffline.studio.model.SurahInfo
import com.qatan.quranoffline.studio.model.TextAnimationStyle
import com.qatan.quranoffline.studio.model.TextColorTheme
import com.qatan.quranoffline.studio.model.TranslationMode
import com.qatan.quranoffline.studio.model.VideoAspectRatio
import com.qatan.quranoffline.studio.model.VideoColorFilter
import com.qatan.quranoffline.studio.model.VideoConfig
import com.qatan.quranoffline.studio.model.WatermarkPosition
import com.qatan.quranoffline.studio.model.WaveformStyle
import com.qatan.quranoffline.studio.model.WordHighlightMode
import com.qatan.quranoffline.studio.video.AudioPreviewController
import com.qatan.quranoffline.studio.video.AudioPreviewState
import com.qatan.quranoffline.studio.video.AyahSegmenter
import com.qatan.quranoffline.studio.video.MediaStoreSaver
import com.qatan.quranoffline.studio.video.QuranVideoExporter
import com.qatan.quranoffline.studio.video.ShortFrameRenderer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

sealed interface AyahLoadState {
    data object Loading : AyahLoadState
    data class Loaded(val ayahs: List<AyahContent>) : AyahLoadState
    data class Error(val message: String) : AyahLoadState
}

data class StudioUiState(
    val videoConfig: VideoConfig = VideoConfig(
        surah = QuranCatalog.surahs.first { it.number == 2 },
        startAyah = 255,
        endAyah = 255,
        reciter = QuranCatalog.reciters.first()
    ),
    val brandingConfig: BrandingConfig = BrandingConfig(),
    val ayahLoadState: AyahLoadState = AyahLoadState.Loading,
    val isPreparingPreviewAudio: Boolean = false,
    val exportState: ExportProgressState = ExportProgressState.Idle,
    val exportedShorts: List<ExportedShort> = emptyList(),
    val latestExportedPreview: ExportedShort? = null,
    val activePreviewAyahIndex: Int = 0,
    val statusMessage: String? = null
)

class StudioViewModel(application: Application) : AndroidViewModel(application) {

    private val quranRepository = QuranRepository(application)
    private val prefsRepository = BrandingPreferencesRepository(application)
    private val videoExporter = QuranVideoExporter(application)
    private val audioPreviewController = AudioPreviewController(viewModelScope)

    private val _uiState = MutableStateFlow(StudioUiState())
    val uiState: StateFlow<StudioUiState> = _uiState.asStateFlow()

    val audioPreviewState: StateFlow<AudioPreviewState> = audioPreviewController.state

    private var fetchAyahsJob: Job? = null
    private var exportJob: Job? = null
    private var previewPrepareJob: Job? = null
    private var brandingSaveJob: Job? = null
    private var activePreviewFile: File? = null
    private var inProgressPreviewFile: File? = null

    init {
        viewModelScope.launch {
            prefsRepository.brandingFlow.collect { branding ->
                _uiState.update { it.copy(brandingConfig = branding) }
            }
        }
        viewModelScope.launch {
            val defaults = prefsRepository.studioDefaultsFlow.first()
            val reciter = QuranCatalog.reciters.firstOrNull { it.id == defaults.reciterId }
                ?: QuranCatalog.reciters.first()
            _uiState.update { state ->
                state.copy(
                    videoConfig = state.videoConfig.copy(
                        reciter = reciter,
                        backgroundPresetId = defaults.bgPresetId,
                        customBackgroundPath = defaults.customBackgroundPath,
                        customBackgroundIsVideo = defaults.customBackgroundIsVideo,
                        slideshowImages = defaults.slideshowImages,
                        transitionStyle = defaults.transitionStyle,
                        slideTimingMode = defaults.slideTimingMode,
                        transitionDurationMs = defaults.transitionDurationMs,
                        videoColorFilter = defaults.videoColorFilter,
                        backgroundMotion = defaults.backgroundMotion,
                        videoSlidePlaybackSpeed = defaults.videoSlidePlaybackSpeed,
                        overlayDarkness = defaults.overlayDarkness,
                        scrimTint = defaults.scrimTint,
                        fontScale = defaults.fontScale,
                        lineSpacingMultiplier = defaults.lineSpacingMultiplier,
                        textVerticalOffset = defaults.textVerticalOffset,
                        textGlowIntensity = defaults.textGlowIntensity,
                        textBoxBackdropAlpha = defaults.textBoxBackdropAlpha,
                        ayahBracketStyle = defaults.ayahBracketStyle,
                        wordHighlightMode = defaults.wordHighlightMode,
                        showSurahHeader = defaults.showSurahHeader,
                        customTopTag = defaults.customTopTag,
                        showBasmala = defaults.showBasmala,
                        translationMode = defaults.translationMode,
                        animationStyle = defaults.animationStyle,
                        aspectRatio = defaults.aspectRatio,
                        exportQuality = defaults.exportQuality,
                        exportFps = defaults.exportFps,
                        fontChoice = defaults.fontChoice,
                        colorTheme = defaults.colorTheme,
                        waveformStyle = defaults.waveformStyle,
                        frameStyle = defaults.frameStyle,
                        particleStyle = defaults.particleStyle,
                        ambientSound = defaults.ambientSound,
                        ambientVolume = defaults.ambientVolume,
                        audioReverb = defaults.audioReverb,
                        ayahGapMode = defaults.ayahGapMode,
                        includeIntro = defaults.includeIntro,
                        includeOutro = defaults.includeOutro,
                        showOutroSadaqa = defaults.showOutroSadaqa,
                        animateLogoToOutro = defaults.animateLogoToOutro,
                        outroLogoPosition = defaults.outroLogoPosition,
                        outroSadaqaPosition = defaults.outroSadaqaPosition,
                        outroLogoAnimation = defaults.outroLogoAnimation,
                        outroCallToAction = defaults.outroCallToAction
                    )
                )
            }
            applyLaunchRequest()
            loadSelectedAyahs()
        }
        refreshLibrary()
    }

    /** Opens the surah / ayah range requested by the web app (for example from the reader), if there is one. */
    private fun applyLaunchRequest() {
        val surah = QuranCatalog.surahs.firstOrNull { it.number == AppBridge.startSurah } ?: return
        val from = if (AppBridge.startFromAyah >= 1) minOf(AppBridge.startFromAyah, surah.ayahsCount) else 1
        val requestedTo = if (AppBridge.startToAyah >= from) AppBridge.startToAyah else from + 2
        val to = minOf(requestedTo, surah.ayahsCount, from + MAX_AYAHS_PER_SHORT - 1)
        _uiState.update {
            it.copy(
                videoConfig = it.videoConfig.copy(surah = surah, startAyah = from, endAyah = to),
                activePreviewAyahIndex = 0
            )
        }
    }

    fun refreshLibrary() {
        viewModelScope.launch {
            val list = prefsRepository.loadExportedShorts()
            _uiState.update { it.copy(exportedShorts = list) }
        }
    }

    fun selectPreset(preset: QuickClipPreset) {
        val surah = QuranCatalog.surahs.firstOrNull { it.number == preset.surahNumber } ?: return
        stopPreview()
        _uiState.update {
            it.copy(
                videoConfig = it.videoConfig.copy(
                    surah = surah,
                    startAyah = preset.startAyah,
                    endAyah = preset.endAyah
                ),
                activePreviewAyahIndex = 0
            )
        }
        loadSelectedAyahs()
    }

    fun applyStyleTemplate(template: StudioStyleTemplate) {
        _uiState.update {
            it.copy(
                videoConfig = it.videoConfig.copy(
                    fontChoice = template.fontChoice,
                    colorTheme = template.colorTheme,
                    scrimTint = template.scrimTint,
                    frameStyle = template.frameStyle,
                    particleStyle = template.particleStyle,
                    waveformStyle = template.waveformStyle,
                    ambientSound = template.ambientSound,
                    backgroundPresetId = template.backgroundPresetId,
                    customBackgroundPath = null,
                    customBackgroundIsVideo = false
                )
            )
        }
        saveStudioDefaultsAsync()
        showStatus("تم تطبيق قالب «${template.titleAr}»")
    }

    fun selectSurah(surah: SurahInfo) {
        stopPreview()
        val defaultEnd = minOf(surah.ayahsCount, 3)
        _uiState.update {
            it.copy(
                videoConfig = it.videoConfig.copy(
                    surah = surah,
                    startAyah = 1,
                    endAyah = defaultEnd
                ),
                activePreviewAyahIndex = 0
            )
        }
        loadSelectedAyahs()
    }

    fun updateAyahRange(newStart: Int, newEnd: Int) {
        stopPreview()
        val maxAyah = _uiState.value.videoConfig.surah.ayahsCount
        val clampedStart = newStart.coerceIn(1, maxAyah)
        val maxAllowedEnd = minOf(maxAyah, clampedStart + MAX_AYAHS_PER_SHORT - 1)
        val clampedEnd = newEnd.coerceIn(clampedStart, maxAllowedEnd)
        _uiState.update {
            it.copy(
                videoConfig = it.videoConfig.copy(
                    startAyah = clampedStart,
                    endAyah = clampedEnd
                ),
                activePreviewAyahIndex = 0
            )
        }
        loadSelectedAyahs()
    }

    fun selectReciter(reciter: Reciter) {
        stopPreview()
        _uiState.update { it.copy(videoConfig = it.videoConfig.copy(reciter = reciter)) }
        saveStudioDefaultsAsync()
    }

    fun selectBackgroundPreset(presetId: String) {
        _uiState.update {
            it.copy(
                videoConfig = it.videoConfig.copy(
                    backgroundPresetId = presetId,
                    customBackgroundPath = null,
                    customBackgroundIsVideo = false
                )
            )
        }
        saveStudioDefaultsAsync()
    }

    fun setCustomBackgroundFromUri(uri: Uri) {
        viewModelScope.launch {
            val media = prefsRepository.persistPickedMediaAsset(uri, "custom_bg_${System.currentTimeMillis()}")
            if (media != null) {
                _uiState.update {
                    it.copy(
                        videoConfig = it.videoConfig.copy(
                            customBackgroundPath = media.filePath,
                            customBackgroundIsVideo = media.isVideo
                        )
                    )
                }
                saveStudioDefaultsAsync()
                showStatus(if (media.isVideo) "تم تعيين الفيديو كخلفية مخصصة" else "تم تعيين الصورة كخلفية مخصصة")
            } else {
                showStatus(studioText("تعذر تحميل الوسيط المختار"))
            }
        }
    }

    fun addMixedMediaSlides(uris: List<Uri>) {
        if (uris.isEmpty()) return
        viewModelScope.launch {
            val currentCount = _uiState.value.videoConfig.slideshowImages.size
            val remainingSlots = (MAX_SLIDESHOW_IMAGES - currentCount).coerceAtLeast(0)
            if (remainingSlots == 0) {
                showStatus("الحد الأقصى لعرض الشرائح هو $MAX_SLIDESHOW_IMAGES وسائط")
                return@launch
            }
            val added = mutableListOf<SlideImageItem>()
            uris.take(remainingSlots).forEachIndexed { idx, uri ->
                val media = prefsRepository.persistPickedMediaAsset(
                    uri,
                    "slide_${System.currentTimeMillis()}_$idx"
                )
                if (media != null) {
                    val orderNum = ShortFrameRenderer.toArabicDigits(currentCount + added.size + 1)
                    added.add(
                        SlideImageItem(
                            id = UUID.randomUUID().toString().take(8),
                            titleAr = if (media.isVideo) "فيديو $orderNum" else "صورة $orderNum",
                            customFilePath = media.filePath,
                            isVideo = media.isVideo,
                            thumbnailPath = media.thumbnailPath,
                            videoDurationMs = media.videoDurationMs
                        )
                    )
                }
            }
            if (added.isNotEmpty()) {
                _uiState.update { state ->
                    state.copy(
                        videoConfig = state.videoConfig.copy(
                            slideshowImages = state.videoConfig.slideshowImages + added
                        )
                    )
                }
                saveStudioDefaultsAsync()
                val vids = added.count { it.isVideo }
                val imgs = added.size - vids
                val msg = when {
                    vids > 0 && imgs > 0 -> "تمت إضافة ${ShortFrameRenderer.toArabicDigits(imgs)} صورة و ${ShortFrameRenderer.toArabicDigits(vids)} فيديو"
                    vids > 0 -> "تمت إضافة ${ShortFrameRenderer.toArabicDigits(vids)} مقطع فيديو للخلفية"
                    else -> "تمت إضافة ${ShortFrameRenderer.toArabicDigits(imgs)} صور لعرض الشرائح"
                }
                showStatus(msg)
            } else {
                showStatus(studioText("تعذر قراءة الملفات المختارة"))
            }
        }
    }

    fun addPresetSlide(preset: BackgroundPreset) {
        if (preset.drawableResId == null) return
        val current = _uiState.value.videoConfig.slideshowImages
        if (current.size >= MAX_SLIDESHOW_IMAGES) {
            showStatus("الحد الأقصى لعرض الشرائح هو $MAX_SLIDESHOW_IMAGES صور")
            return
        }
        val item = SlideImageItem(
            id = "${preset.id}_${UUID.randomUUID().toString().take(4)}",
            titleAr = preset.titleAr,
            drawableResId = preset.drawableResId
        )
        _uiState.update {
            it.copy(videoConfig = it.videoConfig.copy(slideshowImages = current + item))
        }
        saveStudioDefaultsAsync()
    }

    fun removeSlide(slideId: String) {
        _uiState.update { state ->
            state.copy(
                videoConfig = state.videoConfig.copy(
                    slideshowImages = state.videoConfig.slideshowImages.filterNot { it.id == slideId }
                )
            )
        }
        saveStudioDefaultsAsync()
    }

    fun moveSlide(fromIndex: Int, toIndex: Int) {
        val current = _uiState.value.videoConfig.slideshowImages
        if (fromIndex !in current.indices || toIndex !in current.indices || fromIndex == toIndex) return
        val mutable = current.toMutableList()
        val item = mutable.removeAt(fromIndex)
        mutable.add(toIndex, item)
        _uiState.update {
            it.copy(videoConfig = it.videoConfig.copy(slideshowImages = mutable))
        }
        saveStudioDefaultsAsync()
    }

    fun clearSlideshow() {
        _uiState.update { it.copy(videoConfig = it.videoConfig.copy(slideshowImages = emptyList())) }
        saveStudioDefaultsAsync()
    }

    fun setTransitionStyle(style: BackgroundTransitionStyle) {
        _uiState.update { it.copy(videoConfig = it.videoConfig.copy(transitionStyle = style)) }
        saveStudioDefaultsAsync()
    }

    fun setSlideTimingMode(mode: SlideTimingMode) {
        _uiState.update { it.copy(videoConfig = it.videoConfig.copy(slideTimingMode = mode)) }
        saveStudioDefaultsAsync()
    }

    fun updateTransitionDurationMs(ms: Long) {
        _uiState.update {
            it.copy(videoConfig = it.videoConfig.copy(transitionDurationMs = ms.coerceIn(300L, 1600L)))
        }
        saveStudioDefaultsAsync()
    }

    fun updateOverlayDarkness(darkness: Float) {
        _uiState.update { it.copy(videoConfig = it.videoConfig.copy(overlayDarkness = darkness.coerceIn(0.15f, 0.88f))) }
        saveStudioDefaultsAsync()
    }

    fun setScrimTint(tint: ScrimTint) {
        _uiState.update { it.copy(videoConfig = it.videoConfig.copy(scrimTint = tint)) }
        saveStudioDefaultsAsync()
    }

    fun updateFontScale(scale: Float) {
        _uiState.update { it.copy(videoConfig = it.videoConfig.copy(fontScale = scale.coerceIn(0.70f, 1.45f))) }
        saveStudioDefaultsAsync()
    }

    fun updateLineSpacing(multiplier: Float) {
        _uiState.update { it.copy(videoConfig = it.videoConfig.copy(lineSpacingMultiplier = multiplier.coerceIn(1.05f, 1.65f))) }
        saveStudioDefaultsAsync()
    }

    fun updateTextVerticalOffset(offset: Float) {
        _uiState.update { it.copy(videoConfig = it.videoConfig.copy(textVerticalOffset = offset.coerceIn(-0.22f, 0.22f))) }
        saveStudioDefaultsAsync()
    }

    fun updateTextGlowIntensity(intensity: Float) {
        _uiState.update { it.copy(videoConfig = it.videoConfig.copy(textGlowIntensity = intensity.coerceIn(0f, 1f))) }
        saveStudioDefaultsAsync()
    }

    fun updateTextBoxBackdropAlpha(alpha: Float) {
        _uiState.update { it.copy(videoConfig = it.videoConfig.copy(textBoxBackdropAlpha = alpha.coerceIn(0f, 0.72f))) }
        saveStudioDefaultsAsync()
    }

    fun setAyahBracketStyle(style: AyahBracketStyle) {
        _uiState.update { it.copy(videoConfig = it.videoConfig.copy(ayahBracketStyle = style)) }
        saveStudioDefaultsAsync()
    }

    fun setShowSurahHeader(show: Boolean) {
        _uiState.update { it.copy(videoConfig = it.videoConfig.copy(showSurahHeader = show)) }
        saveStudioDefaultsAsync()
    }

    fun updateCustomTopTag(tag: String) {
        _uiState.update { it.copy(videoConfig = it.videoConfig.copy(customTopTag = tag)) }
        saveStudioDefaultsAsync()
    }

    fun setShowBasmala(show: Boolean) {
        _uiState.update { it.copy(videoConfig = it.videoConfig.copy(showBasmala = show)) }
        saveStudioDefaultsAsync()
    }

    fun setTranslationMode(mode: TranslationMode) {
        _uiState.update { it.copy(videoConfig = it.videoConfig.copy(translationMode = mode)) }
        saveStudioDefaultsAsync()
    }

    fun setAnimationStyle(style: TextAnimationStyle) {
        _uiState.update { it.copy(videoConfig = it.videoConfig.copy(animationStyle = style)) }
        saveStudioDefaultsAsync()
    }

    fun setAspectRatio(ratio: VideoAspectRatio) {
        _uiState.update { it.copy(videoConfig = it.videoConfig.copy(aspectRatio = ratio)) }
        saveStudioDefaultsAsync()
    }

    fun setExportQuality(quality: ExportQuality) {
        _uiState.update { it.copy(videoConfig = it.videoConfig.copy(exportQuality = quality)) }
        saveStudioDefaultsAsync()
    }

    fun setExportFps(fps: Int) {
        val valid = if (fps >= 45) 60 else if (fps <= 26) 24 else 30
        _uiState.update { it.copy(videoConfig = it.videoConfig.copy(exportFps = valid)) }
        saveStudioDefaultsAsync()
    }

    fun setFontChoice(font: QuranFontChoice) {
        _uiState.update { it.copy(videoConfig = it.videoConfig.copy(fontChoice = font)) }
        saveStudioDefaultsAsync()
    }

    fun setColorTheme(theme: TextColorTheme) {
        _uiState.update { it.copy(videoConfig = it.videoConfig.copy(colorTheme = theme)) }
        saveStudioDefaultsAsync()
    }

    fun setWaveformStyle(style: WaveformStyle) {
        _uiState.update { it.copy(videoConfig = it.videoConfig.copy(waveformStyle = style)) }
        saveStudioDefaultsAsync()
    }

    fun setFrameStyle(style: FrameBorderStyle) {
        _uiState.update { it.copy(videoConfig = it.videoConfig.copy(frameStyle = style)) }
        saveStudioDefaultsAsync()
    }

    fun setParticleStyle(style: ParticleStyle) {
        _uiState.update { it.copy(videoConfig = it.videoConfig.copy(particleStyle = style)) }
        saveStudioDefaultsAsync()
    }

    fun setAmbientSound(preset: AmbientSoundPreset) {
        _uiState.update { it.copy(videoConfig = it.videoConfig.copy(ambientSound = preset)) }
        saveStudioDefaultsAsync()
    }

    fun updateAmbientVolume(volume: Float) {
        _uiState.update { it.copy(videoConfig = it.videoConfig.copy(ambientVolume = volume.coerceIn(0.05f, 0.45f))) }
        saveStudioDefaultsAsync()
    }

    fun setAudioReverb(reverb: AudioReverbPreset) {
        _uiState.update { it.copy(videoConfig = it.videoConfig.copy(audioReverb = reverb)) }
        saveStudioDefaultsAsync()
    }

    fun setWordHighlightMode(mode: WordHighlightMode) {
        _uiState.update { it.copy(videoConfig = it.videoConfig.copy(wordHighlightMode = mode)) }
        saveStudioDefaultsAsync()
    }

    fun setVideoColorFilter(filter: VideoColorFilter) {
        _uiState.update { it.copy(videoConfig = it.videoConfig.copy(videoColorFilter = filter)) }
        saveStudioDefaultsAsync()
    }

    fun setBackgroundMotion(motion: BackgroundMotionMode) {
        _uiState.update { it.copy(videoConfig = it.videoConfig.copy(backgroundMotion = motion)) }
        saveStudioDefaultsAsync()
    }

    fun updateVideoSlideSpeed(speed: Float) {
        _uiState.update {
            it.copy(videoConfig = it.videoConfig.copy(videoSlidePlaybackSpeed = speed.coerceIn(0.5f, 1.5f)))
        }
        saveStudioDefaultsAsync()
    }

    fun setAyahGapMode(mode: AyahGapMode) {
        _uiState.update { it.copy(videoConfig = it.videoConfig.copy(ayahGapMode = mode)) }
        saveStudioDefaultsAsync()
    }

    fun setIncludeIntro(include: Boolean) {
        _uiState.update { it.copy(videoConfig = it.videoConfig.copy(includeIntro = include)) }
        saveStudioDefaultsAsync()
    }

    fun setIncludeOutro(include: Boolean) {
        _uiState.update { it.copy(videoConfig = it.videoConfig.copy(includeOutro = include)) }
        saveStudioDefaultsAsync()
    }

    fun setShowOutroSadaqa(show: Boolean) {
        _uiState.update { it.copy(videoConfig = it.videoConfig.copy(showOutroSadaqa = show)) }
        saveStudioDefaultsAsync()
    }

    fun setAnimateLogoToOutro(animate: Boolean) {
        _uiState.update { it.copy(videoConfig = it.videoConfig.copy(animateLogoToOutro = animate)) }
        saveStudioDefaultsAsync()
    }

    fun setOutroLogoPosition(position: WatermarkPosition) {
        _uiState.update { it.copy(videoConfig = it.videoConfig.copy(outroLogoPosition = position)) }
        saveStudioDefaultsAsync()
    }

    fun setOutroSadaqaPosition(position: WatermarkPosition) {
        _uiState.update { it.copy(videoConfig = it.videoConfig.copy(outroSadaqaPosition = position)) }
        saveStudioDefaultsAsync()
    }

    fun setOutroLogoAnimation(animation: LogoAnimationStyle) {
        _uiState.update { it.copy(videoConfig = it.videoConfig.copy(outroLogoAnimation = animation)) }
        saveStudioDefaultsAsync()
    }

    fun updateOutroCallToAction(text: String) {
        _uiState.update { it.copy(videoConfig = it.videoConfig.copy(outroCallToAction = text)) }
        saveStudioDefaultsAsync()
    }

    fun setShowSafeZonesGuide(show: Boolean) {
        _uiState.update { it.copy(videoConfig = it.videoConfig.copy(showSafeZonesGuide = show)) }
    }

    fun resetStudioDefaults() {
        val current = _uiState.value.videoConfig
        _uiState.update {
            it.copy(
                videoConfig = VideoConfig(
                    surah = current.surah,
                    startAyah = current.startAyah,
                    endAyah = current.endAyah,
                    reciter = current.reciter
                )
            )
        }
        saveStudioDefaultsAsync()
        showStatus(studioText("تمت استعادة إعدادات الاستوديو الافتراضية"))
    }

    fun exportCoverThumbnail() {
        val loaded = (_uiState.value.ayahLoadState as? AyahLoadState.Loaded)?.ayahs
        if (loaded.isNullOrEmpty()) {
            showStatus(studioText("انتظر تحميل نص الآيات أولاً"))
            return
        }
        val cfg = _uiState.value.videoConfig
        val branding = _uiState.value.brandingConfig
        val activeIndex = _uiState.value.activePreviewAyahIndex.coerceIn(0, loaded.lastIndex)
        viewModelScope.launch {
            val result = withContext(Dispatchers.Default) {
                val estimatedAyahs = loaded.map { a ->
                    if (a.durationMs > 0L) a
                    else a.copy(durationMs = (a.arabicText.length * 65L).coerceIn(3200L, 14000L))
                }
                val segments = AyahSegmenter.buildTimedSegments(
                    ayahs = estimatedAyahs,
                    translationMode = cfg.translationMode,
                    initialOffsetMs = 0L
                )
                val targetAyahNum = estimatedAyahs[activeIndex].numberInSurah
                val targetSeg = segments.firstOrNull { it.ayahNumberInSurah == targetAyahNum }
                    ?: segments.firstOrNull()
                val totalMs = segments.lastOrNull()?.endMs ?: 5000L
                val sampleMs = if (targetSeg != null) {
                    targetSeg.startMs + ((targetSeg.endMs - targetSeg.startMs) * 0.55f).toLong()
                } else 500L

                val outW = if (cfg.exportQuality.is1080p) cfg.aspectRatio.width1080 else cfg.aspectRatio.width720
                val outH = if (cfg.exportQuality.is1080p) cfg.aspectRatio.height1080 else cfg.aspectRatio.height720

                val renderer = ShortFrameRenderer(
                    context = getApplication(),
                    config = cfg.copy(includeIntro = false, includeOutro = false),
                    branding = branding,
                    segments = segments,
                    introDurationMs = 0L,
                    recitationEndMs = totalMs,
                    totalDurationMs = totalMs,
                    width = outW,
                    height = outH
                )
                try {
                    val bmp = renderer.renderCoverBitmap(sampleMs)
                    try {
                        MediaStoreSaver.saveImageToGallery(
                            context = getApplication(),
                            bitmap = bmp,
                            displayTitle = "غلاف سورة ${cfg.surah.arabicName}"
                        )
                    } finally {
                        bmp.recycle()
                    }
                } finally {
                    renderer.release()
                }
            }
            result.fold(
                onSuccess = { msg -> showStatus(msg) },
                onFailure = { err -> showStatus(err.localizedMessage ?: "تعذر تصدير صورة الغلاف") }
            )
        }
    }

    fun stepPreviewAyah(delta: Int) {
        val loaded = (_uiState.value.ayahLoadState as? AyahLoadState.Loaded)?.ayahs ?: return
        if (loaded.isEmpty()) return
        val next = (_uiState.value.activePreviewAyahIndex + delta).coerceIn(0, loaded.lastIndex)
        _uiState.update { it.copy(activePreviewAyahIndex = next) }
    }

    fun selectPreviewAyahIndex(index: Int) {
        val loaded = (_uiState.value.ayahLoadState as? AyahLoadState.Loaded)?.ayahs ?: return
        if (index in loaded.indices) {
            _uiState.update { it.copy(activePreviewAyahIndex = index) }
        }
    }

    fun loadSelectedAyahs() {
        val cfg = _uiState.value.videoConfig
        fetchAyahsJob?.cancel()
        fetchAyahsJob = viewModelScope.launch {
            _uiState.update { it.copy(ayahLoadState = AyahLoadState.Loading) }
            val result = quranRepository.fetchAyahRange(
                surahNumber = cfg.surah.number,
                startAyah = cfg.startAyah,
                endAyah = cfg.endAyah
            )
            result.fold(
                onSuccess = { ayahs ->
                    _uiState.update {
                        it.copy(
                            ayahLoadState = AyahLoadState.Loaded(ayahs),
                            activePreviewAyahIndex = 0
                        )
                    }
                },
                onFailure = { err ->
                    val userMessage = when {
                        err.message?.contains("HTTP 404", ignoreCase = true) == true ||
                            err.message?.contains("not found", ignoreCase = true) == true ->
                            "تعذر العثور على بيانات الآيات حاليًا؛ تحقق من الاتصال ثم أعد المحاولة"
                        err is java.io.IOException || err.cause is java.io.IOException ->
                            "تعذر تحميل نص الآيات حاليًا؛ تحقق من الاتصال أو أعد المحاولة"
                        else -> "تعذر تحميل نص الآيات حاليًا؛ تحقق من الاتصال أو أعد المحاولة"
                    }
                    _uiState.update {
                        it.copy(
                            ayahLoadState = AyahLoadState.Error(userMessage)
                        )
                    }
                }
            )
        }
    }

    fun toggleAudioPreview() {
        if (audioPreviewState.value.isPlaying) {
            stopPreview()
            return
        }
        val loaded = (_uiState.value.ayahLoadState as? AyahLoadState.Loaded)?.ayahs
        if (loaded.isNullOrEmpty()) {
            showStatus(studioText("انتظر حتى يتم تحميل نص الآيات أولاً"))
            return
        }

        val cfg = _uiState.value.videoConfig
        previewPrepareJob?.cancel()
        previewPrepareJob = viewModelScope.launch {
            _uiState.update { it.copy(isPreparingPreviewAudio = true) }
            val audioResult = quranRepository.prepareAyahAudioClips(
                surahNumber = cfg.surah.number,
                reciter = cfg.reciter,
                ayahs = loaded
            )
            audioResult.fold(
                onSuccess = { clips ->
                    _uiState.update { it.copy(ayahLoadState = AyahLoadState.Loaded(clips)) }
                    audioPreviewController.startSeamless(
                        ayahClips = clips,
                        gapMode = cfg.ayahGapMode,
                        ambientPreset = cfg.ambientSound,
                        ambientVolume = cfg.ambientVolume,
                        audioReverb = cfg.audioReverb,
                        includeIntro = cfg.includeIntro,
                        includeOutro = cfg.includeOutro
                    )
                    _uiState.update { it.copy(isPreparingPreviewAudio = false) }
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isPreparingPreviewAudio = false) }
                    showStatus(err.localizedMessage ?: "تعذر تحميل التلاوة الصوتية")
                }
            )
        }
    }

    fun stopPreview() {
        previewPrepareJob?.cancel()
        audioPreviewController.stop()
        _uiState.update { it.copy(isPreparingPreviewAudio = false) }
    }

    /** Export for the Preview button and play the resulting MP4 in the preview surface. */
    fun previewVideo() {
        generateVideoShort(previewOnly = true)
    }

    fun generateVideoShort(previewOnly: Boolean = false) {
        stopPreview()
        val loaded = (_uiState.value.ayahLoadState as? AyahLoadState.Loaded)?.ayahs
        if (loaded.isNullOrEmpty()) {
            showStatus(studioText("يرجى التأكد من تحميل الآيات أولاً"))
            return
        }
        val cfg = _uiState.value.videoConfig
        val branding = _uiState.value.brandingConfig

        exportJob?.cancel()
        if (previewOnly) {
            activePreviewFile?.delete()
            activePreviewFile = null
            inProgressPreviewFile?.delete()
            inProgressPreviewFile = null
            File(getApplication<Application>().cacheDir, "studio-previews")
                .listFiles()
                ?.filter { it.isFile && it.extension.equals("mp4", ignoreCase = true) }
                ?.forEach { it.delete() }
            _uiState.update { it.copy(latestExportedPreview = null) }
        }
        exportJob = viewModelScope.launch {
            var outputFile: File? = null
            try {
                _uiState.update {
                    it.copy(exportState = ExportProgressState.PreparingMedia("تحميل التلاوة الصوتية...", 0, loaded.size))
                }
                val audioResult = quranRepository.prepareAyahAudioClips(
                    surahNumber = cfg.surah.number,
                    reciter = cfg.reciter,
                    ayahs = loaded
                ) { current, total ->
                    _uiState.update {
                        it.copy(
                            exportState = ExportProgressState.PreparingMedia(
                                "جاري جلب تلاوة الآية $current من $total...",
                                current,
                                total
                            )
                        )
                    }
                }

                val clips = audioResult.getOrElse { err ->
                    _uiState.update {
                        it.copy(exportState = ExportProgressState.Failed(err.localizedMessage ?: "تعذر تحميل الصوت"))
                    }
                    return@launch
                }

                val shortId = UUID.randomUUID().toString().take(8)
                val outFile = if (previewOnly) {
                    File(File(getApplication<Application>().cacheDir, "studio-previews"), "preview_$shortId.mp4")
                        .also { it.parentFile?.mkdirs() }
                } else {
                    File(
                        prefsRepository.getVideosDirectory(),
                        "tilawah_${cfg.surah.number}_${cfg.startAyah}_${cfg.endAyah}_$shortId.mp4"
                    )
                }
                outputFile = outFile
                if (previewOnly) inProgressPreviewFile = outFile

                val durationMs = videoExporter.exportMp4(
                    ayahs = clips,
                    videoConfig = cfg,
                    branding = branding,
                    outputFile = outFile
                ) { stageLabel, progress, currentFrame, totalFrames ->
                    if (stageLabel.contains("تجميع")) {
                        _uiState.update { it.copy(exportState = ExportProgressState.FinalizingMux) }
                    } else {
                        _uiState.update {
                            it.copy(
                                exportState = ExportProgressState.RenderingVideo(
                                    progress = progress,
                                    currentFrame = currentFrame,
                                    totalFrames = totalFrames
                                )
                            )
                        }
                    }
                }

                val rangeStr = if (cfg.startAyah == cfg.endAyah) {
                    "الآية ${ShortFrameRenderer.toArabicDigits(cfg.startAyah)}"
                } else {
                    "الآيات ${ShortFrameRenderer.toArabicDigits(cfg.startAyah)} - ${ShortFrameRenderer.toArabicDigits(cfg.endAyah)}"
                }

                val exported = ExportedShort(
                    id = shortId,
                    filePath = outFile.absolutePath,
                    title = "سورة ${cfg.surah.arabicName} ($rangeStr)",
                    surahName = cfg.surah.arabicName,
                    ayahRange = rangeStr,
                    reciterName = cfg.reciter.arabicName,
                    durationMs = durationMs,
                    createdAtMs = System.currentTimeMillis(),
                    fileSizeBytes = outFile.length(),
                    aspectRatioLabel = cfg.aspectRatio.shortLabel
                )
                if (!previewOnly) {
                    prefsRepository.saveExportedShortRecord(exported)
                    refreshLibrary()
                } else {
                    activePreviewFile = outFile
                    inProgressPreviewFile = null
                }
                _uiState.update {
                    it.copy(
                        exportState = if (previewOnly) ExportProgressState.Idle else ExportProgressState.Completed(exported),
                        latestExportedPreview = if (previewOnly) exported else it.latestExportedPreview
                    )
                }
            } catch (e: Exception) {
                if (previewOnly) {
                    outputFile?.delete()
                    if (inProgressPreviewFile == outputFile) inProgressPreviewFile = null
                }
                if (e is kotlinx.coroutines.CancellationException) {
                    _uiState.update { it.copy(exportState = ExportProgressState.Idle) }
                } else {
                    _uiState.update {
                        it.copy(
                            exportState = ExportProgressState.Failed(
                                e.localizedMessage ?: "حدث خطأ أثناء إنتاج الفيديو"
                            )
                        )
                    }
                }
            }
        }
    }

    fun cancelExport() {
        exportJob?.cancel()
        exportJob = null
        inProgressPreviewFile?.delete()
        inProgressPreviewFile = null
        if (activePreviewFile == null) {
            _uiState.update { it.copy(latestExportedPreview = null) }
        }
        _uiState.update { it.copy(exportState = ExportProgressState.Idle) }
    }

    fun dismissExportDialog() {
        _uiState.update { it.copy(exportState = ExportProgressState.Idle) }
    }

    override fun onCleared() {
        inProgressPreviewFile?.delete()
        activePreviewFile?.delete()
        audioPreviewController.stop()
        super.onCleared()
    }

    // Branding Updates
    fun updateChannelName(name: String) {
        saveBranding(_uiState.value.brandingConfig.copy(channelName = name))
    }

    fun updateBrandTagline(tagline: String) {
        saveBranding(_uiState.value.brandingConfig.copy(brandTagline = tagline))
    }

    fun updateLogoFromUri(uri: Uri) {
        viewModelScope.launch {
            val path = prefsRepository.persistPickedAsset(uri, "user_logo_${System.currentTimeMillis()}.png")
            if (path != null) {
                saveBranding(_uiState.value.brandingConfig.copy(logoPath = path))
                showStatus(studioText("تم حفظ شعارك الشخصي"))
            } else {
                showStatus(studioText("تعذر قراءة ملف الشعار"))
            }
        }
    }

    fun removeLogo() {
        saveBranding(_uiState.value.brandingConfig.copy(logoPath = null))
    }

    fun updateWatermarkPosition(pos: WatermarkPosition) {
        saveBranding(_uiState.value.brandingConfig.copy(watermarkPosition = pos))
    }

    fun updateWatermarkOpacity(opacity: Float) {
        saveBranding(_uiState.value.brandingConfig.copy(watermarkOpacity = opacity.coerceIn(0.25f, 1f)))
    }

    fun updateWatermarkSize(sizeRatio: Float) {
        saveBranding(_uiState.value.brandingConfig.copy(watermarkSizeRatio = sizeRatio.coerceIn(0.10f, 0.30f)))
    }

    fun updateWatermarkOffsets(offsetX: Float, offsetY: Float) {
        // Drag events arrive many times per second. Update Compose state
        // immediately, but do not start a DataStore write for every pixel;
        // that makes the finger movement stutter on slower devices.
        val config = _uiState.value.brandingConfig.copy(
            watermarkOffsetX = offsetX.coerceIn(-1.5f, 1.5f),
            watermarkOffsetY = offsetY.coerceIn(-1.5f, 1.5f)
        )
        _uiState.update { it.copy(brandingConfig = config) }
        invalidateExportedPreviewForConfigChange()
        brandingSaveJob?.cancel()
        brandingSaveJob = viewModelScope.launch {
            delay(250L)
            prefsRepository.saveBranding(config)
        }
    }

    fun setLogoShape(shape: LogoShape) {
        saveBranding(_uiState.value.brandingConfig.copy(logoShape = shape))
    }

    fun setLogoGlowBorder(glow: Boolean) {
        saveBranding(_uiState.value.brandingConfig.copy(logoGlowBorder = glow))
    }

    fun setLogoAnimationStyle(style: LogoAnimationStyle) {
        saveBranding(_uiState.value.brandingConfig.copy(logoAnimationStyle = style))
    }

    fun setShowChannelBadge(show: Boolean) {
        saveBranding(_uiState.value.brandingConfig.copy(showChannelBadge = show))
    }

    private fun saveBranding(config: BrandingConfig) {
        _uiState.update { it.copy(brandingConfig = config) }
        invalidateExportedPreviewForConfigChange()
        viewModelScope.launch {
            prefsRepository.saveBranding(config)
        }
    }

    private fun invalidateExportedPreviewForConfigChange() {
        // A previously rendered MP4 must not mask freshly changed outro settings.
        // Keep its file until the player is disposed or the next preview starts;
        // it is still deleted by generateVideoShort() or onCleared().
        if (_uiState.value.latestExportedPreview != null) {
            _uiState.update { it.copy(latestExportedPreview = null) }
        }
    }

    private fun saveStudioDefaultsAsync() {
        invalidateExportedPreviewForConfigChange()
        val cfg = _uiState.value.videoConfig
        viewModelScope.launch {
            prefsRepository.saveStudioDefaults(
                StudioDefaults(
                    reciterId = cfg.reciter.id,
                    bgPresetId = cfg.backgroundPresetId,
                    customBackgroundPath = cfg.customBackgroundPath,
                    customBackgroundIsVideo = cfg.customBackgroundIsVideo,
                    slideshowImages = cfg.slideshowImages,
                    transitionStyle = cfg.transitionStyle,
                    slideTimingMode = cfg.slideTimingMode,
                    transitionDurationMs = cfg.transitionDurationMs,
                    videoColorFilter = cfg.videoColorFilter,
                    backgroundMotion = cfg.backgroundMotion,
                    videoSlidePlaybackSpeed = cfg.videoSlidePlaybackSpeed,
                    overlayDarkness = cfg.overlayDarkness,
                    scrimTint = cfg.scrimTint,
                    fontScale = cfg.fontScale,
                    lineSpacingMultiplier = cfg.lineSpacingMultiplier,
                    textVerticalOffset = cfg.textVerticalOffset,
                    textGlowIntensity = cfg.textGlowIntensity,
                    textBoxBackdropAlpha = cfg.textBoxBackdropAlpha,
                    ayahBracketStyle = cfg.ayahBracketStyle,
                    wordHighlightMode = cfg.wordHighlightMode,
                    showSurahHeader = cfg.showSurahHeader,
                    customTopTag = cfg.customTopTag,
                    showBasmala = cfg.showBasmala,
                    translationMode = cfg.translationMode,
                    animationStyle = cfg.animationStyle,
                    aspectRatio = cfg.aspectRatio,
                    exportQuality = cfg.exportQuality,
                    exportFps = cfg.exportFps,
                    fontChoice = cfg.fontChoice,
                    colorTheme = cfg.colorTheme,
                    waveformStyle = cfg.waveformStyle,
                    frameStyle = cfg.frameStyle,
                    particleStyle = cfg.particleStyle,
                    ambientSound = cfg.ambientSound,
                    ambientVolume = cfg.ambientVolume,
                    audioReverb = cfg.audioReverb,
                    ayahGapMode = cfg.ayahGapMode,
                    includeIntro = cfg.includeIntro,
                    includeOutro = cfg.includeOutro,
                    showOutroSadaqa = cfg.showOutroSadaqa,
                    animateLogoToOutro = cfg.animateLogoToOutro,
                    outroLogoPosition = cfg.outroLogoPosition,
                    outroSadaqaPosition = cfg.outroSadaqaPosition,
                    outroLogoAnimation = cfg.outroLogoAnimation,
                    outroCallToAction = cfg.outroCallToAction
                )
            )
        }
    }

    fun saveShortToGallery(short: ExportedShort) {
        viewModelScope.launch {
            val res = MediaStoreSaver.saveVideoToGallery(
                context = getApplication(),
                videoFile = File(short.filePath),
                displayTitle = short.title
            )
            res.fold(
                onSuccess = { msg -> showStatus(msg) },
                onFailure = { err -> showStatus(err.localizedMessage ?: "تعذر الحفظ في المعرض") }
            )
        }
    }

    fun shareShort(short: ExportedShort) {
        MediaStoreSaver.shareVideo(getApplication(), File(short.filePath), short.title)
    }

    fun deleteShort(short: ExportedShort) {
        viewModelScope.launch {
            prefsRepository.deleteExportedShort(short.id)
            refreshLibrary()
            showStatus(studioText("تم حذف الفيديو"))
        }
    }

    fun showStatus(message: String) {
        _uiState.update { it.copy(statusMessage = message) }
    }

    fun consumeStatus() {
        _uiState.update { it.copy(statusMessage = null) }
    }

    companion object {
        const val MAX_AYAHS_PER_SHORT = 20
        const val MAX_SLIDESHOW_IMAGES = 10
    }
}
