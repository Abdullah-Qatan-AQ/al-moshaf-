package com.qatan.quranoffline.studio.video

import com.qatan.quranoffline.studio.model.AmbientSoundPreset
import com.qatan.quranoffline.studio.model.AudioReverbPreset
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * 100% original procedural DSP audio synthesizer, Mosque Reverb & seamless Ayah PCM smoother.
 */
object AmbientSoundGenerator {

    /**
     * Trims excessive digital/MP3 silence at the start and end of a decoded Ayah PCM buffer,
     * keeping a natural subtle breath and applying smooth cosine fade-in/out to eliminate clicks.
     */
    fun trimAndSmoothAyahPcm(
        pcm: ShortArray,
        sampleRate: Int,
        channels: Int = 2
    ): ShortArray {
        val totalFrames = pcm.size / channels
        if (totalFrames < sampleRate / 4) return pcm

        val threshold = 160
        var firstAudibleFrame = 0
        while (firstAudibleFrame < totalFrames) {
            val idx = firstAudibleFrame * channels
            val peak = maxOf(abs(pcm[idx].toInt()), abs(pcm.getOrElse(idx + 1) { 0 }.toInt()))
            if (peak > threshold) break
            firstAudibleFrame++
        }

        var lastAudibleFrame = totalFrames - 1
        while (lastAudibleFrame > firstAudibleFrame) {
            val idx = lastAudibleFrame * channels
            val peak = maxOf(abs(pcm[idx].toInt()), abs(pcm.getOrElse(idx + 1) { 0 }.toInt()))
            if (peak > threshold) break
            lastAudibleFrame--
        }

        val leadKeepFrames = (sampleRate * 0.045f).toInt()
        val tailKeepFrames = (sampleRate * 0.080f).toInt()

        val startFrame = (firstAudibleFrame - leadKeepFrames).coerceAtLeast(0)
        val endFrame = (lastAudibleFrame + tailKeepFrames).coerceAtMost(totalFrames - 1)
        val outFrames = (endFrame - startFrame + 1).coerceAtLeast(1)

        val out = ShortArray(outFrames * channels)
        pcm.copyInto(out, 0, startFrame * channels, (endFrame + 1) * channels)

        // Smooth 15ms fade-in and 30ms fade-out so Ayah transitions never click or feel cut
        val fadeInFrames = (sampleRate * 0.015f).toInt().coerceAtMost(outFrames / 4)
        val fadeOutFrames = (sampleRate * 0.030f).toInt().coerceAtMost(outFrames / 4)

        for (f in 0 until fadeInFrames) {
            val gain = (0.5 * (1.0 - cos(PI * f / fadeInFrames))).toFloat()
            for (c in 0 until channels) {
                val i = f * channels + c
                out[i] = (out[i] * gain).toInt().toShort()
            }
        }
        for (f in 0 until fadeOutFrames) {
            val frameIdx = outFrames - 1 - f
            val gain = (0.5 * (1.0 - cos(PI * f / fadeOutFrames))).toFloat()
            for (c in 0 until channels) {
                val i = frameIdx * channels + c
                out[i] = (out[i] * gain).toInt().toShort()
            }
        }
        return out
    }

