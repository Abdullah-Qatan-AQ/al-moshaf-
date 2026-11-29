(function () {
  'use strict';

  const MARKS = /[\u0610-\u061A\u064B-\u065F\u0670\u06D6-\u06ED]/g;
  const PUNCTUATION = /[؛،؟,.!؟:\-()[\]{}«»]/g;
  // Do not fold Arabic letters into one another: ة/ه, ى/ي and hamza forms
  // are meaningful differences in a memorization check.
  const BASE_NORMALIZATION = {};

  function normalizeBase(value) {
    return String(value || '').replace(PUNCTUATION, ' ').replace(/[إأآٱىةؤئ]/g, char => BASE_NORMALIZATION[char] || char).replace(/\s+/g, ' ').trim();
  }
  function stripMarks(value) { return String(value || '').replace(MARKS, ''); }
  function markSignature(value) {
    const result = [];
    for (const char of String(value || '')) if (MARKS.test(char)) result.push(char);
    MARKS.lastIndex = 0;
    return result.join('');
  }
  function tokenize(value) {
    if (Array.isArray(value)) return value.flatMap(tokenize);
    return normalizeBase(value).split(' ').filter(Boolean).map(raw => ({
      raw,
      base: stripMarks(raw),
      marks: markSignature(raw)
    }));
  }
  function equivalentBase(a, b) { return normalizeBase(stripMarks(a)) === normalizeBase(stripMarks(b)); }
  function exact(a, b) { return String(a || '') === String(b || ''); }

  function create(referenceWords, options = {}) {
    const reference = (referenceWords || []).map(word => typeof word === 'string' ? { raw:word, base:stripMarks(word), marks:markSignature(word) } : word);
    const repeatWindowMs = options.repeatWindowMs || 1800;
    let lastTranscript = '';
    let lastTranscriptAt = 0;
    let lastAccepted = '';

    function evaluate(heard, expected) {
      if (exact(heard.raw, expected.raw)) return { kind:'exact', accepted:true };
      if (equivalentBase(heard.raw, expected.raw)) {
        if (heard.marks && heard.marks !== expected.marks) return { kind:'diacritic-mismatch', accepted:false };
        return { kind:'unvocalized', accepted:true, warning:true };
      }
      return { kind:'mismatch', accepted:false };
    }

    function consume(transcript, cursor, at = Date.now()) {
      const heard = tokenize(transcript);
      const events = [];
      if (!heard.length) return { events, cursor, ignored:true, reason:'empty' };
      const normalizedTranscript = heard.map(word => word.base).join(' ');
      if (normalizedTranscript === lastTranscript && at - lastTranscriptAt < repeatWindowMs) return { events, cursor, ignored:true, reason:'repeat' };
      lastTranscript = normalizedTranscript;
      lastTranscriptAt = at;

      let position = Math.max(0, cursor || 0);
      for (const heardWord of heard) {
        if (position >= reference.length) break;
        const expected = reference[position];
        if (lastAccepted && heardWord.base === lastAccepted) {
          events.push({ kind:'noise-repeat', heard:heardWord.raw, expected:expected.raw, index:position });
          continue;
        }
        const result = evaluate(heardWord, expected);
        if (result.accepted) {
          events.push({ ...result, heard:heardWord.raw, expected:expected.raw, index:position });
          lastAccepted = heardWord.base;
          position += 1;
          continue;
        }
        // A later exact word proves that one or two reference words were omitted.
        let later = -1;
        for (let offset = 1; offset <= 2 && position + offset < reference.length; offset += 1) {
          if (equivalentBase(heardWord.raw, reference[position + offset].raw)) { later = offset; break; }
        }
        if (later > 0) {
          for (let offset = 0; offset < later; offset += 1) events.push({ kind:'missing', heard:heardWord.raw, expected:reference[position + offset].raw, index:position + offset });
          position += later;
          const laterResult = evaluate(heardWord, reference[position]);
          events.push({ ...laterResult, heard:heardWord.raw, expected:reference[position].raw, index:position });
          lastAccepted = laterResult.accepted ? heardWord.base : '';
          if (laterResult.accepted) position += 1;
          continue;
        }
        events.push({ ...result, heard:heardWord.raw, expected:expected.raw, index:position });
        // Move after a confirmed wrong token so a single error cannot lock the session,
        // but it is never marked as correct and never silently corrected.
        position += 1;
        lastAccepted = '';
      }
      return { events, cursor:position, ignored:false };
    }
    return { consume, reference, reset:() => { lastTranscript=''; lastTranscriptAt=0; lastAccepted=''; } };
  }

  window.RecitationGuard = { create, tokenize, normalizeBase, stripMarks, markSignature };
})();
