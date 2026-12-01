(function (root, factory) {
  const api = factory();
  if (typeof module !== 'undefined' && module.exports) module.exports = api;
  if (root) root.QuranLabFeedbackEngine = api;
})(typeof globalThis !== 'undefined' ? globalThis : this, function () {
  'use strict';

  const SUPPORTED_CALIBRATION_SHA256 = 'aa1680f3aadb1183d4cc79cb4820e0b4c7b6199356d3491f4e5d7a3452f9f1b1';
  const TOKEN_BLANK = 0;
  const TOKEN_WORD_BAR = 1;
  const VOWEL_PAIRS = new Map([[31, 34], [32, 35], [33, 36], [34, 31], [35, 32], [36, 33]]);

  function logAdd(a, b) {
    if (a === -Infinity) return b;
    if (b === -Infinity) return a;
    if (a < b) [a, b] = [b, a];
    return a + Math.log1p(Math.exp(b - a));
  }

  function clip(value, range) {
    return Math.max(Number(range[0]), Math.min(Number(range[1]), value));
  }

  function bytesFromBase64(encoded) {
    if (typeof atob === 'function') {
      const raw = atob(encoded);
      const bytes = new Uint8Array(raw.length);
      for (let i = 0; i < raw.length; i += 1) bytes[i] = raw.charCodeAt(i);
      return bytes;
    }
    if (typeof Buffer !== 'undefined') return new Uint8Array(Buffer.from(encoded, 'base64'));
    throw new Error('base64_unavailable');
  }

  function decodeHead(head, foldWordBar) {
    if (!head || !Number.isInteger(Number(head.frames)) || !Number.isInteger(Number(head.classes))) throw new Error('invalid_head');
    const frames = Number(head.frames), classes = Number(head.classes);
    if (classes < 38 || frames < 1) throw new Error('invalid_head_shape');
    const encoded = head.float32leBase64 || head.float32le_base64;
    const bytes = bytesFromBase64(encoded || '');
    if (bytes.byteLength !== frames * classes * 4) throw new Error('invalid_head_data');
    const view = new DataView(bytes.buffer, bytes.byteOffset, bytes.byteLength);
    const values = new Float64Array(frames * classes);
    for (let i = 0; i < values.length; i += 1) values[i] = view.getFloat32(i * 4, true);
    if (foldWordBar) {
      for (let t = 0; t < frames; t += 1) {
        const offset = t * classes;
        values[offset + TOKEN_BLANK] = logAdd(values[offset + TOKEN_BLANK], values[offset + TOKEN_WORD_BAR]);
        values[offset + TOKEN_WORD_BAR] = -Infinity;
      }
    }
    return { frames, classes, values };
  }

  function ctcLogLikelihood(head, path) {
    const states = new Int32Array(path.length * 2 + 1);
    states[0] = TOKEN_BLANK;
    for (let i = 0; i < path.length; i += 1) {
      states[2 * i + 1] = path[i];
      states[2 * i + 2] = TOKEN_BLANK;
    }
    let previous = new Float64Array(states.length);
    previous.fill(-Infinity);
    const first = head.values;
    previous[0] = first[TOKEN_BLANK];
    if (path.length) previous[1] = first[path[0]];
    for (let t = 1; t < head.frames; t += 1) {
      const current = new Float64Array(states.length);
      current.fill(-Infinity);
      const offset = t * head.classes;
      for (let s = 0; s < states.length; s += 1) {
        let total = previous[s];
        if (s > 0) total = logAdd(total, previous[s - 1]);
        if (s > 1 && states[s] !== TOKEN_BLANK && states[s] !== states[s - 2]) total = logAdd(total, previous[s - 2]);
        current[s] = total + first[offset + states[s]];
      }
      previous = current;
    }
    if (path.length === 0) return previous[0];
    return logAdd(previous[states.length - 1], previous[states.length - 2]);
  }

  function unitsWithoutBars(units) {
    const path = [], wordByUnit = [];
    let word = 0;
    for (const raw of units || []) {
      const unit = Number(raw);
      if (unit === TOKEN_WORD_BAR) { word += 1; continue; }
      path.push(unit);
      wordByUnit.push(word);
    }
    return { path, wordByUnit };
  }

  function classForSubstitution(from, to) {
    if (from >= 31 && from <= 36) {
      if (VOWEL_PAIRS.get(from) === to) return from <= 33 ? 'short_to_long' : 'long_to_short';
      return 'vowel_sub';
    }
    return 'cons_sub';
  }

  function alternativesForWindow(path, start, end) {
    const window = path.slice(start, end);
    const alternatives = [];
    for (let local = 0; local < window.length; local += 1) {
      const token = window[local];
      const group = token >= 2 && token <= 30 ? Array.from({ length: 29 }, (_, i) => i + 2)
        : token >= 31 && token <= 36 ? Array.from({ length: 6 }, (_, i) => i + 31) : [];
      for (const replacement of group) {
        if (replacement === token) continue;
        const changedWindow = window.slice();
        changedWindow[local] = replacement;
        alternatives.push({ className: classForSubstitution(token, replacement), alternative: changedWindow, label: `sub${local}:${replacement}` });
      }
      const deleted = window.slice();
      deleted.splice(local, 1);
      alternatives.push({ className: token >= 31 && token <= 36 ? 'vowel_del' : 'cons_del', alternative: deleted, label: `del${local}` });
      const vowelFollowsInWindow = window.slice(local + 1).some(id => id >= 31 && id <= 36);
      if (token >= 2 && token <= 30 && !vowelFollowsInWindow) {
        for (let vowel = 31; vowel <= 36; vowel += 1) {
          const inserted = window.slice();
          inserted.splice(local + 1, 0, vowel);
          alternatives.push({ className: 'vowel_ins', alternative: inserted, label: `ins${local + 1}:${vowel}` });
        }
      }
    }
    return alternatives;
  }

  function mutateCalibration(calibration, changes) {
    const copy = JSON.parse(JSON.stringify(calibration));
    if (!changes || !Object.keys(changes).length) return copy;
    for (const [path, value] of Object.entries(changes)) {
      const parts = Array.isArray(path) ? path : String(path).split('.');
      let cursor = copy;
      for (let i = 0; i < parts.length - 1; i += 1) {
        if (cursor == null) throw new Error('invalid_calibration_change');
        cursor = cursor[parts[i]];
      }
      if (cursor == null || parts.length === 0) throw new Error('invalid_calibration_change');
      cursor[parts[parts.length - 1]] = value;
    }
    return copy;
  }

  function visibleStatus(status, className, optIn) {
    return status === 'validated' || ((status === 'experimental' || status === 'unverified') && optIn.has(className));
  }

  function evaluate(options) {
    const calibrationSha256 = String(options?.calibrationSha256 || '').toLowerCase();
    if (calibrationSha256 !== SUPPORTED_CALIBRATION_SHA256) return { available: false, reason: 'calibration_unmatched', flagsByWord: {} };
    const calibration = typeof options.calibration === 'string' ? JSON.parse(options.calibration) : options.calibration;
    if (!calibration || !calibration.contexts) return { available: false, reason: 'calibration_missing', flagsByWord: {} };
    const contextName = options.context || calibration.default_context;
    const context = calibration.contexts[contextName];
    if (!context?.fusion || !context?.sites) return { available: false, reason: 'context_unavailable', flagsByWord: {} };
    const optIn = new Set(options.optIn || []);
    const presetNames = ['strict', 'balanced', 'sensitive', 'very_sensitive'];
    const { path, wordByUnit } = unitsWithoutBars(options.units);
    if (!path.length || !Array.isArray(options.units)) return { available: false, reason: 'reference_missing', flagsByWord: {} };
    const headA = decodeHead(options.heads?.log_probs, false);
    const headB = decodeHead(options.heads?.inter1_log_probs, true);
    if (headA.frames !== headB.frames) throw new Error('head_frame_mismatch');
    const baseA = ctcLogLikelihood(headA, path);
    const baseB = ctcLogLikelihood(headB, path);
    const classOrder = calibration.classes || [];
    const sites = [];
    for (let i = 0; i < path.length; i += 1) {
      if (path[i] < 2 || path[i] > 29) continue;
      const end = i + 1 < path.length && path[i + 1] >= 31 && path[i + 1] <= 36 ? i + 2 : i + 1;
      const window = path.slice(i, end);
      const bestByClass = Object.create(null);
      for (const candidate of alternativesForWindow(path, i, end)) {
        const altered = path.slice();
        altered.splice(i, end - i, ...candidate.alternative);
        const llrA = ctcLogLikelihood(headA, altered) - baseA;
        const llrB = ctcLogLikelihood(headB, altered) - baseB;
        const weight = Number(context.fusion.a?.[candidate.className] ?? context.fusion.a?.default);
        if (!Number.isFinite(weight)) continue;
        const fused = clip(weight * llrA + (1 - weight) * llrB, context.fusion.clip || [-30, 30]);
        const current = bestByClass[candidate.className];
        if (!current || fused > current.rawFused) {
          bestByClass[candidate.className] = {
            alternative: candidate.alternative,
            label: candidate.label,
            llr_log_probs: clip(llrA, [-30, 30]),
            llr_inter1: clip(llrB, [-30, 30]),
            fused,
            rawFused: fused
          };
        }
      }
      const classResults = Object.create(null);
      for (const cls of classOrder) {
        const result = bestByClass[cls];
        if (!result) continue;
        const { rawFused, ...publicResult } = result;
        classResults[cls] = publicResult;
      }
      const flagged = Object.create(null);
      let siteClassByPreset = Object.create(null);
      for (const preset of presetNames) {
        const flaggedClasses = classOrder.filter(cls => {
          const result = bestByClass[cls], config = context.sites[cls];
          if (!result || !config || !visibleStatus(config.status, cls, optIn)) return false;
          const threshold = Number(config.thresholds?.[preset]);
          return Number.isFinite(threshold) && result.fused > threshold;
        });
        let selected = null;
        for (const cls of classOrder) {
          if (!flaggedClasses.includes(cls)) continue;
          if (selected === null || bestByClass[cls].fused > bestByClass[selected].fused) selected = cls;
        }
        flagged[preset] = { classes: flaggedClasses, site_class: selected };
        siteClassByPreset[preset] = selected;
      }
      sites.push({ i, window, word: wordByUnit[i] ?? 0, classes: classResults, flagged, site_class: siteClassByPreset });
    }
    const selectedPreset = options.preset || 'strict';
    const flagsByWord = Object.create(null);
    for (const site of sites) {
      const className = site.site_class[selectedPreset];
      if (!className) continue;
      const word = String(site.word);
      if (!flagsByWord[word]) flagsByWord[word] = [];
      flagsByWord[word].push({ unit: site.i, className, alternative: site.classes[className].alternative });
    }
    return { available: true, calibrationSha256, context: contextName, preset: selectedPreset, path, pathWord: wordByUnit, sites, flagsByWord };
  }

  return { SUPPORTED_CALIBRATION_SHA256, evaluate, unitsWithoutBars };
});
