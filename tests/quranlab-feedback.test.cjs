const assert = require('node:assert/strict');
const crypto = require('node:crypto');
const fs = require('node:fs');
const path = require('node:path');
const { test } = require('node:test');
const engine = require('../features/quranlab-feedback.js');

const vectors = JSON.parse(fs.readFileSync(path.join(__dirname, 'fixtures/quranlab-engine-v4.1.5.json'), 'utf8'));
const calibrationSha = crypto.createHash('sha256').update(vectors.calibration, 'utf8').digest('hex');
const casesById = new Map(vectors.cases.map(item => [item.id, item]));

function applyChanges(calibration, changes) {
  const copy = JSON.parse(JSON.stringify(calibration));
  for (const [pathName, value] of Object.entries(changes || {})) {
    const parts = Array.isArray(pathName) ? pathName : String(pathName).split('.');
    let cursor = copy;
    for (const part of parts.slice(0, -1)) cursor = cursor[part];
    cursor[parts[parts.length - 1]] = value;
  }
  return copy;
}

function closeEnough(actual, expected, tolerance, label) {
  assert.ok(Number.isFinite(actual), `${label}: actual value is not finite`);
  assert.ok(Math.abs(actual - expected) <= tolerance, `${label}: ${actual} differs from ${expected} by more than ${tolerance}`);
}

function checkCase(item) {
  const source = item.heads ? item : casesById.get(item.heads_from);
  assert.ok(source?.heads, `${item.id}: missing source heads`);
  const calibration = applyChanges(JSON.parse(vectors.calibration), item.calibration_changes);
  const result = engine.evaluate({
    heads: source.heads,
    calibration,
    calibrationSha256: calibrationSha,
    context: item.context,
    units: item.input.units,
    optIn: item.opt_in || [],
    preset: 'strict'
  });
  assert.equal(result.available, true, `${item.id}: engine unavailable (${result.reason})`);
  const pathAndWords = engine.unitsWithoutBars(item.input.units);
  assert.deepEqual(pathAndWords.path, item.path, `${item.id}: expected path`);
  assert.deepEqual(pathAndWords.wordByUnit, item.path_word, `${item.id}: expected word mapping`);
  assert.equal(result.sites.length, item.sites.length, `${item.id}: site count`);
  for (let i = 0; i < item.sites.length; i += 1) {
    const expected = item.sites[i], actual = result.sites[i], label = `${item.id} site ${i}`;
    assert.equal(actual.i, expected.i, `${label}: index`);
    assert.deepEqual(actual.window, expected.window, `${label}: window`);
    assert.equal(actual.word, expected.word, `${label}: word`);
    assert.deepEqual(Object.keys(actual.classes).sort(), Object.keys(expected.classes).sort(), `${label}: classes`);
    for (const [className, expectedClass] of Object.entries(expected.classes)) {
      const actualClass = actual.classes[className];
      assert.deepEqual(actualClass.alternative, expectedClass.alternative, `${label} ${className}: alternative`);
      closeEnough(actualClass.llr_log_probs, expectedClass.llr_log_probs, vectors.tolerance.llr, `${label} ${className} log_probs`);
      closeEnough(actualClass.llr_inter1, expectedClass.llr_inter1, vectors.tolerance.llr, `${label} ${className} inter1`);
      closeEnough(actualClass.fused, expectedClass.fused, vectors.tolerance.llr, `${label} ${className} fused`);
    }
    for (const preset of vectors.presets.sites) {
      assert.deepEqual(actual.flagged[preset].classes, expected.flagged[preset].classes, `${label} ${preset}: flags`);
      assert.equal(actual.flagged[preset].site_class, expected.flagged[preset].site_class, `${label} ${preset}: site class`);
    }
  }
}

test('published QuranLab vectors file matches its indexed and embedded calibration SHA-256', () => {
  assert.equal(vectors.model.calibration_sha256, engine.SUPPORTED_CALIBRATION_SHA256);
  assert.equal(calibrationSha, vectors.model.calibration_sha256);
  assert.equal(vectors.model.version, '4.1.5');
});

test('CTC site engine matches every published case with heads or a heads_from reference', async t => {
  const applicable = vectors.cases.filter(item => item.heads || item.heads_from);
  assert.equal(applicable.length, 29);
  for (const item of applicable) {
    await t.test(item.id, () => checkCase(item));
  }
});

test('engine refuses to judge a calibration without a matching published fixture', () => {
  const result = engine.evaluate({ calibrationSha256: 'not-a-match' });
  assert.equal(result.available, false);
  assert.equal(result.reason, 'calibration_unmatched');
  assert.deepEqual(result.flagsByWord, {});
});
