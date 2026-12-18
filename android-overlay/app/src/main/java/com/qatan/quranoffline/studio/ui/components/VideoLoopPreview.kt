package com.qatan.quranoffline.studio.ui.components

import android.graphics.ColorMatrixColorFilter
import android.graphics.Matrix
import android.graphics.RenderEffect
import android.graphics.SurfaceTexture
import android.media.MediaPlayer
import android.os.Build
import android.view.Surface
import android.view.TextureView
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.runtime.key
import androidx.compose.ui.viewinterop.AndroidView
import com.qatan.quranoffline.studio.model.VideoColorFilter
import com.qatan.quranoffline.studio.video.VideoSlideFrameSource
import java.io.File

@Composable
fun VideoLoopPreview(
    filePath: String,
    playbackSpeed: Float,
    colorFilter: VideoColorFilter,
    playAudio: Boolean = false,
    loop: Boolean = true,
    autoPlay: Boolean = true,
    modifier: Modifier = Modifier
) {
    var mediaPlayerRef by remember { mutableStateOf<MediaPlayer?>(null) }
    var surfaceRef by remember { mutableStateOf<Surface?>(null) }
    var videoWidth by remember { mutableIntStateOf(0) }
    var videoHeight by remember { mutableIntStateOf(0) }
    var playbackEnded by remember(filePath) { mutableStateOf(false) }

    DisposableEffect(filePath, playAudio, loop, autoPlay) {
        onDispose {
            runCatching { mediaPlayerRef?.stop() }
            runCatching { mediaPlayerRef?.release() }
            mediaPlayerRef = null
            runCatching { surfaceRef?.release() }
            surfaceRef = null
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        key(filePath, playAudio, loop, autoPlay) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { ctx ->
                val tv = TextureView(ctx)
                tv.isOpaque = false
                tv.surfaceTextureListener = object : TextureView.SurfaceTextureListener {
                    override fun onSurfaceTextureAvailable(st: SurfaceTexture, w: Int, h: Int) {
                        val surface = Surface(st)
                        surfaceRef = surface
                        runCatching {
                            val mp = MediaPlayer().apply {
                                setDataSource(filePath)
                                setSurface(surface)
                                isLooping = loop
                                setVolume(if (playAudio) 1f else 0f, if (playAudio) 1f else 0f)
                                setOnVideoSizeChangedListener { _, vw, vh ->
                                    videoWidth = vw
                                    videoHeight = vh
                                    applyCenterCropTransform(tv, vw, vh)
                                }
                                setOnPreparedListener { player ->
                                    runCatching {
                                        player.playbackParams = player.playbackParams.setSpeed(
                                            playbackSpeed.coerceIn(0.5f, 1.5f)
                                        )
                                    }
                                    if (autoPlay) player.start()
                                }
                                setOnCompletionListener {
                                    if (!loop) playbackEnded = true
                                }
                                if (File(filePath).exists()) {
                                    prepareAsync()
                                }
                            }
                            mediaPlayerRef = mp
                        }
                    }

                    override fun onSurfaceTextureSizeChanged(st: SurfaceTexture, w: Int, h: Int) {
                        applyCenterCropTransform(tv, videoWidth, videoHeight)
                    }

                    override fun onSurfaceTextureDestroyed(st: SurfaceTexture): Boolean {
                        runCatching { mediaPlayerRef?.stop() }
                        runCatching { mediaPlayerRef?.release() }
                        mediaPlayerRef = null
                        runCatching { surfaceRef?.release() }
                        surfaceRef = null
                        return true
                    }

                    override fun onSurfaceTextureUpdated(st: SurfaceTexture) = Unit
                }
                tv
                },
                update = { textureView ->
                mediaPlayerRef?.let { mp ->
                    runCatching {
                        if (mp.isPlaying) {
                            mp.playbackParams = mp.playbackParams.setSpeed(playbackSpeed.coerceIn(0.5f, 1.5f))
                        }
                    }
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    val cm = VideoSlideFrameSource.buildColorMatrix(colorFilter)
                    textureView.setRenderEffect(
                        cm?.let { RenderEffect.createColorFilterEffect(ColorMatrixColorFilter(it)) }
                    )
                }
                applyCenterCropTransform(textureView, videoWidth, videoHeight)
                }
            )
        }

        if (playbackEnded && !loop) {
            IconButton(
                onClick = {
                    runCatching {
                        mediaPlayerRef?.apply {
                            seekTo(0)
                            start()
                            playbackEnded = false
                        }
                    }
                },
                modifier = Modifier
                    .align(Alignment.Center)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.62f))
            ) {
                Icon(Icons.Filled.Replay, contentDescription = "إعادة تشغيل المعاينة", tint = Color.White)
            }
        }

        // Subtle fallback tint on pre-API 31 devices so color grading shows cleanly on TextureView
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S && colorFilter != VideoColorFilter.NATURAL) {
            val tint = when (colorFilter) {
                VideoColorFilter.GOLDEN_WARM -> Color(0x2AE5A93B)
                VideoColorFilter.CINEMATIC_MOODY -> Color(0x33081224)
                VideoColorFilter.EMERALD_SERENITY -> Color(0x28107855)
                VideoColorFilter.MONOCHROME_NOIR -> Color(0x55121212)
                VideoColorFilter.NATURAL -> Color.Transparent
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(tint)
            )
        }
    }
}

private fun applyCenterCropTransform(view: TextureView, videoW: Int, videoH: Int) {
    if (videoW <= 0 || videoH <= 0 || view.width <= 0 || view.height <= 0) return
    val viewW = view.width.toFloat()
    val viewH = view.height.toFloat()
    val videoRatio = videoW.toFloat() / videoH.toFloat()
    val viewRatio = viewW / viewH

    var scaleX = 1f
    var scaleY = 1f
    if (videoRatio > viewRatio) {
        scaleX = videoRatio / viewRatio
    } else {
        scaleY = viewRatio / videoRatio
    }

    val matrix = Matrix().apply {
        setScale(scaleX, scaleY, viewW / 2f, viewH / 2f)
    }
    view.setTransform(matrix)
}