    /**
     * Joins multiple Ayah PCM chunks into one continuous stereo track using configurable gap
     * or smooth overlap crossfade so recitations sound continuous and uninterrupted.
     */
    fun joinAyahChunksSmoothly(
        chunks: List<ShortArray>,
        sampleRate: Int,
        gapMs: Long,
        crossfadeMs: Long
    ): Pair<ShortArray, List<Long>> {
        if (chunks.isEmpty()) return ShortArray(0) to emptyList()
        val channels = 2
        val gapSamples = ((sampleRate * gapMs) / 1000L).toInt() * channels
        val overlapSamples = if (gapMs <= 60L) {
            ((sampleRate * crossfadeMs) / 1000L).toInt() * channels
        } else 0

        // Calculate exact output size and per-chunk effective durations
        var totalSamples = 0
        val effectiveDurationsMs = mutableListOf<Long>()
        for (i in chunks.indices) {
            val c = chunks[i]
            val overlapHere = if (i > 0) overlapSamples.coerceAtMost(minOf(chunks[i - 1].size, c.size) / 4) else 0
            val gapHere = if (i > 0 && overlapHere == 0) gapSamples else 0
            totalSamples += gapHere + c.size - overlapHere
        }

        val out = ShortArray(totalSamples.coerceAtLeast(0))
        var cursor = 0

        for (i in chunks.indices) {
            val c = chunks[i]
            val overlapHere = if (i > 0) overlapSamples.coerceAtMost(minOf(cursor, c.size) / 4) else 0
            if (i > 0 && overlapHere == 0) {
                cursor += gapSamples
            } else if (overlapHere > 0) {
                cursor -= overlapHere
            }

            val chunkStartSample = cursor
            for (s in c.indices) {
                val dstIdx = cursor + s
                if (dstIdx in out.indices) {
                    if (s < overlapHere) {
                        val t = s.toFloat() / overlapHere.toFloat()
                        val mixed = (out[dstIdx] * (1f - t) + c[s] * t).toInt().coerceIn(-32768, 32767)
                        out[dstIdx] = mixed.toShort()
                    } else {
                        out[dstIdx] = c[s]
                    }
                }
            }
            cursor += c.size
            val chunkSamplesForTiming = (cursor - chunkStartSample) - if (i < chunks.lastIndex && overlapSamples > 0) {
                overlapSamples.coerceAtMost(minOf(c.size, chunks[i + 1].size) / 4)
            } else 0
            val durMs = ((chunkSamplesForTiming / channels) * 1000L) / sampleRate
            effectiveDurationsMs.add(durMs.coerceAtLeast(800L))
        }

        return out to effectiveDurationsMs
    }

    fun mixAmbientOntoStereoPcm(
        pcm: ShortArray,
        sampleRate: Int,
        preset: AmbientSoundPreset,
        volume: Float
    ) {
        if (preset == AmbientSoundPreset.NONE || volume <= 0.01f || pcm.isEmpty()) return

        val totalFrames = pcm.size / 2
        val gain = (volume.coerceIn(0.02f, 0.45f) * 32767f) * 0.35f
        val rng = Random(4207)

        var lpL1 = 0f
        var lpL2 = 0f
        var lpR1 = 0f
        var lpR2 = 0f

        val fadeFrames = (sampleRate * 1.0f).toInt().coerceAtMost(totalFrames / 3).coerceAtLeast(1)

        for (frame in 0 until totalFrames) {
            val env = when {
                frame < fadeFrames -> frame.toFloat() / fadeFrames
                frame > totalFrames - fadeFrames -> (totalFrames - frame).toFloat() / fadeFrames
                else -> 1f
            }

            val whiteL = rng.nextFloat() * 2f - 1f
            val whiteR = rng.nextFloat() * 2f - 1f

            val sampleL: Float
            val sampleR: Float

            when (preset) {
                AmbientSoundPreset.SOFT_RAIN -> {
                    lpL1 = lpL1 * 0.88f + whiteL * 0.12f
                    lpL2 = lpL2 * 0.68f + lpL1 * 0.32f
                    lpR1 = lpR1 * 0.88f + whiteR * 0.12f
                    lpR2 = lpR2 * 0.68f + lpR1 * 0.32f
                    val drop = if (rng.nextFloat() > 0.9965f) (rng.nextFloat() - 0.5f) * 0.45f else 0f
                    sampleL = (lpL2 * 1.4f + drop) * gain * env
                    sampleR = (lpR2 * 1.4f - drop * 0.7f) * gain * env
                }

                AmbientSoundPreset.NIGHT_BREEZE -> {
                    val t = frame.toDouble() / sampleRate
                    val swell = (0.55 + 0.45 * sin(2.0 * PI * 0.12 * t)).toFloat()
                    lpL1 = lpL1 * 0.96f + whiteL * 0.04f
                    lpR1 = lpR1 * 0.96f + whiteR * 0.04f
                    sampleL = lpL1 * 2.2f * swell * gain * env
                    sampleR = lpR1 * 2.2f * swell * gain * env
                }

                AmbientSoundPreset.OCEAN_WAVES -> {
                    val t = frame.toDouble() / sampleRate
                    val waveMod = (0.30 + 0.70 * ((sin(2.0 * PI * 0.14 * t) + 1.0) * 0.5)).toFloat()
                    lpL1 = lpL1 * 0.94f + whiteL * 0.06f
                    lpR1 = lpR1 * 0.94f + whiteR * 0.06f
                    sampleL = lpL1 * 2.4f * waveMod * gain * env
                    sampleR = lpR1 * 2.4f * waveMod * gain * env
                }

                AmbientSoundPreset.FLOWING_RIVER -> {
                    val t = frame.toDouble() / sampleRate
                    val shimmer = (0.75 + 0.25 * sin(2.0 * PI * 0.35 * t)).toFloat()
                    lpL1 = lpL1 * 0.80f + whiteL * 0.20f
                    lpL2 = lpL2 * 0.55f + lpL1 * 0.45f
                    lpR1 = lpR1 * 0.80f + whiteR * 0.20f
                    lpR2 = lpR2 * 0.55f + lpR1 * 0.45f
                    sampleL = lpL2 * 1.35f * shimmer * gain * env
                    sampleR = lpR2 * 1.35f * shimmer * gain * env
                }

                AmbientSoundPreset.NONE -> {
                    sampleL = 0f
                    sampleR = 0f
                }
            }

            val idxL = frame * 2
            val idxR = idxL + 1
            val mixedL = (pcm[idxL] + sampleL).toInt().coerceIn(-32768, 32767)
            val mixedR = (pcm[idxR] + sampleR).toInt().coerceIn(-32768, 32767)
            pcm[idxL] = mixedL.toShort()
            pcm[idxR] = mixedR.toShort()
        }
    }

