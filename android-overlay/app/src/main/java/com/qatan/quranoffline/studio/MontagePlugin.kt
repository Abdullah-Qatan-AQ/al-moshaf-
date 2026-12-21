package com.qatan.quranoffline.studio

import android.app.ActivityOptions
import android.content.Intent
import android.media.AudioAttributes
import android.media.MediaPlayer
import com.getcapacitor.JSArray
import com.getcapacitor.JSObject
import com.getcapacitor.Plugin
import com.getcapacitor.PluginCall
import com.getcapacitor.PluginMethod
import com.getcapacitor.annotation.CapacitorPlugin
import com.qatan.quranoffline.R
import com.qatan.quranoffline.studio.data.AudioStore
import com.qatan.quranoffline.studio.data.QuranCatalog
import java.io.File
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicLong

/**
 * Bridge between the Al-Moshaf web app and the native Montage studio (JS name: "Montage").
 * The contract (methods, events, storage) is documented in android-overlay/README.md and used by
 * assets/js/montage.js, assets/js/audio.js and the comprehensive download in assets/js/app.js.
 */
@CapacitorPlugin(name = "Montage")
class MontagePlugin : Plugin() {
    private val store by lazy { AudioStore(context) }
    private val worker = Executors.newSingleThreadExecutor()
    private val running = AtomicBoolean(false)
    @Volatile private var cancelRequested = false
    private val playbackGeneration = AtomicLong(0L)
    @Volatile private var playbackPlayer: MediaPlayer? = null
    @Volatile private var playbackFiles: List<File> = emptyList()
    @Volatile private var playbackAyahs: List<PlaybackAyah> = emptyList()
    @Volatile private var playbackIndex = 0
    @Volatile private var playbackCycle = 1
    @Volatile private var playbackRepeatCount = 1
    @Volatile private var playbackReciterId = ""
    @Volatile private var playbackSessionActive = false

    private data class PlaybackAyah(val surah: Int, val ayah: Int)

    @PluginMethod
    fun isAvailable(call: PluginCall) {
        call.resolve(JSObject().put("available", true).put("version", 1))
    }

    @PluginMethod
    fun open(call: PluginCall) {
        val intent = Intent(context, MontageComposeActivity::class.java)
        intent.putExtra(AppBridge.EXTRA_LANG, call.getString("lang", "ar") ?: "ar")
        intent.putExtra(AppBridge.EXTRA_THEME, call.getString("theme", "gold") ?: "gold")
        val surah: Int = call.getInt("surah", 0) ?: 0
        val from: Int = call.getInt("fromAyah", 0) ?: 0
        val to: Int = call.getInt("toAyah", 0) ?: 0
        intent.putExtra(AppBridge.EXTRA_SURAH, surah)
        intent.putExtra(AppBridge.EXTRA_FROM_AYAH, from)
        intent.putExtra(AppBridge.EXTRA_TO_AYAH, to)
        call.getString("section")?.let { intent.putExtra(AppBridge.EXTRA_SECTION, it) }
        AppBridge.remember(context, intent)
        activity.runOnUiThread {
            try {
                val transition = ActivityOptions.makeCustomAnimation(
                    context,
                    R.anim.montage_open_enter,
                    R.anim.montage_open_exit
                ).toBundle()
                activity.startActivity(intent, transition)
                call.resolve()
            } catch (e: Exception) {
                call.reject(e.message ?: "cannot open studio")
            }
        }
    }

    @PluginMethod
    fun getReciters(call: PluginCall) {
        val list = JSArray()
        QuranCatalog.reciters.forEach { r ->
            list.put(
                JSObject()
                    .put("id", r.id)
                    .put("name", r.arabicName)
                    .put("nameEn", r.latinName)
                    .put("edition", r.alQuranCloudSlug)
            )
        }
        call.resolve(JSObject().put("reciters", list))
    }

    @PluginMethod
    fun audioStatus(call: PluginCall) {
        val id = call.getString("reciter")
        if (id == null) {
            val all = JSObject()
            var totalBytes = 0L
            QuranCatalog.reciters.forEach { r ->
                val progress = store.surahProgress(r.alQuranCloudSlug)
                val bytes = store.bytes(r.alQuranCloudSlug)
                totalBytes += bytes
                all.put(
                    r.id,
                    JSObject()
                        .put("ayahsHave", progress.values.sum())
                        .put("bytes", bytes)
                        .put("surahsComplete", progress.count { (surah, have) -> have >= store.ayahCount(surah) })
                )
            }
            call.resolve(JSObject().put("reciters", all).put("bytes", totalBytes))
            return
        }
        val reciter = QuranCatalog.reciters.firstOrNull { it.id == id }
        if (reciter == null) {
            call.reject("unknown reciter")
            return
        }
        val progress = store.surahProgress(reciter.alQuranCloudSlug)
        val surahs = JSObject()
        progress.forEach { (surah, have) ->
            surahs.put(surah.toString(), JSObject().put("have", have).put("total", store.ayahCount(surah)))
        }
        call.resolve(
            JSObject()
                .put("reciter", reciter.id)
                .put("ayahsHave", progress.values.sum())
                .put("ayahsTotal", TOTAL_AYAHS)
                .put("bytes", store.bytes(reciter.alQuranCloudSlug))
                .put("surahsComplete", progress.count { (surah, have) -> have >= store.ayahCount(surah) })
                .put("surahs", surahs)
        )
    }

