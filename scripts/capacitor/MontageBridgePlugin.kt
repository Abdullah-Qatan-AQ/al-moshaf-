package com.qatan.quranoffline

import android.content.Intent
import com.getcapacitor.JSArray
import com.getcapacitor.JSObject
import com.getcapacitor.Plugin
import com.getcapacitor.PluginCall
import com.getcapacitor.PluginMethod
import com.getcapacitor.annotation.CapacitorPlugin
import com.qatan.quranoffline.studio.MontageComposeActivity
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

@CapacitorPlugin(name = "MontageBridge")
class MontageBridgePlugin : Plugin() {
    private val supportedEditions = setOf(
        "ar.alafasy", "ar.husary", "ar.mahermuaiqly", "ar.abdulsamad",
        "ar.saoodshuraym", "ar.abdurrahmaansudais", "ar.muhammadjibreel"
    )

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
        if (edition !in supportedEditions) {
            call.reject("معرّف القارئ غير متاح")
            return
        }
        if (surah !in 1..114) {
            call.reject("رقم السورة غير صحيح")
            return
        }
        Thread({
            try {
                val indexUrl = "https://api.alquran.cloud/v1/surah/$surah/$edition"
                val index = getJson(indexUrl).getJSONObject("data").getJSONArray("ayahs")
                require(index.length() > 0) { "فهرس التلاوة فارغ" }
                val directory = audioDirectory(edition, surah).apply { mkdirs() }
                var completed = 0
                var downloadedBytes = 0L
                for (i in 0 until index.length()) {
                    val item = index.getJSONObject(i)
                    val ayah = item.getInt("numberInSurah")
                    val audioUrl = item.getString("audio")
                    val parsed = URL(audioUrl)
                    require(parsed.protocol == "https" && parsed.host.equals("cdn.islamic.network", ignoreCase = true)) {
                        "رابط صوت غير موثوق"
                    }
                    val target = File(directory, "%03d.mp3".format(ayah))
                    if (!target.isFile || target.length() < 512L) {
                        downloadFile(parsed, target)
                        downloadedBytes += target.length()
                    }
                    completed++
                    notifyListeners("audioDownloadProgress", JSObject().apply {
                        put("edition", edition)
                        put("surah", surah)
                        put("done", completed)
                        put("total", index.length())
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
        root.listFiles()?.filter { it.isDirectory && it.name in supportedEditions }?.sortedBy { it.name }?.forEach { editionDir ->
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
        if (edition !in supportedEditions || surah !in 1..114) {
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

    private fun getJson(url: String): JSONObject {
        val connection = URL(url).openConnection() as HttpURLConnection
        connection.connectTimeout = 20_000
        connection.readTimeout = 45_000
        connection.setRequestProperty("Accept", "application/json")
        return try {
            val status = connection.responseCode
            if (status !in 200..299) error("HTTP $status")
            JSONObject(connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() })
        } finally {
            connection.disconnect()
        }
    }

    private fun downloadFile(url: URL, target: File) {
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
