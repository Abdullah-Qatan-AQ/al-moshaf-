package com.qatan.quranoffline

import android.util.Base64
import com.getcapacitor.JSArray
import com.getcapacitor.JSObject
import com.getcapacitor.Plugin
import com.getcapacitor.PluginCall
import com.getcapacitor.PluginMethod
import com.getcapacitor.annotation.CapacitorPlugin
import ai.quranlab.tajweedformer.TajweedClient
import ai.quranlab.tajweedformer.TajweedError
import ai.quranlab.tajweedformer.TajweedHead
import ai.quranlab.tajweedformer.TajweedHeads
import ai.quranlab.tajweedformer.TajweedModel
import ai.quranlab.tajweedformer.TajweedSession
import ai.quranlab.tajweedformer.TajweedSessionOptions
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.yield

@CapacitorPlugin(name = "QuranLab")
class QuranLabPlugin : Plugin() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var client: TajweedClient? = null
    private var model: TajweedModel? = null
    private var session: TajweedSession? = null
    private var isStarting = false
    private var pendingStopCall: PluginCall? = null
    private var sessionSurah = 0
    private var sessionAyahs: List<Int> = emptyList()
    private var sessionContext = ""
    private var speechSeen = false
    private var sentSettledTokenCount = 0
    private var finishedPayload: CompletableDeferred<JSObject>? = null
    private data class PositionReference(val ayah: Int, val units: List<Int>, val basmalaWordCount: Int)
    private data class StopSnapshot(
        val session: TajweedSession,
        val model: TajweedModel,
        val surah: Int,
        val ayahs: List<Int>,
        val context: String
    )

    private fun client(): TajweedClient {
        return client ?: TajweedClient(getContext(), BuildConfig.QURANLAB_KEY).also { client = it }
    }

    private suspend fun loadModel(): TajweedModel {
        return model ?: client().model().also { model = it }
    }

    private fun firstWords(units: List<Int>, count: Int): List<Int> {
        if (count <= 0) return emptyList()
        val result = mutableListOf<Int>()
        var bars = 0
        for (unit in units) {
            if (unit == 1) {
                if (bars >= count - 1) break
                bars += 1
            }
            result.add(unit)
        }
        return result
    }

    private fun startsWithUnits(units: List<Int>, prefix: List<Int>): Boolean {
        return prefix.isNotEmpty() && units.size >= prefix.size && prefix.indices.all { units[it] == prefix[it] }
    }

    private fun joinUnitSequences(first: List<Int>, second: List<Int>): List<Int> {
        val separator = if (first.lastOrNull() != 1 && second.firstOrNull() != 1) listOf(1) else emptyList()
        return first + separator + second
    }

    private suspend fun loadPositionReference(
        activeModel: TajweedModel,
        surah: Int,
        ayahs: List<Int>,
        separateBasmalaAyahs: Set<Int>
    ): List<PositionReference> {
        val reference = activeModel.reference ?: return emptyList()
        return try {
            reference.fetch()
            val basmalaUnits = firstWords(reference.units(1, 1).map { it.toInt() }, 4)
            ayahs.map { ayahNumber ->
                val units = reference.units(surah, ayahNumber).map { it.toInt() }
                val hasSeparateBasmala = ayahNumber in separateBasmalaAyahs && basmalaUnits.isNotEmpty()
                val positionUnits = if (hasSeparateBasmala && !startsWithUnits(units, basmalaUnits)) {
                    joinUnitSequences(basmalaUnits, units)
                } else {
                    units
                }
                PositionReference(ayahNumber, positionUnits, if (hasSeparateBasmala) 4 else 0)
            }
        } catch (_: Throwable) {
            emptyList()
        }
    }

    private fun positionReferenceJson(references: List<PositionReference>): JSArray {
        val result = JSArray()
        references.forEach { reference ->
            val units = JSArray()
            reference.units.forEach { units.put(it) }
            result.put(
                JSObject()
                    .put("ayah", reference.ayah)
                    .put("units", units)
                    .put("basmalaWordCount", reference.basmalaWordCount)
            )
        }
        return result
    }

    private fun errorObject(error: Throwable): JSObject {
        val result = JSObject()
        if (error is TajweedError) {
            result.put("code", error.code)
            result.put("message", error.message ?: error.code)
            result.put("fix", error.fix)
        } else {
            result.put("code", "unknown")
            result.put("message", error.message ?: "Quran Lab SDK error")
        }
        return result
    }

    private fun reject(call: PluginCall, error: Throwable) {
        val details = errorObject(error)
        notifyListeners("error", details)
        call.reject(details.getString("message", "Quran Lab SDK error"), details.getString("code", "unknown"))
    }

    @PluginMethod
    fun start(call: PluginCall) {
        startSession(call)
    }

    private fun startSession(call: PluginCall) {
        val surah = call.data.optInt("surah", 0)
        val ayah = call.data.optInt("ayah", 0)
        if (surah !in 1..114 || ayah < 1) {
            call.reject("A valid surah and ayah are required", "reference_missing")
            return
        }
        val ayahs = call.data.optJSONArray("ayahs")?.let { array ->
            (0 until array.length()).mapNotNull { index -> array.optInt(index).takeIf { it > 0 } }
        }?.takeIf { it.isNotEmpty() } ?: listOf(ayah)
        val separateBasmalaAyahs = call.data.optJSONArray("separateBasmalaAyahs")?.let { array ->
            (0 until array.length()).mapNotNull { index -> array.optInt(index).takeIf { it > 0 } }.toSet()
        } ?: emptySet()
        if (ayahs.firstOrNull() != ayah || ayahs.zipWithNext().any { (first, second) -> second != first + 1 }) {
            call.reject("A valid ayah range is required", "reference_missing")
            return
        }
        val reserved = synchronized(this) {
            if (session != null || isStarting) false
            else {
                isStarting = true
                pendingStopCall = null
                true
            }
        }
        if (!reserved) {
            call.reject("A recitation session is already running or starting", "session_open")
            return
        }
        scope.launch {
            var startCallResolved = false
            try {
                val activeModel = loadModel()
                val positionReference = loadPositionReference(activeModel, surah, ayahs, separateBasmalaAyahs)
                val context = activeModel.defaultContext
                synchronized(this@QuranLabPlugin) {
                    sessionSurah = surah
                    sessionAyahs = ayahs
                    sessionContext = context
                    speechSeen = false
                    sentSettledTokenCount = 0
                    finishedPayload = null
                }
                val activeSession = activeModel.listen(
                    TajweedSessionOptions(
                        context = context,
                        endOnSilenceMs = 10000,
                        heads = listOf("log_probs", "inter1_log_probs")
                    )
                )
                val pendingStop = synchronized(this@QuranLabPlugin) {
                    session = activeSession
                    isStarting = false
                    pendingStopCall.also { pendingStopCall = null }
                }
                startCallResolved = true
                call.resolve(
                    JSObject()
                        .put("started", true)
                        .put("positionReference", positionReferenceJson(positionReference))
                )
                pendingStop?.let { stopCall ->
                    scope.launch {
                        try {
                            yield()
                            val finished = finishAndNotify(activeModel, activeSession, surah, ayahs, context)
                            stopCall.resolve(JSObject().put("stopped", true).put("finished", finished))
                        } catch (error: Throwable) {
                            reject(stopCall, error)
                        }
                    }
                }
                activeSession.chunks.collect { chunk ->
                    val data = JSObject().put("speech", chunk.speech)
                    if (chunk.speech) {
                        speechSeen = true
                    }
                    val decoded = chunk.decoded
                    val settledCount = decoded.settled.coerceIn(0, decoded.tokens.size)
                    val newStableTokenIds = JSArray()
                    val stableTokenIds = JSArray()
                    if (speechSeen) {
                        // Include a complete stable prefix so a missed bridge event cannot create a gap.
                        val firstNewSettled = minOf(sentSettledTokenCount, settledCount)
                        for (index in 0 until settledCount) {
                            val tokenId = decoded.tokens[index].id
                            stableTokenIds.put(tokenId)
                            if (index >= firstNewSettled) newStableTokenIds.put(tokenId)
                        }
                        sentSettledTokenCount = settledCount
                    }
                    data.put("newStableTokenIds", newStableTokenIds)
                        .put("stableTokenIds", stableTokenIds)
                        .put("settledCount", settledCount)
                        .put("isFinal", decoded.isFinal)
                    notifyListeners("chunk", data)
                }
                finishAndNotify(activeModel, activeSession, surah, ayahs, context)
            } catch (error: Throwable) {
                if (startCallResolved) {
                    notifyListeners("error", errorObject(error))
                } else {
                    reject(call, error)
                }
            } finally {
                val unresolvedStop = synchronized(this@QuranLabPlugin) {
                    session = null
                    isStarting = false
                    pendingStopCall.also { pendingStopCall = null }
                }
                unresolvedStop?.resolve(JSObject().put("stopped", false))
                notifyListeners("ended", JSObject())
            }
        }
    }

    private fun encodeHead(head: TajweedHead?): JSObject? {
        if (head == null) return null
        val bytes = ByteBuffer.allocate(head.values.size * Float.SIZE_BYTES)
            .order(ByteOrder.LITTLE_ENDIAN)
        head.values.forEach(bytes::putFloat)
        return JSObject()
            .put("frames", head.frames)
            .put("classes", head.classes)
            .put("float32leBase64", Base64.encodeToString(bytes.array(), Base64.NO_WRAP))
    }

    private suspend fun buildFinishedPayload(
        activeModel: TajweedModel,
        activeSession: TajweedSession,
        surah: Int,
        ayahs: List<Int>,
        context: String
    ): JSObject {
        val heads: TajweedHeads = activeSession.finish()
        val result = JSObject().put("hadSpeech", speechSeen).put("context", context)
        val calibration = activeModel.calibration
        result.put("calibrationSha256", calibration?.sha256 ?: "")
        result.put("calibration", calibration?.json ?: "")

        val headData = JSObject()
        headData.put("log_probs", encodeHead(heads["log_probs"]))
        headData.put("inter1_log_probs", encodeHead(heads["inter1_log_probs"]))
        result.put("heads", headData)

        val reference = activeModel.reference
        if (reference == null) {
            result.put("referenceError", "reference_missing")
        } else {
            try {
                reference.fetch()
                val units = JSArray()
                val unitsByAyah = JSArray()
                ayahs.forEachIndexed { index, ayahNumber ->
                    val ayahUnits = reference.units(surah, ayahNumber).map { it.toInt() }
                    val ayahUnitsJson = JSArray()
                    ayahUnits.forEach { ayahUnitsJson.put(it) }
                    unitsByAyah.put(JSObject().put("ayah", ayahNumber).put("units", ayahUnitsJson))
                    if (index > 0) units.put(1)
                    ayahUnits.forEach { units.put(it) }
                }
                result.put("units", units).put("unitsByAyah", unitsByAyah)
            } catch (error: Throwable) {
                result.put("referenceError", error.message ?: "reference_missing")
            }
        }
        return result
    }

    private suspend fun finishAndNotify(
        activeModel: TajweedModel,
        activeSession: TajweedSession,
        surah: Int,
        ayahs: List<Int>,
        context: String
    ): JSObject {
        val (gate, owner) = synchronized(this) {
            val existing = finishedPayload
            if (existing != null) {
                existing to false
            } else {
                val created = CompletableDeferred<JSObject>()
                finishedPayload = created
                created to true
            }
        }
        if (owner) {
            try {
                val payload = buildFinishedPayload(activeModel, activeSession, surah, ayahs, context)
                notifyListeners("finished", payload)
                gate.complete(payload)
            } catch (error: Throwable) {
                gate.completeExceptionally(error)
                throw error
            }
        }
        return gate.await()
    }

    @PluginMethod
    fun stop(call: PluginCall) {
        var waitingForStart = false
        var duplicatePendingStop = false
        val snapshot = synchronized(this) {
            if (session == null && isStarting) {
                if (pendingStopCall == null) pendingStopCall = call else duplicatePendingStop = true
                waitingForStart = true
                null
            } else {
                val activeSession = session
                val activeModel = model
                if (activeSession == null || activeModel == null) null
                else StopSnapshot(activeSession, activeModel, sessionSurah, sessionAyahs, sessionContext)
            }
        }
        if (waitingForStart) {
            if (duplicatePendingStop) call.resolve(JSObject().put("stopped", false).put("pending", true))
            return
        }
        if (snapshot == null) {
            call.resolve(JSObject().put("stopped", false))
            return
        }
        scope.launch {
            try {
                val finished = finishAndNotify(snapshot.model, snapshot.session, snapshot.surah, snapshot.ayahs, snapshot.context)
                call.resolve(JSObject().put("stopped", true).put("finished", finished))
            } catch (error: Throwable) {
                reject(call, error)
            }
        }
    }

    @PluginMethod
    fun diagnose(call: PluginCall) {
        scope.launch {
            try {
                val diagnosis = client().diagnose().toJson()
                call.resolve(JSObject().put("diagnosis", diagnosis))
            } catch (error: Throwable) {
                reject(call, error)
            }
        }
    }

    @PluginMethod
    fun sample(call: PluginCall) {
        scope.launch {
            try {
                val activeModel = loadModel()
                val clip = activeModel.sampleClips.firstOrNull()
                    ?: throw IllegalStateException("Quran Lab model has no sample clips")
                val sampleSession = activeModel.listen(clip)
                var finalText: String? = null
                sampleSession.chunks.collect { chunk ->
                    if (chunk.decoded.isFinal) finalText = chunk.decoded.text
                }
                sampleSession.finish()
                call.resolve(JSObject().put("text", finalText ?: "").put("sample", clip.name))
            } catch (error: Throwable) {
                reject(call, error)
            }
        }
    }

    override fun handleOnDestroy() {
        scope.cancel()
        super.handleOnDestroy()
    }
}
