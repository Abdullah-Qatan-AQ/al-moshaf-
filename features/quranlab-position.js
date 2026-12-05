(function (root, factory) {
  const api = factory();
  if (typeof module !== 'undefined' && module.exports) module.exports = api;
  if (root) root.QuranLabPosition = api;
})(typeof globalThis !== 'undefined' ? globalThis : this, function () {
  'use strict';

  const WORD_BAR = 1;
  const RESYNC_WINDOW = 24;
  const MAX_EXPECTED_AHEAD = 48;

  function mergeStableTokenIds(previous, event) {
    const prior = Array.isArray(previous) ? previous : [];
    if (Array.isArray(event?.stableTokenIds)) {
      return event.stableTokenIds.map(Number).filter(Number.isInteger);
    }
    if (Array.isArray(event?.newStableTokenIds)) {
      return prior.concat(event.newStableTokenIds.map(Number).filter(Number.isInteger));
    }
    return prior.slice();
  }

  function uiWord(wordIndex, basmalaWordCount) {
    return basmalaWordCount > 0 && wordIndex < basmalaWordCount
      ? -1
      : Math.max(0, wordIndex - basmalaWordCount);
  }

  function prepareAyahText(originalText, surahNumber, ayahNumber, displayAyahText) {
    const original = String(originalText || '').trim();
    const separateBasmala = Number(ayahNumber) === 1 && Number(surahNumber) !== 1 && Number(surahNumber) !== 9;
    const displayed = typeof displayAyahText === 'function'
      ? String(displayAyahText(original) || '').trim()
      : original;
    if (!separateBasmala) return { text: displayed, separateBasmalaText: '' };

    // Prefer the app's canonical display helper. If its spelling pattern does not
    // recognize this source variant, split the source record's four-word preface
    // without synthesizing or hard-coding Quran text.
    if (displayed && original.endsWith(displayed) && original.length > displayed.length) {
      const prefix = original.slice(0, original.length - displayed.length).trim();
      if (prefix) return { text: displayed, separateBasmalaText: prefix };
    }
    const sourceWords = Array.from(original.matchAll(/\S+/gu));
    if (sourceWords.length > 4) {
      const splitAt = sourceWords[3].index + sourceWords[3][0].length;
      return {
        text: original.slice(splitAt).trim(),
        separateBasmalaText: original.slice(0, splitAt).trim()
      };
    }
    return { text: displayed, separateBasmalaText: '' };
  }

  function createTracker(positionReference, takeAyahs, takeStartIndex) {
    if (!Array.isArray(positionReference) || !Array.isArray(takeAyahs) ||
        positionReference.length !== takeAyahs.length || !Number.isInteger(takeStartIndex)) return null;

    const expected = [];
    const locations = [];
    for (let takeOffset = 0; takeOffset < positionReference.length; takeOffset += 1) {
      const entry = positionReference[takeOffset];
      const ayah = takeAyahs[takeOffset];
      if (!entry || Number(entry.ayah) !== Number(ayah?.number) || !Array.isArray(entry.units)) return null;

      const shownBasmalaWords = String(ayah.separateBasmalaText || '').trim().split(/\s+/u).filter(Boolean).length;
      const basmalaWordCount = shownBasmalaWords
        ? Math.min(shownBasmalaWords, Math.max(0, Number(entry.basmalaWordCount) || 0))
        : 0;
      let wordIndex = 0;
      for (const rawUnit of entry.units) {
        const unit = Number(rawUnit);
        if (!Number.isInteger(unit) || unit < 0 || unit > 37) return null;
        expected.push(unit);
        locations.push({ ayahIndex: takeStartIndex + takeOffset, word: uiWord(wordIndex, basmalaWordCount) });
        if (unit === WORD_BAR) wordIndex += 1;
      }

      if (takeOffset < positionReference.length - 1 && expected.length && expected[expected.length - 1] !== WORD_BAR) {
        expected.push(WORD_BAR);
        locations.push(locations[locations.length - 1]);
      }
    }
    if (!expected.length || expected.length !== locations.length) return null;

    let matchedCursor = 0;
    return {
      update(tokenIds, settled) {
        if (!Array.isArray(tokenIds)) return null;
        const stableCount = Math.max(0, Math.min(tokenIds.length, Math.floor(Number(settled) || 0)));
        if (!stableCount) return null;
        let matched = 0;
        while (matched < stableCount && matched < expected.length && Number(tokenIds[matched]) === expected[matched]) matched += 1;
        if (matched > matchedCursor) matchedCursor = matched;
        if (stableCount > matched) {
          const earliestBoundary = Math.max(0, stableCount - RESYNC_WINDOW);
          for (let boundary = stableCount - 1; boundary >= earliestBoundary && matchedCursor < expected.length; boundary -= 1) {
            if (Number(tokenIds[boundary]) !== WORD_BAR) continue;
            const maxSuffixLength = Math.min(RESYNC_WINDOW, boundary + 1);
            let nextCursor = -1;
            for (let suffixLength = maxSuffixLength; suffixLength >= 2; suffixLength -= 1) {
              const suffixStart = boundary + 1 - suffixLength;
              const maxExpectedEnd = Math.min(expected.length, matchedCursor + MAX_EXPECTED_AHEAD);
              for (let expectedStart = matchedCursor; expectedStart + suffixLength <= maxExpectedEnd; expectedStart += 1) {
                let isMatch = true;
                for (let offset = 0; offset < suffixLength; offset += 1) {
                  if (Number(tokenIds[suffixStart + offset]) !== expected[expectedStart + offset]) {
                    isMatch = false;
                    break;
                  }
                }
                if (isMatch) {
                  nextCursor = expectedStart + suffixLength;
                  break;
                }
              }
              if (nextCursor > matchedCursor) break;
            }
            if (nextCursor > matchedCursor) {
              matchedCursor = nextCursor;
              break;
            }
          }
        }
        if (!matchedCursor) return null;
        const place = locations[matchedCursor - 1];
        return {
          ayahIndex: place.ayahIndex,
          word: place.word,
          matchedUnits: matchedCursor,
          wordComplete: expected[matchedCursor - 1] === WORD_BAR
        };
      }
    };
  }

  return { createTracker, mergeStableTokenIds, prepareAyahText };
});
