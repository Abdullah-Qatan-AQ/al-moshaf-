package com.qatan.quranoffline.studio.video

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorMatrixColorFilter
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.text.Layout
import android.text.Spannable
import android.text.SpannableStringBuilder
import android.text.StaticLayout
import android.text.TextPaint
import android.text.TextDirectionHeuristics
import android.text.style.ForegroundColorSpan
import androidx.core.content.res.ResourcesCompat
import com.qatan.quranoffline.R
import com.qatan.quranoffline.studio.data.QuranCatalog
import com.qatan.quranoffline.studio.model.AyahBracketStyle
import com.qatan.quranoffline.studio.model.AyahContent
import com.qatan.quranoffline.studio.model.BackgroundMotionMode
import com.qatan.quranoffline.studio.model.BackgroundTransitionStyle
import com.qatan.quranoffline.studio.model.BrandingConfig
import com.qatan.quranoffline.studio.model.FrameBorderStyle
import com.qatan.quranoffline.studio.model.LogoAnimationStyle
import com.qatan.quranoffline.studio.model.LogoShape
import com.qatan.quranoffline.studio.model.ParticleStyle
import com.qatan.quranoffline.studio.model.SlideTimingMode
import com.qatan.quranoffline.studio.model.TextAnimationStyle
import com.qatan.quranoffline.studio.model.TranslationMode
import com.qatan.quranoffline.studio.model.VideoConfig
import com.qatan.quranoffline.studio.model.WatermarkPosition
import com.qatan.quranoffline.studio.model.WaveformStyle
import com.qatan.quranoffline.studio.model.WordHighlightMode
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

data class TimedAyahSegment(
    val ayahNumberInSurah: Int,
    val arabicText: String,
    val secondaryText: String?,
    val startMs: Long,
    val endMs: Long,
    val showAyahEndMarker: Boolean
)

object WordHighlightHelper {
    private val wordRegex = Regex("\\S+")

    fun computeWordRanges(text: String): List<IntRange> {
        return wordRegex.findAll(text).map { it.range }.toList()
    }

    fun activeWordIndex(wordCount: Int, progress: Float): Int {
        if (wordCount <= 0) return -1
        return (progress.coerceIn(0f, 0.999f) * wordCount).toInt().coerceIn(0, wordCount - 1)
    }
}

object AyahSegmenter {

    fun buildTimedSegments(
        ayahs: List<AyahContent>,
        translationMode: TranslationMode,
        initialOffsetMs: Long = 0L
    ): List<TimedAyahSegment> {
        val segments = mutableListOf<TimedAyahSegment>()
        var cursorMs = initialOffsetMs

        for (ayah in ayahs) {
            val dur = ayah.durationMs.coerceAtLeast(800L)
            val secondary = when (translationMode) {
                TranslationMode.NONE -> null
                TranslationMode.ARABIC_TAFSIR -> ayah.tafsirArabic
                TranslationMode.ENGLISH_PICKTHALL -> ayah.englishTranslation
                TranslationMode.DUAL_ARABIC_ENGLISH -> {
                    listOfNotNull(
                        ayah.tafsirArabic?.takeIf { it.isNotBlank() },
                        ayah.englishTranslation?.takeIf { it.isNotBlank() }
                    ).joinToString("\n").takeIf { it.isNotBlank() }
                }
                TranslationMode.INDONESIAN -> ayah.indonesianTranslation
            }

            val chunks = splitTextBalanced(ayah.arabicText, maxChars = 145)
            val secondaryChunks = if (secondary != null && chunks.size > 1) {
                splitTextBalanced(secondary, maxChars = (secondary.length / chunks.size).coerceAtLeast(60))
            } else {
                listOfNotNull(secondary)
            }

            val totalWeight = chunks.sumOf { it.length.coerceAtLeast(1) }.toFloat()
            var chunkStart = cursorMs

            chunks.forEachIndexed { idx, chunkText ->
                val isLast = idx == chunks.lastIndex
                val weight = chunkText.length.coerceAtLeast(1) / totalWeight
                val chunkEnd = if (isLast) cursorMs + dur else chunkStart + (dur * weight).toLong()
                val secText = when {
                    secondary == null -> null
                    chunks.size == 1 -> secondary
                    else -> secondaryChunks.getOrNull(idx) ?: secondaryChunks.lastOrNull()
                }
                segments.add(
                    TimedAyahSegment(
                        ayahNumberInSurah = ayah.numberInSurah,
                        arabicText = chunkText,
                        secondaryText = secText,
                        startMs = chunkStart,
                        endMs = chunkEnd.coerceAtLeast(chunkStart + 350L),
                        showAyahEndMarker = isLast
                    )
                )
                chunkStart = chunkEnd
            }

            cursorMs += dur
        }
        return segments
    }

    private fun splitTextBalanced(text: String, maxChars: Int): List<String> {
        val clean = text.trim()
        if (clean.length <= maxChars) return listOf(clean)

        val words = clean.split(Regex("\\s+"))
        val approxChunks = ((clean.length + maxChars - 1) / maxChars).coerceAtLeast(2)
        val targetLen = (clean.length / approxChunks).coerceAtLeast(40)

        val result = mutableListOf<String>()
        val current = StringBuilder()

        for (word in words) {
            if (current.isNotEmpty() && current.length + word.length + 1 > targetLen && result.size < approxChunks - 1) {
                result.add(current.toString().trim())
                current.clear()
            }
            if (current.isNotEmpty()) current.append(' ')
            current.append(word)
        }
        if (current.isNotEmpty()) {
            result.add(current.toString().trim())
        }
        return result.ifEmpty { listOf(clean) }
    }
}

