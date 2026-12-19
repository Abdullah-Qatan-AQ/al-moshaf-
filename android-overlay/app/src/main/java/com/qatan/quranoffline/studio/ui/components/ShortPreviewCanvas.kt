package com.qatan.quranoffline.studio.ui.components

import com.qatan.quranoffline.studio.studioText
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.qatan.quranoffline.R
import com.qatan.quranoffline.studio.data.QuranCatalog
import com.qatan.quranoffline.studio.model.AyahBracketStyle
import com.qatan.quranoffline.studio.model.BackgroundMotionMode
import com.qatan.quranoffline.studio.model.BackgroundTransitionStyle
import com.qatan.quranoffline.studio.model.BrandingConfig
import com.qatan.quranoffline.studio.model.FrameBorderStyle
import com.qatan.quranoffline.studio.model.LogoShape
import com.qatan.quranoffline.studio.model.ParticleStyle
import com.qatan.quranoffline.studio.model.QuranFontChoice
import com.qatan.quranoffline.studio.model.SlideImageItem
import com.qatan.quranoffline.studio.model.SlideTimingMode
import com.qatan.quranoffline.studio.model.TextAnimationStyle
import com.qatan.quranoffline.studio.model.VideoAspectRatio
import com.qatan.quranoffline.studio.model.VideoColorFilter
import com.qatan.quranoffline.studio.model.VideoConfig
import com.qatan.quranoffline.studio.model.WatermarkPosition
import com.qatan.quranoffline.studio.model.WaveformStyle
import com.qatan.quranoffline.studio.model.WordHighlightMode
import com.qatan.quranoffline.studio.ui.AyahLoadState
import com.qatan.quranoffline.studio.ui.theme.AmiriFontFamily
import com.qatan.quranoffline.studio.ui.theme.CairoFontFamily
import com.qatan.quranoffline.studio.ui.theme.VideoObsidian
import com.qatan.quranoffline.studio.ui.theme.ReemKufiFontFamily
import com.qatan.quranoffline.studio.ui.theme.VideoEmerald
import com.qatan.quranoffline.studio.ui.theme.ScheherazadeFontFamily
import com.qatan.quranoffline.studio.video.AudioPreviewState
import com.qatan.quranoffline.studio.video.AyahSegmenter
import com.qatan.quranoffline.studio.video.ShortFrameRenderer
import com.qatan.quranoffline.studio.video.VideoSlideFrameSource
import com.qatan.quranoffline.studio.video.WordHighlightHelper
import kotlinx.coroutines.delay
import java.io.File
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun ShortPreviewCard(
    videoConfig: VideoConfig,
    brandingConfig: BrandingConfig,
    ayahLoadState: AyahLoadState,
    activePreviewIndex: Int,
    audioPreviewState: AudioPreviewState,
    isPreparingAudio: Boolean,
    onTogglePlay: () -> Unit,
    onStepAyah: (Int) -> Unit,
    exportedPreviewPath: String? = null,
    exportedPreviewAspectRatioLabel: String? = null,
    pauseVideoPlayback: Boolean = false,
    modifier: Modifier = Modifier
) {
    val exportedFile = exportedPreviewPath?.let(::File)?.takeIf { it.exists() && it.length() > 0L }
    if (exportedFile != null) {
        val exportedRatio = exportedPreviewAspectRatioLabel
            ?.split(":")
            ?.takeIf { it.size == 2 }
            ?.mapNotNull(String::toFloatOrNull)
            ?.takeIf { it.size == 2 && it[0] > 0f && it[1] > 0f }
            ?.let { it[0] / it[1] }
            ?: videoConfig.aspectRatio.previewRatio
        val exportedMaxWidth = when {
            exportedRatio > 1.2f -> 440.dp
            exportedRatio >= 0.9f -> 340.dp
            else -> 300.dp
        }
        Box(
            modifier = modifier
                .widthIn(max = exportedMaxWidth)
                .fillMaxWidth()
                .aspectRatio(exportedRatio)
                .clip(RoundedCornerShape(22.dp))
                .border(1.5.dp, Color(videoConfig.colorTheme.accentArgb).copy(alpha = 0.48f), RoundedCornerShape(22.dp))
                .background(VideoObsidian)
        ) {
            if (pauseVideoPlayback) {
                Box(Modifier.fillMaxSize().background(VideoObsidian))
            } else {
                VideoLoopPreview(
                    filePath = exportedFile.absolutePath,
                    playbackSpeed = 1.0f,
                    colorFilter = VideoColorFilter.NATURAL,
                    playAudio = true,
                    loop = false,
                    autoPlay = true,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
        return
    }

    val loadedAyahs = (ayahLoadState as? AyahLoadState.Loaded)?.ayahs.orEmpty()
    val effectiveAyahs = if (audioPreviewState.isPlaying && audioPreviewState.timedAyahs.isNotEmpty()) {
        audioPreviewState.timedAyahs
    } else loadedAyahs

    val introOffsetMs = if (audioPreviewState.isPlaying) audioPreviewState.introDurationMs else 0L
    val segments = remember(effectiveAyahs, videoConfig.translationMode, introOffsetMs) {
        if (effectiveAyahs.isNotEmpty()) {
            AyahSegmenter.buildTimedSegments(effectiveAyahs, videoConfig.translationMode, initialOffsetMs = introOffsetMs)
        } else emptyList()
    }

    val isIntroActive = audioPreviewState.isPlaying &&
        audioPreviewState.introDurationMs > 0L &&
        audioPreviewState.currentTimeMs < audioPreviewState.introDurationMs

    val isOutroActive = audioPreviewState.isPlaying &&
        videoConfig.includeOutro &&
        audioPreviewState.recitationEndMs > 0L &&
        audioPreviewState.currentTimeMs >= audioPreviewState.recitationEndMs

    val currentSegment = remember(
        segments,
        audioPreviewState.isPlaying,
        audioPreviewState.currentTimeMs,
        activePreviewIndex,
        effectiveAyahs
    ) {
        if (segments.isEmpty()) {
            null
        } else if (audioPreviewState.isPlaying) {
            segments.firstOrNull { audioPreviewState.currentTimeMs in it.startMs..it.endMs }
                ?: segments.lastOrNull()
        } else {
            val targetAyahNum = effectiveAyahs.getOrNull(activePreviewIndex)?.numberInSurah
            segments.firstOrNull { it.ayahNumberInSurah == targetAyahNum } ?: segments.firstOrNull()
        }
    }

    val preset = remember(videoConfig.backgroundPresetId) {
        QuranCatalog.backgroundPresets.firstOrNull { it.id == videoConfig.backgroundPresetId }
    }

    val effectiveSlides = remember(
        videoConfig.slideshowImages,
        videoConfig.customBackgroundPath,
        videoConfig.customBackgroundIsVideo,
        videoConfig.backgroundPresetId
    ) {
        if (videoConfig.slideshowImages.isNotEmpty()) {
            videoConfig.slideshowImages
        } else {
            listOf(
                SlideImageItem(
                    id = videoConfig.customBackgroundPath ?: videoConfig.backgroundPresetId,
                    titleAr = preset?.titleAr ?: "خلفية",
                    drawableResId = if (videoConfig.customBackgroundPath == null) preset?.drawableResId else null,
                    customFilePath = videoConfig.customBackgroundPath,
                    isVideo = videoConfig.customBackgroundIsVideo && videoConfig.customBackgroundPath != null
                )
            )
        }
    }

    var timedIdleSlideTick by remember { mutableIntStateOf(0) }
    LaunchedEffect(effectiveSlides.size, videoConfig.slideTimingMode, audioPreviewState.isPlaying) {
        if (effectiveSlides.size > 1 && !audioPreviewState.isPlaying && videoConfig.slideTimingMode != SlideTimingMode.SYNC_PER_AYAH) {
            val intervalMs = if (videoConfig.slideTimingMode == SlideTimingMode.EVERY_4_SECONDS) 3500L else 5000L
            while (true) {
                delay(intervalMs)
                timedIdleSlideTick = (timedIdleSlideTick + 1) % effectiveSlides.size
            }
        }
    }

    val activeSlideIndex = remember(
        effectiveSlides.size,
        videoConfig.slideTimingMode,
        audioPreviewState.isPlaying,
        audioPreviewState.currentTimeMs,
        currentSegment,
        effectiveAyahs,
        activePreviewIndex,
        timedIdleSlideTick
    ) {
        if (effectiveSlides.size <= 1) 0
        else if (audioPreviewState.isPlaying) {
            when (videoConfig.slideTimingMode) {
                SlideTimingMode.SYNC_PER_AYAH -> {
                    val idx = effectiveAyahs.indexOfFirst { it.numberInSurah == currentSegment?.ayahNumberInSurah }
                    (if (idx >= 0) idx else 0) % effectiveSlides.size
                }
                SlideTimingMode.EVERY_4_SECONDS -> ((audioPreviewState.currentTimeMs / 4000L).toInt()) % effectiveSlides.size
                SlideTimingMode.EVERY_6_SECONDS -> ((audioPreviewState.currentTimeMs / 6000L).toInt()) % effectiveSlides.size
            }
        } else {
            when (videoConfig.slideTimingMode) {
                SlideTimingMode.SYNC_PER_AYAH -> activePreviewIndex % effectiveSlides.size
                else -> timedIdleSlideTick % effectiveSlides.size
            }
        }
    }

    val quranFontFamily = when (videoConfig.fontChoice) {
        QuranFontChoice.AMIRI -> AmiriFontFamily
        QuranFontChoice.SCHEHERAZADE -> ScheherazadeFontFamily
        QuranFontChoice.REEM_KUFI -> ReemKufiFontFamily
        QuranFontChoice.CAIRO -> CairoFontFamily
    }
    val accentColor = Color(videoConfig.colorTheme.accentArgb)
    val primaryColor = Color(videoConfig.colorTheme.primaryArgb)
    val secondaryColor = Color(videoConfig.colorTheme.secondaryArgb)
    val scrimBaseColor = Color(0xFF000000 or videoConfig.scrimTint.rgbColor.toLong())

    var animClock by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(audioPreviewState.isPlaying, videoConfig.particleStyle, videoConfig.backgroundMotion) {
        while (audioPreviewState.isPlaying ||
            videoConfig.particleStyle != ParticleStyle.NONE ||
            videoConfig.backgroundMotion != BackgroundMotionMode.STATIC
        ) {
            animClock += 0.06f
            delay(50L)
        }
    }

    val composeColorFilter = remember(videoConfig.videoColorFilter) {
        VideoSlideFrameSource.buildColorMatrix(videoConfig.videoColorFilter)?.let { cm ->
            ColorFilter.colorMatrix(ColorMatrix(cm.array))
        }
    }

    val maxCardWidth = when (videoConfig.aspectRatio) {
        VideoAspectRatio.VERTICAL_9_16 -> 300.dp
        VideoAspectRatio.SQUARE_1_1 -> 340.dp
        VideoAspectRatio.LANDSCAPE_16_9 -> 440.dp
    }

    Box(
        modifier = modifier
            .widthIn(max = maxCardWidth)
            .fillMaxWidth()
            .aspectRatio(videoConfig.aspectRatio.previewRatio)
            .clip(RoundedCornerShape(22.dp))
            .border(1.5.dp, accentColor.copy(alpha = 0.48f), RoundedCornerShape(22.dp))
            .background(VideoObsidian)
    ) {
        // 1. Multi-Image Slideshow Background with Configurable Transitions
        val currentSlide = effectiveSlides.getOrElse(activeSlideIndex) { effectiveSlides.first() }
        AnimatedContent(
            targetState = activeSlideIndex to currentSlide,
            transitionSpec = {
                val dur = videoConfig.transitionDurationMs.toInt().coerceIn(250, 1500)
                val resolvedStyle = if (videoConfig.transitionStyle == BackgroundTransitionStyle.RANDOM_MIX) {
                    val styles = listOf(
                        BackgroundTransitionStyle.CROSSFADE,
                        BackgroundTransitionStyle.ZOOM_FADE,
                        BackgroundTransitionStyle.SLIDE_LEFT,
                        BackgroundTransitionStyle.SLIDE_RIGHT,
                        BackgroundTransitionStyle.WIPE_VERTICAL
                    )
                    styles[targetState.first % styles.size]
                } else videoConfig.transitionStyle

                when (resolvedStyle) {
                    BackgroundTransitionStyle.CROSSFADE -> {
                        fadeIn(tween(dur)) togetherWith fadeOut(tween(dur))
                    }
                    BackgroundTransitionStyle.ZOOM_FADE -> {
                        (fadeIn(tween(dur)) + scaleIn(initialScale = 1.12f, animationSpec = tween(dur))) togetherWith
                            (fadeOut(tween(dur)) + scaleOut(targetScale = 0.94f, animationSpec = tween(dur)))
                    }
                    BackgroundTransitionStyle.SLIDE_LEFT -> {
                        (slideInHorizontally(tween(dur)) { it / 2 } + fadeIn(tween(dur))) togetherWith
                            (slideOutHorizontally(tween(dur)) { -it / 2 } + fadeOut(tween(dur)))
                    }
                    BackgroundTransitionStyle.SLIDE_RIGHT -> {
                        (slideInHorizontally(tween(dur)) { -it / 2 } + fadeIn(tween(dur))) togetherWith
                            (slideOutHorizontally(tween(dur)) { it / 2 } + fadeOut(tween(dur)))
                    }
                    BackgroundTransitionStyle.WIPE_VERTICAL -> {
                        (slideInVertically(tween(dur)) { it / 3 } + fadeIn(tween(dur))) togetherWith
                            (slideOutVertically(tween(dur)) { -it / 3 } + fadeOut(tween(dur)))
                    }
                    BackgroundTransitionStyle.RANDOM_MIX -> {
                        fadeIn(tween(dur)) togetherWith fadeOut(tween(dur))
                    }
                }
            },
            label = "bg_slideshow_transition",
            modifier = Modifier.fillMaxSize()
        ) { (_, slide) ->
            val motionModifier = when (videoConfig.backgroundMotion) {
                BackgroundMotionMode.KEN_BURNS_ZOOM -> {
                    val s = 1.0f + 0.06f * (0.5f + 0.5f * sin(animClock * 0.22f))
                    Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = s
                            scaleY = s
                        }
                }
                BackgroundMotionMode.SLOW_PAN -> {
                    val tx = sin(animClock * 0.22f) * 14f
                    Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = 1.07f
                            scaleY = 1.07f
                            translationX = tx
                        }
                }
                BackgroundMotionMode.STATIC -> Modifier.fillMaxSize()
            }

            when {
                slide.isVideo && slide.customFilePath != null -> {
                    if (pauseVideoPlayback) {
                        val thumbnailPath = slide.thumbnailPath
                        if (thumbnailPath != null) {
                            AsyncImage(
                                model = File(thumbnailPath),
                                contentDescription = slide.titleAr,
                                contentScale = ContentScale.Crop,
                                colorFilter = composeColorFilter,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Box(Modifier.fillMaxSize().background(VideoObsidian))
                        }
                    } else {
                        VideoLoopPreview(
                            filePath = slide.customFilePath,
                            playbackSpeed = videoConfig.videoSlidePlaybackSpeed,
                            colorFilter = videoConfig.videoColorFilter,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
                slide.customFilePath != null -> {
                    AsyncImage(
                        model = File(slide.customFilePath),
                        contentDescription = slide.titleAr,
                        contentScale = ContentScale.Crop,
                        colorFilter = composeColorFilter,
                        modifier = motionModifier
                    )
                }
                slide.drawableResId != null -> {
                    Image(
                        painter = painterResource(id = slide.drawableResId),
                        contentDescription = slide.titleAr,
                        contentScale = ContentScale.Crop,
                        colorFilter = composeColorFilter,
                        modifier = motionModifier
                    )
                }
                else -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color(preset?.gradientTopColor ?: 0xFF071A15),
                                        Color(preset?.gradientBottomColor ?: 0xFF0E3328)
                                    )
                                )
                            )
                    )
                }
            }
        }

        // 2. Tinted Dark Atmosphere Scrim
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            scrimBaseColor.copy(alpha = (videoConfig.overlayDarkness * 0.85f).coerceIn(0.15f, 0.88f)),
                            scrimBaseColor.copy(alpha = videoConfig.overlayDarkness.coerceIn(0.18f, 0.92f)),
                            scrimBaseColor.copy(alpha = (videoConfig.overlayDarkness * 1.15f).coerceIn(0.28f, 0.95f))
                        )
                    )
                )
        )

        // 3. Ambient Particles Layer
        if (videoConfig.particleStyle != ParticleStyle.NONE) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val count = 18
                for (i in 0 until count) {
                    val speed = 0.35f + (i % 4) * 0.14f
                    val px = (((i * 7919) % 1000) / 1000f + sin(animClock * speed + i) * 0.03f) * size.width
                    val rawY = (((i * 3571) % 1000) / 1000f - (animClock * 0.018f * speed))
                    val py = ((rawY % 1f + 1f) % 1f) * size.height
                    val twinkle = (0.35f + 0.65f * abs(sin(animClock * 0.8f + i * 1.3f)))
                    val pColor = accentColor.copy(alpha = twinkle * 0.45f)

                    when (videoConfig.particleStyle) {
                        ParticleStyle.GOLDEN_DUST -> {
                            drawCircle(pColor, radius = (1.6f + (i % 3) * 0.8f).dp.toPx(), center = Offset(px, py))
                        }
                        ParticleStyle.SOFT_BOKEH -> {
                            drawCircle(pColor.copy(alpha = twinkle * 0.18f), radius = (6f + (i % 4) * 2.5f).dp.toPx(), center = Offset(px, py))
                        }
                        ParticleStyle.TWINKLE_STARS -> {
                            val arm = (2.5f + (i % 3)).dp.toPx() * twinkle
                            drawLine(pColor, Offset(px - arm, py), Offset(px + arm, py), strokeWidth = 1.dp.toPx())
                            drawLine(pColor, Offset(px, py - arm), Offset(px, py + arm), strokeWidth = 1.dp.toPx())
                        }
                        ParticleStyle.NONE -> Unit
                    }
                }
            }
        }

        // 4. Ornamental Frame Border
        if (videoConfig.frameStyle != FrameBorderStyle.NONE) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(10.dp)
                    .border(0.8.dp, accentColor.copy(alpha = 0.32f), RoundedCornerShape(14.dp))
            )
            if (videoConfig.frameStyle == FrameBorderStyle.DOUBLE_ROYAL) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(15.dp)
                        .border(0.6.dp, accentColor.copy(alpha = 0.48f), RoundedCornerShape(10.dp))
                )
            } else if (videoConfig.frameStyle == FrameBorderStyle.GOLD_CORNERS) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val c = 6.dp.toPx()
                    val len = 14.dp.toPx()
                    val stroke = 2.dp.toPx()
                    val color = accentColor.copy(alpha = 0.72f)
                    drawLine(color, Offset(c, c), Offset(c + len, c), stroke, StrokeCap.Round)
                    drawLine(color, Offset(c, c), Offset(c, c + len), stroke, StrokeCap.Round)
                    drawLine(color, Offset(size.width - c, c), Offset(size.width - c - len, c), stroke, StrokeCap.Round)
                    drawLine(color, Offset(size.width - c, c), Offset(size.width - c, c + len), stroke, StrokeCap.Round)
                    drawLine(color, Offset(c, size.height - c), Offset(c + len, size.height - c), stroke, StrokeCap.Round)
                    drawLine(color, Offset(c, size.height - c), Offset(c, size.height - c - len), stroke, StrokeCap.Round)
                    drawLine(color, Offset(size.width - c, size.height - c), Offset(size.width - c - len, size.height - c), stroke, StrokeCap.Round)
                    drawLine(color, Offset(size.width - c, size.height - c), Offset(size.width - c, size.height - c - len), stroke, StrokeCap.Round)
                }
            }
        }

        // Slide counter & video badge if slideshow or video active
        if (effectiveSlides.size > 1 || currentSlide.isVideo) {
            val badgeText = when {
                effectiveSlides.size > 1 && currentSlide.isVideo ->
                    "فيديو ${ShortFrameRenderer.toArabicDigits(activeSlideIndex + 1)}/${ShortFrameRenderer.toArabicDigits(effectiveSlides.size)}"
                effectiveSlides.size > 1 ->
                    "خلفية ${ShortFrameRenderer.toArabicDigits(activeSlideIndex + 1)}/${ShortFrameRenderer.toArabicDigits(effectiveSlides.size)}"
                else -> "خلفية فيديو"
            }
            Surface(
                color = VideoObsidian.copy(alpha = 0.68f),
                shape = RoundedCornerShape(50),
                border = BorderStroke(0.6.dp, accentColor.copy(alpha = 0.45f)),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 14.dp, end = 14.dp)
            ) {
                Text(
                    text = badgeText,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, color = accentColor),
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
        }

        // 5. Surah Header Pill + Custom Top Tag
        if (videoConfig.showSurahHeader && !isIntroActive && !isOutroActive) {
            val topPad = if (brandingConfig.watermarkPosition in listOf(
                    WatermarkPosition.TOP_START,
                    WatermarkPosition.TOP_CENTER,
                    WatermarkPosition.TOP_END
                )
            ) 56.dp else 18.dp

            Column(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = topPad, start = 16.dp, end = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (videoConfig.customTopTag.isNotBlank()) {
                    Text(
                        text = videoConfig.customTopTag,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = CairoFontFamily,
                            color = primaryColor.copy(alpha = 0.88f),
                            fontSize = 9.5.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                }
                Surface(
                    color = VideoObsidian.copy(alpha = 0.65f),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(0.75.dp, accentColor.copy(alpha = 0.58f))
                ) {
                    Text(
                        text = "سورة ${videoConfig.surah.arabicName} • ${videoConfig.reciter.arabicName}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = CairoFontFamily,
                            color = accentColor,
                            fontSize = 10.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }

                if (videoConfig.showBasmala &&
                    videoConfig.startAyah == 1 &&
                    videoConfig.surah.number != 1 &&
                    videoConfig.surah.number != 9 &&
                    videoConfig.aspectRatio != VideoAspectRatio.LANDSCAPE_16_9
                ) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ",
                        fontFamily = quranFontFamily,
                        fontSize = 12.sp,
                        color = accentColor.copy(alpha = 0.9f),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        // 6. Center Content (Intro Card / Outro Card / Ayah Calligraphy)
        val verticalPad = if (videoConfig.aspectRatio == VideoAspectRatio.LANDSCAPE_16_9) 46.dp else 74.dp
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    horizontal = if (isOutroActive) 0.dp else 18.dp,
                    vertical = if (isOutroActive) 0.dp else verticalPad
                ),
            contentAlignment = Alignment.Center
        ) {
            val yOffsetDp = maxHeight * videoConfig.textVerticalOffset * 0.42f
            val previewContentHeight = maxHeight

            when {
                isIntroActive -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "سورة ${videoConfig.surah.arabicName}",
                            fontFamily = quranFontFamily,
                            fontSize = 24.sp,
                            color = accentColor,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "بصوت القارئ: ${videoConfig.reciter.arabicName}",
                            fontFamily = CairoFontFamily,
                            fontSize = 12.sp,
                            color = primaryColor,
                            textAlign = TextAlign.Center
                        )
                    }
                }
                isOutroActive -> {
                    val outroGroupAlignment = when (videoConfig.outroLogoPosition) {
                        WatermarkPosition.TOP_START -> AbsoluteAlignment.TopRight
                        WatermarkPosition.TOP_CENTER -> Alignment.TopCenter
                        WatermarkPosition.TOP_END -> AbsoluteAlignment.TopLeft
                        WatermarkPosition.CENTER -> Alignment.Center
                        WatermarkPosition.BOTTOM_START -> AbsoluteAlignment.BottomRight
                        WatermarkPosition.BOTTOM_CENTER -> Alignment.BottomCenter
                        WatermarkPosition.BOTTOM_END -> AbsoluteAlignment.BottomLeft
                    }
                    val logoPreviewSize = minOf(maxWidth * 0.34f, previewContentHeight * 0.14f)
                    val logoClipShape = when (brandingConfig.logoShape) {
                        LogoShape.CIRCLE -> CircleShape
                        LogoShape.ROUNDED -> RoundedCornerShape(12.dp)
                        LogoShape.ORIGINAL -> androidx.compose.ui.graphics.RectangleShape
                    }
                    Column(
                        modifier = Modifier
                            .align(outroGroupAlignment)
                            .padding(12.dp)
                            .widthIn(max = (maxWidth - 24.dp).coerceAtLeast(1.dp)),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        brandingConfig.logoPath?.let { logoPath ->
                            AsyncImage(
                                model = File(logoPath),
                                contentDescription = "شعار الخاتمة",
                                contentScale = if (brandingConfig.logoShape == LogoShape.CIRCLE) {
                                    ContentScale.Crop
                                } else {
                                    ContentScale.Fit
                                },
                                modifier = Modifier
                                    .size(logoPreviewSize)
                                    .clip(logoClipShape)
                                    .then(
                                        if (brandingConfig.logoGlowBorder) {
                                            Modifier.border(1.6.dp, accentColor, logoClipShape)
                                        } else Modifier
                                    )
                            )
                        }

                        if (videoConfig.showOutroSadaqa) {
                            Text(
                                text = "صَدَقَ اللَّهُ الْعَظِيمُ",
                                fontFamily = quranFontFamily,
                                fontSize = 19.sp,
                                color = accentColor,
                                textAlign = TextAlign.Center
                            )
                        }

                        brandingConfig.channelName.trim().takeIf { it.isNotEmpty() }?.let { channel ->
                            Text(
                                text = channel,
                                fontFamily = CairoFontFamily,
                                fontSize = 13.sp,
                                color = accentColor,
                                textAlign = TextAlign.Center
                            )
                        }
                        brandingConfig.brandTagline.trim().takeIf { it.isNotEmpty() }?.let { tagline ->
                            Text(
                                text = tagline,
                                fontFamily = CairoFontFamily,
                                fontSize = 11.sp,
                                color = primaryColor,
                                textAlign = TextAlign.Center
                            )
                        }
                        videoConfig.outroCallToAction.trim().takeIf { it.isNotEmpty() }?.let { callToAction ->
                            Text(
                                text = callToAction,
                                fontFamily = CairoFontFamily,
                                fontSize = 11.sp,
                                color = primaryColor,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
                ayahLoadState is AyahLoadState.Loading -> {
                    CircularProgressIndicator(
                        color = accentColor,
                        modifier = Modifier.size(28.dp),
                        strokeWidth = 2.5.dp
                    )
                }
                ayahLoadState is AyahLoadState.Error -> {
                    Text(
                        text = ayahLoadState.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Center
                    )
                }
                ayahLoadState is AyahLoadState.Loaded && currentSegment != null -> {
                    AnimatedContent(
                        targetState = currentSegment,
                        transitionSpec = {
                            when (videoConfig.animationStyle) {
                                TextAnimationStyle.FADE_GLOW -> fadeIn(tween(260)) togetherWith fadeOut(tween(200))
                                TextAnimationStyle.SLIDE_UP -> (slideInVertically(tween(280)) { it / 4 } + fadeIn(tween(280))) togetherWith
                                    (slideOutVertically(tween(200)) { -it / 5 } + fadeOut(tween(200)))
                                TextAnimationStyle.SCALE_REVEAL -> (scaleIn(initialScale = 0.90f, animationSpec = tween(280)) + fadeIn(tween(280))) togetherWith
                                    fadeOut(tween(200))
                                TextAnimationStyle.STEADY_CALLIGRAPHY -> fadeIn(tween(120)) togetherWith fadeOut(tween(120))
                            }
                        },
                        modifier = Modifier.offset(y = yOffsetDp),
                        label = "ayah_transition"
                    ) { seg ->
                        val ayahSuffix = if (seg.showAyahEndMarker) {
                            when (videoConfig.ayahBracketStyle) {
                                AyahBracketStyle.ORNATE -> " ﴿${ShortFrameRenderer.toArabicDigits(seg.ayahNumberInSurah)}﴾"
                                AyahBracketStyle.SIMPLE -> " (${ShortFrameRenderer.toArabicDigits(seg.ayahNumberInSurah)})"
                                AyahBracketStyle.HIDDEN -> ""
                            }
                        } else ""
                        val fullDisplay = seg.arabicText + ayahSuffix

                        val baseFontSp = when {
                            fullDisplay.length <= 55 -> 19f
                            fullDisplay.length <= 105 -> 16f
                            fullDisplay.length <= 160 -> 14f
                            else -> 12f
                        } * videoConfig.fontScale

                        val cardShape = RoundedCornerShape(16.dp)
                        val boxMod = if (videoConfig.textBoxBackdropAlpha > 0.02f) {
                            Modifier
                                .clip(cardShape)
                                .background(VideoObsidian.copy(alpha = videoConfig.textBoxBackdropAlpha))
                                .border(0.6.dp, accentColor.copy(alpha = 0.25f), cardShape)
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                        } else Modifier

                        val segProgress = if (audioPreviewState.isPlaying) {
                            val dur = (seg.endMs - seg.startMs).coerceAtLeast(1L).toFloat()
                            ((audioPreviewState.currentTimeMs - seg.startMs).toFloat() / dur).coerceIn(0f, 1f)
                        } else {
                            0.35f
                        }

                        val styledAyahText = remember(
                            fullDisplay,
                            videoConfig.wordHighlightMode,
                            segProgress,
                            primaryColor,
                            accentColor
                        ) {
                            buildAnnotatedString {
                                append(fullDisplay)
                                if (videoConfig.wordHighlightMode != WordHighlightMode.NONE) {
                                    val wordRanges = WordHighlightHelper.computeWordRanges(seg.arabicText)
                                    val activeIdx = WordHighlightHelper.activeWordIndex(wordRanges.size, segProgress)
                                    wordRanges.forEachIndexed { idx, range ->
                                        val wordColor = when (videoConfig.wordHighlightMode) {
                                            WordHighlightMode.WORD_BY_WORD_GOLD ->
                                                if (idx <= activeIdx) accentColor else primaryColor
                                            WordHighlightMode.ACTIVE_WORD_SPOTLIGHT ->
                                                if (idx == activeIdx) accentColor else primaryColor.copy(alpha = 0.68f)
                                            WordHighlightMode.NONE -> primaryColor
                                        }
                                        addStyle(SpanStyle(color = wordColor), range.first, range.last + 1)
                                    }
                                    if (ayahSuffix.isNotEmpty() && seg.arabicText.length < fullDisplay.length) {
                                        addStyle(
                                            SpanStyle(color = accentColor),
                                            seg.arabicText.length,
                                            fullDisplay.length
                                        )
                                    }
                                }
                            }
                        }

                        Column(
                            modifier = boxMod,
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = styledAyahText,
                                style = TextStyle(
                                    fontFamily = quranFontFamily,
                                    fontSize = baseFontSp.sp,
                                    lineHeight = (baseFontSp * (videoConfig.lineSpacingMultiplier * 1.28f)).sp,
                                    color = primaryColor,
                                    shadow = if (videoConfig.textGlowIntensity > 0.05f) {
                                        Shadow(
                                            color = accentColor.copy(alpha = videoConfig.textGlowIntensity * 0.55f),
                                            offset = Offset.Zero,
                                            blurRadius = 12f * videoConfig.textGlowIntensity
                                        )
                                    } else null
                                ),
                                textAlign = TextAlign.Center
                            )
                            val secondary = seg.secondaryText?.takeIf { it.isNotBlank() }
                            if (secondary != null) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Box(
                                    modifier = Modifier
                                        .width(68.dp)
                                        .height(1.dp)
                                        .background(accentColor.copy(alpha = 0.45f))
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = secondary,
                                    fontFamily = CairoFontFamily,
                                    fontSize = (10f * videoConfig.fontScale).coerceIn(8.5f, 12.5f).sp,
                                    lineHeight = 14.5.sp,
                                    color = secondaryColor.copy(alpha = 0.85f),
                                    textAlign = TextAlign.Center,
                                    maxLines = 5,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        // 7. Audio Visualizer
        if (videoConfig.waveformStyle != WaveformStyle.NONE && !isIntroActive && !isOutroActive) {
            val clipProgress = if (audioPreviewState.isPlaying && audioPreviewState.totalDurationMs > 0L) {
                (audioPreviewState.currentTimeMs.toFloat() / audioPreviewState.totalDurationMs.toFloat()).coerceIn(0f, 1f)
            } else 0f

            Canvas(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 64.dp, start = 44.dp, end = 44.dp)
                    .fillMaxWidth()
                    .height(26.dp)
            ) {
                when (videoConfig.waveformStyle) {
                    WaveformStyle.CLASSIC_BARS -> {
                        val barCount = 22
                        val step = size.width / (barCount - 1).coerceAtLeast(1)
                        val midY = size.height * 0.40f
                        for (i in 0 until barCount) {
                            val dist = abs(i - (barCount - 1) / 2f) / (barCount / 2f)
                            val env = 1f - dist * 0.6f
                            val amp = if (audioPreviewState.isPlaying) {
                                (0.3f + 0.7f * abs(sin(animClock * 4f + i * 0.65f))) * 9.dp.toPx() * env
                            } else {
                                (0.35f + 0.45f * abs(sin(i * 0.7f))) * 5.dp.toPx() * env
                            }
                            val x = i * step
                            drawLine(
                                color = if (i / barCount.toFloat() <= clipProgress) accentColor else VideoEmerald.copy(alpha = 0.65f),
                                start = Offset(x, midY - amp),
                                end = Offset(x, midY + amp),
                                strokeWidth = 2.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                        }
                    }
                    WaveformStyle.CIRCULAR_HALO -> {
                        val cx = size.width / 2f
                        val cy = size.height * 0.42f
                        val baseR = 6.dp.toPx()
                        val spokes = 20
                        for (i in 0 until spokes) {
                            val ang = (i.toDouble() / spokes) * 2.0 * PI
                            val pulse = if (audioPreviewState.isPlaying) {
                                2.dp.toPx() + abs(sin(animClock * 4f + i * 0.7)).toFloat() * 5.dp.toPx()
                            } else 3.dp.toPx()
                            drawLine(
                                color = accentColor.copy(alpha = 0.85f),
                                start = Offset(cx + (cos(ang) * baseR).toFloat(), cy + (sin(ang) * baseR).toFloat()),
                                end = Offset(cx + (cos(ang) * (baseR + pulse)).toFloat(), cy + (sin(ang) * (baseR + pulse)).toFloat()),
                                strokeWidth = 1.6.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                        }
                    }
                    WaveformStyle.MINIMAL_LINE, WaveformStyle.NONE -> Unit
                }

                val barY = size.height - 2.dp.toPx()
                drawLine(
                    color = Color.White.copy(alpha = 0.25f),
                    start = Offset(0f, barY),
                    end = Offset(size.width, barY),
                    strokeWidth = 2.dp.toPx(),
                    cap = StrokeCap.Round
                )
                if (clipProgress > 0f) {
                    drawLine(
                        color = accentColor,
                        start = Offset(0f, barY),
                        end = Offset(size.width * clipProgress, barY),
                        strokeWidth = 2.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
            }
        }

        // 8. Animated Watermark Logo & Channel Badge (with Outro Center Glide!)
        if (!isOutroActive) {
            WatermarkPreviewOverlay(
                brandingConfig = brandingConfig,
                accentColor = accentColor,
                isOutroActive = false,
                modifier = Modifier.fillMaxSize()
            )
        }

        // 9. Safe Zone Guide Overlay
        if (videoConfig.showSafeZonesGuide) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val dash = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                drawRect(
                    color = Color.Red.copy(alpha = 0.20f),
                    topLeft = Offset(size.width * 0.82f, size.height * 0.42f),
                    size = Size(size.width * 0.16f, size.height * 0.42f)
                )
                drawRect(
                    color = Color.Red.copy(alpha = 0.20f),
                    topLeft = Offset(0f, size.height * 0.82f),
                    size = Size(size.width, size.height * 0.18f)
                )
                drawRect(
                    color = Color.Green.copy(alpha = 0.55f),
                    topLeft = Offset(size.width * 0.08f, size.height * 0.14f),
                    size = Size(size.width * 0.72f, size.height * 0.66f),
                    style = Stroke(width = 1.5.dp.toPx(), pathEffect = dash)
                )
            }
        }

        // 10. Interactive Preview Controls
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (!audioPreviewState.isPlaying && loadedAyahs.size > 1) {
                Surface(
                    color = VideoObsidian.copy(alpha = 0.78f),
                    shape = CircleShape,
                    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f))
                ) {
                    IconButton(
                        onClick = { onStepAyah(-1) },
                        enabled = activePreviewIndex > 0,
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = studioText("الآية السابقة"),
                            tint = primaryColor,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Surface(
                onClick = onTogglePlay,
                color = accentColor,
                contentColor = VideoObsidian,
                shape = RoundedCornerShape(50),
                modifier = Modifier.testTag("preview_play_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    if (isPreparingAudio) {
                        CircularProgressIndicator(
                            color = VideoObsidian,
                            modifier = Modifier.size(15.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(
                            imageVector = if (audioPreviewState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = stringResource(R.string.preview_clip_button),
                            modifier = Modifier.size(17.dp)
                        )
                    }
                    Text(
                        text = if (audioPreviewState.isPlaying) {
                            stringResource(R.string.stop_preview_button)
                        } else {
                            studioText("تصدير ومعاينة الفيديو")
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = VideoObsidian
                    )
                }
            }

            if (!audioPreviewState.isPlaying && loadedAyahs.size > 1) {
                Surface(
                    color = VideoObsidian.copy(alpha = 0.78f),
                    shape = CircleShape,
                    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f))
                ) {
                    IconButton(
                        onClick = { onStepAyah(1) },
                        enabled = activePreviewIndex < loadedAyahs.lastIndex,
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDescription = studioText("الآية التالية"),
                            tint = primaryColor,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}