    @PluginMethod
    fun downloadAudio(call: PluginCall) {
        val reciter = QuranCatalog.reciters.firstOrNull { it.id == call.getString("reciter") }
        if (reciter == null) {
            call.reject("unknown reciter")
            return
        }
        val surahs = parseSurahs(call)
        if (surahs.isEmpty()) {
            call.reject("no surahs selected")
            return
        }
        if (!running.compareAndSet(false, true)) {
            call.reject("busy")
            return
        }
        cancelRequested = false
        worker.execute {
            try {
                call.resolve(runDownload(reciter.id, reciter.alQuranCloudSlug, surahs))
            } catch (e: Exception) {
                call.reject(e.message ?: "download failed")
            } finally {
                running.set(false)
            }
        }
    }

    @PluginMethod
    fun cancelAudioDownload(call: PluginCall) {
        cancelRequested = true
        call.resolve()
    }

    @PluginMethod
    fun deleteAudio(call: PluginCall) {
        val reciter = QuranCatalog.reciters.firstOrNull { it.id == call.getString("reciter") }
        if (reciter == null) {
            call.reject("unknown reciter")
            return
        }
        if (playbackSessionActive) {
            call.reject("playback active")
            return
        }
        if (running.get()) {
            call.reject("busy")
            return
        }
        val surah: Int? = call.getInt("surah")
        val freed = store.delete(reciter.alQuranCloudSlug, surah?.takeIf { it in 1..114 })
        call.resolve(JSObject().put("freedBytes", freed))
    }

    /** Prepare only the requested ayahs in the same persistent store used by Montage, then play them in order. */
    @PluginMethod
    fun playRecitation(call: PluginCall) {
        val reciter = QuranCatalog.reciters.firstOrNull { it.id == call.getString("reciter") }
        if (reciter == null) {
            call.reject("unknown reciter")
            return
        }
        val ayahs = parsePlaybackAyahs(call)
        if (ayahs.isEmpty() || ayahs.size > MAX_PLAYBACK_AYAHS) {
            call.reject("invalid ayah selection")
            return
        }
        val repeatCount = call.getInt("repeatCount", 1) ?: 1
        if (repeatCount !in 0..MAX_PLAYBACK_REPEATS) {
            call.reject("invalid repeat count")
            return
        }
        if (!running.compareAndSet(false, true)) {
            call.reject("busy")
            return
        }

        val token = playbackGeneration.incrementAndGet()
        playbackReciterId = reciter.id
        playbackAyahs = ayahs
        playbackFiles = emptyList()
        playbackIndex = 0
        playbackCycle = 1
        playbackRepeatCount = repeatCount
        playbackSessionActive = true
        activity.runOnUiThread { releasePlaybackPlayer() }
        cancelRequested = false
        call.resolve(JSObject().put("reciter", reciter.id).put("ayahsTotal", ayahs.size))

        worker.execute {
            try {
                val files = ArrayList<File>(ayahs.size)
                val indexBySurah = HashMap<Int, Map<Int, String>>()
                ayahs.forEachIndexed { index, item ->
                    if (playbackGeneration.get() != token) return@execute
                    emitPlaybackState("preparing", index, ayahs.size, item)
                    var file: File? = store.file(reciter.alQuranCloudSlug, item.surah, item.ayah)
                        .takeIf { store.isValid(it) }
                    var lastError: Exception? = null
                    if (file == null) {
                        val indexUrls = indexBySurah.getOrPut(item.surah) {
                            runCatching { store.indexUrls(reciter.alQuranCloudSlug, item.surah) }.getOrNull().orEmpty()
                        }
                        repeat(2) {
                            if (file == null && playbackGeneration.get() == token) {
                                try {
                                    file = store.ensureAyah(reciter.alQuranCloudSlug, item.surah, item.ayah, indexUrls)
                                } catch (error: Exception) {
                                    lastError = error
                                }
                            }
                        }
                    }
                    if (playbackGeneration.get() != token) return@execute
                    val ready = file ?: throw lastError ?: IllegalStateException("audio unavailable")
                    files.add(ready)
                    emitPlaybackState("preparing", index + 1, ayahs.size, item)
                }
                if (playbackGeneration.get() == token) {
                    playbackFiles = files
                    activity.runOnUiThread { startPlaybackFile(token) }
                }
            } catch (error: Exception) {
                if (playbackGeneration.get() == token) {
                    playbackSessionActive = false
                    notifyPlaybackError(error)
                }
            } finally {
                running.set(false)
            }
        }
    }

