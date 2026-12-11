package com.qatan.quranoffline.studio

import android.app.ActivityOptions
import android.content.Intent
import com.getcapacitor.JSArray
import com.getcapacitor.JSObject
import com.getcapacitor.Plugin
import com.getcapacitor.PluginCall
import com.getcapacitor.PluginMethod
import com.getcapacitor.annotation.CapacitorPlugin
import com.qatan.quranoffline.R
import com.qatan.quranoffline.studio.data.AudioStore
import com.qatan.quranoffline.studio.data.QuranCatalog
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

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
        if (running.get()) {
            call.reject("busy")
            return
        }
        val surah: Int? = call.getInt("surah")
        val freed = store.delete(reciter.alQuranCloudSlug, surah?.takeIf { it in 1..114 })
        call.resolve(JSObject().put("freedBytes", freed))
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
    }
}
