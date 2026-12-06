package com.qatan.quranoffline.studio.video

import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import com.qatan.quranoffline.studio.model.AmbientSoundPreset
import com.qatan.quranoffline.studio.model.AudioReverbPreset
import com.qatan.quranoffline.studio.model.AyahContent
import com.qatan.quranoffline.studio.model.AyahGapMode
import kotlinx.coroutines.ensureActive
import java.io.File
import java.nio.ByteOrder
import kotlin.coroutines.coroutineContext

data class PreparedAudioMix(
    val fullStereoPcm: ShortArray,
    val timedAyahs: List<AyahContent>,
    val introDurationMs: Long,
    val recitationEndMs: Long,
    val totalDurationMs: Long
)

object QuranAudioProcessor {

    const val TARGET_SAMPLE_RATE = 44100
    const val TARGET_CHANNELS = 2

    suspend fun buildContinuousMix(
        ayahs: List<AyahContent>,
        gapMode: AyahGapMode,
        ambientSound: AmbientSoundPreset,
        ambientVolume: Float,
        audioReverb: AudioReverbPreset = AudioReverbPreset.NONE,
        includeIntro: Boolean,
        includeOutro: Boolean
    ): PreparedAudioMix {
        val introDurationMs = if (includeIntro) 1600L else 0L
        val outroDurationMs = if (includeOutro) 2200L else 0L

        val decodedTrimmedChunks = ArrayList<ShortArray>(ayahs.size)
        for (ayah in ayahs) {
            coroutineContext.ensureActive()
            val audioFile = ayah.audioFile ?: error("الملف الصوتي غير متوفر للآية ${ayah.numberInSurah}")
            val rawStereo = decodeMp3To44100StereoPcm(audioFile, TARGET_SAMPLE_RATE)
            val smoothed = AmbientSoundGenerator.trimAndSmoothAyahPcm(
                pcm = rawStereo,
                sampleRate = TARGET_SAMPLE_RATE,
                channels = TARGET_CHANNELS
            )
            decodedTrimmedChunks.add(smoothed)
        }

        val (joinedRecitationPcm, effectiveDurationsMs) = AmbientSoundGenerator.joinAyahChunksSmoothly(
            chunks = decodedTrimmedChunks,
            sampleRate = TARGET_SAMPLE_RATE,
            gapMs = gapMode.gapMs,
            crossfadeMs = gapMode.crossfadeMs
        )

        AmbientSoundGenerator.applyStudioReverb(
            pcm = joinedRecitationPcm,
            sampleRate = TARGET_SAMPLE_RATE,
            preset = audioReverb
        )

        val updatedAyahs = ayahs.mapIndexed { idx, ayah ->
            ayah.copy(durationMs = effectiveDurationsMs.getOrElse(idx) { ayah.durationMs.coerceAtLeast(1500L) })
        }

        val introSamples = ((TARGET_SAMPLE_RATE * introDurationMs) / 1000L).toInt() * TARGET_CHANNELS
        val outroSamples = ((TARGET_SAMPLE_RATE * outroDurationMs) / 1000L).toInt() * TARGET_CHANNELS

        val fullPcm = ShortArray(introSamples + joinedRecitationPcm.size + outroSamples)
        joinedRecitationPcm.copyInto(fullPcm, destinationOffset = introSamples)

        AmbientSoundGenerator.mixAmbientOntoStereoPcm(
            pcm = fullPcm,
            sampleRate = TARGET_SAMPLE_RATE,
            preset = ambientSound,
            volume = ambientVolume
        )

        val recitationSamples = joinedRecitationPcm.size / TARGET_CHANNELS
        val recitationEndMs = introDurationMs + (recitationSamples * 1000L) / TARGET_SAMPLE_RATE
        val totalDurationMs = ((fullPcm.size / TARGET_CHANNELS) * 1000L) / TARGET_SAMPLE_RATE

        return PreparedAudioMix(
            fullStereoPcm = fullPcm,
            timedAyahs = updatedAyahs,
            introDurationMs = introDurationMs,
            recitationEndMs = recitationEndMs,
            totalDurationMs = totalDurationMs
        )
    }

