(function (root, factory) {
  const api = factory();
  if (typeof module !== 'undefined' && module.exports) module.exports = api;
  if (root) root.QuranLabPosition = api;
})(typeof globalThis !== 'undefined' ? globalThis : this, function () {
  'use strict';

  const WORD_BAR = 1;

  function uiWord(wordIndex, basmalaWordCount) {
    return basmalaWordCount > 0 && wordIndex < basmalaWordCount
      ? -1
      : Math.max(0, wordIndex - basmalaWordCount);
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
        if (!matchedCursor) return null;
        const place = locations[matchedCursor - 1];
        return { ayahIndex: place.ayahIndex, word: place.word, matchedUnits: matchedCursor };
      }
    };
  }

  return { createTracker };
});