    @PluginMethod
    fun pauseRecitation(call: PluginCall) {
        val token = playbackGeneration.get()
        activity.runOnUiThread {
            if (playbackGeneration.get() != token) return@runOnUiThread
            val current = playbackPlayer
            if (current != null && runCatching { current.isPlaying }.getOrDefault(false)) {
                runCatching { current.pause() }
                emitPlaybackState("paused", playbackIndex + 1, playbackAyahs.size, playbackAyahs.getOrNull(playbackIndex))
            }
        }
        call.resolve()
    }

    @PluginMethod
    fun resumeRecitation(call: PluginCall) {
        val token = playbackGeneration.get()
        activity.runOnUiThread {
            if (playbackGeneration.get() != token) return@runOnUiThread
            val current = playbackPlayer
            if (current != null && playbackSessionActive) {
                runCatching { current.start() }
                    .onSuccess {
                        if (runCatching { current.isPlaying }.getOrDefault(false)) {
                            emitPlaybackState("playing", playbackIndex + 1, playbackAyahs.size, playbackAyahs.getOrNull(playbackIndex))
                        }
                    }
                    .onFailure { failPlayback(token, it.message ?: "audio playback failed") }
            }
        }
        call.resolve()
    }

    @PluginMethod
    fun stopRecitation(call: PluginCall) {
        playbackGeneration.incrementAndGet()
        activity.runOnUiThread {
            releasePlaybackPlayer()
            playbackFiles = emptyList()
            playbackAyahs = emptyList()
            playbackIndex = 0
            playbackCycle = 1
            playbackRepeatCount = 1
            playbackSessionActive = false
            emitPlaybackState("stopped", 0, 0, null)
        }
        call.resolve()
    }

    private fun parsePlaybackAyahs(call: PluginCall): List<PlaybackAyah> {
        val raw = call.data.optJSONArray("ayahs") ?: return emptyList()
        if (raw.length() !in 1..MAX_PLAYBACK_AYAHS) return emptyList()
        val parsed = ArrayList<PlaybackAyah>(raw.length())
        for (index in 0 until raw.length()) {
            val row = raw.optJSONObject(index) ?: return emptyList()
            val surah = row.optInt("surah", 0)
            val ayah = row.optInt("ayah", 0)
            if (surah !in 1..114 || ayah !in 1..store.ayahCount(surah)) return emptyList()
            parsed.add(PlaybackAyah(surah, ayah))
        }
        return parsed
    }