    fun generateLoopingAmbientBuffer(
        sampleRate: Int,
        durationSeconds: Int,
        preset: AmbientSoundPreset,
        volume: Float
    ): ShortArray {
        val totalSamples = sampleRate * durationSeconds * 2
        val buf = ShortArray(totalSamples)
        mixAmbientOntoStereoPcm(buf, sampleRate, preset, volume)
        return buf
    }

    /**
     * Applies a warm, damped stereo acoustic Mosque / Grand Hall reverb onto stereo PCM.
     */
    fun applyStudioReverb(
        pcm: ShortArray,
        sampleRate: Int,
        preset: AudioReverbPreset
    ) {
        if (preset == AudioReverbPreset.NONE || pcm.isEmpty()) return
        val totalFrames = pcm.size / 2
        val (tapMs, feedback, wetMix) = when (preset) {
            AudioReverbPreset.SOFT_MOSQUE -> Triple(intArrayOf(31, 47, 71, 97), 0.34f, 0.17f)
            AudioReverbPreset.GRAND_HALL -> Triple(intArrayOf(43, 67, 103, 149), 0.44f, 0.25f)
            AudioReverbPreset.NONE -> return
        }

        val delays = tapMs.map { ((sampleRate * it) / 1000).coerceAtLeast(1) }
        val maxDelay = delays.maxOrNull() ?: return
        val bufLen = maxDelay + 16
        val tailFrames = (sampleRate * 0.35f).toInt().coerceAtMost(totalFrames)

        val bufL = FloatArray(bufLen)
        val bufR = FloatArray(bufLen)
        var lpL = 0f
        var lpR = 0f
        var writePos = 0

        for (frame in 0 until totalFrames) {
            val idxL = frame * 2
            val idxR = idxL + 1
            val dryL = pcm[idxL].toFloat()
            val dryR = pcm[idxR].toFloat()

            var tapSumL = 0f
            var tapSumR = 0f
            delays.forEachIndexed { i, d ->
                val rPosL = (writePos - d + bufLen) % bufLen
                val rPosR = (writePos - (d + (i % 2) * 5) + bufLen) % bufLen
                tapSumL += bufL[rPosL]
                tapSumR += bufR[rPosR]
            }
            tapSumL /= delays.size
            tapSumR /= delays.size

            // Warm low-pass damping simulating stone/carpet mosque absorption
            lpL = lpL * 0.52f + tapSumL * 0.48f
            lpR = lpR * 0.52f + tapSumR * 0.48f

            // Subtle cross-channel diffusion
            bufL[writePos] = dryL + lpR * feedback
            bufR[writePos] = dryR + lpL * feedback
            writePos = (writePos + 1) % bufLen

            val env = if (frame > totalFrames - tailFrames) {
                (totalFrames - frame).toFloat() / tailFrames.toFloat()
            } else 1f

            val outL = (dryL * (1f - wetMix * 0.35f) + lpL * wetMix * env).toInt().coerceIn(-32768, 32767)
            val outR = (dryR * (1f - wetMix * 0.35f) + lpR * wetMix * env).toInt().coerceIn(-32768, 32767)
            pcm[idxL] = outL.toShort()
            pcm[idxR] = outR.toShort()
        }
    }
}