class ShortFrameRenderer(
    private val context: Context,
    private val config: VideoConfig,
    private val branding: BrandingConfig,
    private val segments: List<TimedAyahSegment>,
    private val introDurationMs: Long,
    private val recitationEndMs: Long,
    private val totalDurationMs: Long,
    val width: Int = 720,
    val height: Int = 1280
) {
    private sealed interface SlideRenderEntry {
        data class StaticBitmap(val bitmap: Bitmap) : SlideRenderEntry
        data class VideoSource(val source: VideoSlideFrameSource) : SlideRenderEntry
    }

    private val s: Float = minOf(width, height) / 720f

    private val quranTypeface: Typeface =
        ResourcesCompat.getFont(context, config.fontChoice.fontResId) ?: Typeface.SERIF
    private val cairoTypeface: Typeface =
        ResourcesCompat.getFont(context, R.font.cairo) ?: Typeface.SANS_SERIF

    private val accentColor = config.colorTheme.accentArgb
    private val primaryColor = config.colorTheme.primaryArgb
    private val secondaryColor = config.colorTheme.secondaryArgb

    private val slideEntries: List<SlideRenderEntry> = loadAllSlideSources()
    private val slideSwitchTimesMs: List<Long> = computeSlideSwitchTimes()
    private val logoBitmap: Bitmap? = loadLogoBitmap()

    private val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
        colorFilter = VideoSlideFrameSource.buildColorMatrix(config.videoColorFilter)?.let { ColorMatrixColorFilter(it) }
    }
    private val scrimPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val particlePaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val textBoxPaint = Paint(Paint.ANTI_ALIAS_FLAG)

    private val badgeFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(150, 10, 18, 22)
        style = Paint.Style.FILL
    }
    private val badgeStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = withAlpha(accentColor, 165)
        style = Paint.Style.STROKE
        strokeWidth = 2f * s
    }
    private val headerTextPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = cairoTypeface
        color = accentColor
        textSize = 24f * s
        textAlign = Paint.Align.CENTER
    }
    private val customTagPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = cairoTypeface
        color = primaryColor
        textSize = 21f * s
        textAlign = Paint.Align.CENTER
    }
    private val basmalaPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = quranTypeface
        color = withAlpha(accentColor, 225)
        textSize = 35f * s
        textAlign = Paint.Align.CENTER
    }
    private val ayahTextPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = quranTypeface
        color = primaryColor
    }
    private val secondaryTextPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = cairoTypeface
        color = secondaryColor
    }
    private val dividerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = withAlpha(accentColor, 125)
        strokeWidth = 2f * s
    }
    private val wavePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        strokeCap = Paint.Cap.ROUND
        strokeWidth = 5f * s
    }
    private val progressBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(70, 255, 255, 255)
        strokeWidth = 4f * s
        strokeCap = Paint.Cap.ROUND
    }
    private val progressFgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = accentColor
        strokeWidth = 4f * s
        strokeCap = Paint.Cap.ROUND
    }
    private val channelTextPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = cairoTypeface
        color = primaryColor
        textSize = 22f * s
    }
    private val logoPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    private val logoGlowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 3f * s
    }

    private val frameRect = RectF(0f, 0f, width.toFloat(), height.toFloat())

    fun renderFrame(bitmap: Bitmap, timeMs: Long) {
        val canvas = Canvas(bitmap)
        val progress = (timeMs.toFloat() / totalDurationMs.coerceAtLeast(1L).toFloat()).coerceIn(0f, 1f)

        drawSlideshowBackground(canvas, timeMs, progress)
        drawAtmosphereScrim(canvas)
        drawParticles(canvas, timeMs)
        drawOrnamentalFrame(canvas)

        when {
            introDurationMs > 0L && timeMs < introDurationMs -> {
                drawIntroCard(canvas, timeMs)
            }
            config.includeOutro && timeMs >= recitationEndMs -> {
                drawOutroCard(canvas, timeMs - recitationEndMs, (totalDurationMs - recitationEndMs).coerceAtLeast(500L))
            }
            else -> {
                if (config.showSurahHeader) {
                    drawSurahHeader(canvas)
                }
                val activeSegment = segments.firstOrNull { timeMs in it.startMs..it.endMs }
                    ?: segments.lastOrNull()
                if (activeSegment != null) {
                    drawAyahContent(canvas, activeSegment, timeMs)
                }
                val recDuration = (recitationEndMs - introDurationMs).coerceAtLeast(1L)
                val recProgress = ((timeMs - introDurationMs).toFloat() / recDuration.toFloat()).coerceIn(0f, 1f)
                drawAudioVisualizer(canvas, timeMs, recProgress)
                drawBrandingOverlay(canvas, timeMs, outroBlend = 0f)
            }
        }
    }

    private fun resolveSlideBitmap(entry: SlideRenderEntry, timeMs: Long): Bitmap? {
        return when (entry) {
            is SlideRenderEntry.StaticBitmap -> entry.bitmap
            is SlideRenderEntry.VideoSource -> entry.source.getFrameBitmapAt(timeMs)
        }
    }

    private fun drawMotionBitmap(canvas: Canvas, bmp: Bitmap, motionProgress: Float, alpha: Int, isVideo: Boolean) {
        bgPaint.alpha = alpha
        if (isVideo || config.backgroundMotion == BackgroundMotionMode.STATIC) {
            canvas.drawBitmap(bmp, null, frameRect, bgPaint)
            return
        }
        canvas.save()
        when (config.backgroundMotion) {
            BackgroundMotionMode.KEN_BURNS_ZOOM -> {
                val scale = 1.0f + 0.08f * motionProgress
                canvas.scale(scale, scale, width / 2f, height / 2f)
            }
            BackgroundMotionMode.SLOW_PAN -> {
                val pan = (sin(motionProgress * PI).toFloat() - 0.5f) * 28f * s
                canvas.scale(1.07f, 1.07f, width / 2f, height / 2f)
                canvas.translate(pan, 0f)
            }
            BackgroundMotionMode.STATIC -> Unit
        }
        canvas.drawBitmap(bmp, null, frameRect, bgPaint)
        canvas.restore()
    }

    private fun drawSlideshowBackground(canvas: Canvas, timeMs: Long, totalProgress: Float) {
        if (slideEntries.isEmpty()) {
            val preset = QuranCatalog.backgroundPresets.firstOrNull { it.id == config.backgroundPresetId }
            val topColor = preset?.gradientTopColor?.toInt() ?: 0xFF071A15.toInt()
            val bottomColor = preset?.gradientBottomColor?.toInt() ?: 0xFF0E3328.toInt()
            scrimPaint.shader = LinearGradient(
                0f, 0f, 0f, height.toFloat(),
                topColor, bottomColor, Shader.TileMode.CLAMP
            )
            canvas.drawRect(frameRect, scrimPaint)
            scrimPaint.shader = null
            return
        }

        if (slideEntries.size == 1) {
            val entry = slideEntries[0]
            val bmp = resolveSlideBitmap(entry, timeMs) ?: return
            drawMotionBitmap(canvas, bmp, totalProgress, 255, entry is SlideRenderEntry.VideoSource)
            return
        }

        var slideIndex = 0
        for (i in slideSwitchTimesMs.indices) {
            if (timeMs >= slideSwitchTimesMs[i]) slideIndex = i else break
        }
        val curEntry = slideEntries[slideIndex % slideEntries.size]
        val currentBmp = resolveSlideBitmap(curEntry, timeMs) ?: return
        val slideStartMs = slideSwitchTimesMs.getOrElse(slideIndex) { 0L }
        val elapsedInSlide = (timeMs - slideStartMs).coerceAtLeast(0L)
        val transDur = config.transitionDurationMs.coerceIn(300L, 1600L)

        if (slideIndex == 0 || elapsedInSlide >= transDur) {
            val motionP = ((elapsedInSlide % 8000L) / 8000f)
            drawMotionBitmap(canvas, currentBmp, motionP, 255, curEntry is SlideRenderEntry.VideoSource)
            return
        }

        val prevEntry = slideEntries[(slideIndex - 1) % slideEntries.size]
        val prevBmp = resolveSlideBitmap(prevEntry, timeMs) ?: currentBmp
        val rawP = (elapsedInSlide.toFloat() / transDur.toFloat()).coerceIn(0f, 1f)
        val easeP = easeInOutCubic(rawP)

        val effectiveStyle = if (config.transitionStyle == BackgroundTransitionStyle.RANDOM_MIX) {
            val choices = listOf(
                BackgroundTransitionStyle.CROSSFADE,
                BackgroundTransitionStyle.ZOOM_FADE,
                BackgroundTransitionStyle.SLIDE_LEFT,
                BackgroundTransitionStyle.SLIDE_RIGHT,
                BackgroundTransitionStyle.WIPE_VERTICAL
            )
            choices[slideIndex % choices.size]
        } else {
            config.transitionStyle
        }

        when (effectiveStyle) {
            BackgroundTransitionStyle.CROSSFADE -> {
                bgPaint.alpha = 255
                canvas.drawBitmap(prevBmp, null, frameRect, bgPaint)
                bgPaint.alpha = (easeP * 255).toInt()
                canvas.drawBitmap(currentBmp, null, frameRect, bgPaint)
                bgPaint.alpha = 255
            }

            BackgroundTransitionStyle.ZOOM_FADE -> {
                val outScale = 1.0f + 0.10f * easeP
                canvas.save()
                canvas.scale(outScale, outScale, width / 2f, height / 2f)
                bgPaint.alpha = ((1f - easeP) * 255).toInt()
                canvas.drawBitmap(prevBmp, null, frameRect, bgPaint)
                canvas.restore()

                val inScale = 1.08f - 0.08f * easeP
                canvas.save()
                canvas.scale(inScale, inScale, width / 2f, height / 2f)
                bgPaint.alpha = (easeP * 255).toInt()
                canvas.drawBitmap(currentBmp, null, frameRect, bgPaint)
                canvas.restore()
                bgPaint.alpha = 255
            }

            BackgroundTransitionStyle.SLIDE_LEFT -> {
                bgPaint.alpha = 255
                canvas.save()
                canvas.translate(-width * easeP, 0f)
                canvas.drawBitmap(prevBmp, null, frameRect, bgPaint)
                canvas.restore()

                canvas.save()
                canvas.translate(width * (1f - easeP), 0f)
                canvas.drawBitmap(currentBmp, null, frameRect, bgPaint)
                canvas.restore()
            }

            BackgroundTransitionStyle.SLIDE_RIGHT -> {
                bgPaint.alpha = 255
                canvas.save()
                canvas.translate(width * easeP, 0f)
                canvas.drawBitmap(prevBmp, null, frameRect, bgPaint)
                canvas.restore()

                canvas.save()
                canvas.translate(-width * (1f - easeP), 0f)
                canvas.drawBitmap(currentBmp, null, frameRect, bgPaint)
                canvas.restore()
            }

            BackgroundTransitionStyle.WIPE_VERTICAL -> {
                bgPaint.alpha = 255
                canvas.drawBitmap(prevBmp, null, frameRect, bgPaint)
                canvas.save()
                canvas.clipRect(0f, height * (1f - easeP), width.toFloat(), height.toFloat())
                canvas.drawBitmap(currentBmp, null, frameRect, bgPaint)
                canvas.restore()
            }

            BackgroundTransitionStyle.RANDOM_MIX -> Unit
        }
    }

    private fun drawAtmosphereScrim(canvas: Canvas) {
        val rgb = config.scrimTint.rgbColor
        val r = Color.red(rgb)
        val g = Color.green(rgb)
        val b = Color.blue(rgb)
        val baseAlpha = (config.overlayDarkness.coerceIn(0.2f, 0.85f) * 255).toInt()
        scrimPaint.shader = RadialGradient(
            width / 2f, height * 0.48f, maxOf(width, height) * 0.72f,
            intArrayOf(
                Color.argb((baseAlpha * 0.82f).toInt(), r, g, b),
                Color.argb(baseAlpha, r, g, b),
                Color.argb((baseAlpha * 1.15f).coerceAtMost(242f).toInt(), r, g, b)
            ),
            floatArrayOf(0f, 0.6f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(frameRect, scrimPaint)
        scrimPaint.shader = null
    }

    private fun drawParticles(canvas: Canvas, timeMs: Long) {
        if (config.particleStyle == ParticleStyle.NONE) return
        val t = timeMs / 1000f
        val count = when (config.particleStyle) {
            ParticleStyle.SOFT_BOKEH -> 14
            ParticleStyle.TWINKLE_STARS -> 24
            else -> 20
        }
        for (i in 0 until count) {
            val seedX = ((i * 197 + 43) % 100) / 100f
            val seedY = ((i * 313 + 71) % 100) / 100f
            val speed = if (config.particleStyle == ParticleStyle.TWINKLE_STARS) 0.004f else 0.018f + (i % 5) * 0.006f
            val yNorm = (seedY - t * speed) % 1f
            val py = (if (yNorm < 0f) yNorm + 1f else yNorm) * height
            val px = seedX * width + sin(t * 0.7f + i) * 16f * s
            val alpha = (24 + (sin(t * 1.4f + i * 0.9f) * 0.5f + 0.5f) * 52).toInt()
            val radius = when (config.particleStyle) {
                ParticleStyle.SOFT_BOKEH -> (8f + (i % 4) * 5f) * s
                ParticleStyle.TWINKLE_STARS -> (1.5f + (i % 3) * 1.1f) * s
                else -> (2.0f + (i % 3) * 1.3f) * s
            }
            particlePaint.color = if (i % 2 == 0) {
                withAlpha(accentColor, if (config.particleStyle == ParticleStyle.SOFT_BOKEH) alpha / 2 else alpha)
            } else {
                withAlpha(primaryColor, if (config.particleStyle == ParticleStyle.SOFT_BOKEH) alpha / 2 else alpha)
            }
            canvas.drawCircle(px, py, radius, particlePaint)
        }
    }

    private fun drawOrnamentalFrame(canvas: Canvas) {
        if (config.frameStyle == FrameBorderStyle.NONE) return
        val inset = 28f * s
        val rect = RectF(inset, inset, width - inset, height - inset)
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = withAlpha(accentColor, 65)
            style = Paint.Style.STROKE
            strokeWidth = 1.6f * s
        }
        canvas.drawRoundRect(rect, 34f * s, 34f * s, borderPaint)

        if (config.frameStyle == FrameBorderStyle.DOUBLE_ROYAL) {
            val innerRect = RectF(inset + 10f * s, inset + 10f * s, width - inset - 10f * s, height - inset - 10f * s)
            borderPaint.color = withAlpha(accentColor, 110)
            canvas.drawRoundRect(innerRect, 26f * s, 26f * s, borderPaint)
        }

        if (config.frameStyle == FrameBorderStyle.GOLD_CORNERS || config.frameStyle == FrameBorderStyle.DOUBLE_ROYAL) {
            val cornerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = withAlpha(accentColor, 175)
                style = Paint.Style.STROKE
                strokeWidth = 3f * s
                strokeCap = Paint.Cap.ROUND
            }
            val len = 36f * s
            val c = 18f * s
            canvas.drawLine(c, c + len, c, c, cornerPaint)
            canvas.drawLine(c, c, c + len, c, cornerPaint)
            canvas.drawLine(width - c - len, c, width - c, c, cornerPaint)
            canvas.drawLine(width - c, c, width - c, c + len, cornerPaint)
            canvas.drawLine(c, height - c - len, c, height - c, cornerPaint)
            canvas.drawLine(c, height - c, c + len, height - c, cornerPaint)
            canvas.drawLine(width - c - len, height - c, width - c, height - c, cornerPaint)
            canvas.drawLine(width - c, height - c - len, width - c, height - c, cornerPaint)
        }
    }

    private fun drawIntroCard(canvas: Canvas, timeMs: Long) {
        val p = (timeMs.toFloat() / introDurationMs.toFloat()).coerceIn(0f, 1f)
        val alpha = (sin(p * PI).toFloat() * 1.4f).coerceIn(0f, 1f)
        val scale = 0.94f + 0.06f * easeInOutCubic(p)

        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = quranTypeface
            color = withAlpha(accentColor, (255 * alpha).toInt())
            textSize = 68f * s
            textAlign = Paint.Align.CENTER
            setShadowLayer(18f * s, 0f, 0f, withAlpha(accentColor, (120 * alpha).toInt()))
        }
        val subPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = cairoTypeface
            color = withAlpha(primaryColor, (235 * alpha).toInt())
            textSize = 30f * s
            textAlign = Paint.Align.CENTER
        }
        val istiPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = quranTypeface
            color = withAlpha(secondaryColor, (200 * alpha).toInt())
            textSize = 32f * s
            textAlign = Paint.Align.CENTER
        }

        val cy = height * 0.48f
        canvas.save()
        canvas.scale(scale, scale, width / 2f, cy)
        canvas.drawText("سورة ${config.surah.arabicName}", width / 2f, cy - 30f * s, titlePaint)
        canvas.drawText("بصوت القارئ ${config.reciter.arabicName}", width / 2f, cy + 32f * s, subPaint)
        canvas.drawText("أَعُوذُ بِاللَّهِ مِنَ الشَّيْطَانِ الرَّجِيمِ", width / 2f, cy + 92f * s, istiPaint)
        canvas.restore()
    }

    private fun drawOutroCard(canvas: Canvas, elapsedMs: Long, durMs: Long) {
        val fadeIn = (elapsedMs / 420f).coerceIn(0f, 1f)
        val fadeOut = ((durMs - elapsedMs) / 280f).coerceIn(0f, 1f)
        val alpha = (fadeIn * fadeOut).coerceIn(0f, 1f)

        val logoSize = 132f * s
        val (baseLogoWidth, baseLogoHeight) = logoDrawDimensions(logoSize)
        val logoX = outroAnchorX(config.outroLogoPosition, baseLogoWidth)
        val logoY = outroAnchorY(config.outroLogoPosition, baseLogoHeight)
        val animationProgress = (elapsedMs / 720f).coerceIn(0f, 1f)
        val pulse = sin(elapsedMs / 220f * 2f * PI).toFloat()
        val animationScale = when (config.outroLogoAnimation) {
            LogoAnimationStyle.PULSE_GLOW -> 1f + 0.035f * pulse
            LogoAnimationStyle.GLIDE_TO_OUTRO_CENTER -> if (config.animateLogoToOutro) {
                0.94f + 0.06f * animationProgress
            } else 1f
            LogoAnimationStyle.FLOAT_SMOOTH, LogoAnimationStyle.STATIC -> 1f
        }
        val animationY = when (config.outroLogoAnimation) {
            LogoAnimationStyle.FLOAT_SMOOTH -> sin(elapsedMs / 520f * 2f * PI).toFloat() * 6f * s
            LogoAnimationStyle.GLIDE_TO_OUTRO_CENTER -> if (config.animateLogoToOutro) {
                (1f - animationProgress) * 12f * s
            } else 0f
            LogoAnimationStyle.PULSE_GLOW, LogoAnimationStyle.STATIC -> 0f
        }
        if (logoBitmap != null) {
            if (config.outroLogoAnimation == LogoAnimationStyle.PULSE_GLOW) {
                val (pulseW, pulseH) = logoDrawDimensions(logoSize * 1.035f)
                val glowRadius = maxOf(pulseW, pulseH) * 0.72f
                val glowAlpha = ((70f + 45f * (pulse + 1f) / 2f) * alpha).toInt().coerceIn(0, 115)
                val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = RadialGradient(
                        logoX, logoY, glowRadius,
                        intArrayOf(withAlpha(accentColor, glowAlpha), withAlpha(accentColor, 0)),
                        null,
                        Shader.TileMode.CLAMP
                    )
                }
                canvas.drawCircle(logoX, logoY, glowRadius, glowPaint)
            }
            drawShapedLogo(canvas, logoX, logoY + animationY, logoSize * animationScale, (255 * alpha).toInt())
        }

        val sadaqaPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = quranTypeface
            color = withAlpha(accentColor, (255 * alpha).toInt())
            textSize = 54f * s
            textAlign = Paint.Align.CENTER
            setShadowLayer(16f * s, 0f, 0f, withAlpha(accentColor, (110 * alpha).toInt()))
        }
        val ctaPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = cairoTypeface
            color = withAlpha(primaryColor, (230 * alpha).toInt())
            textSize = 27f * s
            textAlign = Paint.Align.CENTER
        }

        val textParts = listOf(branding.channelName, branding.brandTagline, config.outroCallToAction)
        val outroText = textParts.filter { it.isNotBlank() }.joinToString(" ")
        val isArabicOutro = containsArabic(outroText)
        val safeWidth = (width * if (isArabicOutro) 0.90f else 0.84f).toInt().coerceAtLeast(1)
        data class OutroTextBlock(val text: String, val paint: TextPaint, val gapAfter: Float)
        val blocks = buildList {
            if (config.showOutroSadaqa) {
                add(OutroTextBlock("صَدَقَ اللَّهُ الْعَظِيمُ", sadaqaPaint, 12f * s))
            }
            branding.channelName.trim().takeIf { it.isNotEmpty() }?.let { channel ->
                val channelPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    typeface = cairoTypeface
                    color = withAlpha(accentColor, (240 * alpha).toInt())
                    textSize = (if (isArabicOutro) 27f else 30f) * s
                    textAlign = Paint.Align.CENTER
                }
                add(OutroTextBlock(channel, channelPaint, 8f * s))
            }
            branding.brandTagline.trim().takeIf { it.isNotEmpty() }?.let {
                add(OutroTextBlock(it, ctaPaint, 8f * s))
            }
            config.outroCallToAction.trim().takeIf { it.isNotEmpty() }?.let {
                add(OutroTextBlock(it, ctaPaint, 0f))
            }
        }
        if (blocks.isNotEmpty()) {
            val verticalInset = 16f * s
            val maxBlockWidth = (width - 2f * verticalInset).toInt().coerceAtLeast(1)
            val sideAnchoredText = when (config.outroSadaqaPosition) {
                WatermarkPosition.TOP_START,
                WatermarkPosition.TOP_END,
                WatermarkPosition.BOTTOM_START,
                WatermarkPosition.BOTTOM_END -> true
                WatermarkPosition.TOP_CENTER,
                WatermarkPosition.CENTER,
                WatermarkPosition.BOTTOM_CENTER -> false
            }
            // Edge placements use a true half-frame text column so the visible
            // text can sit at the requested physical edge without crossing the
            // center or being clamped back to the middle.
            val blockWidth = minOf(
                safeWidth,
                maxBlockWidth,
                if (sideAnchoredText) (width * 0.46f).toInt().coerceAtLeast(1) else maxBlockWidth
            )
            val layouts = blocks.map { block ->
                StaticLayout.Builder
                    .obtain(block.text, 0, block.text.length, block.paint, blockWidth)
                    .setAlignment(Layout.Alignment.ALIGN_CENTER)
                    .setIncludePad(true)
                    .setTextDirection(if (containsArabic(block.text)) TextDirectionHeuristics.RTL else TextDirectionHeuristics.LTR)
                    .build()
            }
            val rawGroupHeight = layouts.indices.fold(0f) { total, i ->
                total + layouts[i].height.toFloat() + blocks[i].gapAfter
            }.coerceAtLeast(1f)
            val visibleTextWidth = layouts.maxOfOrNull { layout ->
                (0 until layout.lineCount).maxOfOrNull { line ->
                    abs(layout.getLineRight(line) - layout.getLineLeft(line))
                } ?: 0f
            }?.coerceAtLeast(1f) ?: 1f
            val availableHeight = (height - verticalInset * 2f).coerceAtLeast(1f)
            val groupScale = minOf(1f, availableHeight / rawGroupHeight)
            val groupHeight = rawGroupHeight * groupScale
            val visibleGroupWidth = visibleTextWidth * groupScale
            val textCenterX = outroAnchorX(config.outroSadaqaPosition, visibleGroupWidth)
            val position = config.outroSadaqaPosition
            var groupTop = when (position) {
                WatermarkPosition.TOP_START, WatermarkPosition.TOP_CENTER, WatermarkPosition.TOP_END -> verticalInset
                WatermarkPosition.CENTER -> height * 0.455f
                WatermarkPosition.BOTTOM_START, WatermarkPosition.BOTTOM_CENTER, WatermarkPosition.BOTTOM_END -> height - verticalInset - groupHeight
            }.coerceIn(verticalInset, (height - verticalInset - groupHeight).coerceAtLeast(verticalInset))

            if (logoBitmap != null) {
                val (maxLogoW, maxLogoH) = logoDrawDimensions(logoSize * 1.04f)
                val logoSlack = 10f * s
                val logoLeft = logoX - maxLogoW / 2f - logoSlack
                val logoRight = logoX + maxLogoW / 2f + logoSlack
                val logoTop = minOf(logoY, logoY + animationY) - maxLogoH / 2f - logoSlack
                val logoBottom = maxOf(logoY, logoY + animationY) + maxLogoH / 2f + logoSlack
                val groupLeft = textCenterX - visibleGroupWidth / 2f
                val groupRight = textCenterX + visibleGroupWidth / 2f
                val overlapsLogoHorizontally = groupLeft < logoRight && groupRight > logoLeft
                val overlapsLogoVertically = groupTop < logoBottom && groupTop + groupHeight > logoTop
                if (overlapsLogoHorizontally && overlapsLogoVertically) {
                    val below = logoBottom + 14f * s
                    val above = logoTop - 14f * s - groupHeight
                    val nonOverlappingTop = if (below + groupHeight <= height - verticalInset) below else above
                    groupTop = nonOverlappingTop.coerceIn(
                        verticalInset,
                        (height - verticalInset - groupHeight).coerceAtLeast(verticalInset)
                    )
                }
            }

            canvas.save()
            canvas.translate(textCenterX, groupTop)
            canvas.scale(groupScale, groupScale)
            canvas.translate(-blockWidth / 2f, 0f)
            var cursorY = 0f
            layouts.forEachIndexed { index, layout ->
                canvas.save()
                canvas.translate(0f, cursorY)
                layout.draw(canvas)
                canvas.restore()
                cursorY += layout.height + blocks[index].gapAfter
            }
            canvas.restore()
        }
    }

    // Coordinates are physical video-frame coordinates: START is right and END is left, independent of RTL.
    private fun outroAnchorX(position: WatermarkPosition, contentWidth: Float): Float {
        val halfContent = contentWidth.coerceIn(0f, width.toFloat()) / 2f
        val inset = 16f * s
        val minX = inset + halfContent
        val maxX = width - inset - halfContent
        if (minX > maxX) return width / 2f
        return when (position) {
            WatermarkPosition.TOP_START, WatermarkPosition.CENTER, WatermarkPosition.BOTTOM_START -> width - inset - halfContent
            WatermarkPosition.TOP_END, WatermarkPosition.BOTTOM_END -> inset + halfContent
            WatermarkPosition.TOP_CENTER, WatermarkPosition.BOTTOM_CENTER -> width / 2f
        }.coerceIn(minX, maxX)
    }

    private fun outroAnchorY(position: WatermarkPosition, contentHeight: Float): Float = when (position) {
        WatermarkPosition.TOP_START, WatermarkPosition.TOP_CENTER, WatermarkPosition.TOP_END -> height * 0.28f
        WatermarkPosition.CENTER -> height / 2f
        WatermarkPosition.BOTTOM_START, WatermarkPosition.BOTTOM_CENTER, WatermarkPosition.BOTTOM_END -> height - 16f * s - contentHeight / 2f
    }.coerceIn(contentHeight / 2f + 2f * s, height - contentHeight / 2f - 2f * s)

    private fun containsArabic(value: String): Boolean =
        value.any { it in '\u0600'..'\u06ff' || it in '\u0750'..'\u077f' || it in '\ufb50'..'\ufdff' || it in '\ufe70'..'\ufeff' }

    private fun drawSurahHeader(canvas: Canvas) {
        val label = "سورة ${config.surah.arabicName}  •  ${config.reciter.arabicName}"
        val textWidth = headerTextPaint.measureText(label)
        val pillWidth = (textWidth + 68f * s).coerceAtMost(width - 96f * s)
        val pillHeight = 52f * s
        val topOffset = if (branding.watermarkPosition in listOf(
                WatermarkPosition.TOP_START,
                WatermarkPosition.TOP_CENTER,
                WatermarkPosition.TOP_END
            )
        ) 152f * s else 66f * s

        var cursorY = topOffset
        val customTag = config.customTopTag.trim()
        if (customTag.isNotEmpty()) {
            canvas.drawText(customTag, width / 2f, cursorY + 20f * s, customTagPaint)
            cursorY += 34f * s
        }

        val rect = RectF(
            (width - pillWidth) / 2f,
            cursorY,
            (width + pillWidth) / 2f,
            cursorY + pillHeight
        )
        canvas.drawRoundRect(rect, 26f * s, 26f * s, badgeFillPaint)
        canvas.drawRoundRect(rect, 26f * s, 26f * s, badgeStrokePaint)
        canvas.drawText(label, width / 2f, cursorY + 34f * s, headerTextPaint)

        if (config.showBasmala && config.startAyah == 1 && config.surah.number != 1 && config.surah.number != 9) {
            canvas.drawText(
                "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ",
                width / 2f,
                cursorY + pillHeight + 50f * s,
                basmalaPaint
            )
        }
    }

    private fun drawAyahContent(
        canvas: Canvas,
        segment: TimedAyahSegment,
        timeMs: Long
    ) {
        val elapsed = (timeMs - segment.startMs).coerceAtLeast(0L).toFloat()
        val remaining = (segment.endMs - timeMs).coerceAtLeast(0L).toFloat()

        val fadeIn = (elapsed / 320f).coerceIn(0f, 1f)
        val fadeOut = (remaining / 260f).coerceIn(0f, 1f)
        val alphaFactor = when (config.animationStyle) {
            TextAnimationStyle.STEADY_CALLIGRAPHY -> 1f
            else -> (fadeIn * fadeOut).coerceIn(0f, 1f)
        }

        val slideOffsetY = if (config.animationStyle == TextAnimationStyle.SLIDE_UP) {
            (1f - fadeIn) * 30f * s
        } else 0f

        val textScale = if (config.animationStyle == TextAnimationStyle.SCALE_REVEAL) {
            0.92f + 0.08f * easeInOutCubic(fadeIn)
        } else 1f

        val bracketSuffix = when (config.ayahBracketStyle) {
            AyahBracketStyle.ORNATE -> if (segment.showAyahEndMarker) "  ﴿${toArabicDigits(segment.ayahNumberInSurah)}﴾" else ""
            AyahBracketStyle.SIMPLE -> if (segment.showAyahEndMarker) "  (${toArabicDigits(segment.ayahNumberInSurah)})" else ""
            AyahBracketStyle.HIDDEN -> ""
        }
        val fullAyahDisplay = "${segment.arabicText}$bracketSuffix"

        val baseSize = when {
            fullAyahDisplay.length <= 55 -> 50f
            fullAyahDisplay.length <= 105 -> 42f
            fullAyahDisplay.length <= 160 -> 36f
            else -> 30f
        } * config.fontScale * s

        val textWidth = (width * 0.84f).toInt()
        ayahTextPaint.textSize = baseSize
        ayahTextPaint.color = withAlpha(primaryColor, (255 * alphaFactor).toInt())
        val glowAlpha = (config.textGlowIntensity.coerceIn(0f, 1f) * 150f * alphaFactor).toInt()
        if (config.animationStyle == TextAnimationStyle.FADE_GLOW || config.textGlowIntensity > 0.05f) {
            ayahTextPaint.setShadowLayer(18f * s, 0f, 0f, withAlpha(accentColor, glowAlpha))
        } else {
            ayahTextPaint.setShadowLayer(8f * s, 0f, 2f * s, Color.argb((160 * alphaFactor).toInt(), 0, 0, 0))
        }

        val segDuration = (segment.endMs - segment.startMs).coerceAtLeast(1L).toFloat()
        val segProgress = (elapsed / segDuration).coerceIn(0f, 1f)

        val spannable = SpannableStringBuilder(fullAyahDisplay)
        val baseColor = withAlpha(primaryColor, (255 * alphaFactor).toInt())
        val goldHighlightColor = withAlpha(accentColor, (255 * alphaFactor).toInt())
        val dimColor = withAlpha(primaryColor, (175 * alphaFactor).toInt())

        if (config.wordHighlightMode != WordHighlightMode.NONE) {
            val wordRanges = WordHighlightHelper.computeWordRanges(segment.arabicText)
            val activeIdx = WordHighlightHelper.activeWordIndex(wordRanges.size, segProgress)
            if (config.wordHighlightMode == WordHighlightMode.WORD_BY_WORD_GOLD) {
                wordRanges.forEachIndexed { idx, range ->
                    val c = if (idx <= activeIdx) goldHighlightColor else baseColor
                    spannable.setSpan(ForegroundColorSpan(c), range.first, range.last + 1, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
                }
            } else {
                wordRanges.forEachIndexed { idx, range ->
                    val c = if (idx == activeIdx) goldHighlightColor else dimColor
                    spannable.setSpan(ForegroundColorSpan(c), range.first, range.last + 1, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
                }
            }
            if (bracketSuffix.isNotEmpty() && segment.arabicText.length < fullAyahDisplay.length) {
                spannable.setSpan(
                    ForegroundColorSpan(goldHighlightColor),
                    segment.arabicText.length,
                    fullAyahDisplay.length,
                    Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
                )
            }
        }

        val arabicLayout = StaticLayout.Builder
            .obtain(spannable, 0, spannable.length, ayahTextPaint, textWidth)
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setLineSpacing(8f * s, config.lineSpacingMultiplier.coerceIn(1.0f, 1.6f))
            .setIncludePad(true)
            .build()

        var secondaryLayout: StaticLayout? = null
        val secondary = segment.secondaryText?.takeIf { it.isNotBlank() }
        if (secondary != null) {
            secondaryTextPaint.textSize = (23f * config.fontScale).coerceIn(18f, 29f) * s
            secondaryTextPaint.color = withAlpha(secondaryColor, (215 * alphaFactor).toInt())
            secondaryLayout = StaticLayout.Builder
                .obtain(secondary, 0, secondary.length, secondaryTextPaint, (width * 0.80f).toInt())
                .setAlignment(Layout.Alignment.ALIGN_CENTER)
                .setLineSpacing(6f * s, 1.18f)
                .setIncludePad(true)
                .build()
        }

        val totalBlockHeight = arabicLayout.height +
            (if (secondaryLayout != null) (44f * s).toInt() + secondaryLayout.height else 0)

        val centerY = height * (0.49f + config.textVerticalOffset.coerceIn(-0.18f, 0.18f)) + slideOffsetY
        val minTop = height * 0.17f
        val maxTop = (height * 0.80f - totalBlockHeight).coerceAtLeast(minTop)
        val startY = (centerY - totalBlockHeight / 2f).coerceIn(minTop, maxTop)

        if (config.textBoxBackdropAlpha > 0.02f) {
            val pad = 26f * s
            val boxRect = RectF(
                width * 0.06f,
                startY - pad,
                width * 0.94f,
                startY + totalBlockHeight + pad
            )
            textBoxPaint.color = Color.argb((config.textBoxBackdropAlpha * 210 * alphaFactor).toInt(), 8, 13, 16)
            canvas.drawRoundRect(boxRect, 26f * s, 26f * s, textBoxPaint)
        }

        canvas.save()
        canvas.scale(textScale, textScale, width / 2f, startY + totalBlockHeight / 2f)
        canvas.translate((width - textWidth) / 2f, startY)
        arabicLayout.draw(canvas)
        canvas.restore()

        if (secondaryLayout != null) {
            val dividerY = startY + arabicLayout.height + 20f * s
            dividerPaint.color = withAlpha(accentColor, (120 * alphaFactor).toInt())
            canvas.drawLine(width * 0.34f, dividerY, width * 0.66f, dividerY, dividerPaint)

            canvas.save()
            canvas.translate((width - (width * 0.80f)) / 2f, dividerY + 22f * s)
            secondaryLayout.draw(canvas)
            canvas.restore()
        }
    }

    private fun drawAudioVisualizer(canvas: Canvas, timeMs: Long, progress: Float) {
        if (config.waveformStyle == WaveformStyle.NONE) return
        val waveY = height - 205f * s
        val t = timeMs / 1000f

        when (config.waveformStyle) {
            WaveformStyle.CLASSIC_BARS -> {
                val barCount = 24
                val barSpacing = 14f * s
                val totalWaveWidth = (barCount - 1) * barSpacing
                val startX = (width - totalWaveWidth) / 2f

                for (i in 0 until barCount) {
                    val distFromCenter = abs(i - (barCount - 1) / 2f) / (barCount / 2f)
                    val envelope = 1f - distFromCenter * 0.65f
                    val amp = (0.3f + 0.7f * abs(sin(t * 5.2f + i * 0.65f))) * 30f * s * envelope
                    val x = startX + i * barSpacing
                    wavePaint.color = if (i / barCount.toFloat() <= progress) {
                        withAlpha(accentColor, 230)
                    } else {
                        Color.argb(125, 40, 164, 123)
                    }
                    canvas.drawLine(x, waveY - amp, x, waveY + amp, wavePaint)
                }
            }

            WaveformStyle.CIRCULAR_HALO -> {
                val cx = width / 2f
                val cy = waveY - 12f * s
                val baseR = 26f * s
                val spokes = 28
                for (i in 0 until spokes) {
                    val angle = (i.toDouble() / spokes.toDouble()) * 2.0 * PI
                    val pulse = 6f * s + abs(sin(t * 4.5 + i * 0.7)).toFloat() * 16f * s
                    val x1 = cx + (cos(angle) * baseR).toFloat()
                    val y1 = cy + (sin(angle) * baseR).toFloat()
                    val x2 = cx + (cos(angle) * (baseR + pulse)).toFloat()
                    val y2 = cy + (sin(angle) * (baseR + pulse)).toFloat()
                    wavePaint.color = withAlpha(accentColor, 200)
                    canvas.drawLine(x1, y1, x2, y2, wavePaint)
                }
            }

            WaveformStyle.MINIMAL_LINE, WaveformStyle.NONE -> Unit
        }

        val barLeft = width * 0.18f
        val barRight = width * 0.82f
        val barY = waveY + 42f * s
        canvas.drawLine(barLeft, barY, barRight, barY, progressBgPaint)
        canvas.drawLine(barLeft, barY, barLeft + (barRight - barLeft) * progress, barY, progressFgPaint)
    }

    private fun drawBrandingOverlay(canvas: Canvas, timeMs: Long, outroBlend: Float) {
        val hasLogo = logoBitmap != null
        val channelText = branding.channelName.trim().takeIf { branding.showChannelBadge && it.isNotEmpty() }
        if (!hasLogo && channelText == null) return

        val opacityAlpha = (branding.watermarkOpacity.coerceIn(0.25f, 1f) * 255).toInt()
        val minDim = minOf(width, height).toFloat()
        val baseLogoSize = if (hasLogo) {
            minDim * branding.watermarkSizeRatio.coerceIn(0.10f, 0.28f)
        } else 0f

        val t = timeMs / 1000f
        val animScale = when (branding.logoAnimationStyle) {
            LogoAnimationStyle.PULSE_GLOW -> 1f + 0.045f * sin(t * 2.6f)
            else -> 1f
        }
        val floatDy = when (branding.logoAnimationStyle) {
            LogoAnimationStyle.FLOAT_SMOOTH, LogoAnimationStyle.GLIDE_TO_OUTRO_CENTER -> sin(t * 2.0f) * 7f * s
            else -> 0f
        }

        val textWidth = channelText?.let { channelTextPaint.measureText(it) } ?: 0f
        val badgePaddingH = 24f * s
        val badgeHeight = 44f * s
        // The watermark may be placed across the complete video frame. Only
        // keep a tiny inset so its pixels are not clipped at the edge.
        val marginH = 2f * s
        val badgeWidth = if (channelText != null) {
            (textWidth + badgePaddingH * 2f).coerceAtMost(width - marginH * 2f)
        } else 0f

        val spacing = if (hasLogo && channelText != null) 10f * s else 0f
        val totalHeight = baseLogoSize + spacing + (if (channelText != null) badgeHeight else 0f)
        val marginTop = 2f * s
        val marginBottom = 2f * s
        val logoOrBadgeWidth = if (hasLogo) baseLogoSize else badgeWidth

        // Keep logo placement physical and language-independent. The position
        // labels describe the actual video frame: START is the right edge and
        // END is the left edge, regardless of the UI layout direction.
        val startIsRight = true
        val baseCenterX = when (branding.watermarkPosition) {
            WatermarkPosition.TOP_START, WatermarkPosition.BOTTOM_START ->
                if (startIsRight) width - marginH - logoOrBadgeWidth / 2f
                else marginH + logoOrBadgeWidth / 2f
            WatermarkPosition.TOP_END, WatermarkPosition.BOTTOM_END ->
                if (startIsRight) marginH + logoOrBadgeWidth / 2f
                else width - marginH - logoOrBadgeWidth / 2f
            WatermarkPosition.TOP_CENTER, WatermarkPosition.CENTER, WatermarkPosition.BOTTOM_CENTER ->
                width / 2f
        } + (branding.watermarkOffsetX * width)

        val baseTopY = when (branding.watermarkPosition) {
            WatermarkPosition.TOP_START, WatermarkPosition.TOP_CENTER, WatermarkPosition.TOP_END -> marginTop
            WatermarkPosition.CENTER -> (height - totalHeight) / 2f
            WatermarkPosition.BOTTOM_START, WatermarkPosition.BOTTOM_CENTER, WatermarkPosition.BOTTOM_END ->
                height - marginBottom - totalHeight
        } + (branding.watermarkOffsetY * height)

        val safeCenterX = baseCenterX.coerceIn(
            marginH + logoOrBadgeWidth / 2f,
            width - marginH - logoOrBadgeWidth / 2f
        )
        val safeTopY = baseTopY.coerceIn(marginTop, (height - marginBottom - totalHeight).coerceAtLeast(marginTop))

        val startLogoCenterY = safeTopY + baseLogoSize / 2f + floatDy
        val targetCenterX = width / 2f
        val targetCenterY = height * 0.34f
        val targetLogoSize = 136f * s

        val drawCenterX = lerp(safeCenterX, targetCenterX, outroBlend)
        val drawLogoCenterY = lerp(startLogoCenterY, targetCenterY, outroBlend)
        val drawLogoSize = lerp(baseLogoSize * animScale, targetLogoSize, outroBlend)

        if (logoBitmap != null) {
            drawShapedLogo(canvas, drawCenterX, drawLogoCenterY, drawLogoSize, opacityAlpha)
        }

        if (channelText != null && outroBlend < 0.85f) {
            val badgeAlpha = (opacityAlpha * (1f - outroBlend)).toInt().coerceIn(0, 255)
            val badgeTop = drawLogoCenterY + drawLogoSize / 2f + spacing
            val pillRect = RectF(
                drawCenterX - badgeWidth / 2f,
                badgeTop,
                drawCenterX + badgeWidth / 2f,
                badgeTop + badgeHeight
            )
            badgeFillPaint.alpha = (badgeAlpha * 0.72f).toInt()
            badgeStrokePaint.alpha = (badgeAlpha * 0.65f).toInt()
            canvas.drawRoundRect(pillRect, 22f * s, 22f * s, badgeFillPaint)
            canvas.drawRoundRect(pillRect, 22f * s, 22f * s, badgeStrokePaint)
            channelTextPaint.alpha = badgeAlpha
            channelTextPaint.textAlign = Paint.Align.CENTER
            // This is a single badge line. Drawing it directly on the same
            // center as the pill avoids StaticLayout's includePad shifting
            // the text above the badge in exported frames.
            val badgeTextY = badgeTop + badgeHeight / 2f -
                (channelTextPaint.ascent() + channelTextPaint.descent()) / 2f
            canvas.drawText(channelText, drawCenterX, badgeTextY, channelTextPaint)
        }
    }

    private fun drawShapedLogo(
        canvas: Canvas,
        centerX: Float,
        centerY: Float,
        targetSize: Float,
        alpha: Int
    ) {
        val bmp = logoBitmap ?: return
        val (drawW, drawH) = logoDrawDimensions(targetSize)
        val safeCenterX = centerX.coerceIn(drawW / 2f + 2f * s, width - drawW / 2f - 2f * s)
        val safeCenterY = centerY.coerceIn(drawH / 2f + 2f * s, height - drawH / 2f - 2f * s)
        val dst = RectF(
            safeCenterX - drawW / 2f,
            safeCenterY - drawH / 2f,
            safeCenterX + drawW / 2f,
            safeCenterY + drawH / 2f
        )
        logoPaint.alpha = alpha
        val clipPath = Path().apply {
            when (branding.logoShape) {
                LogoShape.CIRCLE -> addOval(dst, Path.Direction.CW)
                LogoShape.ROUNDED -> addRoundRect(dst, 20f * s, 20f * s, Path.Direction.CW)
                LogoShape.ORIGINAL -> addRect(dst, Path.Direction.CW)
            }
        }
        canvas.save()
        canvas.clipPath(clipPath)
        canvas.drawBitmap(bmp, null, dst, logoPaint)
        canvas.restore()

        if (branding.logoGlowBorder && branding.logoShape != LogoShape.ORIGINAL) {
            logoGlowPaint.color = withAlpha(accentColor, (alpha * 0.65f).toInt())
            when (branding.logoShape) {
                LogoShape.CIRCLE -> canvas.drawOval(dst, logoGlowPaint)
                LogoShape.ROUNDED -> canvas.drawRoundRect(dst, 20f * s, 20f * s, logoGlowPaint)
                LogoShape.ORIGINAL -> Unit
            }
        }
    }

    private fun logoDrawDimensions(targetSize: Float): Pair<Float, Float> {
        val bmp = logoBitmap ?: return targetSize to targetSize
        val aspect = bmp.width.toFloat() / bmp.height.coerceAtLeast(1).toFloat()
        return if (branding.logoShape == LogoShape.CIRCLE) {
            targetSize to targetSize
        } else if (aspect >= 1f) {
            targetSize to targetSize / aspect
        } else {
            targetSize * aspect to targetSize
        }
    }

    private fun computeSlideSwitchTimes(): List<Long> {
        if (slideEntries.size <= 1) return listOf(0L)
        return when (config.slideTimingMode) {
            SlideTimingMode.SYNC_PER_AYAH -> {
                val ayahStarts = segments.groupBy { it.ayahNumberInSurah }
                    .values
                    .mapNotNull { list -> list.minOfOrNull { it.startMs } }
                    .sorted()
                if (ayahStarts.isEmpty()) listOf(0L) else ayahStarts
            }
            SlideTimingMode.EVERY_4_SECONDS -> {
                val list = mutableListOf<Long>()
                var t = 0L
                while (t < totalDurationMs) {
                    list.add(t)
                    t += 4000L
                }
                list
            }
            SlideTimingMode.EVERY_6_SECONDS -> {
                val list = mutableListOf<Long>()
                var t = 0L
                while (t < totalDurationMs) {
                    list.add(t)
                    t += 6000L
                }
                list
            }
        }
    }

    private fun loadAllSlideSources(): List<SlideRenderEntry> {
        val loaded = mutableListOf<SlideRenderEntry>()
        if (config.slideshowImages.isNotEmpty()) {
            for (slide in config.slideshowImages) {
                if (slide.isVideo && slide.customFilePath != null) {
                    loaded.add(
                        SlideRenderEntry.VideoSource(
                            VideoSlideFrameSource(
                                filePath = slide.customFilePath,
                                targetWidth = width,
                                targetHeight = height,
                                durationHintMs = slide.videoDurationMs,
                                playbackSpeed = config.videoSlidePlaybackSpeed
                            )
                        )
                    )
                } else {
                    val raw = when {
                        slide.customFilePath != null -> BitmapFactory.decodeFile(slide.customFilePath)
                        slide.drawableResId != null -> BitmapFactory.decodeResource(context.resources, slide.drawableResId)
                        else -> null
                    }
                    if (raw != null) {
                        loaded.add(SlideRenderEntry.StaticBitmap(VideoSlideFrameSource.cropAndScaleCenter(raw, width, height)))
                    }
                }
            }
        }
        if (loaded.isEmpty()) {
            if (config.customBackgroundPath != null && config.customBackgroundIsVideo) {
                loaded.add(
                    SlideRenderEntry.VideoSource(
                        VideoSlideFrameSource(
                            filePath = config.customBackgroundPath,
                            targetWidth = width,
                            targetHeight = height,
                            durationHintMs = 8000L,
                            playbackSpeed = config.videoSlidePlaybackSpeed
                        )
                    )
                )
            } else {
                val raw = when {
                    config.customBackgroundPath != null -> BitmapFactory.decodeFile(config.customBackgroundPath)
                    else -> {
                        val preset = QuranCatalog.backgroundPresets.firstOrNull { it.id == config.backgroundPresetId }
                        preset?.drawableResId?.let { BitmapFactory.decodeResource(context.resources, it) }
                    }
                }
                if (raw != null) {
                    loaded.add(SlideRenderEntry.StaticBitmap(VideoSlideFrameSource.cropAndScaleCenter(raw, width, height)))
                }
            }
        }
        return loaded
    }

    private fun loadLogoBitmap(): Bitmap? {
        val path = branding.logoPath ?: return null
        return try {
            val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(path, opts)
            val maxDim = maxOf(opts.outWidth, opts.outHeight)
            val sample = if (maxDim > 512) (maxDim / 256).coerceAtLeast(1) else 1
            BitmapFactory.decodeFile(
                path,
                BitmapFactory.Options().apply { inSampleSize = sample }
            )
        } catch (_: Exception) {
            null
        }
    }

    fun renderCoverBitmap(timeMs: Long): Bitmap {
        val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        renderFrame(bmp, timeMs)
        return bmp
    }

    fun release() {
        slideEntries.forEach { entry ->
            when (entry) {
                is SlideRenderEntry.StaticBitmap -> entry.bitmap.recycle()
                is SlideRenderEntry.VideoSource -> entry.source.release()
            }
        }
        logoBitmap?.recycle()
    }

    companion object {
        private fun lerp(a: Float, b: Float, t: Float): Float = a + (b - a) * t

        private fun easeInOutCubic(t: Float): Float {
            return if (t < 0.5f) 4f * t * t * t else 1f - ((-2f * t + 2f) * (-2f * t + 2f) * (-2f * t + 2f)) / 2f
        }

        fun withAlpha(argb: Int, alpha: Int): Int {
            return Color.argb(alpha.coerceIn(0, 255), Color.red(argb), Color.green(argb), Color.blue(argb))
        }

        fun toArabicDigits(number: Int): String {
            val arabicDigits = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')
            return number.toString().map { ch ->
                if (ch in '0'..'9') arabicDigits[ch - '0'] else ch
            }.joinToString("")
        }
    }
}
