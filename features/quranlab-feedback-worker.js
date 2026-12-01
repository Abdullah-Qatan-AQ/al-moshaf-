'use strict';

importScripts('./quranlab-feedback.js');

self.onmessage = event => {
  try {
    const result = self.QuranLabFeedbackEngine.evaluate(event.data);
    self.postMessage({ ok: true, result: JSON.parse(JSON.stringify(result)) });
  } catch (error) {
    self.postMessage({ ok: false, error: String(error?.message || error || 'engine_error') });
  }
};
