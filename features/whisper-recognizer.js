(function () {
  'use strict';

  const MODEL = Object.freeze({
    id: 'nael239/tasme3-whisper-base-ar-quran-web',
    localPath: 'models/whisper-base-ar-quran-web',
    baseModel: 'tarteel-ai/whisper-base-ar-quran',
    format: 'ONNX dynamic INT8',
    license: 'Apache-2.0',
    files: Object.freeze({
      encoder: 'onnx/encoder_model_quantized.onnx',
      decoder: 'onnx/decoder_model_merged_quantized.onnx'
    }),
    source: 'https://huggingface.co/nael239/tasme3-whisper-base-ar-quran-web',
    revision: 'de82316c38fe2a9f03217aad7eb5865877cc0899',
    approximateBytes: 130314626
  });

  // The model is intentionally not re-trained or auto-corrected here. This
  // adapter only exposes the pinned model identity to a local ASR runtime.
  // A runtime can be registered by the Android/WebView integration without
  // mixing inference code into the recitation guard or tahfiz UI.
  let runtime = null;
  let pipelinePromise = null;
  async function load() {
    if (pipelinePromise) return pipelinePromise;
    pipelinePromise = import('https://cdn.jsdelivr.net/npm/@huggingface/transformers@3.7.2/+esm').then(({ pipeline, env }) => {
      env.allowRemoteModels = false;
      if (env.backends?.onnx?.wasm) env.backends.onnx.wasm.wasmPaths = `${MODEL.localPath}/engine/`;
      return pipeline('automatic-speech-recognition', MODEL.localPath, {
        device: 'wasm',
        dtype: 'q8'
      });
    });
    return pipelinePromise;
  }
  window.QuranWhisperRecognizer = {
    model: MODEL,
    register(nextRuntime) { runtime = nextRuntime || null; },
    load,
    isAvailable() { return Boolean(runtime && typeof runtime.start === 'function'); },
    async start(options = {}) {
      if (!runtime || typeof runtime.start !== 'function') throw new Error('whisper-runtime-unavailable');
      return runtime.start({ ...options, model: MODEL });
    },
    async stop() { if (runtime && typeof runtime.stop === 'function') return runtime.stop(); },
    async transcribe(audio, options = {}) {
      if (!runtime) {
        const transcriber = await load();
        return transcriber(audio, { language:'arabic', task:'transcribe', ...options });
      }
      if (!runtime || typeof runtime.transcribe !== 'function') throw new Error('whisper-runtime-unavailable');
      return runtime.transcribe(audio, { ...options, model: MODEL });
    }
  };
})();
