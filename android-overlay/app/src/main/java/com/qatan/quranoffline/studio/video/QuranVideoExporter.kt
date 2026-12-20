package com.qatan.quranoffline.studio.video

import android.content.Context
import android.graphics.Bitmap
import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaCodecList
import android.media.MediaFormat
import android.media.MediaMuxer
import android.os.Build
import android.util.Log
import com.qatan.quranoffline.studio.model.AyahContent
import com.qatan.quranoffline.studio.model.BrandingConfig
import com.qatan.quranoffline.studio.model.VideoConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.coroutines.coroutineContext

private const val EXPORTER_TAG = "QuranVideoExporter"

class QuranVideoExporter(private val context: Context) {

    data class EncodedPacket(
        val data: ByteArray,
        val size: Int,
        val presentationTimeUs: Long,
        val flags: Int
    )

    data class AudioTrackBuildResult(
        val format: MediaFormat,
        val packets: List<EncodedPacket>,
        val timedAyahs: List<AyahContent>,
        val introDurationMs: Long,
        val recitationEndMs: Long,
        val totalDurationMs: Long
    )

    suspend fun exportMp4(
        ayahs: List<AyahContent>,
        videoConfig: VideoConfig,
        branding: BrandingConfig,
        outputFile: File,
        onStage: (String, Float, Int, Int) -> Unit
    ): Long = withContext(Dispatchers.Default) {
        if (outputFile.exists()) outputFile.delete()
        outputFile.parentFile?.mkdirs()

        onStage("تجهيز ومزج الصوت المتصل...", 0.05f, 0, 1)
        val audioPrepStartNs = System.nanoTime()
        val audioResult = buildSynchronizedAacTrack(ayahs, videoConfig)
        val audioPrepDurationNs = System.nanoTime() - audioPrepStartNs

        val totalDurationMs = audioResult.totalDurationMs.coerceAtLeast(1500L)
        val segments = AyahSegmenter.buildTimedSegments(
            ayahs = audioResult.timedAyahs,
            translationMode = videoConfig.translationMode,
            initialOffsetMs = audioResult.introDurationMs
        )

        val width = if (videoConfig.exportQuality.is1080p) {
            videoConfig.aspectRatio.width1080
        } else {
            videoConfig.aspectRatio.width720
        }
        val height = if (videoConfig.exportQuality.is1080p) {
            videoConfig.aspectRatio.height1080
        } else {
            videoConfig.aspectRatio.height720
        }
        val fps = videoConfig.exportFps.coerceIn(24, 60)
        val totalFrames = ((totalDurationMs * fps) / 1000L).toInt().coerceAtLeast(30)

        val frameRenderer = ShortFrameRenderer(
            context = context,
            config = videoConfig,
            branding = branding,
            segments = segments,
            introDurationMs = audioResult.introDurationMs,
            recitationEndMs = audioResult.recitationEndMs,
            totalDurationMs = totalDurationMs,
            width = width,
            height = height
        )
        val frameBitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)

        var videoEncoder: MediaCodec? = null
        var inputSurface: InputSurfaceHelper? = null
        var muxer: MediaMuxer? = null

        try {
            val videoFormat = MediaFormat.createVideoFormat(MediaFormat.MIMETYPE_VIDEO_AVC, width, height).apply {
                setInteger(MediaFormat.KEY_COLOR_FORMAT, MediaCodecInfo.CodecCapabilities.COLOR_FormatSurface)
                setInteger(MediaFormat.KEY_BIT_RATE, videoConfig.exportQuality.bitrateBps)
                setInteger(MediaFormat.KEY_FRAME_RATE, fps)
                setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 1)
            }

            videoEncoder = createConfiguredVideoEncoder(videoFormat, width, height, fps)
            val surface = videoEncoder.createInputSurface()
            inputSurface = InputSurfaceHelper(surface)
            videoEncoder.start()

