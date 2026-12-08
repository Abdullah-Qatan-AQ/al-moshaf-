package com.qatan.quranoffline.studio.data

import android.content.Context
import android.media.MediaMetadataRetriever
import com.qatan.quranoffline.studio.model.AyahContent
import com.qatan.quranoffline.studio.model.Reciter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.net.URL
import java.util.concurrent.TimeUnit

/** Uses the same al-moshaf-data page and translation files as the app's Quran reader. */
class QuranRepository(private val context: Context) {
    private val dataBase = "https://raw.githubusercontent.com/Abdullah-Qatan-AQ/al-moshaf-data/main/"
    private val http = OkHttpClient.Builder().connectTimeout(20, TimeUnit.SECONDS).readTimeout(45, TimeUnit.SECONDS).build()
    private val rangeMemoryCache = mutableMapOf<String, List<AyahContent>>()
    private val translationCache = mutableMapOf<String, Map<String, String>>()
    private val pageStarts = intArrayOf(1,2,50,77,106,128,151,177,187,208,221,235,249,255,262,267,282,293,305,312,322,332,342,350,359,367,377,385,396,404,411,415,418,428,434,440,446,453,458,467,477,483,489,496,499,502,507,511,515,518,520,523,526,528,531,534,537,542,545,549,551,553,554,556,558,560,562,564,566,568,570,572,574,575,577,578,580,582,583,585,586,587,587,589,590,591,591,592,593,594,595,595,596,596,597,597,598,598,599,599,600,600,601,601,601,602,602,602,603,603,603,604,604,604)
    private val pageEnds = intArrayOf(1,49,76,106,127,150,176,186,207,221,235,248,255,261,267,281,293,304,312,321,331,341,349,359,366,377,385,396,404,410,414,417,427,433,437,445,452,458,467,476,482,489,495,498,502,506,510,515,517,520,523,525,528,531,534,537,541,545,548,551,552,554,555,557,559,561,564,566,568,570,571,573,574,576,577,579,581,583,584,585,586,587,588,589,590,591,591,592,593,594,595,595,596,596,597,597,598,598,599,599,600,600,601,601,601,602,602,602,603,603,603,604,604,604)

