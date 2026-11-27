(function () {
  'use strict';
  const state = { ready:false, mode:'recite', surahNumber:1, ayahs:[], ayahIndex:0, wordIndex:0, listening:false, recognition:null, lastWrong:'', quizAyah:0, restartTimer:null };
  const $ = id => document.getElementById(id);
  const arabicDigits = n => String(n).replace(/\d/g, d => '٠١٢٣٤٥٦٧٨٩'[d]);
  const normalize = value => String(value || '').replace(/[ًٌٍَُِّْـٰٓٱ]/g, '').replace(/[إأآا]/g, 'ا').replace(/ى/g, 'ي').replace(/ة/g, 'ه').replace(/ؤ/g, 'و').replace(/ئ/g, 'ي').replace(/[؛،؟,.!؟:\-()[\]{}«»]/g, ' ').replace(/\s+/g, ' ').trim();
  const words = text => normalize(text).split(' ').filter(Boolean);
  const storedErrors = () => { try { return JSON.parse(localStorage.getItem('mq_recitation_errors') || '[]'); } catch (_) { return []; } };
  const saveError = item => { const errors = storedErrors(); errors.unshift({...item, id: Date.now()}); localStorage.setItem('mq_recitation_errors', JSON.stringify(errors.slice(0, 200))); updateErrorCount(); };
  function updateErrorCount() { const el = $('recitationErrorCount'); if (el) el.textContent = arabicDigits(storedErrors().length); }
  function pickSurahs() { const select = $('recitationSurahSelect'); if (!select || !Array.isArray(window.surahs)) return; select.innerHTML = window.surahs.map(s => `<option value="${s.n}">${s.n}. ${escapeHtml(typeof window.getSurahName === 'function' ? window.getSurahName(s) : s.name)}</option>`).join(''); select.value = String(state.surahNumber); }
  function escapeHtml(value) { return String(value ?? '').replace(/[&<>"']/g, c => ({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c])); }
  function tokensForCurrent() { return words(state.ayahs[state.ayahIndex]?.text || ''); }
  function renderVerse() {
    const verse = $('recitationVerse'); if (!verse) return;
    const tokenList = tokensForCurrent();
    verse.innerHTML = tokenList.map((token, index) => `<span class="recitation-token ${index < state.wordIndex ? 'revealed' : ''} ${index === state.wordIndex ? 'current' : ''}" data-word="${index}">${index < state.wordIndex ? escapeHtml(token) : '•••'}</span>`).join(' ');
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
    try { state.ayahs = await loadSurah(state.surahNumber); state.ayahIndex = 0; state.wordIndex = 0; state.lastWrong = ''; showSession(); setFeedback(state.mode === 'quiz' ? 'اختر سؤالًا من الأسفل أو ابدأ بالآية الحالية.' : 'اضغط «استمع لي» ثم اقرأ من حفظك.', ''); }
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
    recognition.lang = 'ar-SA'; recognition.continuous = true; recognition.interimResults = true; recognition.maxAlternatives = 1;
    $('recitationListenBtn').textContent = '■ إيقاف الاستماع'; setFeedback('أستمع إليك… اقرأ بهدوء من حفظك.', 'good');
    recognition.onresult = event => {
      for (let i = event.resultIndex; i < event.results.length; i++) {
        // Interim results are unstable and often repeated by Web Speech. Compare only final chunks.
        if (!event.results[i].isFinal) continue;
        processSpeech(words(event.results[i][0].transcript));
      }
    };
    recognition.onerror = event => {
      if (event.error === 'not-allowed' || event.error === 'service-not-allowed' || event.error === 'audio-capture') {
        stopListening();
        setFeedback('تعذر الوصول إلى الميكروفون. اسمح بإذن الميكروفون ثم أعد المحاولة.', 'warn');
      } else if (event.error !== 'no-speech' && event.error !== 'aborted') {
        setFeedback('تعذر التقاط الصوت. تحقق من الميكروفون ثم أعد المحاولة.', 'warn');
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
    try { recognition.start(); } catch (_) { state.listening = false; state.recognition = null; }
  }
  function stopListening() {
    state.listening = false;
    clearTimeout(state.restartTimer);
    state.restartTimer = null;
    if (state.recognition) { state.recognition.onend = null; try { state.recognition.stop(); } catch (_) {} }
    state.recognition = null;
    const button = $('recitationListenBtn'); if (button) button.textContent = '● استمع لي';
  }
  function processSpeech(spoken) {
    if (!spoken.length || !state.ayahs[state.ayahIndex]) return;
    for (const token of spoken) {
      if (!state.ayahs[state.ayahIndex]) break;
      const expected = tokensForCurrent();
      if (state.wordIndex >= expected.length) break;
      const target = expected[state.wordIndex];
      if (normalize(token) === normalize(target)) {
        state.wordIndex += 1;
        state.lastWrong = '';
        renderVerse();
        setFeedback('صحيح — واصل القراءة.', 'good');
        if (state.wordIndex >= expected.length) { nextAyah(); break; }
      } else {
        const key = `${state.ayahIndex}:${state.wordIndex}:${token}`;
        if (state.lastWrong !== key) {
          state.lastWrong = key;
          saveError({surah:state.surahNumber, ayah:state.ayahs[state.ayahIndex].number, expected:target, heard:token, createdAt:Date.now()});
          setFeedback(`تنبيه: توقعت «${target}» وسمعت «${token}». أعد الموضع بهدوء.`, 'warn');
          const node = document.querySelector(`[data-word="${state.wordIndex}"]`);
          if (node) { node.textContent = escapeHtml(target); node.classList.add('wrong','revealed'); }
        }
        // Do not consume later words from a chunk after a mismatch.
        break;
      }
    }
  }
  function nextAyah() { if (state.ayahIndex >= state.ayahs.length - 1) { stopListening(); setFeedback('اكتمل التسميع — بارك الله في حفظك.', 'good'); if ($('recitationCurrentWord')) $('recitationCurrentWord').textContent = 'انتهت السورة تلقائيًا'; return; } state.ayahIndex += 1; state.wordIndex = 0; renderVerse(); }
  function quiz(type) { if (!state.ayahs.length) { setFeedback('ابدأ جلسة واختر سورة أولًا لتفعيل الاختبار.', 'warn'); return; } const current = state.ayahs[state.quizAyah % state.ayahs.length]; const previous = state.ayahs[(state.quizAyah - 1 + state.ayahs.length) % state.ayahs.length]; const next = state.ayahs[(state.quizAyah + 1) % state.ayahs.length]; const area = $('recitationQuizArea'); area.hidden = false; let prompt = '', answer = '';
    if (type === 'next') { prompt = `ما الآية التالية للآية ${arabicDigits(current.number)}؟`; answer = next.text; } else if (type === 'previous') { prompt = `ما الآية السابقة للآية ${arabicDigits(current.number)}؟`; answer = previous.text; } else if (type === 'missing') { const list = words(current.text); const hidden = list[Math.floor(list.length / 2)]; prompt = `أكمل الآية ${arabicDigits(current.number)}: ${escapeHtml(current.text).replace(escapeHtml(hidden), 'ـــــــ')}`; answer = `الكلمة الناقصة: ${hidden}`; } else { prompt = `هذه الآية في سورة ${escapeHtml($('recitationSessionSurah').textContent)} — الآية ${arabicDigits(current.number)}`; answer = current.text; }
    area.innerHTML = `<div>${prompt}</div><button type="button" data-recitation-reveal>إظهار الإجابة</button><div class="recitation-quiz-answer" hidden>${escapeHtml(answer)}</div>`; area.querySelector('[data-recitation-reveal]').onclick = e => { e.currentTarget.nextElementSibling.hidden = false; e.currentTarget.disabled = true; }; state.quizAyah += 1;
  }
  async function mount() { if (state.ready) return; const mountPoint = $('recitationMount'); if (!mountPoint) return; try { const response = await fetch('features/misbar.html', { cache:'no-cache' }); if (!response.ok) throw new Error('fragment'); mountPoint.innerHTML = await response.text(); const link = document.createElement('link'); link.rel = 'stylesheet'; link.href = 'features/misbar.css'; document.head.appendChild(link); } catch (_) { mountPoint.innerHTML = '<div class="empty-state"><div class="empty-state-title">تعذر تحميل قسم التسميع الذكي</div><div class="empty-state-desc">أعد فتح التطبيق لتحديث ملف القسم.</div></div>'; return; }
    state.ready = true; pickSurahs(); updateErrorCount(); $('recitationStartBtn').onclick = start; $('recitationListenBtn').onclick = startListening; $('recitationStopBtn').onclick = () => { stopListening(); $('recitationSession').hidden = true; }; document.querySelectorAll('[data-recitation-mode]').forEach(button => button.onclick = () => { state.mode = button.dataset.recitationMode; document.querySelectorAll('[data-recitation-mode]').forEach(item => item.classList.toggle('active', item === button)); }); document.querySelectorAll('[data-recitation-action="errors"]').forEach(button => button.onclick = () => setFeedback(`لديك ${arabicDigits(storedErrors().length)} موضعًا محفوظًا. افتح «أخطائي» من هذه الصفحة بعد كل جلسة لمراجعتها.`, '')); document.querySelectorAll('[data-recitation-action="review"]').forEach(button => button.onclick = () => setFeedback('خطة اليوم تقترح البدء بالمواضع التي أخطأت فيها مؤخرًا، ثم مراجعة الجديد.', '')); document.querySelectorAll('[data-recitation-quiz]').forEach(button => button.onclick = () => quiz(button.dataset.recitationQuiz)); }
  window.QuranRecitation = { mount, refresh: () => { if (state.ready) { pickSurahs(); updateErrorCount(); } } };
  window.addEventListener('load', () => { if (document.getElementById('recitationPage')) mount(); });
})();
