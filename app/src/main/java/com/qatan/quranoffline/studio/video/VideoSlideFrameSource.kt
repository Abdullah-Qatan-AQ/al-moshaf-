package com.qatan.quranoffline.studio.video

import android.graphics.Bitmap
import android.graphics.ColorMatrix
import android.media.MediaMetadataRetriever
import android.os.Build
import com.qatan.quranoffline.studio.model.VideoColorFilter

/**
 * Handles on-demand frame extraction from user-selected background videos (with looping & speed)
 * plus shared ColorMatrix definitions for both Export and Live Preview.
 */
class VideoSlideFrameSource(
    private val filePath: String,
    private val targetWidth: Int,
    private val targetHeight: Int,
    private val durationHintMs: Long,
    private val playbackSpeed: Float = 1.0f
) {
    private val retriever: MediaMetadataRetriever? = runCatching {
        MediaMetadataRetriever().apply { setDataSource(filePath) }
    }.getOrNull()

    private val actualDurationMs: Long = runCatching {
        retriever?.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull()
    }.getOrNull()?.takeIf { it > 100L } ?: durationHintMs.coerceAtLeast(3000L)

    private var cachedBucket: Long = -1L
    private var cachedBitmap: Bitmap? = null

    fun getFrameBitmapAt(timelineMs: Long): Bitmap? {
        val r = retriever ?: return null
        val speed = playbackSpeed.coerceIn(0.4f, 1.5f)
        val scaledMs = (timelineMs * speed).toLong()
        val loopMs = if (actualDurationMs > 0L) scaledMs % actualDurationMs else 0L
        // Quantize to ~65ms buckets (~15fps background video smoothness) for fast export
        val bucket = loopMs / 65L
        if (bucket == cachedBucket && cachedBitmap != null && !cachedBitmap!!.isRecycled) {
            return cachedBitmap
        }

        val timeUs = (bucket * 65L) * 1000L
        val raw = runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
                r.getScaledFrameAtTime(
                    timeUs,
                    MediaMetadataRetriever.OPTION_CLOSEST,
                    targetWidth,
                    targetHeight
                )
            } else {
                r.getFrameAtTime(timeUs, MediaMetadataRetriever.OPTION_CLOSEST)
            }
        }.getOrNull() ?: return cachedBitmap

        val fitted = cropAndScaleCenter(raw, targetWidth, targetHeight)
        cachedBitmap?.recycle()
        cachedBitmap = fitted
        cachedBucket = bucket
        return fitted
    }

    fun release() {
        cachedBitmap?.recycle()
        cachedBitmap = null
        runCatching { retriever?.release() }
    }

    companion object {
        fun cropAndScaleCenter(raw: Bitmap, width: Int, height: Int): Bitmap {
            val targetRatio = width.toFloat() / height.toFloat()
            val srcRatio = raw.width.toFloat() / raw.height.coerceAtLeast(1).toFloat()
            val cropW: Int
            val cropH: Int
            val cropX: Int
            val cropY: Int
            if (srcRatio > targetRatio) {
                cropH = raw.height
                cropW = (raw.height * targetRatio).toInt().coerceAtMost(raw.width)
                cropX = (raw.width - cropW) / 2
                cropY = 0
            } else {
                cropW = raw.width
                cropH = (raw.width / targetRatio).toInt().coerceAtMost(raw.height)
                cropX = 0
                cropY = (raw.height - cropH) / 2
            }
            val cropped = Bitmap.createBitmap(raw, cropX.coerceAtLeast(0), cropY.coerceAtLeast(0), cropW.coerceAtLeast(1), cropH.coerceAtLeast(1))
            val scaled = Bitmap.createScaledBitmap(cropped, width, height, true)
            if (cropped !== raw) cropped.recycle()
            if (raw !== scaled) raw.recycle()
            return scaled
        }

        fun buildColorMatrixArray(filter: VideoColorFilter): FloatArray? {
            return when (filter) {
                VideoColorFilter.NATURAL -> null
                VideoColorFilter.GOLDEN_WARM -> floatArrayOf(
                    1.10f, 0.04f, 0f, 0f, 8f,
                    0.02f, 1.03f, 0f, 0f, 2f,
                    0f, 0f, 0.86f, 0f, -6f,
                    0f, 0f, 0f, 1f, 0f
                )
                VideoColorFilter.CINEMATIC_MOODY -> floatArrayOf(
                    1.12f, 0f, 0f, 0f, -14f,
                    0f, 1.08f, 0f, 0f, -12f,
                    0f, 0f, 1.15f, 0f, -6f,
                    0f, 0f, 0f, 1f, 0f
                )
                VideoColorFilter.EMERALD_SERENITY -> floatArrayOf(
                    0.90f, 0f, 0f, 0f, -4f,
                    0f, 1.08f, 0.04f, 0f, 4f,
                    0f, 0.05f, 1.02f, 0f, 2f,
                    0f, 0f, 0f, 1f, 0f
                )
                VideoColorFilter.MONOCHROME_NOIR -> floatArrayOf(
                    0.213f, 0.715f, 0.072f, 0f, 0f,
                    0.213f, 0.715f, 0.072f, 0f, 0f,
                    0.213f, 0.715f, 0.072f, 0f, 0f,
                    0f, 0f, 0f, 1f, 0f
                )
            }
        }

        fun buildColorMatrix(filter: VideoColorFilter): ColorMatrix? {
            return buildColorMatrixArray(filter)?.let { ColorMatrix(it) }
        }
    }
}
