(function () {
  'use strict';
  const state = { ready:false, mode:'recite', surahNumber:1, ayahs:[], ayahIndex:0, wordIndex:0, wrongWords:{}, listening:false, recognition:null, nativeMode:false, nativeOnDevice:false, nativeListeners:[], lastWrong:'', lastFinalTranscript:'', lastFinalAt:0, quizAyah:0, restartTimer:null, guard:null };
  const $ = id => document.getElementById(id);
  const arabicDigits = n => String(n).replace(/\d/g, d => '٠١٢٣٤٥٦٧٨٩'[d]);
  const displayWords = text => String(text || '').replace(/[؛،؟,.!؟:\-()[\]{}«»]/g, ' ').replace(/\s+/g, ' ').trim().split(' ').filter(Boolean);
  const words = text => displayWords(text).map(word => window.RecitationGuard ? window.RecitationGuard.stripMarks(word) : word).filter(Boolean);
  function exactTranscriptScore(spoken) {
    const expected = displayWords(state.ayahs[state.ayahIndex]?.text || '').slice(state.wordIndex);
    const heard = displayWords(spoken || '');
    if (!heard.length || !expected.length) return -100;
    let score = 0;
    for (let i = 0; i < Math.min(heard.length, expected.length); i += 1) {
      if (window.RecitationGuard?.normalizeBase(heard[i]) === window.RecitationGuard?.normalizeBase(expected[i])) score += 1;
    }
    return score - Math.max(0, heard.length - expected.length) * 0.25;
  }
  function transcriptAlignmentScore(spoken) { return exactTranscriptScore(displayWords(spoken).join(' ')); }
  const storedErrors = () => { try { return JSON.parse(localStorage.getItem('mq_recitation_errors') || '[]'); } catch (_) { return []; } };
  const saveError = item => { const errors = storedErrors(); const duplicate = errors.find(error => error.surah === item.surah && error.ayah === item.ayah && error.expected === item.expected && error.heard === item.heard && error.kind === item.kind); if (duplicate) { duplicate.lastSeen = item.createdAt; } else errors.unshift({...item, id: Date.now()}); localStorage.setItem('mq_recitation_errors', JSON.stringify(errors.slice(0, 200))); updateErrorCount(); };
  function updateErrorCount() { const el = $('recitationErrorCount'); if (el) el.textContent = arabicDigits(storedErrors().length); }
  function pickSurahs() { const select = $('recitationSurahSelect'); if (!select || !Array.isArray(window.surahs)) return; select.innerHTML = window.surahs.map(s => `<option value="${s.n}">${s.n}. ${escapeHtml(typeof window.getSurahName === 'function' ? window.getSurahName(s) : s.name)}</option>`).join(''); select.value = String(state.surahNumber); }
  function escapeHtml(value) { return String(value ?? '').replace(/[&<>"']/g, c => ({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c])); }
  function tokensForCurrent() { return displayWords(state.ayahs[state.ayahIndex]?.text || ''); }
  function renderVerse() {
    const verse = $('recitationVerse'); if (!verse) return;
    const tokenList = tokensForCurrent();
    const currentPage = state.ayahs[state.ayahIndex]?.page;
    const pageAyahs = state.ayahs.map((ayah, index) => ({ayah, index})).filter(item => item.ayah.page === currentPage);
    verse.innerHTML = pageAyahs.map(({ayah, index: ayahIndex}) => {
      const tokens = displayWords(ayah.text);
      const completed = ayahIndex < state.ayahIndex;
      const current = ayahIndex === state.ayahIndex;
      const wrong = state.wrongWords[ayahIndex];
      const content = tokens.map((token, index) => {
        const revealed = completed || index < state.wordIndex && current || wrong?.has(index);
        const active = current && index === state.wordIndex;
        return `<span class="recitation-token ${revealed ? 'revealed' : ''} ${active ? 'current' : ''} ${wrong?.has(index) ? 'wrong revealed' : ''}" data-ayah="${ayahIndex}" data-word="${index}">${revealed ? escapeHtml(token) : '•••'}</span>`;
      }).join(' ');
      return `<div class="recitation-page-ayah ${current ? 'active' : ''} ${completed ? 'completed' : ''}"><span class="recitation-ayah-number">${arabicDigits(ayah.number)}</span><span class="recitation-ayah-text">${content}</span></div>`;
    }).join('');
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
      if (data?.ayahs) pages.push(...data.ayahs.filter(a => Number(a.surah?.number) === Number(number)).map(a => ({...a, page})));
    }
    if (!pages.length) throw new Error('offline');
    return pages.map(a => ({ number:a.numberInSurah, text:a.text, page:a.page }));
  }
  function setFeedback(text, type) { const el = $('recitationFeedback'); if (!el) return; el.textContent = text; el.className = `recitation-feedback ${type || ''}`; }
  function showSession() { $('recitationSession').hidden = false; $('recitationSessionSurah').textContent = $('recitationSurahSelect').selectedOptions[0]?.textContent || 'السورة'; $('recitationSessionLabel').textContent = state.mode === 'quiz' ? 'اختبار الحفظ' : 'جلسة التسميع'; renderVerse(); }
  async function start() {
    const btn = $('recitationStartBtn'); state.surahNumber = Number($('recitationSurahSelect').value); btn.disabled = true; btn.textContent = 'جارٍ تجهيز الآيات...';
    try { state.ayahs = await loadSurah(state.surahNumber); state.ayahIndex = 0; state.wordIndex = 0; state.wrongWords = {}; state.guard = window.RecitationGuard.create(displayWords(state.ayahs[0]?.text || '')); state.lastWrong = ''; showSession(); setFeedback(state.mode === 'quiz' ? 'اختر سؤالًا من الأسفل أو ابدأ بالآية الحالية.' : 'اضغط «استمع لي» ثم اقرأ من حفظك.', ''); }
    catch (error) { setFeedback(error.message === 'offline' ? 'هذه السورة غير موجودة في التخزين المحلي. نزّل صفحات القرآن أولًا أو اتصل بالإنترنت مرة واحدة.' : 'تعذر تجهيز السورة. حاول مرة أخرى.', 'warn'); }
    finally { btn.disabled = false; btn.innerHTML = 'ابدأ التسميع <span>←</span>'; }
  }
  function recognitionSupported() { return window.SpeechRecognition || window.webkitSpeechRecognition; }
  function nativeSpeechPlugin() { return window.Capacitor?.Plugins?.NativeSpeech || null; }
  function chooseTranscript(transcripts) {
    let best = transcripts?.[0] || '', bestScore = -Infinity;
    for (const candidate of transcripts || []) {
      const score = transcriptAlignmentScore(words(candidate));
      if (score > bestScore) { best = candidate; bestScore = score; }
    }
    return best;
  }
  async function startNativeListening(plugin) {
    try {
      const availability = await plugin.isAvailable();
      if (!availability?.available) return false;
      state.nativeMode = true; state.nativeOnDevice = Boolean(availability.onDevice); state.listening = true; state.lastWrong = '';
      const handle = await plugin.addListener('result', event => {
        const best = chooseTranscript(event.transcripts || []);
        const normalizedTranscript = window.RecitationGuard.normalizeBase(best);
        const now = Date.now();
        if (!normalizedTranscript || (normalizedTranscript === state.lastFinalTranscript && now - state.lastFinalAt < 1800)) return;
        state.lastFinalTranscript = normalizedTranscript; state.lastFinalAt = now;
        processSpeech(best);
        if (state.listening) { clearTimeout(state.restartTimer); state.restartTimer = setTimeout(() => { if (state.listening) plugin.start({language:'ar-SA'}).catch(() => {}); }, 180); }
      });
      state.nativeListeners.push(handle);
      state.nativeListeners.push(await plugin.addListener('error', event => {
        if ([1, 2, 4, 6, 7, 8, 9, 10, 11, 12, 13].includes(Number(event.code))) {
          if (Number(event.code) === 6 || Number(event.code) === 7) return;
          stopListening();
          setFeedback(state.nativeOnDevice ? 'لم أفهم الصوت بوضوح. أعد القراءة من الموضع الحالي.' : 'التعرف المحلي غير متوفر للغة العربية على هذا الجهاز. نزّل حزمة الكلام العربية ثم أعد المحاولة.', 'warn');
        }
      }));
      state.nativeListeners.push(await plugin.addListener('status', event => {
        if (event.status === 'end' && state.listening) {
          clearTimeout(state.restartTimer);
          state.restartTimer = setTimeout(() => { if (state.listening) plugin.start({language:'ar-SA'}).catch(() => {}); }, 220);
        }
      }));
      $('recitationListenBtn').textContent = '■ إيقاف الاستماع';
      setFeedback(state.nativeOnDevice ? 'المستمع المحلي يعمل دون اتصال… اقرأ بسرعة طبيعية.' : 'أستمع إليك عبر خدمة الكلام المتاحة…', 'good');
      await plugin.start({language:'ar-SA'});
      return true;
    } catch (_) {
      state.nativeListeners.forEach(listener => listener?.remove?.()); state.nativeListeners = []; state.nativeMode = false; state.listening = false;
      return false;
    }
  }
  async function startListening() {
    if (!state.ayahs.length) { setFeedback('ابدأ جلسة واختر سورة أولًا قبل تشغيل الاستماع.', 'warn'); return; }
    if (state.listening) { stopListening(); return; }
    const plugin = nativeSpeechPlugin();
    if (plugin && await startNativeListening(plugin)) return;
    const Recognition = recognitionSupported();
    if (!Recognition) { setFeedback('التعرف الصوتي غير متاح على هذا الجهاز. نزّل حزمة الكلام العربية أو استخدم الاختبارات النصية.', 'warn'); return; }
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
        const normalizedTranscript = window.RecitationGuard.normalizeBase(best);
        const now = Date.now();
        if (!normalizedTranscript || (normalizedTranscript === state.lastFinalTranscript && now - state.lastFinalAt < 1800)) continue;
        state.lastFinalTranscript = normalizedTranscript;
        state.lastFinalAt = now;
        processSpeech(best);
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
    if (state.nativeMode) {
      const plugin = nativeSpeechPlugin();
      state.nativeListeners.forEach(listener => listener?.remove?.());
      state.nativeListeners = [];
      state.nativeMode = false;
      if (plugin) plugin.stop().catch(() => {});
    }
    if (state.recognition) { state.recognition.onend = null; try { state.recognition.stop(); } catch (_) {} }
    state.recognition = null;
    const button = $('recitationListenBtn'); if (button) button.textContent = '● استمع لي';
  }
  function recordMistake(index, expected, heard, kind = 'mismatch') {
    const key = `${state.ayahIndex}:${index}:${heard}:${kind}`;
    if (state.lastWrong === key) return;
    state.lastWrong = key;
    saveError({surah:state.surahNumber, ayah:state.ayahs[state.ayahIndex].number, expected, heard, kind, createdAt:Date.now()});
    if (!state.wrongWords[state.ayahIndex]) state.wrongWords[state.ayahIndex] = new Set();
    state.wrongWords[state.ayahIndex].add(index);
    const node = document.querySelector(`[data-ayah="${state.ayahIndex}"][data-word="${index}"]`);
    if (node) { node.textContent = escapeHtml(expected); node.classList.add('wrong','revealed'); }
  }
  function processSpeech(transcript) {
    if (!transcript || !state.ayahs[state.ayahIndex] || !state.guard) return;
    const result = state.guard.consume(transcript, state.wordIndex);
    if (result.ignored) return;
    for (const event of result.events) {
      if (event.kind === 'exact' || event.kind === 'unvocalized') {
        state.wordIndex = event.index + 1;
        if (event.kind === 'unvocalized') {
          recordMistake(event.index, event.expected, event.heard, 'diacritic-unverified');
          setFeedback(`الكلمة صحيحة حرفياً، لكن التشكيل غير موجود في ناتج التعرف: «${event.expected}».`, 'warn');
        } else setFeedback('صحيح — واصل القراءة.', 'good');
      } else if (event.kind === 'diacritic-mismatch') {
        state.wordIndex = event.index + 1;
        recordMistake(event.index, event.expected, event.heard, 'diacritic-mismatch');
        setFeedback(`تنبيه تشكيل: نُطق «${event.heard}» بينما المرجع «${event.expected}».`, 'warn');
      } else if (event.kind === 'missing') {
        recordMistake(event.index, event.expected, event.heard, 'missing');
        setFeedback(`نقص: لم تُسمع كلمة «${event.expected}».`, 'warn');
      } else if (event.kind === 'mismatch') {
        state.wordIndex = event.index + 1;
        recordMistake(event.index, event.expected, event.heard, 'mismatch');
        setFeedback(`خطأ: سُمعت «${event.heard}» والمتوقع «${event.expected}». لم يُجرَ تصحيح تلقائي.`, 'warn');
      }
    }
    state.wordIndex = Math.max(state.wordIndex, result.cursor);
    renderVerse();
    if (state.wordIndex >= displayWords(state.ayahs[state.ayahIndex].text).length) nextAyah();
  }
  function repeatAyah() {
    if (!state.ayahs.length) { setFeedback('ابدأ جلسة واختر سورة أولًا لتكرار الآية.', 'warn'); return; }
    const restartRecognition = state.listening;
    stopListening();
    state.wordIndex = 0;
    state.guard = window.RecitationGuard.create(displayWords(state.ayahs[state.ayahIndex]?.text || ''));
    delete state.wrongWords[state.ayahIndex];
    state.lastWrong = '';
    renderVerse();
    setFeedback(`أعيدت الآية ${arabicDigits(state.ayahIndex + 1)}؛ ابدأ التسميع من جديد.`, 'good');
    if (restartRecognition) setTimeout(() => { if (!state.listening) startListening(); }, 120);
  }
  function nextAyah() { if (state.ayahIndex >= state.ayahs.length - 1) { stopListening(); setFeedback('اكتمل التسميع — بارك الله في حفظك.', 'good'); if ($('recitationCurrentWord')) $('recitationCurrentWord').textContent = 'انتهت السورة تلقائيًا'; return; } state.ayahIndex += 1; state.wordIndex = 0; state.guard = window.RecitationGuard.create(displayWords(state.ayahs[state.ayahIndex]?.text || '')); state.lastWrong = ''; renderVerse(); }
  function quiz(type) { if (!state.ayahs.length) { setFeedback('ابدأ جلسة واختر سورة أولًا لتفعيل الاختبار.', 'warn'); return; } const current = state.ayahs[state.quizAyah % state.ayahs.length]; const previous = state.ayahs[(state.quizAyah - 1 + state.ayahs.length) % state.ayahs.length]; const next = state.ayahs[(state.quizAyah + 1) % state.ayahs.length]; const area = $('recitationQuizArea'); area.hidden = false; let prompt = '', answer = '';
    if (type === 'next') { prompt = `ما الآية التالية للآية ${arabicDigits(current.number)}؟`; answer = next.text; } else if (type === 'previous') { prompt = `ما الآية السابقة للآية ${arabicDigits(current.number)}؟`; answer = previous.text; } else if (type === 'missing') { const list = displayWords(current.text); const hidden = list[Math.floor(list.length / 2)]; prompt = `أكمل الآية ${arabicDigits(current.number)}: ${escapeHtml(current.text).replace(escapeHtml(hidden), 'ـــــــ')}`; answer = `الكلمة الناقصة: ${hidden}`; } else { prompt = `هذه الآية في سورة ${escapeHtml($('recitationSessionSurah').textContent)} — الآية ${arabicDigits(current.number)}`; answer = current.text; }
    area.innerHTML = `<div>${prompt}</div><button type="button" data-recitation-reveal>إظهار الإجابة</button><div class="recitation-quiz-answer" hidden>${escapeHtml(answer)}</div>`; area.querySelector('[data-recitation-reveal]').onclick = e => { e.currentTarget.nextElementSibling.hidden = false; e.currentTarget.disabled = true; }; state.quizAyah += 1;
  }
  async function mount() { if (state.ready) return; const mountPoint = $('recitationMount'); if (!mountPoint) return; try { const response = await fetch('features/tahfiz.html', { cache:'no-cache' }); if (!response.ok) throw new Error('fragment'); mountPoint.innerHTML = await response.text(); const link = document.createElement('link'); link.rel = 'stylesheet'; link.href = 'features/tahfiz.css'; document.head.appendChild(link); } catch (_) { mountPoint.innerHTML = '<div class="empty-state"><div class="empty-state-title">تعذر تحميل قسم التحفيظ</div><div class="empty-state-desc">أعد فتح التطبيق لتحديث ملف القسم.</div></div>'; return; }
    state.ready = true; pickSurahs(); updateErrorCount(); $('recitationStartBtn').onclick = start; $('recitationListenBtn').onclick = startListening; $('recitationRepeatBtn').onclick = repeatAyah; $('recitationStopBtn').onclick = () => { stopListening(); $('recitationSession').hidden = true; }; document.querySelectorAll('[data-recitation-mode]').forEach(button => button.onclick = () => { state.mode = button.dataset.recitationMode; document.querySelectorAll('[data-recitation-mode]').forEach(item => item.classList.toggle('active', item === button)); }); document.querySelectorAll('[data-recitation-action="errors"]').forEach(button => button.onclick = () => setFeedback(`لديك ${arabicDigits(storedErrors().length)} موضعًا محفوظًا. افتح «أخطائي» من هذه الصفحة بعد كل جلسة لمراجعتها.`, '')); document.querySelectorAll('[data-recitation-action="review"]').forEach(button => button.onclick = () => setFeedback('خطة اليوم تقترح البدء بالمواضع التي أخطأت فيها مؤخرًا، ثم مراجعة الجديد.', '')); document.querySelectorAll('[data-recitation-quiz]').forEach(button => button.onclick = () => quiz(button.dataset.recitationQuiz)); }
  window.QuranRecitation = { mount, refresh: () => { if (state.ready) { pickSurahs(); updateErrorCount(); } } };
})();
