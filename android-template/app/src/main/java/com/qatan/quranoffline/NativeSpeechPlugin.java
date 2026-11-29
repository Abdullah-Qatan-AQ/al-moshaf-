package com.qatan.quranoffline;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.speech.RecognitionListener;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;

import androidx.core.content.ContextCompat;

import com.getcapacitor.JSArray;
import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;
import com.getcapacitor.annotation.Permission;
import com.getcapacitor.annotation.PermissionCallback;

import java.util.ArrayList;

@CapacitorPlugin(name = "NativeSpeech", permissions = {
    @Permission(alias = "audio", strings = { Manifest.permission.RECORD_AUDIO })
})
public class NativeSpeechPlugin extends Plugin implements RecognitionListener {
    private SpeechRecognizer recognizer;
    private boolean listening = false;

    @PluginMethod
    public void isAvailable(PluginCall call) {
        try {
            boolean available = SpeechRecognizer.isRecognitionAvailable(getContext());
            boolean onDevice = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
                && SpeechRecognizer.isOnDeviceRecognitionAvailable(getContext());
            JSObject result = new JSObject();
            result.put("available", available);
            result.put("onDevice", onDevice);
            call.resolve(result);
        } catch (RuntimeException error) {
            call.reject("Speech recognition is unavailable", error);
        }
    }

    @PluginMethod
    public void start(PluginCall call) {
        if (getPermissionState("audio") != com.getcapacitor.PermissionState.GRANTED) {
            requestPermissionForAlias("audio", call, "audioPermsCallback");
            return;
        }
        startAfterPermission(call);
    }

    @PermissionCallback
    private void audioPermsCallback(PluginCall call) {
        if (getPermissionState("audio") != com.getcapacitor.PermissionState.GRANTED) {
            call.reject("RECORD_AUDIO permission was denied");
            return;
        }
        startAfterPermission(call);
    }

    private void startAfterPermission(PluginCall call) {
        try {
            if (ContextCompat.checkSelfPermission(getContext(), Manifest.permission.RECORD_AUDIO)
                != PackageManager.PERMISSION_GRANTED) {
                call.reject("RECORD_AUDIO permission is not granted");
                return;
            }
            if (!SpeechRecognizer.isRecognitionAvailable(getContext())) {
                call.reject("Speech recognition service is unavailable");
                return;
            }
            stopRecognizer();
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
                && SpeechRecognizer.isOnDeviceRecognitionAvailable(getContext())) {
                recognizer = SpeechRecognizer.createOnDeviceSpeechRecognizer(getContext());
            } else {
                recognizer = SpeechRecognizer.createSpeechRecognizer(getContext());
            }
            if (recognizer == null) {
                call.reject("Speech recognizer could not be created");
                return;
            }
            recognizer.setRecognitionListener(this);
            Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, call.getString("language", "ar-SA"));
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, call.getString("language", "ar-SA"));
            intent.putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true);
            intent.putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 5);
            intent.putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true);
            intent.putExtra(RecognizerIntent.EXTRA_REQUEST_WORD_CONFIDENCE, true);
            listening = true;
            recognizer.startListening(intent);
            JSObject result = new JSObject();
            result.put("onDevice", Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
                && SpeechRecognizer.isOnDeviceRecognitionAvailable(getContext()));
            call.resolve(result);
        } catch (SecurityException error) {
            stopRecognizer();
            call.reject("Microphone permission is unavailable", error);
        } catch (RuntimeException error) {
            stopRecognizer();
            call.reject("Speech recognition could not be started", error);
        }
    }

    @PluginMethod
    public void stop(PluginCall call) {
        stopRecognizer();
        call.resolve();
    }

    private void stopRecognizer() {
        listening = false;
        if (recognizer != null) {
            try { recognizer.stopListening(); } catch (RuntimeException ignored) {}
            try { recognizer.cancel(); } catch (RuntimeException ignored) {}
            try { recognizer.destroy(); } catch (RuntimeException ignored) {}
            recognizer = null;
        }
    }

    private void emitText(String event, Bundle bundle) {
        ArrayList<String> values = bundle == null
            ? null
            : bundle.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
        if (values == null || values.isEmpty()) return;
        JSObject data = new JSObject();
        JSArray transcripts = new JSArray();
        for (String value : values) transcripts.put(value);
        data.put("transcripts", transcripts);
        notifyListeners(event, data);
    }

    @Override public void onReadyForSpeech(Bundle params) { notifyStatus("ready"); }
    @Override public void onBeginningOfSpeech() { notifyStatus("begin"); }
    @Override public void onRmsChanged(float rmsdB) {}
    @Override public void onBufferReceived(byte[] buffer) {}
    @Override public void onEndOfSpeech() { notifyStatus("end"); }
    @Override public void onPartialResults(Bundle results) { emitText("partial", results); }
    @Override public void onResults(Bundle results) { emitText("result", results); notifyStatus("resultEnd"); }
    @Override public void onEvent(int eventType, Bundle params) {}

    @Override
    public void onError(int error) {
        listening = false;
        JSObject data = new JSObject();
        data.put("code", error);
        notifyListeners("error", data);
    }

    private void notifyStatus(String status) {
        JSObject data = new JSObject();
        data.put("status", status);
        notifyListeners("status", data);
    }
}
