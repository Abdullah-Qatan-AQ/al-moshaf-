package com.qatan.quranoffline.studio.data

import android.content.Context
import android.media.MediaMetadataRetriever
import com.qatan.quranoffline.studio.model.AyahContent
import com.qatan.quranoffline.studio.model.Reciter
import com.qatan.quranoffline.studio.model.TranslationMode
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
    private val editionRangeCache = mutableMapOf<String, Map<String, Map<Int, String>>>()
    private val pageStarts = intArrayOf(1,2,50,77,106,128,151,177,187,208,221,235,249,255,262,267,282,293,305,312,322,332,342,350,359,367,377,385,396,404,411,415,418,428,434,440,446,453,458,467,477,483,489,496,499,502,507,511,515,518,520,523,526,528,531,534,537,542,545,549,551,553,554,556,558,560,562,564,566,568,570,572,574,575,577,578,580,582,583,585,586,587,587,589,590,591,591,592,593,594,595,595,596,596,597,597,598,598,599,599,600,600,601,601,601,602,602,602,603,603,603,604,604,604)
    private val pageEnds = intArrayOf(1,49,76,106,127,150,176,186,207,221,235,248,255,261,267,281,293,304,312,321,331,341,349,359,366,377,385,396,404,410,414,417,427,433,437,445,452,458,467,476,482,489,495,498,502,506,510,515,517,520,523,525,528,531,534,537,541,545,548,551,552,554,555,557,559,561,564,566,568,570,571,573,574,576,577,579,581,583,584,585,586,587,588,589,590,591,591,592,593,594,595,595,596,596,597,597,598,598,599,599,600,600,601,601,601,602,602,602,603,603,603,604,604,604)

    suspend fun fetchAyahRange(
        surahNumber: Int,
        startAyah: Int,
        endAyah: Int,
        translationMode: TranslationMode = TranslationMode.NONE
    ): Result<List<AyahContent>> = withContext(Dispatchers.IO) {
        val surah = surahNumber.coerceIn(1, 114)
        val start = startAyah.coerceAtLeast(1)
        val end = endAyah.coerceAtLeast(start)
        val key = "$surah:$start:$end:${translationMode.name}"
        rangeMemoryCache[key]?.let { return@withContext Result.success(it) }
        try {
            val pickthall = if (translationMode == TranslationMode.PICKTHALL) loadTranslation("en-pickthall.json") else emptyMap()
            val kemenag = if (translationMode == TranslationMode.KEMENAG) loadTranslation("id-kemenag.json") else emptyMap()
            val editions = runCatching { loadOriginalEditions(surah, start, end, translationMode) }.getOrDefault(emptyMap())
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
                            arabicText = cleanBismillahIfNeeded(row.getString("text"), surah, number),
                            tafsirMuyassar = editions["ar.muyassar"]?.get(number),
                            englishTranslation = editions["en.sahih"]?.get(number),
                            frenchTranslation = editions["fr.hamidullah"]?.get(number),
                            indonesianTranslation = editions["id.indonesian"]?.get(number),
                            pickthallTranslation = pickthall[lookup],
                            kemenagTranslation = kemenag[lookup]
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
            require(reciter.everyAyahFolder.matches(Regex("[A-Za-z0-9_-]+"))) { "معرّف مجلد القارئ غير صالح" }
            require(reciter.downloadKey.matches(Regex("[A-Za-z0-9._-]+"))) { "معرّف تخزين القارئ غير صالح" }
            val dir = File(File(File(context.filesDir, "recitations"), reciter.downloadKey), "surah-$surah").also { it.mkdirs() }
            val cachedFiles = ayahs.map { ayah -> File(dir, "%03d.mp3".format(ayah.numberInSurah)) }
            if (cachedFiles.isNotEmpty() && cachedFiles.all { it.isFile && it.length() >= 512L }) {
                val cachedClips = ayahs.mapIndexed { index, ayah ->
                    onProgress(index + 1, ayahs.size)
                    val audioFile = cachedFiles[index]
                    ayah.copy(audioFile = audioFile, durationMs = measureAudioDurationMs(audioFile).coerceAtLeast(1500L))
                }
                return@withContext Result.success(cachedClips)
            }
            var index: org.json.JSONArray? = null
            val enriched = ayahs.mapIndexed { position, ayah ->
                onProgress(position + 1, ayahs.size)
                val target = File(dir, "%03d.mp3".format(ayah.numberInSurah))
                if (!target.isFile || target.length() < 512L) {
                    val fileName = "%03d%03d.mp3".format(surah, ayah.numberInSurah)
                    var downloaded = downloadToFile("https://everyayah.com/data/${reciter.everyAyahFolder}/$fileName", target)
                    if (!downloaded && reciter.alQuranCloudSlug != null) {
                        if (index == null) {
                            index = JSONObject(readText("https://api.alquran.cloud/v1/surah/$surah/${reciter.alQuranCloudSlug}"))
                                .getJSONObject("data").getJSONArray("ayahs")
                        }
                        val apiAyah = (0 until (index?.length() ?: 0)).asSequence()
                            .map { index!!.getJSONObject(it) }
                            .firstOrNull { it.optInt("numberInSurah") == ayah.numberInSurah }
                            ?: error("تعذر العثور على صوت الآية ${ayah.numberInSurah}")
                        val raw = apiAyah.optString("audio")
                        val parsed = URL(raw)
                        require(parsed.protocol == "https" && parsed.host.equals("cdn.islamic.network", true)) { "رابط صوت خارج CDN الرسمي مرفوض" }
                        downloaded = downloadToFile(parsed.toString(), target)
                    }
                    if (!downloaded) error("تعذر تنزيل صوت الآية ${ayah.numberInSurah} من EveryAyah أو المصدر الاحتياطي")
                }
                ayah.copy(audioFile = target, durationMs = measureAudioDurationMs(target).coerceAtLeast(1500L))
            }
            Result.success(enriched)
        } catch (e: Exception) { Result.failure(e) }
    }

    private fun loadOriginalEditions(
        surah: Int,
        start: Int,
        end: Int,
        translationMode: TranslationMode
    ): Map<String, Map<Int, String>> {
        val identifiers = when (translationMode) {
            TranslationMode.NONE, TranslationMode.ARABIC_MUYASSAR, TranslationMode.PICKTHALL, TranslationMode.KEMENAG -> listOf("ar.muyassar")
            TranslationMode.ENGLISH_SAHIH -> listOf("ar.muyassar", "en.sahih")
            TranslationMode.DUAL_ARABIC_ENGLISH -> listOf("ar.muyassar", "en.sahih")
            TranslationMode.FRENCH_HAMIDULLAH -> listOf("ar.muyassar", "fr.hamidullah")
            TranslationMode.INDONESIAN -> listOf("ar.muyassar", "id.indonesian")
        }
        if (identifiers.isEmpty()) return emptyMap()
        val editionPath = identifiers.joinToString(",")
        val key = "$surah:$start:$end:$editionPath"
        return editionRangeCache.getOrPut(key) {
            val offset = start - 1
            val limit = end - start + 1
            val payload = JSONObject(readText("https://api.alquran.cloud/v1/surah/$surah/editions/$editionPath?offset=$offset&limit=$limit"))
            require(payload.optInt("code") == 200) { "تعذر تحميل ترجمات الاستوديو" }
            val data = payload.getJSONArray("data")
            val wanted = identifiers.toSet()
            buildMap {
                for (i in 0 until data.length()) {
                    val edition = data.getJSONObject(i)
                    val id = edition.getJSONObject("edition").optString("identifier")
                    if (id !in wanted) continue
                    val ayahs = edition.getJSONArray("ayahs")
                    put(id, buildMap {
                        for (j in 0 until ayahs.length()) {
                            val ayah = ayahs.getJSONObject(j)
                            put(ayah.getInt("numberInSurah"), ayah.optString("text").trim())
                        }
                    })
                }
            }
        }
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

    private fun cleanBismillahIfNeeded(rawText: String, surahNumber: Int, numberInSurah: Int): String {
        val trimmed = rawText.trim()
        if (surahNumber == 1 || surahNumber == 9 || numberInSurah != 1) return trimmed
        val prefixes = listOf(
            "بِسْمِ ٱللَّهِ ٱلرَّحْمَـٰنِ ٱلرَّحِيمِ",
            "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ",
            "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ"
        )
        val prefix = prefixes.firstOrNull { trimmed.startsWith(it) } ?: return trimmed
        return trimmed.removePrefix(prefix).trim().ifEmpty { trimmed }
    }

    private fun downloadToFile(url: String, target: File): Boolean {
        val temporary = File(target.parentFile, target.name + ".part")
        return try {
            val parsed = URL(url)
            if (parsed.protocol != "https" || parsed.host !in setOf("everyayah.com", "cdn.islamic.network")) return false
            http.newCall(Request.Builder().url(url).build()).execute().use { response ->
                if (!response.isSuccessful) return false
                response.body?.byteStream()?.use { input -> FileOutputStream(temporary).use { output -> input.copyTo(output) } } ?: error("ملف صوت فارغ")
            }
            if (temporary.length() < 512L) return false
            if (target.exists()) target.delete()
            check(temporary.renameTo(target)) { "تعذر حفظ الملف الصوتي" }
            true
        } catch (_: Exception) {
            false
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
