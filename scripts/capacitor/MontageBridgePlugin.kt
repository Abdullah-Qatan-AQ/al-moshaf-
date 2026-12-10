package com.qatan.quranoffline

import android.content.Intent
import com.getcapacitor.JSArray
import com.getcapacitor.JSObject
import com.getcapacitor.Plugin
import com.getcapacitor.PluginCall
import com.getcapacitor.PluginMethod
import com.getcapacitor.annotation.CapacitorPlugin
import com.qatan.quranoffline.studio.MontageComposeActivity
import com.qatan.quranoffline.studio.data.QuranCatalog
import com.qatan.quranoffline.studio.model.Reciter
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

@CapacitorPlugin(name = "MontageBridge")
class MontageBridgePlugin : Plugin() {
    private val supportedDownloadKeys = QuranCatalog.reciters.map { it.downloadKey }.toSet()

    @PluginMethod
    fun openStudio(call: PluginCall) {
        val host = activity
        if (host == null) {
            call.reject("تعذر فتح الاستوديو")
            return
        }
        host.runOnUiThread {
            host.startActivity(Intent(host, MontageComposeActivity::class.java))
            call.resolve()
        }
    }

    @PluginMethod
    fun downloadSurah(call: PluginCall) {
        val edition = call.getString("edition")?.trim().orEmpty()
        val surah = call.getInt("surah", 0) ?: 0
        val reciter = QuranCatalog.reciters.firstOrNull { it.downloadKey == edition }
        if (reciter == null) {
            call.reject("معرّف القارئ غير متاح")
            return
        }
        if (surah !in 1..114) {
            call.reject("رقم السورة غير صحيح")
            return
        }
        Thread({
            try {
                require(reciter.everyAyahFolder.matches(Regex("[A-Za-z0-9_-]+"))) { "مجلد القارئ غير صالح" }
                val ayahCount = QuranCatalog.surahs[surah - 1].ayahsCount
                val directory = audioDirectory(edition, surah).apply { mkdirs() }
                var completed = 0
                var downloadedBytes = 0L
                for (ayah in 1..ayahCount) {
                    val target = File(directory, "%03d.mp3".format(ayah))
                    if (!target.isFile || target.length() < 512L) {
                        val everyAyahName = "%03d%03d.mp3".format(surah, ayah)
                        var downloaded = runCatching {
                            downloadFile(URL("https://everyayah.com/data/${reciter.everyAyahFolder}/$everyAyahName"), target)
                        }.isSuccess
                        if (!downloaded && reciter.alQuranCloudSlug != null) {
                            val globalAyah = QuranCatalog.surahs.take(surah - 1).sumOf { it.ayahsCount } + ayah
                            val fallback = URL("https://cdn.islamic.network/quran/audio/128/${reciter.alQuranCloudSlug}/$globalAyah.mp3")
                            downloaded = runCatching { downloadFile(fallback, target) }.isSuccess
                        }
                        require(downloaded) { "تعذر تنزيل الآية $ayah من EveryAyah أو المصدر الاحتياطي" }
                        downloadedBytes += target.length()
                    }
                    completed++
                    notifyListeners("audioDownloadProgress", JSObject().apply {
                        put("edition", edition)
                        put("surah", surah)
                        put("done", completed)
                        put("total", ayahCount)
                    })
                }
                call.resolve(JSObject().apply {
                    put("edition", edition)
                    put("surah", surah)
                    put("ayahCount", completed)
                    put("downloadedBytes", downloadedBytes)
                })
            } catch (error: Exception) {
                call.reject(error.message ?: "تعذر تنزيل التلاوة", error)
            }
        }, "montage-audio-download").start()
    }

    @PluginMethod
    fun listDownloads(call: PluginCall) {
        val items = JSArray()
        val root = File(context.filesDir, "recitations")
        root.listFiles()?.filter { it.isDirectory && it.name in supportedDownloadKeys }?.sortedBy { it.name }?.forEach { editionDir ->
            editionDir.listFiles()?.filter { it.isDirectory && it.name.matches(Regex("surah-[1-9][0-9]{0,2}")) }?.forEach { surahDir ->
                val audioFiles = surahDir.listFiles()?.filter { it.isFile && it.extension == "mp3" && it.length() >= 512L }.orEmpty()
                if (audioFiles.isNotEmpty()) {
                    val surah = surahDir.name.removePrefix("surah-").toIntOrNull() ?: return@forEach
                    if (surah in 1..114) items.put(JSObject().apply {
                        put("edition", editionDir.name)
                        put("surah", surah)
                        put("ayahCount", audioFiles.size)
                        put("bytes", audioFiles.sumOf { it.length() })
                    })
                }
            }
        }
        call.resolve(JSObject().put("items", items))
    }

    @PluginMethod
    fun deleteSurah(call: PluginCall) {
        val edition = call.getString("edition")?.trim().orEmpty()
        val surah = call.getInt("surah", 0) ?: 0
        if (edition !in supportedDownloadKeys || surah !in 1..114) {
            call.reject("اختيار التنزيل غير صالح")
            return
        }
        val directory = audioDirectory(edition, surah)
        val removed = !directory.exists() || directory.deleteRecursively()
        if (removed) call.resolve(JSObject().put("deleted", true))
        else call.reject("تعذر حذف ملفات التلاوة")
    }

    @PluginMethod
    fun deleteAllDownloads(call: PluginCall) {
        val root = File(context.filesDir, "recitations")
        if (!root.exists() || root.deleteRecursively()) call.resolve(JSObject().put("deleted", true))
        else call.reject("تعذر حذف ملفات التلاوة")
    }

    private fun audioDirectory(edition: String, surah: Int): File =
        File(File(File(context.filesDir, "recitations"), edition), "surah-$surah")

    private fun downloadFile(url: URL, target: File) {
        require(url.protocol == "https" && url.host.lowercase() in setOf("everyayah.com", "cdn.islamic.network")) {
            "رابط صوت غير موثوق"
        }
        target.parentFile?.mkdirs()
        val temporary = File(target.parentFile, target.name + ".part")
        try {
            val connection = url.openConnection() as HttpURLConnection
            connection.connectTimeout = 20_000
            connection.readTimeout = 60_000
            try {
                val status = connection.responseCode
                if (status !in 200..299) error("HTTP audio $status")
                connection.inputStream.use { input -> FileOutputStream(temporary).use { output -> input.copyTo(output) } }
            } finally {
                connection.disconnect()
            }
            require(temporary.length() >= 512L) { "ملف صوت غير صالح" }
            if (target.exists()) target.delete()
            check(temporary.renameTo(target)) { "تعذر حفظ الملف الصوتي" }
        } finally {
            if (temporary.exists()) temporary.delete()
        }
    }
}