    private fun decodeMp3To44100StereoPcm(file: File, targetSampleRate: Int): ShortArray {
        val extractor = MediaExtractor()
        var decoder: MediaCodec? = null
        try {
            extractor.setDataSource(file.absolutePath)
            var audioTrackIdx = -1
            var trackFormat: MediaFormat? = null
            for (i in 0 until extractor.trackCount) {
                val fmt = extractor.getTrackFormat(i)
                val mime = fmt.getString(MediaFormat.KEY_MIME) ?: ""
                if (mime.startsWith("audio/")) {
                    audioTrackIdx = i
                    trackFormat = fmt
                    break
                }
            }
            require(audioTrackIdx >= 0 && trackFormat != null) { "لا يوجد مسار صوتي في الملف" }
            extractor.selectTrack(audioTrackIdx)

            val mime = trackFormat.getString(MediaFormat.KEY_MIME)!!
            var srcSampleRate = trackFormat.getInteger(MediaFormat.KEY_SAMPLE_RATE)
            var srcChannels = trackFormat.getInteger(MediaFormat.KEY_CHANNEL_COUNT)

            decoder = MediaCodec.createDecoderByType(mime)
            decoder.configure(trackFormat, null, null, 0)
            decoder.start()

            val decodedChunks = mutableListOf<ShortArray>()
            var totalDecodedShorts = 0
            val info = MediaCodec.BufferInfo()
            var inputDone = false

            while (true) {
                if (!inputDone) {
                    val inIdx = decoder.dequeueInputBuffer(5_000L)
                    if (inIdx >= 0) {
                        val buf = decoder.getInputBuffer(inIdx)!!
                        val sampleSize = extractor.readSampleData(buf, 0)
                        if (sampleSize < 0) {
                            decoder.queueInputBuffer(inIdx, 0, 0, 0L, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
                            inputDone = true
                        } else {
                            decoder.queueInputBuffer(inIdx, 0, sampleSize, extractor.sampleTime, 0)
                            extractor.advance()
                        }
                    }
                }

                val outIdx = decoder.dequeueOutputBuffer(info, 5_000L)
                when {
                    outIdx == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                        val outFmt = decoder.outputFormat
                        if (outFmt.containsKey(MediaFormat.KEY_SAMPLE_RATE)) {
                            srcSampleRate = outFmt.getInteger(MediaFormat.KEY_SAMPLE_RATE)
                        }
                        if (outFmt.containsKey(MediaFormat.KEY_CHANNEL_COUNT)) {
                            srcChannels = outFmt.getInteger(MediaFormat.KEY_CHANNEL_COUNT)
                        }
                    }
                    outIdx >= 0 -> {
                        val outBuf = decoder.getOutputBuffer(outIdx)
                        if (outBuf != null && info.size > 0) {
                            outBuf.position(info.offset)
                            outBuf.limit(info.offset + info.size)
                            val shortCount = info.size / 2
                            val shorts = ShortArray(shortCount)
                            outBuf.order(ByteOrder.LITTLE_ENDIAN).asShortBuffer().get(shorts)
                            decodedChunks.add(shorts)
                            totalDecodedShorts += shortCount
                        }
                        val eos = (info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0
                        decoder.releaseOutputBuffer(outIdx, false)
                        if (eos) break
                    }
                }
            }

            val rawPcm = ShortArray(totalDecodedShorts)
            var pos = 0
            for (c in decodedChunks) {
                c.copyInto(rawPcm, pos)
                pos += c.size
            }

            return normalizeToStereo44100(rawPcm, srcSampleRate, srcChannels, targetSampleRate)
        } finally {
            runCatching { decoder?.stop() }
            runCatching { decoder?.release() }
            runCatching { extractor.release() }
        }
    }

    private fun normalizeToStereo44100(
        pcm: ShortArray,
        srcRate: Int,
        srcChannels: Int,
        dstRate: Int
    ): ShortArray {
        val srcFrames = pcm.size / srcChannels.coerceAtLeast(1)
        if (srcFrames == 0) return ShortArray(0)
        if (srcRate == dstRate && srcChannels == 2) return pcm

        val ratio = srcRate.toDouble() / dstRate.toDouble()
        val dstFrames = ((srcFrames.toDouble() * dstRate.toDouble()) / srcRate.toDouble()).toInt().coerceAtLeast(1)
        val out = ShortArray(dstFrames * 2)

        for (i in 0 until dstFrames) {
            val srcPos = i * ratio
            val idx0 = srcPos.toInt().coerceIn(0, srcFrames - 1)
            val idx1 = (idx0 + 1).coerceIn(0, srcFrames - 1)
            val frac = (srcPos - idx0).toFloat()

            if (srcChannels == 1) {
                val s0 = pcm[idx0].toFloat()
                val s1 = pcm[idx1].toFloat()
                val sample = (s0 + (s1 - s0) * frac).toInt().coerceIn(-32768, 32767).toShort()
                out[i * 2] = sample
                out[i * 2 + 1] = sample
            } else {
                val l0 = pcm[idx0 * srcChannels].toFloat()
                val l1 = pcm[idx1 * srcChannels].toFloat()
                val r0 = pcm[idx0 * srcChannels + 1].toFloat()
                val r1 = pcm[idx1 * srcChannels + 1].toFloat()
                out[i * 2] = (l0 + (l1 - l0) * frac).toInt().coerceIn(-32768, 32767).toShort()
                out[i * 2 + 1] = (r0 + (r1 - r0) * frac).toInt().coerceIn(-32768, 32767).toShort()
            }
        }
        return out
    }
}
