(function () {
  'use strict';
  const state = { ready:false, mode:'recite', surahNumber:1, ayahs:[], ayahIndex:0, wordIndex:0, wrongWords:{}, listening:false, recognition:null, lastWrong:'', lastFinalTranscript:'', lastFinalAt:0, quizAyah:0, restartTimer:null };
  const $ = id => document.getElementById(id);
  const arabicDigits = n => String(n).replace(/\d/g, d => '٠١٢٣٤٥٦٧٨٩'[d]);
  const normalize = value => String(value || '').replace(/[ًٌٍَُِّْـٰٓٱۖۗۘۙۚۛۜ۝۞]/g, '').replace(/[إأآٱ]/g, 'ا').replace(/ى/g, 'ي').replace(/ة/g, 'ه').replace(/ؤ/g, 'و').replace(/ئ/g, 'ي').replace(/[أإآ]/g, 'ا').replace(/[؛،؟,.!؟:\-()[\]{}«»]/g, ' ').replace(/\s+/g, ' ').trim();
  const displayWords = text => String(text || '').replace(/[؛،؟,.!؟:\-()[\]{}«»]/g, ' ').replace(/\s+/g, ' ').trim().split(' ').filter(Boolean);
  const words = text => displayWords(text).map(normalize).filter(Boolean);
  function editDistance(a, b) {
    const previous = Array.from({length:b.length + 1}, (_, i) => i);
    for (let i = 1; i <= a.length; i += 1) {
      const current = [i];
      for (let j = 1; j <= b.length; j += 1) current[j] = Math.min(current[j - 1] + 1, previous[j] + 1, previous[j - 1] + (a[i - 1] === b[j - 1] ? 0 : 1));
      for (let j = 0; j < current.length; j += 1) previous[j] = current[j];
    }
    return previous[b.length];
  }
  function wordSimilarity(spoken, expected) {
    const a = normalize(spoken), b = normalize(expected);
    if (!a || !b) return 0;
    if (a === b) return 1;
    // Speech engines may attach or drop the definite article, or join a short
    // Quranic word to its neighbour. Keep this forgiving but never accept a
    // one-letter match as a correct word.
    const withoutArticle = value => value.startsWith('ال') && value.length > 3 ? value.slice(2) : value;
    if (withoutArticle(a) === withoutArticle(b)) return 0.94;
    if (a.length < 3 || b.length < 3) return 0;
    const score = 1 - editDistance(a, b) / Math.max(a.length, b.length);
    // An inserted or missing Arabic letter can change the recitation meaning
    // (for example مَلِك versus مَالِك). Do not let fuzzy matching promote
    // that kind of difference to a correct answer.
    if (a.length !== b.length) return Math.min(score, 0.44);
    return score;
  }
  function isWordMatch(spoken, expected, score = wordSimilarity(spoken, expected)) {
    const length = Math.min(normalize(spoken).length, normalize(expected).length);
    return score >= (length <= 4 ? 0.78 : 0.68);
  }
  function compactTokens(list) { return list.map(normalize).join(''); }
  function phraseSimilarity(spoken, expected) {
    const a = compactTokens(spoken), b = compactTokens(expected);
    if (!a || !b) return 0;
    const compactScore = a === b ? 1 : 1 - editDistance(a, b) / Math.max(a.length, b.length);
    const pairs = Math.min(spoken.length, expected.length);
    let wordScore = 0;
    for (let index = 0; index < pairs; index += 1) wordScore += wordSimilarity(spoken[index], expected[index]);
    wordScore = pairs ? wordScore / pairs : 0;
    // Keep exact joined/split phrases valid, but penalize a changed character
    // count so a short/long-vowel substitution cannot pass as correct.
    if (a.length !== b.length) return Math.min(compactScore, 0.44);
    return Math.max(compactScore, (compactScore * 0.62) + (wordScore * 0.38));
  }
  function bestChunk(spoken, expected, start) {
    let best = { score:0, spokenCount:1, expectedCount:1, offset:0 };
    for (let spokenCount = 1; spokenCount <= Math.min(3, spoken.length); spokenCount += 1) {
      for (let expectedCount = 1; expectedCount <= Math.min(3, expected.length - start); expectedCount += 1) {
        for (let offset = 0; offset <= Math.min(4, expected.length - start - expectedCount); offset += 1) {
          const score = phraseSimilarity(spoken.slice(0, spokenCount), expected.slice(start + offset, start + offset + expectedCount));
          if (score > best.score || (score === best.score && expectedCount > best.expectedCount)) best = { score, spokenCount, expectedCount, offset };
        }
      }
    }
    return best;
  }
  const storedErrors = () => { try { return JSON.parse(localStorage.getItem('mq_recitation_errors') || '[]'); } catch (_) { return []; } };
  const saveError = item => { const errors = storedErrors(); const duplicate = errors.find(error => error.surah === item.surah && error.ayah === item.ayah && error.expected === item.expected && error.heard === item.heard && error.kind === item.kind); if (duplicate) { duplicate.lastSeen = item.createdAt; } else errors.unshift({...item, id: Date.now()}); localStorage.setItem('mq_recitation_errors', JSON.stringify(errors.slice(0, 200))); updateErrorCount(); };
  function updateErrorCount() { const el = $('recitationErrorCount'); if (el) el.textContent = arabicDigits(storedErrors().length); }
  function pickSurahs() { const select = $('recitationSurahSelect'); if (!select || !Array.isArray(window.surahs)) return; select.innerHTML = window.surahs.map(s => `<option value="${s.n}">${s.n}. ${escapeHtml(typeof window.getSurahName === 'function' ? window.getSurahName(s) : s.name)}</option>`).join(''); select.value = String(state.surahNumber); }
  function escapeHtml(value) { return String(value ?? '').replace(/[&<>"']/g, c => ({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c])); }
  function tokensForCurrent() { return displayWords(state.ayahs[state.ayahIndex]?.text || ''); }
  function renderVerse() {
    const verse = $('recitationVerse'); if (!verse) return;
    const tokenList = tokensForCurrent();
    verse.innerHTML = tokenList.map((token, index) => `<span class="recitation-token ${index < state.wordIndex ? 'revealed' : ''} ${index === state.wordIndex ? 'current' : ''} ${state.wrongWords[state.ayahIndex]?.has(index) ? 'wrong revealed' : ''}" data-word="${index}">${index < state.wordIndex || state.wrongWords[state.ayahIndex]?.has(index) ? escapeHtml(token) : '•••'}</span>`).join(' ');
    const current = $('recitationCurrentWord'); if (current) current.textContent = state.wordIndex < tokenList.length ? `الكلمة ${arabicDigits(state.wordIndex + 1)} من ${arabicDigits(tokenList.length)}` : 'أحسنت، انتقل إلى الآية التالية';
    const total = state.ayahs.reduce((n, a) => n + words(a.text).length, 0) || 1;
    const done = state.ayahs.slice(0, state.ayahIndex).reduce((n, a) => n + words(a.text).length, 0) + state.wordIndex;
    const percent = Math.round((done / total) * 100);
    if ($('recitationProgress')) $('recitationProgress').textContent = `${arabicDigits(percent)}٪`;
    if ($('recitationProgressBar')) $('recitationProgressBar').style.width = `${percent}%`;
  }
  async function loadSurah(number) {
    const selected = window.surahs?.find(s => Number(s.n) === Number(number));
    if (!selected) throw new Error('surah');
    const pages = [];
    for (let page = Number(selected.sp); page <= Number(selected.ep); page += 1) {
      const key = `page_ar_${page}`;
      let data = window.db ? await window.dbGet('pages', key) : null;
      if (!data && navigator.onLine && typeof window.fetchQuranPageData === 'function') {
        const result = await window.fetchQuranPageData(page, 'ar', window.quranEditions?.ar);
        if (result?.code === 200 && result.data?.ayahs) { data = { ayahs: result.data.ayahs, pageNum:key, lang:'ar' }; if (window.db) await window.dbPut('pages', data); }
      }
      if (data?.ayahs) pages.push(...data.ayahs.filter(a => Number(a.surah?.number) === Number(number)));
    }
    if (!pages.length) throw new Error('offline');
    return pages.map(a => ({ number:a.numberInSurah, text:a.text }));
  }
  function setFeedback(text, type) { const el = $('recitationFeedback'); if (!el) return; el.textContent = text; el.className = `recitation-feedback ${type || ''}`; }
  function showSession() { $('recitationSession').hidden = false; $('recitationSessionSurah').textContent = $('recitationSurahSelect').selectedOptions[0]?.textContent || 'السورة'; $('recitationSessionLabel').textContent = state.mode === 'quiz' ? 'اختبار الحفظ' : 'جلسة التسميع'; renderVerse(); }
  async function start() {
    const btn = $('recitationStartBtn'); state.surahNumber = Number($('recitationSurahSelect').value); btn.disabled = true; btn.textContent = 'جارٍ تجهيز الآيات...';
    try { state.ayahs = await loadSurah(state.surahNumber); state.ayahIndex = 0; state.wordIndex = 0; state.wrongWords = {}; state.lastWrong = ''; showSession(); setFeedback(state.mode === 'quiz' ? 'اختر سؤالًا من الأسفل أو ابدأ بالآية الحالية.' : 'اضغط «استمع لي» ثم اقرأ من حفظك.', ''); }
    catch (error) { setFeedback(error.message === 'offline' ? 'هذه السورة غير موجودة في التخزين المحلي. نزّل صفحات القرآن أولًا أو اتصل بالإنترنت مرة واحدة.' : 'تعذر تجهيز السورة. حاول مرة أخرى.', 'warn'); }
    finally { btn.disabled = false; btn.innerHTML = 'ابدأ التسميع <span>←</span>'; }
  }
  function recognitionSupported() { return window.SpeechRecognition || window.webkitSpeechRecognition; }
  function startListening() {
    if (!state.ayahs.length) { setFeedback('ابدأ جلسة واختر سورة أولًا قبل تشغيل الاستماع.', 'warn'); return; }
    const Recognition = recognitionSupported();
    if (!Recognition) { setFeedback('التعرف الصوتي غير متاح في هذا المتصفح. يمكنك استخدام الاختبارات النصية بدلًا منه.', 'warn'); return; }
    if (state.listening) { stopListening(); return; }
    const recognition = new Recognition(); state.recognition = recognition; state.listening = true; state.lastWrong = '';
    recognition.lang = 'ar-SA'; recognition.continuous = true; recognition.interimResults = false; recognition.maxAlternatives = 5;
    $('recitationListenBtn').textContent = '■ إيقاف الاستماع'; setFeedback('أستمع إليك… اقرأ بهدوء من حفظك.', 'good');
    recognition.onresult = event => {
      for (let i = event.resultIndex; i < event.results.length; i++) {
        // Interim results are unstable and often repeated by Web Speech. Compare only final chunks.
        if (!event.results[i].isFinal) continue;
        const result = event.results[i];
        let best = result[0]?.transcript || '';
        let bestScore = -Infinity;
        for (let alternative = 0; alternative < result.length; alternative += 1) {
          const candidate = result[alternative]?.transcript || '';
          const score = transcriptAlignmentScore(words(candidate));
          if (score > bestScore) { bestScore = score; best = candidate; }
        }
        const normalizedTranscript = normalize(best);
        const now = Date.now();
        if (!normalizedTranscript || (normalizedTranscript === state.lastFinalTranscript && now - state.lastFinalAt < 1800)) continue;
        state.lastFinalTranscript = normalizedTranscript;
        state.lastFinalAt = now;
        processSpeech(words(best));
      }
    };
    recognition.onerror = event => {
      const error = event.error || 'unknown';
      console.warn('[Tahfiz] SpeechRecognition error:', error);
      if (error === 'not-allowed') {
        stopListening();
        setFeedback('لم يُسمح للتعرف الصوتي باستخدام الميكروفون. فعّل إذن الميكروفون للتطبيق ثم أعد المحاولة.', 'warn');
      } else if (error === 'service-not-allowed') {
        stopListening();
        setFeedback('خدمة التعرف الصوتي غير مسموحة على هذا الجهاز. فعّل خدمة الكلام أو جرّب محركًا عربيًا مثبتًا.', 'warn');
      } else if (error === 'audio-capture') {
        stopListening();
        setFeedback('تعذر فتح الميكروفون. أغلق أي تطبيق يستخدمه، ثم أعد المحاولة.', 'warn');
      } else if (error === 'network') {
        setFeedback('تعذر تشغيل خدمة التعرف الصوتي. قد يحتاج محرك الكلام إلى اتصال أو حزمة عربية غير متوفرة.', 'warn');
      } else if (error !== 'no-speech' && error !== 'aborted') {
        setFeedback(`تعذر التقاط الصوت (${error}). تحقق من الميكروفون ثم أعد المحاولة.`, 'warn');
      }
    };
    recognition.onend = () => {
      if (!state.listening || state.recognition !== recognition) return;
      clearTimeout(state.restartTimer);
      state.restartTimer = setTimeout(() => {
        if (!state.listening || state.recognition !== recognition) return;
        try { recognition.start(); } catch (_) { /* browser may still be closing the session */ }
      }, 180);
    };
    try {
      recognition.start();
    } catch (_) {
      state.listening = false;
      state.recognition = null;
      $('recitationListenBtn').textContent = '● استمع لي';
      setFeedback('تعذر بدء التعرف الصوتي. أغلق أي جلسة استماع أخرى ثم أعد المحاولة.', 'warn');
    }
  }
  function stopListening() {
    state.listening = false;
    clearTimeout(state.restartTimer);
    state.restartTimer = null;
    if (state.recognition) { state.recognition.onend = null; try { state.recognition.stop(); } catch (_) {} }
    state.recognition = null;
    const button = $('recitationListenBtn'); if (button) button.textContent = '● استمع لي';
  }
  function transcriptAlignmentScore(spoken) {
    if (!spoken.length || !state.ayahs[state.ayahIndex]) return -100;
    const expected = tokensForCurrent();
    const chunk = bestChunk(spoken, expected, state.wordIndex);
    return chunk.score - (chunk.offset * 0.08);
  }
  function recordMistake(index, expected, heard, kind = 'mismatch') {
    const key = `${state.ayahIndex}:${index}:${heard}:${kind}`;
    if (state.lastWrong === key) return;
    state.lastWrong = key;
    saveError({surah:state.surahNumber, ayah:state.ayahs[state.ayahIndex].number, expected, heard, kind, createdAt:Date.now()});
    if (!state.wrongWords[state.ayahIndex]) state.wrongWords[state.ayahIndex] = new Set();
    state.wrongWords[state.ayahIndex].add(index);
    const node = document.querySelector(`[data-word="${index}"]`);
    if (node) { node.textContent = escapeHtml(expected); node.classList.add('wrong','revealed'); }
  }
  function processSpeech(spoken) {
    if (!spoken.length || !state.ayahs[state.ayahIndex]) return;
    let remaining = spoken.slice();
    while (remaining.length && state.ayahs[state.ayahIndex]) {
      const expected = tokensForCurrent();
      if (state.wordIndex >= expected.length) { nextAyah(); continue; }
      const chunk = bestChunk(remaining, expected, state.wordIndex);
      // Do not punish a low-confidence Web Speech guess. It is common for
      // Arabic engines to emit a transient or unrelated word between chunks.
      if (chunk.score < 0.70) {
        const directScore = wordSimilarity(remaining[0], expected[state.wordIndex]);
        if (directScore >= 0.35) {
          const target = expected[state.wordIndex];
          recordMistake(state.wordIndex, target, remaining[0]);
          const lengthChanged = normalize(remaining[0]).length !== normalize(target).length;
          state.wordIndex += 1;
          remaining = remaining.slice(1);
          renderVerse();
          setFeedback(lengthChanged ? `تنبيه: تحقق من حرف المد في «${target}».` : `تنبيه: راجع كلمة «${target}».`, 'warn');
        }
        break;
      }
      const heard = remaining.slice(0, chunk.spokenCount).join(' ');
      if (chunk.offset > 0) {
        const skipped = expected.slice(state.wordIndex, state.wordIndex + chunk.offset);
        skipped.forEach((missing, offset) => recordMistake(state.wordIndex + offset, missing, heard, 'skipped'));
        state.wordIndex += chunk.offset;
        setFeedback(`تنبيه: تم تجاوز ${arabicDigits(skipped.length)} كلمة؛ راجع الموضع المعلّم.`, 'warn');
      }
      state.wordIndex += chunk.expectedCount;
      state.lastWrong = '';
      remaining = remaining.slice(chunk.spokenCount);
      renderVerse();
      if (state.wordIndex >= expected.length) {
        nextAyah();
      } else {
        setFeedback('صحيح — واصل القراءة.', 'good');
      }
    }
  }
  function repeatAyah() {
    if (!state.ayahs.length) { setFeedback('ابدأ جلسة واختر سورة أولًا لتكرار الآية.', 'warn'); return; }
    const restartRecognition = state.listening;
    stopListening();
    state.wordIndex = 0;
    delete state.wrongWords[state.ayahIndex];
    state.lastWrong = '';
    renderVerse();
    setFeedback(`أعيدت الآية ${arabicDigits(state.ayahIndex + 1)}؛ ابدأ التسميع من جديد.`, 'good');
    if (restartRecognition) setTimeout(() => { if (!state.listening) startListening(); }, 120);
  }
  function nextAyah() { if (state.ayahIndex >= state.ayahs.length - 1) { stopListening(); setFeedback('اكتمل التسميع — بارك الله في حفظك.', 'good'); if ($('recitationCurrentWord')) $('recitationCurrentWord').textContent = 'انتهت السورة تلقائيًا'; return; } state.ayahIndex += 1; state.wordIndex = 0; state.lastWrong = ''; renderVerse(); }
  function quiz(type) { if (!state.ayahs.length) { setFeedback('ابدأ جلسة واختر سورة أولًا لتفعيل الاختبار.', 'warn'); return; } const current = state.ayahs[state.quizAyah % state.ayahs.length]; const previous = state.ayahs[(state.quizAyah - 1 + state.ayahs.length) % state.ayahs.length]; const next = state.ayahs[(state.quizAyah + 1) % state.ayahs.length]; const area = $('recitationQuizArea'); area.hidden = false; let prompt = '', answer = '';
    if (type === 'next') { prompt = `ما الآية التالية للآية ${arabicDigits(current.number)}؟`; answer = next.text; } else if (type === 'previous') { prompt = `ما الآية السابقة للآية ${arabicDigits(current.number)}؟`; answer = previous.text; } else if (type === 'missing') { const list = displayWords(current.text); const hidden = list[Math.floor(list.length / 2)]; prompt = `أكمل الآية ${arabicDigits(current.number)}: ${escapeHtml(current.text).replace(escapeHtml(hidden), 'ـــــــ')}`; answer = `الكلمة الناقصة: ${hidden}`; } else { prompt = `هذه الآية في سورة ${escapeHtml($('recitationSessionSurah').textContent)} — الآية ${arabicDigits(current.number)}`; answer = current.text; }
    area.innerHTML = `<div>${prompt}</div><button type="button" data-recitation-reveal>إظهار الإجابة</button><div class="recitation-quiz-answer" hidden>${escapeHtml(answer)}</div>`; area.querySelector('[data-recitation-reveal]').onclick = e => { e.currentTarget.nextElementSibling.hidden = false; e.currentTarget.disabled = true; }; state.quizAyah += 1;
  }
  async function mount() { if (state.ready) return; const mountPoint = $('recitationMount'); if (!mountPoint) return; try { const response = await fetch('features/tahfiz.html', { cache:'no-cache' }); if (!response.ok) throw new Error('fragment'); mountPoint.innerHTML = await response.text(); const link = document.createElement('link'); link.rel = 'stylesheet'; link.href = 'features/tahfiz.css'; document.head.appendChild(link); } catch (_) { mountPoint.innerHTML = '<div class="empty-state"><div class="empty-state-title">تعذر تحميل قسم التحفيظ</div><div class="empty-state-desc">أعد فتح التطبيق لتحديث ملف القسم.</div></div>'; return; }
    state.ready = true; pickSurahs(); updateErrorCount(); $('recitationStartBtn').onclick = start; $('recitationListenBtn').onclick = startListening; $('recitationRepeatBtn').onclick = repeatAyah; $('recitationStopBtn').onclick = () => { stopListening(); $('recitationSession').hidden = true; }; document.querySelectorAll('[data-recitation-mode]').forEach(button => button.onclick = () => { state.mode = button.dataset.recitationMode; document.querySelectorAll('[data-recitation-mode]').forEach(item => item.classList.toggle('active', item === button)); }); document.querySelectorAll('[data-recitation-action="errors"]').forEach(button => button.onclick = () => setFeedback(`لديك ${arabicDigits(storedErrors().length)} موضعًا محفوظًا. افتح «أخطائي» من هذه الصفحة بعد كل جلسة لمراجعتها.`, '')); document.querySelectorAll('[data-recitation-action="review"]').forEach(button => button.onclick = () => setFeedback('خطة اليوم تقترح البدء بالمواضع التي أخطأت فيها مؤخرًا، ثم مراجعة الجديد.', '')); document.querySelectorAll('[data-recitation-quiz]').forEach(button => button.onclick = () => quiz(button.dataset.recitationQuiz)); }
  window.QuranRecitation = { mount, refresh: () => { if (state.ready) { pickSurahs(); updateErrorCount(); } } };
})();
