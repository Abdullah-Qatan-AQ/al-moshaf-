const assert = require('node:assert/strict');
const { test } = require('node:test');
const { createTracker, mergeStableTokenIds } = require('../features/quranlab-position.js');

test('replaces the stable-token prefix from a full snapshot and supports incremental batches', () => {
  assert.deepEqual(mergeStableTokenIds([2, 3], { stableTokenIds: [2, 3, 1], newStableTokenIds: [1] }), [2, 3, 1]);
  assert.deepEqual(mergeStableTokenIds([2, 3], { newStableTokenIds: [1, 4] }), [2, 3, 1, 4]);
});

test('maps only settled recognized units to their Quran word position', () => {
  const tracker = createTracker([{ ayah: 1, units: [2, 3, 1, 4, 5], basmalaWordCount: 0 }], [{ number: 1, text: 'كلمة كلمة' }], 0);
  assert.deepEqual(tracker.update([2, 3, 1, 4], 2), { ayahIndex: 0, word: 0, matchedUnits: 2 });
  assert.deepEqual(tracker.update([2, 3, 1, 4], 4), { ayahIndex: 0, word: 1, matchedUnits: 4 });
});

test('does not advance when stable decoder tokens stop matching the reference', () => {
  const tracker = createTracker([{ ayah: 1, units: [2, 3, 1, 4, 5], basmalaWordCount: 0 }], [{ number: 1, text: 'كلمة كلمة' }], 0);
  assert.deepEqual(tracker.update([2, 3, 9, 4, 5], 5), { ayahIndex: 0, word: 0, matchedUnits: 2 });
  assert.deepEqual(tracker.update([2, 3, 9, 4, 5], 5), { ayahIndex: 0, word: 0, matchedUnits: 2 });
});

test('resynchronizes position after a mismatch when a later complete word matches', () => {
  const tracker = createTracker(
    [{ ayah: 1, units: [2, 3, 1, 4, 5, 1, 6, 7], basmalaWordCount: 0 }],
    [{ number: 1, text: 'كلمة كلمة كلمة' }],
    0
  );
  assert.deepEqual(tracker.update([2, 9, 4, 5, 1], 5), { ayahIndex: 0, word: 1, matchedUnits: 6 });
});

test('resynchronizes after a skipped word at the next complete reference word', () => {
  const tracker = createTracker(
    [{ ayah: 1, units: [2, 3, 1, 4, 5, 1, 6, 7, 1, 8, 9, 1], basmalaWordCount: 0 }],
    [{ number: 1, text: 'كلمة كلمة كلمة كلمة' }],
    0
  );
  assert.deepEqual(tracker.update([2, 3, 1, 6, 7, 1], 6), { ayahIndex: 0, word: 2, matchedUnits: 9 });
});

test('maps a distinct prefatory basmala separately from the displayed ayah text', () => {
  const tracker = createTracker(
    [{ ayah: 1, units: [2, 3, 1, 4, 1, 5, 6], basmalaWordCount: 2 }],
    [{ number: 1, text: 'آية', separateBasmalaText: 'بسم الله' }],
    0
  );
  assert.deepEqual(tracker.update([2, 3, 1, 4], 4), { ayahIndex: 0, word: -1, matchedUnits: 4 });
  assert.deepEqual(tracker.update([2, 3, 1, 4, 1, 5], 6), { ayahIndex: 0, word: 0, matchedUnits: 6 });
});

test('crosses the SDK word bar and the boundary between consecutive ayahs', () => {
  const tracker = createTracker(
    [{ ayah: 5, units: [2, 3] }, { ayah: 6, units: [4, 1, 5] }],
    [{ number: 5, text: 'آية' }, { number: 6, text: 'آية آية' }],
    3
  );
  assert.deepEqual(tracker.update([2, 3, 1, 4], 4), { ayahIndex: 4, word: 0, matchedUnits: 4 });
  assert.deepEqual(tracker.update([2, 3, 1, 4, 1, 5], 6), { ayahIndex: 4, word: 1, matchedUnits: 6 });
});

test('refuses a reference whose ayah order does not match the current take', () => {
  assert.equal(createTracker([{ ayah: 2, units: [2] }], [{ number: 1, text: 'آية' }], 0), null);
});
