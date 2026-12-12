package com.qatan.quranoffline.studio.data

import android.content.Context
import android.util.Base64
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.TimeUnit

/** One shared HTTP client for every studio network call. */
object StudioHttp {
    val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()
}

/**
 * Reads Quran text, translations and tafsir from EXACTLY the same places as the normal reader of the app:
 *  1. the app's offline cache (Capacitor Filesystem, Directory.Data = filesDir/mushaf-data/<store>/<key>.json),
 *  2. the unified data repository (raw.githubusercontent.com), then
 *  3. its jsDelivr mirror.
 * See `nativeRecordPath` / `fetchRepositoryJSON` in assets/js/app.js.
 */
class AppDataSource(private val context: Context) {
    private val bases = listOf(
        "https://raw.githubusercontent.com/Abdullah-Qatan-AQ/al-moshaf-data/main/",
        "https://cdn.jsdelivr.net/gh/Abdullah-Qatan-AQ/al-moshaf-data@main/"
    )
    private val textCache = HashMap<String, String>()

    /** Same encoding as `encodeStorageKey` in app.js: Base64(UTF-8) with every non [A-Za-z0-9_-] char replaced by "_". */
    fun encodeKey(key: String): String =
        Base64.encodeToString(key.toByteArray(Charsets.UTF_8), Base64.NO_WRAP).replace(Regex("[^a-zA-Z0-9_-]"), "_")

    /** A record the web app already stored for offline use, or null. */
    fun localRecord(store: String, key: String): JSONObject? {
        val file = File(context.filesDir, "mushaf-data/$store/${encodeKey(key)}.json")
        if (!file.isFile || file.length() < 2L) return null
        return runCatching { JSONObject(file.readText(Charsets.UTF_8)) }.getOrNull()
    }

    /** Quran page `page` for lang ar/en/id: the app's offline copy first, otherwise the repository (Arabic only). */
    fun pageAyahs(lang: String, page: Int): JSONArray? {
        localRecord("pages", "page_${lang}_$page")?.optJSONArray("ayahs")?.takeIf { it.length() > 0 }?.let { return it }
        if (lang != "ar") return null
        val key = "page_${lang}_$page"
        val relativePath = "quran/pages/ar/page-%03d.json".format(page)
        val payload = JSONObject(repositoryText(relativePath))
        val rows = payload.getJSONArray("ayahs")
        // Keep the exact normal-reader record so the montage works offline next time.
        val cacheRecord = JSONObject()
            .put("schemaVersion", 2)
            .put("pageNum", key)
            .put("lang", lang)
            .put("ayahs", rows)
            .put("timestamp", System.currentTimeMillis())
        persistLocalRecord("pages", key, cacheRecord)
        return rows
    }

    private fun persistLocalRecord(store: String, key: String, payload: JSONObject) {
        val directory = File(context.filesDir, "mushaf-data/$store")
        directory.mkdirs()
        val target = File(directory, "${encodeKey(key)}.json")
        val part = File(directory, target.name + ".part")
        runCatching {
            FileOutputStream(part).use { it.write(payload.toString().toByteArray(Charsets.UTF_8)) }
            if (target.exists()) target.delete()
            check(part.renameTo(target))
        }.onFailure { part.delete() }
    }

    /** Offline tafsir copy of one surah as "ayah -> text", or null. */
    fun localTafsir(sourceId: String, surah: Int): Map<Int, String>? {
        val ayahs = localRecord("tafsir", "tafsir_${sourceId}_$surah")?.optJSONArray("ayahs") ?: return null
        val result = HashMap<Int, String>()
        for (i in 0 until ayahs.length()) {
            val row = ayahs.getJSONObject(i)
            val text = row.optString("tafsir").ifBlank { row.optString("text") }
            if (text.isNotBlank()) result[row.optInt("numberInSurah")] = text
        }
        return result.takeIf { it.isNotEmpty() }
    }

    /** A repository dataset with an `items: [{surah, ayah, text}]` array, as "surah:ayah -> text". */
    fun repositoryItems(relativePath: String): Map<String, String> {
        val items = JSONObject(repositoryText(relativePath)).getJSONArray("items")
        val map = HashMap<String, String>(items.length() * 2)
        for (i in 0 until items.length()) {
            val row = items.getJSONObject(i)
            map["${row.getInt("surah")}:${row.getInt("ayah")}"] = row.getString("text")
        }
        return map
    }

    fun repositoryText(relativePath: String): String {
        synchronized(textCache) { textCache[relativePath]?.let { return it } }
        var last: Exception? = null
        for (base in bases) {
            try {
                val request = Request.Builder().url(base + relativePath).header("Accept", "application/json").build()
                val body: String = StudioHttp.client.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) throw IllegalStateException("HTTP ${response.code}")
                    response.body?.string() ?: throw IllegalStateException("empty response")
                }
                synchronized(textCache) { if (body.length < 1_500_000) textCache[relativePath] = body }
                return body
            } catch (e: Exception) { last = e }
        }
        throw last ?: IllegalStateException("data repository unavailable: $relativePath")
    }
}
