package com.qatan.quranoffline.studio.data

import android.content.Context
import android.media.MediaMetadataRetriever
import com.qatan.quranoffline.studio.model.AyahContent
import com.qatan.quranoffline.studio.model.Reciter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Studio data source. Verses, translations and tafsir come from the SAME path as the app's normal reader
 * (offline cache of the app first, then the al-moshaf-data repository); recitations come from the persistent
 * [AudioStore] and are downloaded from the Islamic Network CDN only when missing.
 */
class QuranRepository(private val context: Context) {
    private val source = AppDataSource(context)
    private val audioStore = AudioStore(context)
    private val rangeMemoryCache = mutableMapOf<String, List<AyahContent>>()
    private val datasetCache = mutableMapOf<String, Map<String, String>>()

    private val pageStarts = intArrayOf(1,2,50,77,106,128,151,177,187,208,221,235,249,255,262,267,282,293,305,312,322,332,342,350,359,367,377,385,396,404,411,415,418,428,434,440,446,453,458,467,477,483,489,496,499,502,507,511,515,518,520,523,526,528,531,534,537,542,545,549,551,553,554,556,558,560,562,564,566,568,570,572,574,575,577,578,580,582,583,585,586,587,587,589,590,591,591,592,593,594,595,595,596,596,597,597,598,598,599,599,600,600,601,601,601,602,602,602,603,603,603,604,604,604)
    private val pageEnds = intArrayOf(1,49,76,106,127,150,176,186,207,221,235,248,255,261,267,281,293,304,312,321,331,341,349,359,366,377,385,396,404,410,414,417,427,433,437,445,452,458,467,476,482,489,495,498,502,506,510,515,517,520,523,525,528,531,534,537,541,545,548,551,552,554,555,557,559,561,564,566,568,570,571,573,574,576,577,579,581,583,584,585,586,587,588,589,590,591,591,592,593,594,595,595,596,596,597,597,598,598,599,599,600,600,601,601,601,602,602,602,603,603,603,604,604,604)

    suspend fun fetchAyahRange(surahNumber: Int, startAyah: Int, endAyah: Int): Result<List<AyahContent>> = withContext(Dispatchers.IO) {
        val surah = surahNumber.coerceIn(1, 114)
        val start = startAyah.coerceAtLeast(1)
        val end = endAyah.coerceAtLeast(start)
        val key = "$surah:$start:$end"
        rangeMemoryCache[key]?.let { return@withContext Result.success(it) }
        try {
            val pages = pageStarts[surah - 1]..pageEnds[surah - 1]
            val arabic = HashMap<Int, Pair<Int, String>>() // ayah -> (global number, text)
            for (page in pages) {
                val rows = runCatching { source.pageAyahs("ar", page) }.getOrNull() ?: continue
                for (i in 0 until rows.length()) {
                    val row = rows.getJSONObject(i)
                    val number = row.getInt("numberInSurah")
                    if (row.getJSONObject("surah").getInt("number") == surah && number in start..end) {
                        arabic[number] = row.getInt("number") to row.getString("text")
                    }
                }
            }
            if (arabic.size < (end - start + 1)) {
                // Page JSON may be absent from a partial/temporary mirror. Fall back to
                // the canonical text file used by the normal reader.
                source.repositoryText("quran/uthmani-tanzil.txt")
                    .lineSequence()
                    .filter { it.isNotBlank() }
                    .forEach { line ->
                        val fields = line.split('|', limit = 3)
                        if (fields.size < 3) return@forEach
                        val lineSurah = fields[0].toIntOrNull() ?: return@forEach
                        val number = fields[1].toIntOrNull() ?: return@forEach
                        if (lineSurah != surah || number !in start..end) return@forEach
                        val global = QuranCatalog.surahs.take(surah - 1).sumOf { it.ayahsCount } + number
                        arabic[number] = global to fields[2]
                    }
            }
            if (arabic.isEmpty()) error("لم يتم العثور على الآيات المطلوبة")

            // Optional layers: a missing/offline one must not block the Arabic text.
            val tafsir = runCatching { tafsirFor(surah) }.getOrNull()
            val english = runCatching { translationFor("en", surah, pages) }.getOrNull()
            val indonesian = runCatching { translationFor("id", surah, pages) }.getOrNull()

            val result = arabic.keys.sorted().map { number ->
                val (global, text) = arabic.getValue(number)
                AyahContent(
                    numberInSurah = number,
                    globalNumber = global,
                    arabicText = stripBasmala(text, BASMALA_AR, surah, number),
                    tafsirArabic = tafsir?.get(number),
                    englishTranslation = english?.get(number)?.let { stripBasmala(it, BASMALA_EN, surah, number) },
                    indonesianTranslation = indonesian?.get(number)?.let { stripBasmala(it, BASMALA_ID, surah, number) }
                )
            }
            rangeMemoryCache[key] = result
            Result.success(result)
        } catch (e: Exception) { Result.failure(e) }
    }

