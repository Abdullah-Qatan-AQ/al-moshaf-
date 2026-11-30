package com.qatan.quranoffline

import android.Manifest
import com.getcapacitor.JSObject
import com.getcapacitor.Plugin
import com.getcapacitor.PluginCall
import com.getcapacitor.PluginMethod
import com.getcapacitor.annotation.CapacitorPlugin
import com.getcapacitor.annotation.Permission
import com.getcapacitor.annotation.PermissionCallback
import com.getcapacitor.PermissionState
import ai.quranlab.tajweedformer.TajweedClient
import ai.quranlab.tajweedformer.TajweedError
import ai.quranlab.tajweedformer.TajweedModel
import ai.quranlab.tajweedformer.TajweedSession
import ai.quranlab.tajweedformer.TajweedSessionOptions
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

@CapacitorPlugin(name = "QuranLab", permissions = [Permission(alias = "audio", strings = [Manifest.permission.RECORD_AUDIO])])
class QuranLabPlugin : Plugin() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var client: TajweedClient? = null
    private var model: TajweedModel? = null
    private var session: TajweedSession? = null
    private var startJob: Job? = null
    private var startInProgress = false
    private var permissionPending = false
    private var cancelRequested = false

    private fun client(): TajweedClient {
        return client ?: TajweedClient(getContext(), BuildConfig.QURANLAB_KEY).also { client = it }
    }

    private suspend fun loadModel(): TajweedModel {
        return model ?: client().model().also { model = it }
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
        if (startInProgress || permissionPending || session != null) {
            call.reject("A recitation session is already starting or running", "session_open")
            return
        }
        cancelRequested = false
        if (getPermissionState("audio") != PermissionState.GRANTED) {
            permissionPending = true
            requestPermissionForAlias("audio", call, "audioPermissionCallback")
            return
        }
        startSession(call)
    }

    @PermissionCallback
    private fun audioPermissionCallback(call: PluginCall) {
        permissionPending = false
        if (cancelRequested) {
            cancelRequested = false
            call.resolve(JSObject().put("started", false))
            return
        }
        if (getPermissionState("audio") != PermissionState.GRANTED) {
            call.reject("Microphone permission is required for recitation practice", "permission_denied")
            return
        }
        startSession(call)
    }

    private fun startSession(call: PluginCall) {
        if (startInProgress || session != null) {
            call.reject("A recitation session is already starting or running", "session_open")
            return
        }
        startInProgress = true
        startJob = scope.launch {
            var startCallResolved = false
            fun resolveStart(started: Boolean) {
                if (!startCallResolved) {
                    startCallResolved = true
                    call.resolve(JSObject().put("started", started))
                }
            }
            try {
                val activeModel = loadModel()
                if (cancelRequested) {
                    resolveStart(false)
                    return@launch
                }
                val activeSession = activeModel.listen(TajweedSessionOptions(endOnSilenceMs = 1500))
                if (cancelRequested) {
                    activeSession.finish()
                    resolveStart(false)
                    return@launch
                }
                session = activeSession
                resolveStart(true)
                activeSession.chunks.collect { chunk ->
                    val data = JSObject()
                    data.put("text", chunk.decoded.text)
                    data.put("settled", chunk.decoded.settled)
                    data.put("isFinal", chunk.decoded.isFinal)
                    notifyListeners("chunk", data)
                }
            } catch (error: CancellationException) {
                resolveStart(false)
            } catch (error: Throwable) {
                if (startCallResolved) notifyListeners("error", errorObject(error)) else reject(call, error)
            } finally {
                session = null
                startInProgress = false
                startJob = null
                cancelRequested = false
                notifyListeners("ended", JSObject())
            }
        }
    }

    @PluginMethod
    fun stop(call: PluginCall) {
        cancelRequested = true
        if (permissionPending) {
            call.resolve(JSObject().put("stopped", true))
            return
        }
        if (startInProgress && session == null) {
            startJob?.cancel()
        }
        scope.launch {
            try {
                session?.finish()
                call.resolve(JSObject().put("stopped", true))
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
                    if (chunk.decoded.isFinal) {
                        finalText = chunk.decoded.text
                    }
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
