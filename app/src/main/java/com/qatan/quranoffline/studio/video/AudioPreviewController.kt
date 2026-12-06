package com.qatan.quranoffline.studio.video

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.qatan.quranoffline.studio.model.AmbientSoundPreset
import com.qatan.quranoffline.studio.model.AudioReverbPreset
import com.qatan.quranoffline.studio.model.AyahContent
import com.qatan.quranoffline.studio.model.AyahGapMode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class AudioPreviewState(
    val isPlaying: Boolean = false,
    val currentTimeMs: Long = 0L,
    val totalDurationMs: Long = 0L,
    val introDurationMs: Long = 0L,
    val recitationEndMs: Long = 0L,
    val timedAyahs: List<AyahContent> = emptyList()
)

class AudioPreviewController(private val scope: CoroutineScope) {

    private val _state = MutableStateFlow(AudioPreviewState())
    val state: StateFlow<AudioPreviewState> = _state.asStateFlow()

    private var audioTrack: AudioTrack? = null
    private var playbackJob: Job? = null
    private var tickerJob: Job? = null

    suspend fun startSeamless(
        ayahClips: List<AyahContent>,
        gapMode: AyahGapMode,
        ambientPreset: AmbientSoundPreset,
        ambientVolume: Float,
        audioReverb: AudioReverbPreset,
        includeIntro: Boolean,
        includeOutro: Boolean
    ) {
        stop()
        val playable = ayahClips.filter { it.audioFile?.exists() == true }
        if (playable.isEmpty()) return

        val mix = kotlinx.coroutines.withContext(Dispatchers.Default) {
            QuranAudioProcessor.buildContinuousMix(
                ayahs = playable,
                gapMode = gapMode,
                ambientSound = ambientPreset,
                ambientVolume = ambientVolume,
                audioReverb = audioReverb,
                includeIntro = includeIntro,
                includeOutro = includeOutro
            )
        }

        if (mix.fullStereoPcm.isEmpty()) return

        val sampleRate = QuranAudioProcessor.TARGET_SAMPLE_RATE
        val minBuf = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_STEREO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(16384)

        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setSampleRate(sampleRate)
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_STEREO)
                    .build()
            )
            .setBufferSizeInBytes(minBuf)
            .setTransferMode(AudioTrack.MODE_STREAM)
            .build()

        audioTrack = track
        _state.value = AudioPreviewState(
            isPlaying = true,
            currentTimeMs = 0L,
            totalDurationMs = mix.totalDurationMs,
            introDurationMs = mix.introDurationMs,
            recitationEndMs = mix.recitationEndMs,
            timedAyahs = mix.timedAyahs
        )

        track.play()

        playbackJob = scope.launch(Dispatchers.IO) {
            try {
                val chunkShorts = 4096
                var offset = 0
                val pcm = mix.fullStereoPcm
                while (isActive && offset < pcm.size) {
                    val toWrite = minOf(chunkShorts, pcm.size - offset)
                    val written = track.write(pcm, offset, toWrite)
                    if (written <= 0) break
                    offset += written
                }
                // Let remaining buffered audio finish cleanly
                val remainingMs = (mix.totalDurationMs - _state.value.currentTimeMs).coerceIn(0L, 1200L)
                delay(remainingMs)
            } finally {
                stop()
            }
        }

        tickerJob = scope.launch {
            while (isActive && _state.value.isPlaying) {
                val headFrames = runCatching {
                    audioTrack?.playbackHeadPosition?.toLong() ?: 0L
                }.getOrDefault(0L).coerceAtLeast(0L)
                val posMs = ((headFrames * 1000L) / sampleRate).coerceIn(0L, mix.totalDurationMs)
                _state.value = _state.value.copy(currentTimeMs = posMs)
                delay(30L)
            }
        }
    }

    fun stop() {
        tickerJob?.cancel()
        tickerJob = null
        playbackJob?.cancel()
        playbackJob = null
        runCatching {
            audioTrack?.pause()
            audioTrack?.flush()
            audioTrack?.release()
        }
        audioTrack = null
        _state.value = _state.value.copy(
            isPlaying = false,
            currentTimeMs = 0L
        )
    }
}
