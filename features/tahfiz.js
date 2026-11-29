(function () {
  'use strict';
  const state = { ready:false, mode:'recite', surahNumber:1, ayahs:[], ayahIndex:0, listening:false, plugin:null, listeners:[], restartTimer:null };
  const $ = id => document.getElementById(id);
  const arabicDigits = n => String(n).replace(/\d/g, d => '٠١٢٣٤٥٦٧٨٩'[d]);
  const displayWords = text => String(text || '').replace(/[؛،؟,.!؟:\-()[\]{}«»]/g, ' ').replace(/\s+/g, ' ').trim().split(' ').filter(Boolean);
  function escapeHtml(value) { return String(value ?? '').replace(/[&<>"']/g, c => ({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c])); }
  function setFeedback(text, type) { const el = $('recitationFeedback'); if (!el) return; el.textContent = text; el.className = `recitation-feedback ${type || ''}`; }
  function tokensForCurrent() { return displayWords(state.ayahs[state.ayahIndex]?.text || ''); }
  function renderVerse() {
    const verse = $('recitationVerse'); if (!verse) return;
    const current = state.ayahs[state.ayahIndex];
    verse.innerHTML = state.ayahs.map((ayah, index) => `<div class="recitation-page-ayah ${index === state.ayahIndex ? 'active' : ''}"><span class="recitation-ayah-number">${arabicDigits(ayah.number)}</span><span class="recitation-ayah-text">${escapeHtml(ayah.text)}</span></div>`).join('');
    const total = state.ayahs.reduce((n, ayah) => n + displayWords(ayah.text).length, 0) || 1;
    const percent = Math.round((state.ayahIndex / Math.max(1, state.ayahs.length - 1)) * 100);
    if ($('recitationCurrentWord')) $('recitationCurrentWord').textContent = current ? `الآية ${arabicDigits(current.number)} — يظهر هنا ما سمعه النموذج أثناء القراءة` : 'ابدأ الاستماع لعرض ما سمعه النموذج';
    if ($('recitationProgress')) $('recitationProgress').textContent = `${arabicDigits(Math.max(0, percent))}٪`;
    if ($('recitationProgressBar')) $('recitationProgressBar').style.width = `${Math.max(0, percent)}%`;
    void total;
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
  function showSession() { $('recitationSession').hidden = false; $('recitationSessionSurah').textContent = $('recitationSurahSelect').selectedOptions[0]?.textContent || 'السورة'; $('recitationSessionLabel').textContent = 'جلسة عرض التلاوة'; renderVerse(); }
  async function start() {
    const btn = $('recitationStartBtn'); state.surahNumber = Number($('recitationSurahSelect').value); btn.disabled = true; btn.textContent = 'جارٍ تجهيز الآيات...';
    try { state.ayahs = await loadSurah(state.surahNumber); state.ayahIndex = 0; showSession(); setFeedback('اضغط «استمع لي» لبدء محرك Quran Lab.', ''); }
    catch (error) { setFeedback(error.message === 'offline' ? 'هذه السورة غير موجودة في التخزين المحلي. نزّل صفحات القرآن أولًا أو اتصل بالإنترنت مرة واحدة.' : 'تعذر تجهيز السورة. حاول مرة أخرى.', 'warn'); }
    finally { btn.disabled = false; btn.innerHTML = 'ابدأ التسميع <span>←</span>'; }
  }
  function removeListeners() { state.listeners.forEach(listener => listener?.remove?.()); state.listeners = []; }
  async function startListening() {
    if (!state.ayahs.length) { setFeedback('ابدأ جلسة واختر سورة أولًا قبل تشغيل الاستماع.', 'warn'); return; }
    if (state.listening) { stopListening(); return; }
    const plugin = window.Capacitor?.Plugins?.QuranLab;
    if (!plugin) { setFeedback('Quran Lab متاح داخل نسخة Android فقط.', 'warn'); return; }
    state.plugin = plugin;
    try {
      state.listeners.push(await plugin.addListener('chunk', event => { if (event?.text) setFeedback(`ما سمعه النموذج: ${event.text}`, 'good'); }));
      state.listeners.push(await plugin.addListener('error', event => { state.listening = false; removeListeners(); $('recitationListenBtn').textContent = '● استمع لي'; setFeedback(event?.fix ? `${event.message} — ${event.fix}` : (event?.message || 'تعذر تشغيل Quran Lab.'), 'warn'); }));
      state.listeners.push(await plugin.addListener('ended', () => { state.listening = false; removeListeners(); $('recitationListenBtn').textContent = '● استمع لي'; }));
      await plugin.start(); state.listening = true; $('recitationListenBtn').textContent = '■ إيقاف الاستماع'; setFeedback('Quran Lab يستمع إليك ويعرض ما سمعه فقط. قد يحتاج أول تشغيل إلى تنزيل النموذج.', 'good');
    } catch (error) { state.listening = false; removeListeners(); $('recitationListenBtn').textContent = '● استمع لي'; setFeedback(error?.message || 'تعذر بدء Quran Lab. تحقق من الاتصال وإذن الميكروفون.', 'warn'); }
  }
  function stopListening() { state.listening = false; clearTimeout(state.restartTimer); state.restartTimer = null; removeListeners(); const plugin = state.plugin || window.Capacitor?.Plugins?.QuranLab; if (plugin) plugin.stop().catch(() => {}); state.plugin = null; const button = $('recitationListenBtn'); if (button) button.textContent = '● استمع لي'; }
  function repeatAyah() { if (!state.ayahs.length) { setFeedback('ابدأ جلسة واختر سورة أولًا.', 'warn'); return; } stopListening(); renderVerse(); setFeedback(`أعيد عرض الآية ${arabicDigits(state.ayahIndex + 1)}.`, 'good'); }
  function quiz(type) { if (!state.ayahs.length) { setFeedback('ابدأ جلسة واختر سورة أولًا لتفعيل الاختبار.', 'warn'); return; } const index = state.ayahIndex; const current = state.ayahs[index]; const previous = state.ayahs[(index - 1 + state.ayahs.length) % state.ayahs.length]; const next = state.ayahs[(index + 1) % state.ayahs.length]; const area = $('recitationQuizArea'); area.hidden = false; let prompt = '', answer = ''; if (type === 'next') { prompt = `ما الآية التالية للآية ${arabicDigits(current.number)}؟`; answer = next.text; } else if (type === 'previous') { prompt = `ما الآية السابقة للآية ${arabicDigits(current.number)}؟`; answer = previous.text; } else if (type === 'missing') { const list = displayWords(current.text); const hidden = list[Math.floor(list.length / 2)]; prompt = `أكمل الآية ${arabicDigits(current.number)}: ${escapeHtml(current.text).replace(escapeHtml(hidden), 'ـــــــ')}`; answer = `الكلمة الناقصة: ${hidden}`; } else { prompt = `هذه الآية في سورة ${escapeHtml($('recitationSessionSurah').textContent)} — الآية ${arabicDigits(current.number)}`; answer = current.text; } area.innerHTML = `<div>${prompt}</div><button type="button" data-recitation-reveal>إظهار الإجابة</button><div class="recitation-quiz-answer" hidden>${escapeHtml(answer)}</div>`; area.querySelector('[data-recitation-reveal]').onclick = e => { e.currentTarget.nextElementSibling.hidden = false; e.currentTarget.disabled = true; }; }
  function pickSurahs() { const select = $('recitationSurahSelect'); if (!select || !Array.isArray(window.surahs)) return; select.innerHTML = window.surahs.map(s => `<option value="${s.n}">${s.n}. ${escapeHtml(typeof window.getSurahName === 'function' ? window.getSurahName(s) : s.name)}</option>`).join(''); select.value = String(state.surahNumber); }
  async function mount() { if (state.ready) return; const mountPoint = $('recitationMount'); if (!mountPoint) return; try { const response = await fetch('features/tahfiz.html', { cache:'no-cache' }); if (!response.ok) throw new Error('fragment'); mountPoint.innerHTML = await response.text(); const link = document.createElement('link'); link.rel = 'stylesheet'; link.href = 'features/tahfiz.css'; document.head.appendChild(link); } catch (_) { mountPoint.innerHTML = '<div class="empty-state"><div class="empty-state-title">تعذر تحميل قسم التحفيظ</div><div class="empty-state-desc">أعد فتح التطبيق لتحديث ملف القسم.</div></div>'; return; }
    state.ready = true; pickSurahs(); $('recitationStartBtn').onclick = start; $('recitationListenBtn').onclick = startListening; $('recitationRepeatBtn').onclick = repeatAyah; $('recitationStopBtn').onclick = () => { stopListening(); $('recitationSession').hidden = true; }; document.querySelectorAll('[data-recitation-mode]').forEach(button => button.onclick = () => { state.mode = button.dataset.recitationMode; document.querySelectorAll('[data-recitation-mode]').forEach(item => item.classList.toggle('active', item === button)); }); document.querySelectorAll('[data-recitation-quiz]').forEach(button => button.onclick = () => quiz(button.dataset.recitationQuiz));
  }
  window.QuranRecitation = { mount, refresh: () => { if (state.ready) pickSurahs(); } };
})();
