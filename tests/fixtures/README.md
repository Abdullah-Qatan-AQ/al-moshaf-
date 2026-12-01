# QuranLab engine vectors fixture

`quranlab-engine-v4.1.5.json` is the published QuranLab engine-vector file for model v4.1.5. It is used only by the local unit test for the documented CTC site checks.

- Published index: https://sdk.quranlab.ai/engine-vectors/index.json
- Fixture: https://sdk.quranlab.ai/engine-vectors/aa1680f3aadb1183d4cc79cb4820e0b4c7b6199356d3491f4e5d7a3452f9f1b1.json
- Calibration SHA-256: `aa1680f3aadb1183d4cc79cb4820e0b4c7b6199356d3491f4e5d7a3452f9f1b1`
- Fixture SHA-256: `052ca3e1e44a06f57efeebd30c07cfb7d049cb925224223185c79714c0ab72bc`

This fixture verifies the engine math against its published cases; it does not mean the v4.1.5 calibration's site checks are validated for all learners. The app only displays experimental/unverified site flags after an explicit opt-in and labels them as experimental. If the loaded calibration SHA-256 does not match, the app displays no flags.
