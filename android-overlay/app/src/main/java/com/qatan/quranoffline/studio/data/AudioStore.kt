package com.qatan.quranoffline.studio.data

import android.content.Context
import okhttp3.Request
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.net.URL

/**
 * Persistent recitation store (survives cache clearing; shown in the app's Downloads screen).
 * Layout: filesDir/montage_audio/<edition>/<SSS>/<AAA>.mp3 — only Islamic Network CDN files, never re-hosted.
 */
class AudioStore(context: Context) {
    val root = File(context.filesDir, "montage_audio")

    fun file(edition: String, surah: Int, ayah: Int) =
        File(root, "$edition/%03d/%03d.mp3".format(surah, ayah))

    fun isValid(file: File) = file.isFile && file.length() >= MIN_AUDIO_BYTES

    fun ayahCount(surah: Int): Int = QuranCatalog.surahs[surah - 1].ayahsCount

    /** Global ayah number 1..6236 (Quran order), the numbering used by the CDN. */
    fun globalNumber(surah: Int, ayah: Int): Int {
        var total = 0
        for (s in 1 until surah) total += QuranCatalog.surahs[s - 1].ayahsCount
        return total + ayah
    }

    /** "ayah -> exact CDN url" from the AlQuran.cloud index of one surah (index only, no audio). */
    fun indexUrls(edition: String, surah: Int): Map<Int, String> {
        val request = Request.Builder().url("https://api.alquran.cloud/v1/surah/$surah/$edition").build()
        val payload: String = StudioHttp.client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) throw IllegalStateException("HTTP ${response.code}")
            response.body?.string() ?: throw IllegalStateException("empty response")
        }
        val ayahs = JSONObject(payload).getJSONObject("data").getJSONArray("ayahs")
        val map = HashMap<Int, String>()
        for (i in 0 until ayahs.length()) {
            val row = ayahs.getJSONObject(i)
            val url = row.optString("audio")
            if (url.isNotBlank()) map[row.getInt("numberInSurah")] = url
        }
        return map
    }

    fun requireOfficialUrl(raw: String) {
        val parsed = URL(raw)
        require(parsed.protocol == "https" && parsed.host.equals(CDN_HOST, ignoreCase = true)) {
            "رابط صوت خارج CDN الرسمي مرفوض"
        }
    }

    /** Downloads one ayah if it is not stored yet; returns the file. Caller handles retries/offline errors. */
    fun ensureAyah(edition: String, surah: Int, ayah: Int, indexed: Map<Int, String>?): File {
        val target = file(edition, surah, ayah)
        if (isValid(target)) return target
        val global = globalNumber(surah, ayah)
        val candidates = buildList {
            indexed?.get(ayah)?.let { add(it) }
            add("https://$CDN_HOST/quran/audio/128/$edition/$global.mp3")
            add("https://$CDN_HOST/quran/audio/64/$edition/$global.mp3")
            add("https://$CDN_HOST/quran/audio/192/$edition/$global.mp3")
        }.distinct()
        var last: Exception? = null
        for (url in candidates) {
            try {
                requireOfficialUrl(url)
                download(url, target)
                return target
            } catch (e: Exception) { last = e }
        }
        throw last ?: IllegalStateException("audio unavailable")
    }

    private fun download(url: String, target: File) {
        target.parentFile?.mkdirs()
        val part = File(target.parentFile, target.name + ".part")
        StudioHttp.client.newCall(Request.Builder().url(url).build()).execute().use { response ->
            if (!response.isSuccessful) throw IllegalStateException("HTTP audio ${response.code}")
            val body = response.body ?: throw IllegalStateException("ملف صوت فارغ")
            body.byteStream().use { input -> FileOutputStream(part).use { output -> input.copyTo(output) } }
        }
        if (part.length() < MIN_AUDIO_BYTES) { part.delete(); error("ملف صوت غير صالح") }
        if (target.exists()) target.delete()
        check(part.renameTo(target)) { "تعذر حفظ الملف الصوتي" }
    }

    /** Per-surah "downloaded ayahs" for one reciter edition. */
    fun surahProgress(edition: String): Map<Int, Int> {
        val result = LinkedHashMap<Int, Int>()
        for (surah in 1..114) {
            val dir = File(root, "$edition/%03d".format(surah))
            val have = dir.listFiles { f -> f.name.endsWith(".mp3") && isValid(f) }?.size ?: 0
            result[surah] = have.coerceAtMost(ayahCount(surah))
        }
        return result
    }

    fun bytes(edition: String): Long = File(root, edition).walkTopDown().filter { it.isFile }.sumOf { it.length() }

    fun editions(): List<String> = root.listFiles { f -> f.isDirectory }?.map { it.name } ?: emptyList()

    /** Deletes one surah or the whole edition and returns the freed bytes. */
    fun delete(edition: String, surah: Int?): Long {
        val dir = if (surah == null) File(root, edition) else File(root, "$edition/%03d".format(surah))
        val size = dir.walkTopDown().filter { it.isFile }.sumOf { it.length() }
        dir.deleteRecursively()
        return size
    }

    companion object {
        const val CDN_HOST = "cdn.islamic.network"
        const val MIN_AUDIO_BYTES = 1024L
    }
}