    /** Tafsir al-Mukhtasar (Tafsir Center, CC BY 4.0): the app's offline copy, otherwise the data repository. */
    private fun tafsirFor(surah: Int): Map<Int, String> {
        source.localTafsir(TAFSIR_SOURCE_ID, surah)?.let { return it }
        val all = datasetCache.getOrPut("tafsir/ar-mukhtasar.json") { source.repositoryItems("tafsir/ar-mukhtasar.json") }
        val prefix = "$surah:"
        return all.filterKeys { it.startsWith(prefix) }.mapKeys { it.key.substringAfter(':').toInt() }
    }

    /** Translation of one surah (Tanzil): the app's offline page copy, otherwise the repository dataset. */
    private fun translationFor(lang: String, surah: Int, pages: IntRange): Map<Int, String> {
        val local = HashMap<Int, String>()
        var complete = true
        for (page in pages) {
            val rows = source.pageAyahs(lang, page)
            if (rows == null) { complete = false; break }
            for (i in 0 until rows.length()) {
                val row = rows.getJSONObject(i)
                if (row.getJSONObject("surah").getInt("number") == surah) {
                    local[row.getInt("numberInSurah")] = row.getString("text")
                }
            }
        }
        if (complete && local.isNotEmpty()) return local
        val file = if (lang == "en") "quran/translations/en-pickthall.json" else "quran/translations/id-kemenag.json"
        val all = datasetCache.getOrPut(file) { source.repositoryItems(file) }
        val prefix = "$surah:"
        return all.filterKeys { it.startsWith(prefix) }.mapKeys { it.key.substringAfter(':').toInt() }
    }

    /**
     * Makes sure every ayah's recitation is in the persistent store (downloading only what is missing) and
     * measures its duration. Works fully offline for ayahs already downloaded from the Downloads screen.
     */
    suspend fun prepareAyahAudioClips(
        surahNumber: Int,
        reciter: Reciter,
        ayahs: List<AyahContent>,
        onProgress: (Int, Int) -> Unit = { _, _ -> }
    ): Result<List<AyahContent>> = withContext(Dispatchers.IO) {
        try {
            val edition = reciter.alQuranCloudSlug
            var index: Map<Int, String>? = null
            var indexTried = false
            val enriched = ayahs.mapIndexed { position, ayah ->
                onProgress(position + 1, ayahs.size)
                val stored = audioStore.file(edition, surahNumber, ayah.numberInSurah)
                val target = if (audioStore.isValid(stored)) stored else {
                    if (!indexTried) { indexTried = true; index = runCatching { audioStore.indexUrls(edition, surahNumber) }.getOrNull() }
                    audioStore.ensureAyah(edition, surahNumber, ayah.numberInSurah, index)
                }
                ayah.copy(audioFile = target, durationMs = measureAudioDurationMs(target).coerceAtLeast(1500L))
            }
            Result.success(enriched)
        } catch (e: Exception) { Result.failure(e) }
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

    /** Same rule as `displayAyahText` in app.js: the basmala is shown separately, not as part of ayah 1 (except Al-Fatiha and At-Tawba). */
    private fun stripBasmala(text: String, pattern: Regex, surah: Int, ayah: Int): String {
        val value = text.trim()
        if (surah == 1 || surah == 9 || ayah != 1) return value
        return value.replace(pattern, "").trim()
    }

    private companion object {
        const val TAFSIR_SOURCE_ID = "ar-tafsir-al-mukhtasar"
        val BASMALA_AR = Regex("""^بِسْمِ\s+ٱ?للَّهِ\s+ٱ?لرَّحْمَـٰنِ\s+ٱ?لرَّحِيمِ\s*""")
        val BASMALA_EN = Regex("""^In the name of Allah, the Beneficent, the Merciful\.?\s*""", RegexOption.IGNORE_CASE)
        val BASMALA_ID = Regex("""^Dengan menyebut nama Allah Yang Maha Pemurah lagi Maha Penyayang\.?\s*""", RegexOption.IGNORE_CASE)
    }
}
