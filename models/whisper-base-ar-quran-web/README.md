# whisper-base-ar-quran-web (vendored model)

This directory vendors the compressed ONNX browser conversion of
`tarteel-ai/whisper-base-ar-quran` at revision
`de82316c38fe2a9f03217aad7eb5865877cc0899`.

Source: https://huggingface.co/nael239/tasme3-whisper-base-ar-quran-web
License: Apache-2.0
Format: ONNX dynamic INT8

The model is loaded from this local directory by `features/whisper-recognizer.js`.
The Quran reference text remains the application database; model output is never
used as the source of truth and is always checked by `features/recitation-guard.js`.

SHA-256:
- `onnx/encoder_model_quantized.onnx`: `adb17f1036fb4695a5ea51a9d2562c4a5df2a9ee71302275492ad31aa37eb3f5`
- `onnx/decoder_model_merged_quantized.onnx`: `c84a21d9cfd3dab3d943b748fe114b7cfb1983690112918e05b74590cf2c7026`
- `engine/ort-wasm-simd-threaded.asyncify.wasm`: `49871f5a4409519797e127440868a6d1923339d9185907f301a5b2a1d90af082`
