const assert = require('node:assert/strict');
const { test } = require('node:test');
const { createTracker, mergeStableTokenIds, prepareAyahText } = require('../features/quranlab-position.js');

test('keeps the Fatiha basmala inside its ayah and does not invent one for At-Tawbah', () => {
  const source = 'بسم الله الرحمن الرحيم بقية الآية';
  assert.deepEqual(prepareAyahText(source, 1, 1, text => text), { text: source, separateBasmalaText: '' });
  assert.deepEqual(prepareAyahText(source, 9, 1, text => text), { text: source, separateBasmalaText: '' });
  assert.deepEqual(prepareAyahText(source, 2, 2, text => text), { text: source, separateBasmalaText: '' });
});

test('separates a prefatory basmala from the first ayah using the canonical display result', () => {
  assert.deepEqual(
    prepareAyahText('بسم الله الرحمن الرحيم آية أولى', 2, 1, text => text.replace(/^بسم الله الرحمن الرحيم\s*/u, '')),
    { text: 'آية أولى', separateBasmalaText: 'بسم الله الرحمن الرحيم' }
  );
});

test('separates the source record basmala when its spelling differs from the display helper pattern', () => {
  assert.deepEqual(
    prepareAyahText('بِسْمِ اللّٰهِ الرَّحْمَٰنِ الرَّحِيمِ نص الآية', 2, 1, text => text),
    { text: 'نص الآية', separateBasmalaText: 'بِسْمِ اللّٰهِ الرَّحْمَٰنِ الرَّحِيمِ' }
  );
});

test('replaces the stable-token prefix from a full snapshot and supports incremental batches', () => {
  assert.deepEqual(mergeStableTokenIds([2, 3], { stableTokenIds: [2, 3, 1], newStableTokenIds: [1] }), [2, 3, 1]);
  assert.deepEqual(mergeStableTokenIds([2, 3], { newStableTokenIds: [1, 4] }), [2, 3, 1, 4]);
});

test('maps only settled recognized units to their Quran word position', () => {
  const tracker = createTracker([{ ayah: 1, units: [2, 3, 1, 4, 5], basmalaWordCount: 0 }], [{ number: 1, text: 'كلمة كلمة' }], 0);
  assert.deepEqual(tracker.update([2, 3, 1, 4], 2), { ayahIndex: 0, word: 0, matchedUnits: 2, wordComplete: false });
  assert.deepEqual(tracker.update([2, 3, 1, 4], 4), { ayahIndex: 0, word: 1, matchedUnits: 4, wordComplete: false });
});

test('does not advance when stable decoder tokens stop matching the reference', () => {
  const tracker = createTracker([{ ayah: 1, units: [2, 3, 1, 4, 5], basmalaWordCount: 0 }], [{ number: 1, text: 'كلمة كلمة' }], 0);
  assert.deepEqual(tracker.update([2, 3, 9, 4, 5], 5), { ayahIndex: 0, word: 0, matchedUnits: 2, wordComplete: false });
  assert.deepEqual(tracker.update([2, 3, 9, 4, 5], 5), { ayahIndex: 0, word: 0, matchedUnits: 2, wordComplete: false });
});

test('resynchronizes position after a mismatch when a later complete word matches', () => {
  const tracker = createTracker(
    [{ ayah: 1, units: [2, 3, 1, 4, 5, 1, 6, 7], basmalaWordCount: 0 }],
    [{ number: 1, text: 'كلمة كلمة كلمة' }],
    0
  );
  assert.deepEqual(tracker.update([2, 9, 4, 5, 1], 5), { ayahIndex: 0, word: 1, matchedUnits: 6, wordComplete: true });
});

test('resynchronizes after a skipped word at the next complete reference word', () => {
  const tracker = createTracker(
    [{ ayah: 1, units: [2, 3, 1, 4, 5, 1, 6, 7, 1, 8, 9, 1], basmalaWordCount: 0 }],
    [{ number: 1, text: 'كلمة كلمة كلمة كلمة' }],
    0
  );
  assert.deepEqual(tracker.update([2, 3, 1, 6, 7, 1], 6), { ayahIndex: 0, word: 2, matchedUnits: 9, wordComplete: true });
});

test('resynchronizes on the latest complete word even when a later stable word is partial', () => {
  const tracker = createTracker(
    [{ ayah: 1, units: [2, 3, 1, 4, 5, 1, 6, 7, 1, 8, 9, 1], basmalaWordCount: 0 }],
    [{ number: 1, text: 'كلمة كلمة كلمة كلمة' }],
    0
  );
  assert.deepEqual(tracker.update([2, 3, 1, 9], 4), { ayahIndex: 0, word: 0, matchedUnits: 3, wordComplete: true });
  assert.deepEqual(tracker.update([2, 3, 1, 9, 6, 7, 1, 8], 8), { ayahIndex: 0, word: 2, matchedUnits: 9, wordComplete: true });
});

test('does not jump to a short matching suffix more than 48 expected units ahead', () => {
  const units = [];
  for (let index = 0; index < 24; index += 1) units.push(2, 3, 1);
  units.push(6, 7, 1);
  const tracker = createTracker([{ ayah: 1, units }], [{ number: 1, text: 'كلمة '.repeat(26) }], 0);
  assert.equal(tracker.update([9, 6, 7, 1], 4), null);
});

test('maps a distinct prefatory basmala separately from the displayed ayah text', () => {
  const tracker = createTracker(
    [{ ayah: 1, units: [2, 3, 1, 4, 1, 5, 6], basmalaWordCount: 2 }],
    [{ number: 1, text: 'آية', separateBasmalaText: 'بسم الله' }],
    0
  );
  assert.deepEqual(tracker.update([2, 3, 1, 4], 4), { ayahIndex: 0, word: -1, matchedUnits: 4, wordComplete: false });
  assert.deepEqual(tracker.update([2, 3, 1, 4, 1, 5], 6), { ayahIndex: 0, word: 0, matchedUnits: 6, wordComplete: false });
});

test('crosses the SDK word bar and the boundary between consecutive ayahs', () => {
  const tracker = createTracker(
    [{ ayah: 5, units: [2, 3] }, { ayah: 6, units: [4, 1, 5] }],
    [{ number: 5, text: 'آية' }, { number: 6, text: 'آية آية' }],
    3
  );
  assert.deepEqual(tracker.update([2, 3, 1, 4], 4), { ayahIndex: 4, word: 0, matchedUnits: 4, wordComplete: false });
  assert.deepEqual(tracker.update([2, 3, 1, 4, 1, 5], 6), { ayahIndex: 4, word: 1, matchedUnits: 6, wordComplete: false });
});

test('refuses a reference whose ayah order does not match the current take', () => {
  assert.equal(createTracker([{ ayah: 2, units: [2] }], [{ number: 1, text: 'آية' }], 0), null);
});