    private fun startPlaybackFile(token: Long) {
        if (playbackGeneration.get() != token) return
        val file = playbackFiles.getOrNull(playbackIndex)
        val ayah = playbackAyahs.getOrNull(playbackIndex)
        if (file == null || ayah == null) {
            playbackSessionActive = false
            releasePlaybackPlayer()
            emitPlaybackState("complete", playbackAyahs.size, playbackAyahs.size, null)
            return
        }
        releasePlaybackPlayer()
        val next = MediaPlayer()
        playbackPlayer = next
        try {
            next.setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
            )
            next.setDataSource(file.absolutePath)
            next.setOnPreparedListener { prepared ->
                if (playbackGeneration.get() != token) {
                    runCatching { prepared.release() }
                    return@setOnPreparedListener
                }
                runCatching { prepared.start() }.onFailure {
                    failPlayback(token, it.message ?: "audio playback failed")
                }
                if (runCatching { prepared.isPlaying }.getOrDefault(false)) {
                    emitPlaybackState("playing", playbackIndex + 1, playbackAyahs.size, ayah)
                }
            }
            next.setOnCompletionListener {
                if (playbackGeneration.get() != token) return@setOnCompletionListener
                releasePlaybackPlayer()
                playbackIndex++
                if (playbackIndex >= playbackFiles.size) {
                    if (playbackRepeatCount == 0 || playbackCycle < playbackRepeatCount) {
                        playbackCycle++
                        playbackIndex = 0
                    } else {
                        playbackSessionActive = false
                        emitPlaybackState("complete", playbackAyahs.size, playbackAyahs.size, null)
                        return@setOnCompletionListener
                    }
                }
                startPlaybackFile(token)
            }
            next.setOnErrorListener { _, _, _ ->
                failPlayback(token, "audio playback failed")
                true
            }
            emitPlaybackState("loading", playbackIndex + 1, playbackAyahs.size, ayah)
            next.prepareAsync()
        } catch (error: Exception) {
            failPlayback(token, error.message ?: "audio playback failed")
        }
    }

    private fun failPlayback(token: Long, message: String) {
        if (playbackGeneration.get() != token) return
        playbackSessionActive = false
        releasePlaybackPlayer()
        notifyPlaybackError(IllegalStateException(message), "playback")
    }

    private fun releasePlaybackPlayer() {
        val current = playbackPlayer
        playbackPlayer = null
        if (current != null) {
            runCatching { current.setOnPreparedListener(null) }
            runCatching { current.setOnCompletionListener(null) }
            runCatching { current.setOnErrorListener(null) }
            runCatching { if (current.isPlaying) current.stop() }
            runCatching { current.release() }
        }
    }

    private fun emitPlaybackState(state: String, index: Int, total: Int, item: PlaybackAyah?) {
        notifyListeners(
            "readerPlaybackState",
            JSObject()
                .put("state", state)
                .put("reciter", playbackReciterId)
                .put("surah", item?.surah ?: 0)
                .put("ayah", item?.ayah ?: 0)
                .put("index", index)
                .put("total", total)
                .put("cycle", playbackCycle)
                .put("repeatCount", playbackRepeatCount)
        )
    }

    private fun notifyPlaybackError(error: Throwable, codeOverride: String? = null) {
        val message = error.message ?: "audio unavailable"
        val code = codeOverride ?: when {
            message == "busy" -> "busy"
            error is java.io.IOException -> "network"
            message.startsWith("HTTP", ignoreCase = true) -> "download"
            else -> "download"
        }
        notifyListeners(
            "readerPlaybackState",
            JSObject()
                .put("state", "error")
                .put("reciter", playbackReciterId)
                .put("code", code)
                .put("message", message)
        )
    }

    private fun parseSurahs(call: PluginCall): List<Int> {
        val raw = call.data.opt("surahs")
        if (raw is String) {
            return if (raw == "all") (1..114).toList() else emptyList()
        }
        if (raw is org.json.JSONArray) {
            val list = ArrayList<Int>()
            for (i in 0 until raw.length()) {
                val n = raw.optInt(i, 0)
                if (n in 1..114 && !list.contains(n)) list.add(n)
            }
            return list
        }
        return emptyList()
    }

    private fun runDownload(reciterId: String, edition: String, surahs: List<Int>): JSObject {
        val ayahsTotal = surahs.sumOf { store.ayahCount(it) }
        var ayahsDone = 0
        var downloaded = 0
        var skipped = 0
        var failed = 0
        var consecutiveFailures = 0
        var surahsDone = 0
        var lastEmit = 0L

        fun emit(surah: Int, force: Boolean) {
            val now = System.currentTimeMillis()
            if (!force && now - lastEmit < 150L) return
            lastEmit = now
            notifyListeners(
                "audioProgress",
                JSObject()
                    .put("reciter", reciterId)
                    .put("surah", surah)
                    .put("surahsDone", surahsDone)
                    .put("surahsTotal", surahs.size)
                    .put("ayahsDone", ayahsDone)
                    .put("ayahsTotal", ayahsTotal)
            )
        }

        surahLoop@ for (surah in surahs) {
            var index: Map<Int, String>? = null
            var indexTried = false
            for (ayah in 1..store.ayahCount(surah)) {
                if (cancelRequested) break@surahLoop
                if (store.isValid(store.file(edition, surah, ayah))) {
                    skipped++
                } else {
                    if (!indexTried) {
                        indexTried = true
                        index = runCatching { store.indexUrls(edition, surah) }.getOrNull()
                    }
                    var ok = false
                    for (attempt in 1..2) {
                        try {
                            store.ensureAyah(edition, surah, ayah, index)
                            ok = true
                            break
                        } catch (e: Exception) {
                            if (cancelRequested) break
                        }
                    }
                    if (ok) {
                        downloaded++
                        consecutiveFailures = 0
                    } else {
                        failed++
                        consecutiveFailures++
                        // No connection (or the source is down): stop instead of retrying thousands of files.
                        if (consecutiveFailures >= MAX_CONSECUTIVE_FAILURES) {
                            ayahsDone++
                            emit(surah, true)
                            break@surahLoop
                        }
                    }
                }
                ayahsDone++
                emit(surah, false)
            }
            surahsDone++
            emit(surah, true)
        }

        return JSObject()
            .put("reciter", reciterId)
            .put("downloaded", downloaded)
            .put("skipped", skipped)
            .put("failed", failed)
            .put("bytes", store.bytes(edition))
            .put("cancelled", cancelRequested)
    }

    private companion object {
        const val TOTAL_AYAHS = 6236
        const val MAX_CONSECUTIVE_FAILURES = 8
        const val MAX_PLAYBACK_AYAHS = 286
        const val MAX_PLAYBACK_REPEATS = 10
    }
}
