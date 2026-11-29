const fs = require('fs');
const vm = require('vm');
const context = { window: {}, console };
vm.createContext(context);
vm.runInContext(fs.readFileSync('features/recitation-guard.js', 'utf8'), context);
const Guard = context.window.RecitationGuard;
const assert = (condition, message) => { if (!condition) throw new Error(message); };

let guard = Guard.create(['رَبِّ', 'الْعَالَمِينَ']);
let result = guard.consume('رَبِّ', 0);
assert(result.events[0].kind === 'exact' && result.cursor === 1, 'exact word must advance');

result = guard.consume('الْعَالَمُونَ', result.cursor);
assert(result.events[0].kind === 'mismatch', 'changed letter must be an immediate mismatch');

// Missing diacritics are not silently called fully correct.
guard = Guard.create(['الْحَمْدُ']);
result = guard.consume('الحمد', 0);
assert(result.events[0].kind === 'unvocalized', 'missing diacritics must be visible');

// A wrong diacritic must not pass as an exact word.
guard = Guard.create(['الرَّحْمَنِ']);
result = guard.consume('الرَّحْمَنُ', 0);
assert(result.events[0].kind === 'diacritic-mismatch', 'different case ending must be flagged');

// Skipping a reference word is recorded and does not get auto-corrected.
guard = Guard.create(['وَ', 'الشَّمْسِ', 'وَضُحَاهَا']);
result = guard.consume('وَ وَضُحَاهَا', 0);
assert(result.events.some(event => event.kind === 'missing' && event.expected === 'الشَّمْسِ'), 'omitted word must be recorded');

// A repeated transcript from a short silence is ignored.
guard = Guard.create(['قُلْ']);
result = guard.consume('قُلْ', 0, 1000);
const repeated = guard.consume('قُلْ', result.cursor, 1500);
assert(repeated.ignored && repeated.reason === 'repeat', 'short repeated result must be ignored');

console.log('recitation-guard: all tests passed');