    suspend fun fetchAyahRange(surahNumber: Int, startAyah: Int, endAyah: Int): Result<List<AyahContent>> = withContext(Dispatchers.IO) {
        val surah = surahNumber.coerceIn(1, 114)
        val start = startAyah.coerceAtLeast(1)
        val end = endAyah.coerceAtLeast(start)
        val key = "$surah:$start:$end"
        rangeMemoryCache[key]?.let { return@withContext Result.success(it) }
        try {
            val english = loadTranslation("en-pickthall.json")
            val indonesian = loadTranslation("id-kemenag.json")
            val found = mutableListOf<AyahContent>()
            for (page in pageStarts[surah - 1]..pageEnds[surah - 1]) {
                val rows = JSONObject(readText(dataBase + "quran/pages/ar/page-%03d.json".format(page))).getJSONArray("ayahs")
                for (i in 0 until rows.length()) {
                    val row = rows.getJSONObject(i)
                    val number = row.getInt("numberInSurah")
                    if (row.getJSONObject("surah").getInt("number") == surah && number in start..end) {
                        val lookup = "$surah:$number"
                        found += AyahContent(
                            numberInSurah = number,
                            globalNumber = row.getInt("number"),
                            arabicText = row.getString("text"),
                            englishTranslation = english[lookup],
                            indonesianTranslation = indonesian[lookup]
                        )
                    }
                }
                if (found.size >= end - start + 1) break
            }
            if (found.isEmpty()) error("لم يتم العثور على الآيات المطلوبة")
            val result = found.sortedBy { it.numberInSurah }
            rangeMemoryCache[key] = result
            Result.success(result)
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun prepareAyahAudioClips(surahNumber: Int, reciter: Reciter, ayahs: List<AyahContent>, onProgress: (Int, Int) -> Unit = { _, _ -> }): Result<List<AyahContent>> = withContext(Dispatchers.IO) {
        try {
            val surah = surahNumber.coerceIn(1, 114)
            val dir = File(File(File(context.filesDir, "recitations"), reciter.alQuranCloudSlug), "surah-$surah").also { it.mkdirs() }
            val cachedFiles = ayahs.map { ayah -> File(dir, "%03d.mp3".format(ayah.numberInSurah)) }
            if (cachedFiles.isNotEmpty() && cachedFiles.all { it.isFile && it.length() >= 512L }) {
                val cachedClips = ayahs.mapIndexed { index, ayah ->
                    onProgress(index + 1, ayahs.size)
                    val audioFile = cachedFiles[index]
                    ayah.copy(audioFile = audioFile, durationMs = measureAudioDurationMs(audioFile).coerceAtLeast(1500L))
                }
                return@withContext Result.success(cachedClips)
            }
            val index = JSONObject(readText("https://api.alquran.cloud/v1/surah/$surah/${reciter.alQuranCloudSlug}")).getJSONObject("data").getJSONArray("ayahs")
            val enriched = ayahs.mapIndexed { position, ayah ->
                onProgress(position + 1, ayahs.size)
                val apiAyah = (0 until index.length()).asSequence().map { index.getJSONObject(it) }.firstOrNull { it.optInt("numberInSurah") == ayah.numberInSurah } ?: error("تعذر العثور على صوت الآية ${ayah.numberInSurah}")
                val raw = apiAyah.optString("audio")
                val parsed = URL(raw)
                require(parsed.protocol == "https" && parsed.host.equals("cdn.islamic.network", true)) { "رابط صوت خارج CDN الرسمي مرفوض" }
                val target = File(dir, "%03d.mp3".format(ayah.numberInSurah))
                if (!target.exists() || target.length() < 512L) downloadToFile(raw, target)
                ayah.copy(audioFile = target, durationMs = measureAudioDurationMs(target).coerceAtLeast(1500L))
            }
            Result.success(enriched)
        } catch (e: Exception) { Result.failure(e) }
    }

    private fun loadTranslation(file: String): Map<String, String> = translationCache.getOrPut(file) {
        val items = JSONObject(readText(dataBase + "quran/translations/$file")).getJSONArray("items")
        buildMap { for (i in 0 until items.length()) { val x = items.getJSONObject(i); put("${x.getInt("surah")}:${x.getInt("ayah")}", x.getString("text")) } }
    }

    private fun dataCacheFile(url: String): File? {
        if (!url.startsWith(dataBase)) return null
        val relative = url.removePrefix(dataBase).substringBefore('?')
        val isQuranPage = Regex("quran/pages/ar/page-[0-9]{3}\\.json").matches(relative)
        val isTranslation = Regex("quran/translations/[a-z0-9-]+\\.json").matches(relative)
        if (!isQuranPage && !isTranslation) return null
        return File(File(context.filesDir, "studio-data"), relative)
    }

    private fun readText(url: String): String {
        val cacheFile = dataCacheFile(url)
        if (cacheFile?.isFile == true && cacheFile.length() > 0L) return cacheFile.readText(Charsets.UTF_8)
        val body = http.newCall(Request.Builder().url(url).header("Accept", "application/json").build()).execute().use { response ->
            if (!response.isSuccessful) error("HTTP ${response.code}")
            response.body?.string() ?: error("استجابة فارغة")
        }
        if (cacheFile != null) {
            cacheFile.parentFile?.mkdirs()
            val temporary = File(cacheFile.parentFile, cacheFile.name + ".part")
            runCatching { temporary.writeText(body, Charsets.UTF_8); if (cacheFile.exists()) cacheFile.delete(); temporary.renameTo(cacheFile) }
            if (temporary.exists()) temporary.delete()
        }
        return body
    }

    private fun downloadToFile(url: String, target: File) {
        val temporary = File(target.parentFile, target.name + ".part")
        try {
            http.newCall(Request.Builder().url(url).build()).execute().use { response ->
                if (!response.isSuccessful) error("HTTP audio ${response.code}")
                response.body?.byteStream()?.use { input -> FileOutputStream(temporary).use { output -> input.copyTo(output) } } ?: error("ملف صوت فارغ")
            }
            if (temporary.length() < 512L) error("ملف صوت غير صالح")
            if (target.exists()) target.delete()
            check(temporary.renameTo(target)) { "تعذر حفظ الملف الصوتي" }
        } finally {
            if (temporary.exists()) temporary.delete()
        }
    }

    private fun measureAudioDurationMs(file: File): Long = runCatching {
        MediaMetadataRetriever().let { retriever ->
            try {
                retriever.setDataSource(file.absolutePath)
                retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 3000L
            } finally {
                retriever.release()
            }
        }
    }.getOrDefault(3000L)
}
