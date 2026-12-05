(function (root, factory) {
  const api = factory();
  if (typeof module !== 'undefined' && module.exports) module.exports = api;
  if (root) root.TahfizEvaluation = api;
})(typeof globalThis !== 'undefined' ? globalThis : this, function () {
  'use strict';

  const WORD_BAR = 1;
  const ORNAMENT_ONLY = /^[۞۩ۛ]+$/u;

  function verseWords(text) {
    return String(text || '').trim().split(/\s+/u).filter(word => word && !ORNAMENT_ONLY.test(word));
  }

  function takeWordCount(ayah) {
    return verseWords(ayah?.text).length;
  }

  function splitUnitWords(rawUnits) {
    const groups = [];
    let word = [];
    for (const raw of Array.isArray(rawUnits) ? rawUnits : []) {
      const unit = Number(raw);
      if (!Number.isInteger(unit) || unit < 0 || unit > 37) return [];
      if (unit === WORD_BAR) {
        if (word.length) groups.push(word);
        word = [];
      } else {
        word.push(unit);
      }
    }
    if (word.length) groups.push(word);
    return groups;
  }

  function joinWordGroups(groups) {
    const result = [];
    for (const group of groups) {
      if (!Array.isArray(group) || !group.length) continue;
      if (result.length) result.push(WORD_BAR);
      result.push(...group);
    }
    return result;
  }

  function minCtcFramesForUnits(units) {
    const path = (Array.isArray(units) ? units : []).map(Number).filter(unit => unit !== WORD_BAR);
    if (path.some(unit => !Number.isInteger(unit) || unit < 0 || unit > 37)) return Infinity;
    let frames = path.length;
    for (let index = 1; index < path.length; index += 1) {
      if (path[index] === path[index - 1]) frames += 1;
    }
    return frames;
  }

  function normalizeUnitsByAyah(unitsByAyah) {
    if (!Array.isArray(unitsByAyah)) return [];
    return unitsByAyah.map((entry, index) => {
      const isObject = entry && typeof entry === 'object' && !Array.isArray(entry);
      const units = isObject ? entry.units : entry;
      if (!Array.isArray(units)) return null;
      return {
        ayah: isObject && Number.isInteger(Number(entry.ayah)) ? Number(entry.ayah) : index + 1,
        units: units.map(Number)
      };
    }).filter(Boolean);
  }

  function resolveTakeRangeForEvaluation(options = {}) {
    const entries = normalizeUnitsByAyah(options.unitsByAyah);
    const startAyahIndex = Number(options.startAyahIndex);
    const reachedAyahIndex = Number(options.reachedAyahIndex);
    const reachedWord = Number(options.reachedWord);
    const frames = Number(options.frames);
    if (!entries.length || !Number.isInteger(startAyahIndex) || !Number.isInteger(reachedAyahIndex) ||
        !Number.isInteger(reachedWord) || !Number.isFinite(frames) || frames < 1) return null;
    const reachedOffset = reachedAyahIndex - startAyahIndex;
    if (reachedOffset < 0 || reachedOffset >= entries.length) return null;

    const selectedGroups = entries.map(() => []);
    let flattened = [];
    let exhaustedFrames = false;
    for (let ayahOffset = 0; ayahOffset <= reachedOffset && !exhaustedFrames; ayahOffset += 1) {
      const groups = splitUnitWords(entries[ayahOffset].units);
      const completeWordLimit = ayahOffset < reachedOffset
        ? groups.length
        : Math.max(0, reachedWord + ((options.currentWordComplete || options.finalChunk) ? 1 : 0));
      const wordLimit = Math.min(groups.length, completeWordLimit);
      for (let wordIndex = 0; wordIndex < wordLimit; wordIndex += 1) {
        const candidateGroups = selectedGroups.map(items => items.slice());
        candidateGroups[ayahOffset].push(groups[wordIndex]);
        const candidate = [];
        for (const ayahGroups of candidateGroups) {
          if (!ayahGroups.length) continue;
          const ayahUnits = joinWordGroups(ayahGroups);
          if (candidate.length) candidate.push(WORD_BAR);
          candidate.push(...ayahUnits);
        }
        if (minCtcFramesForUnits(candidate) > frames) {
          exhaustedFrames = true;
          break;
        }
        selectedGroups[ayahOffset].push(groups[wordIndex]);
        flattened = candidate;
      }
    }

    const selectedSegments = selectedGroups.map((groups, index) => ({
      ayah: entries[index].ayah,
      ayahIndex: startAyahIndex + index,
      units: joinWordGroups(groups),
      wordCount: groups.length
    })).filter(segment => segment.wordCount > 0);
    if (!flattened.length || !selectedSegments.length) return null;
    return { units: flattened, segments: selectedSegments, minFrames: minCtcFramesForUnits(flattened) };
  }

  function mapFlagsToAyahWords(flagsByWord, segments) {
    const mapped = [];
    for (const [rawWord, flags] of Object.entries(flagsByWord || {})) {
      let remaining = Number(rawWord);
      if (!Number.isInteger(remaining) || remaining < 0 || !Array.isArray(flags)) continue;
      for (const segment of segments || []) {
        if (remaining < segment.wordCount) {
          for (const flag of flags) {
            mapped.push({ ayahIndex: segment.ayahIndex, word: remaining, className: flag.className });
          }
          break;
        }
        remaining -= segment.wordCount;
      }
    }
    return mapped;
  }

  function calculateProgressPercent(ayahCount, ayahIndex, wordIndex, wordsInAyah, positionKnown) {
    const total = Math.max(0, Math.floor(Number(ayahCount) || 0));
    if (!total || !positionKnown) return 0;
    const index = Math.max(0, Math.min(total - 1, Math.floor(Number(ayahIndex) || 0)));
    const wordCount = Math.max(1, Math.floor(Number(wordsInAyah) || 0));
    const wordProgress = Math.max(0, Math.min(wordCount, Math.floor(Number(wordIndex) || 0) + 1));
    return Math.max(0, Math.min(100, Math.round(((index + wordProgress / wordCount) / total) * 100)));
  }

  function buildMissingWordQuiz(text, wordIndex) {
    const items = verseWords(text);
    if (!items.length) return { prompt: '', answer: '' };
    const index = Math.max(0, Math.min(items.length - 1, Math.floor(Number(wordIndex) || 0)));
    const hidden = items[index];
    return {
      prompt: items.map((word, position) => position === index ? 'ـــــــ' : word).join(' '),
      answer: `الكلمة الناقصة: ${hidden}`
    };
  }

  return {
    verseWords,
    takeWordCount,
    minCtcFramesForUnits,
    normalizeUnitsByAyah,
    resolveTakeRangeForEvaluation,
    mapFlagsToAyahWords,
    calculateProgressPercent,
    buildMissingWordQuiz
  };
});
