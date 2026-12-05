const assert = require('node:assert/strict');
const { test } = require('node:test');
const evaluation = require('../features/tahfiz-evaluation.js');

test('counts lexical words without adding a separate basmala or counting standalone ornaments', () => {
  assert.deepEqual(evaluation.verseWords('بسم الله ۞ الرحمن الرحيم ۩'), ['بسم', 'الله', 'الرحمن', 'الرحيم']);
  assert.equal(evaluation.takeWordCount({ text: 'آية ۛ ثانية', separateBasmalaText: 'بسم الله الرحمن الرحيم' }), 2);
});

test('minimum CTC frames include blanks required between identical adjacent units', () => {
  assert.equal(evaluation.minCtcFramesForUnits([2, 1, 2]), 3);
  assert.equal(evaluation.minCtcFramesForUnits([2, 1, 2, 2]), 5);
});

test('stopping before the next ayah evaluates only completed words reached in the current ayah', () => {
  const range = evaluation.resolveTakeRangeForEvaluation({
    unitsByAyah: [
      { ayah: 4, units: [2, 3, 1, 4, 1, 5, 6] },
      { ayah: 5, units: [7, 1, 8, 9] }
    ],
    startAyahIndex: 3,
    reachedAyahIndex: 3,
    reachedWord: 1,
    currentWordComplete: true,
    frames: 20
  });
  assert.deepEqual(range.units, [2, 3, 1, 4]);
  assert.deepEqual(range.segments.map(item => ({ ayah: item.ayah, ayahIndex: item.ayahIndex, wordCount: item.wordCount })), [
    { ayah: 4, ayahIndex: 3, wordCount: 2 }
  ]);
});

test('an incomplete current word is excluded from the expected reference', () => {
  const range = evaluation.resolveTakeRangeForEvaluation({
    unitsByAyah: [{ ayah: 1, units: [2, 3, 1, 4, 5] }],
    startAyahIndex: 0,
    reachedAyahIndex: 0,
    reachedWord: 1,
    currentWordComplete: false,
    frames: 12
  });
  assert.deepEqual(range.units, [2, 3]);
  assert.equal(range.segments[0].wordCount, 1);
});

test('frame budget further clips the selected range at a whole-word boundary', () => {
  const range = evaluation.resolveTakeRangeForEvaluation({
    unitsByAyah: [{ ayah: 1, units: [2, 3, 1, 4, 5, 1, 6] }],
    startAyahIndex: 0,
    reachedAyahIndex: 0,
    reachedWord: 2,
    currentWordComplete: true,
    frames: 4
  });
  assert.deepEqual(range.units, [2, 3, 1, 4, 5]);
  assert.equal(range.minFrames, 4);
});

test('feedback word indices map across per-ayah references and do not shift for basmala or ornaments', () => {
  const mapped = evaluation.mapFlagsToAyahWords({
    0: [{ className: 'cons_sub' }],
    2: [{ className: 'vowel_del' }],
    3: [{ className: 'cons_del' }]
  }, [
    { ayah: 8, ayahIndex: 5, wordCount: 2 },
    { ayah: 9, ayahIndex: 6, wordCount: 1 }
  ]);
  assert.deepEqual(mapped, [
    { ayahIndex: 5, word: 0, className: 'cons_sub' },
    { ayahIndex: 6, word: 0, className: 'vowel_del' }
  ]);
});

test('single-ayah progress advances by words and quiz hides exactly one full word', () => {
  assert.equal(evaluation.calculateProgressPercent(1, 0, 4, 10, true), 50);
  assert.deepEqual(evaluation.buildMissingWordQuiz('كتب كتب', 1), {
    prompt: 'كتب ـــــــ',
    answer: 'الكلمة الناقصة: كتب'
  });
});