            muxer = MediaMuxer(outputFile.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
            var videoTrackIndex = -1
            var audioTrackIndex = -1
            var muxerStarted = false

            val bufferInfo = MediaCodec.BufferInfo()
            var frameRenderDurationNs = 0L
            var surfaceSubmitDurationNs = 0L
            var encoderDrainDurationNs = 0L

            fun drainVideoEncoder(endOfStream: Boolean) {
                if (endOfStream) {
                    videoEncoder.signalEndOfInputStream()
                }
                while (true) {
                    val outIndex = videoEncoder.dequeueOutputBuffer(bufferInfo, if (endOfStream) 10_000L else 0L)
                    when {
                        outIndex == MediaCodec.INFO_TRY_AGAIN_LATER -> {
                            if (!endOfStream) break
                        }
                        outIndex == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                            if (!muxerStarted) {
                                videoTrackIndex = muxer.addTrack(videoEncoder.outputFormat)
                                audioTrackIndex = muxer.addTrack(audioResult.format)
                                muxer.start()
                                muxerStarted = true

                                for (pkt in audioResult.packets) {
                                    val info = MediaCodec.BufferInfo().apply {
                                        set(0, pkt.size, pkt.presentationTimeUs, pkt.flags)
                                    }
                                    muxer.writeSampleData(audioTrackIndex, ByteBuffer.wrap(pkt.data, 0, pkt.size), info)
                                }
                            }
                        }
                        outIndex >= 0 -> {
                            val encodedBuf = videoEncoder.getOutputBuffer(outIndex)
                            if (encodedBuf != null && bufferInfo.size > 0 &&
                                (bufferInfo.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG) == 0 && muxerStarted
                            ) {
                                encodedBuf.position(bufferInfo.offset)
                                encodedBuf.limit(bufferInfo.offset + bufferInfo.size)
                                muxer.writeSampleData(videoTrackIndex, encodedBuf, bufferInfo)
                            }
                            val eos = (bufferInfo.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0
                            videoEncoder.releaseOutputBuffer(outIndex, false)
                            if (eos) break
                        }
                    }
                }
            }

            for (frameIdx in 0 until totalFrames) {
                coroutineContext.ensureActive()
                val ptsUs = (frameIdx * 1_000_000L) / fps
                val timeMs = ptsUs / 1000L

                var phaseStartNs = System.nanoTime()
                frameRenderer.renderFrame(frameBitmap, timeMs)
                frameRenderDurationNs += System.nanoTime() - phaseStartNs
                phaseStartNs = System.nanoTime()
                inputSurface.drawBitmapFrame(frameBitmap, ptsUs)
                surfaceSubmitDurationNs += System.nanoTime() - phaseStartNs
                phaseStartNs = System.nanoTime()
                drainVideoEncoder(endOfStream = false)
                encoderDrainDurationNs += System.nanoTime() - phaseStartNs

                if (frameIdx % 4 == 0 || frameIdx == totalFrames - 1) {
                    val progress = (frameIdx + 1).toFloat() / totalFrames.toFloat()
                    onStage("جاري المونتاج والتصدير...", progress, frameIdx + 1, totalFrames)
                }
            }

            onStage("تجميع الفيديو النهائي...", 1f, totalFrames, totalFrames)
            val finalDrainStartNs = System.nanoTime()
            drainVideoEncoder(endOfStream = true)
            encoderDrainDurationNs += System.nanoTime() - finalDrainStartNs

            if (muxerStarted) {
                muxer.stop()
            } else {
                error("لم يبدأ مسجّل الفيديو بشكل صحيح")
            }

            Log.i(
                EXPORTER_TAG,
                "Export timing ms: audio=${audioPrepDurationNs / 1_000_000}, " +
                    "render=${frameRenderDurationNs / 1_000_000}, " +
                    "surface=${surfaceSubmitDurationNs / 1_000_000}, " +
                    "drain=${encoderDrainDurationNs / 1_000_000}, frames=$totalFrames"
            )
            totalDurationMs
        } finally {
            frameBitmap.recycle()
            frameRenderer.release()
            runCatching { inputSurface?.release() }
            runCatching { videoEncoder?.stop() }
            runCatching { videoEncoder?.release() }
            runCatching { muxer?.release() }
        }
    }

    private fun createConfiguredVideoEncoder(
        format: MediaFormat,
        width: Int,
        height: Int,
        fps: Int
    ): MediaCodec {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val hardwareEncoders = runCatching {
                MediaCodecList(MediaCodecList.REGULAR_CODECS).codecInfos.filter { info ->
                    info.isEncoder && info.isHardwareAccelerated &&
                        info.supportedTypes.any { it.equals(MediaFormat.MIMETYPE_VIDEO_AVC, ignoreCase = true) } &&
                        runCatching {
                            info.getCapabilitiesForType(MediaFormat.MIMETYPE_VIDEO_AVC)
                                .videoCapabilities
                                .areSizeAndRateSupported(width, height, fps.toDouble())
                        }.getOrDefault(false)
                }
            }.getOrDefault(emptyList())

            for (codecInfo in hardwareEncoders) {
                val encoder = runCatching { MediaCodec.createByCodecName(codecInfo.name) }.getOrNull() ?: continue
                try {
                    encoder.configure(format, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
                    Log.i(EXPORTER_TAG, "Using hardware AVC encoder ${codecInfo.name} for ${width}x${height}@${fps}")
                    return encoder
                } catch (error: Exception) {
                    runCatching { encoder.release() }
                    Log.w(EXPORTER_TAG, "Hardware AVC encoder ${codecInfo.name} rejected this format; trying fallback", error)
                }
            }
        }

        return MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_VIDEO_AVC).apply {
            configure(format, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
            Log.i(EXPORTER_TAG, "Using default AVC encoder $name")
        }
    }

    private suspend fun buildSynchronizedAacTrack(
        ayahs: List<AyahContent>,
        videoConfig: VideoConfig
    ): AudioTrackBuildResult {
        val targetSampleRate = QuranAudioProcessor.TARGET_SAMPLE_RATE
        val targetChannels = QuranAudioProcessor.TARGET_CHANNELS

        val mix = QuranAudioProcessor.buildContinuousMix(
            ayahs = ayahs,
            gapMode = videoConfig.ayahGapMode,
            ambientSound = videoConfig.ambientSound,
            ambientVolume = videoConfig.ambientVolume,
            audioReverb = videoConfig.audioReverb,
            includeIntro = videoConfig.includeIntro,
            includeOutro = videoConfig.includeOutro
        )

        val fullStereoPcm = mix.fullStereoPcm

        val aacFormat = MediaFormat.createAudioFormat(MediaFormat.MIMETYPE_AUDIO_AAC, targetSampleRate, targetChannels).apply {
            setInteger(MediaFormat.KEY_AAC_PROFILE, MediaCodecInfo.CodecProfileLevel.AACObjectLC)
            setInteger(MediaFormat.KEY_BIT_RATE, 128_000)
            setInteger(MediaFormat.KEY_MAX_INPUT_SIZE, 16384)
        }

        val encoder = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_AUDIO_AAC)
        encoder.configure(aacFormat, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
        encoder.start()

        val encodedPackets = mutableListOf<EncodedPacket>()
        var outputFormat: MediaFormat? = null
        val info = MediaCodec.BufferInfo()

        try {
            var totalSamplesFed = 0L
            var inputDone = false
            var shortOffset = 0
            val maxShortsPerInput = 2048 * targetChannels

            while (true) {
                coroutineContext.ensureActive()
                if (!inputDone) {
                    val inIdx = encoder.dequeueInputBuffer(5_000L)
                    if (inIdx >= 0) {
                        val inBuf = encoder.getInputBuffer(inIdx)!!
                        inBuf.clear()

                        if (shortOffset >= fullStereoPcm.size) {
                            encoder.queueInputBuffer(
                                inIdx, 0, 0,
                                (totalSamplesFed * 1_000_000L) / targetSampleRate,
                                MediaCodec.BUFFER_FLAG_END_OF_STREAM
                            )
                            inputDone = true
                        } else {
                            val available = fullStereoPcm.size - shortOffset
                            val capacityShorts = (inBuf.remaining() / 2).coerceAtMost(maxShortsPerInput)
                            val toWrite = minOf(available, capacityShorts)

                            val byteBuf = ByteBuffer.allocate(toWrite * 2).order(ByteOrder.LITTLE_ENDIAN)
                            for (i in 0 until toWrite) {
                                byteBuf.putShort(fullStereoPcm[shortOffset + i])
                            }
                            inBuf.put(byteBuf.array())

                            val ptsUs = (totalSamplesFed * 1_000_000L) / targetSampleRate
                            encoder.queueInputBuffer(inIdx, 0, toWrite * 2, ptsUs, 0)

                            totalSamplesFed += (toWrite / targetChannels)
                            shortOffset += toWrite
                        }
                    }
                }

                val outIdx = encoder.dequeueOutputBuffer(info, 5_000L)
                when {
                    outIdx == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                        outputFormat = encoder.outputFormat
                    }
                    outIdx >= 0 -> {
                        val outBuf = encoder.getOutputBuffer(outIdx)
                        if (outBuf != null && info.size > 0 &&
                            (info.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG) == 0
                        ) {
                            outBuf.position(info.offset)
                            outBuf.limit(info.offset + info.size)
                            val bytes = ByteArray(info.size)
                            outBuf.get(bytes)
                            encodedPackets.add(
                                EncodedPacket(
                                    data = bytes,
                                    size = info.size,
                                    presentationTimeUs = info.presentationTimeUs,
                                    flags = info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM.inv()
                                )
                            )
                        }
                        val eos = (info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0
                        encoder.releaseOutputBuffer(outIdx, false)
                        if (eos) break
                    }
                }
            }
        } finally {
            runCatching { encoder.stop() }
            runCatching { encoder.release() }
        }

        return AudioTrackBuildResult(
            format = outputFormat ?: aacFormat,
            packets = encodedPackets,
            timedAyahs = mix.timedAyahs,
            introDurationMs = mix.introDurationMs,
            recitationEndMs = mix.recitationEndMs,
            totalDurationMs = mix.totalDurationMs
        )
    }
}
