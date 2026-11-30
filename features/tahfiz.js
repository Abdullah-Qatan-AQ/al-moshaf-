(function () {
  'use strict';
  const REVIEW_KEY = 'quranlab_tahfiz_reviews_v1';
  const state = { ready:false, mode:'memorize', surahNumber:1, ayahs:[], ayahIndex:0, listening:false, plugin:null, listeners:[], revealed:false, tajweed:false };
  const $ = id => document.getElementById(id);
  const arabicDigits = n => String(n).replace(/\d/g, d => '٠١٢٣٤٥٦٧٨٩'[d]);
  const words = text => String(text || '').replace(/[؛،؟,.!؟:\-()[\]{}«»]/g, ' ').replace(/\s+/g, ' ').trim().split(' ').filter(Boolean);
  const escapeHtml = value => String(value ?? '').replace(/[&<>"']/g, c => ({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c]));
  function feedback(text, type) { const el = $('recitationFeedback'); if (el) { el.textContent = text; el.className = `recitation-feedback ${type || ''}`; } }
  function readReviews() { try { return JSON.parse(localStorage.getItem(REVIEW_KEY) || '{}') || {}; } catch (_) { return {}; } }
  function saveReviews(data) { try { localStorage.setItem(REVIEW_KEY, JSON.stringify(data)); } catch (_) { feedback('تعذر حفظ خطة المراجعة على هذا الجهاز.', 'warn'); } }
  function itemKey(surah, ayah) { return `${Number(surah)}:${Number(ayah)}`; }
  function renderVerse() {
    const verse = $('recitationVerse'); if (!verse) return;
    verse.innerHTML = state.ayahs.map((ayah, index) => `<div class="recitation-page-ayah ${index === state.ayahIndex ? 'active' : ''} ${index < state.ayahIndex ? 'completed' : ''}"><span class="recitation-ayah-number">${arabicDigits(ayah.number)}</span><span class="recitation-ayah-text ${state.revealed ? '' : 'concealed'}">${escapeHtml(ayah.text)}</span></div>`).join('');
    const current = state.ayahs[state.ayahIndex];
    const percent = state.ayahs.length < 2 ? 0 : Math.round((state.ayahIndex / (state.ayahs.length - 1)) * 100);
    if ($('recitationCurrentWord')) $('recitationCurrentWord').textContent = current ? `الآية ${arabicDigits(current.number)} من ${arabicDigits(state.ayahs.length)}` : '';
    if ($('recitationProgress')) $('recitationProgress').textContent = `${arabicDigits(percent)}٪`;
    if ($('recitationProgressBar')) $('recitationProgressBar').style.width = `${percent}%`;
    const reveal = $('recitationRevealBtn'); if (reveal) { reveal.textContent = state.revealed ? 'إخفاء الآيات' : 'إظهار الآيات'; reveal.setAttribute('aria-pressed', String(state.revealed)); }
    const tajweed = $('recitationTajweedBtn'); if (tajweed) { tajweed.textContent = `وضع التجويد: ${state.tajweed ? 'مفعّل' : 'إيقاف'}`; tajweed.setAttribute('aria-pressed', String(state.tajweed)); }
    if ($('recitationTajweedGuide')) $('recitationTajweedGuide').hidden = !state.tajweed;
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
        if (result?.code === 200 && result.data?.ayahs) { data = { ayahs:result.data.ayahs, pageNum:key, lang:'ar' }; if (window.db) await window.dbPut('pages', data); }
      }
      if (data?.ayahs) pages.push(...data.ayahs.filter(a => Number(a.surah?.number) === Number(number)).map(a => ({...a, page})));
    }
    if (!pages.length) throw new Error('offline');
    return pages.map(a => ({ number:a.numberInSurah, text:a.text, page:a.page }));
  }
  function renderReviews() {
    const all = Object.entries(readReviews()).map(([key, value]) => { const [surah, ayah] = key.split(':').map(Number); return {key, surah, ayah, ...value}; }).sort((a,b) => String(a.due).localeCompare(String(b.due)));
    const now = Date.now(), due = all.filter(item => !item.due || Date.parse(item.due) <= now);
    const count = $('recitationDueCount'); if (count) count.textContent = `${arabicDigits(due.length)} مستحقة`;
    const summary = $('recitationReviewSummary'); if (summary) summary.textContent = all.length ? (due.length ? `لديك ${arabicDigits(due.length)} آية مستحقة للمراجعة. اختر آية للبدء.` : 'أحسنت، لا توجد مراجعات مستحقة الآن. يمكنك متابعة حفظك.') : 'ابدأ جلسة ثم قيّم الآيات؛ سيضع التطبيق موعد المراجعة التالية تلقائياً.';
    const list = $('recitationReviewList'); if (!list) return;
    list.innerHTML = due.slice(0, 8).map(item => { const surah = window.surahs?.find(s => Number(s.n) === item.surah); const name = typeof window.getSurahName === 'function' && surah ? window.getSurahName(surah) : (surah?.name || `سورة ${item.surah}`); return `<button type="button" class="recitation-review-item" data-review-key="${item.key}">${escapeHtml(name)} — الآية ${arabicDigits(item.ayah)} <span>ابدأ</span></button>`; }).join('');
    list.querySelectorAll('[data-review-key]').forEach(button => button.addEventListener('click', () => openReviewItem(button.dataset.reviewKey)));
  }
  function showSession() {
    $('recitationSession').hidden = false;
    const selected = window.surahs?.find(s => Number(s.n) === state.surahNumber);
    $('recitationSessionSurah').textContent = selected ? (typeof window.getSurahName === 'function' ? window.getSurahName(selected) : selected.name) : 'السورة';
    $('recitationSessionLabel').textContent = state.mode === 'review' ? 'مراجعة متباعدة' : 'جلسة الحفظ';
    renderVerse();
  }
  async function start() {
    const btn = $('recitationStartBtn'); state.surahNumber = Number($('recitationSurahSelect').value); btn.disabled = true; btn.textContent = 'جارٍ تجهيز الآيات...';
    try {
      if (state.mode === 'review') {
        const due = Object.keys(readReviews()).map(key => ({key, due:readReviews()[key]?.due})).filter(item => !item.due || Date.parse(item.due) <= Date.now()).sort((a,b) => String(a.due).localeCompare(String(b.due)))[0];
        if (due) { const [surah, ayah] = due.key.split(':').map(Number); state.surahNumber = surah; $('recitationSurahSelect').value = String(surah); state.ayahs = await loadSurah(surah); state.ayahIndex = Math.max(0, state.ayahs.findIndex(item => Number(item.number) === ayah)); }
        else { state.ayahs = await loadSurah(state.surahNumber); state.ayahIndex = 0; feedback('لا توجد آية مستحقة بعد؛ ابدأ من أول السورة ثم قيّم حفظك.', 'good'); }
      } else { state.ayahs = await loadSurah(state.surahNumber); state.ayahIndex = 0; }
      state.revealed = false; showSession(); if (!($('recitationFeedback').textContent.startsWith('لا توجد'))) feedback('حاول التسميع أولاً من غير نظر، ثم اكشف الآيات لمراجعة حفظك.', '');
    } catch (error) { feedback(error.message === 'offline' ? 'هذه السورة غير موجودة في التخزين المحلي. نزّل صفحات القرآن أولاً أو اتصل بالإنترنت مرة واحدة.' : 'تعذر تجهيز السورة. حاول مرة أخرى.', 'warn'); }
    finally { btn.disabled = false; btn.innerHTML = 'ابدأ التسميع <span>←</span>'; }
  }
  function removeListeners() { state.listeners.forEach(listener => listener?.remove?.()); state.listeners = []; }
  function normalize(text) { return String(text || '').normalize('NFD').replace(/[\u064B-\u065F\u0670\u0640]/g, '').replace(/[أإآٱ]/g,'ا').replace(/ى/g,'ي').replace(/[^\u0621-\u064A\s]/g,' ').replace(/\s+/g,' ').trim(); }
  async function startListening() {
    if (!state.ayahs.length) { feedback('ابدأ جلسة واختر سورة أولاً قبل تشغيل التسميع الصوتي.', 'warn'); return; }
    if (state.listening) { stopListening(); return; }
    const plugin = window.Capacitor?.Plugins?.QuranLab;
    if (!plugin) { feedback('التسميع الصوتي متاح داخل نسخة Android فقط.', 'warn'); return; }
    state.plugin = plugin;
    try {
      state.listeners.push(await plugin.addListener('chunk', event => {
        const heard = String(event?.text || '').trim(); if (!heard) return;
        const expected = state.ayahs[state.ayahIndex]?.text || '', heardWords = normalize(heard).split(' ').filter(Boolean), expectedWords = normalize(expected).split(' ').filter(Boolean);
        const phraseCovered = heardWords.length >= Math.min(4, expectedWords.length) && expectedWords.slice(0, heardWords.length).join(' ').includes(heardWords.slice(0, Math.min(4, heardWords.length)).join(' '));
        feedback(phraseCovered ? 'يبدو أن جزءاً من التفريغ يوافق الآية. راجع النص بنفسك؛ النتيجة تقريبية.' : 'قد يكون التفريغ مختلفاً عن الآية المحددة؛ أعد المحاولة أو راجع المصحف. قد يكون الاختلاف من التعرف الصوتي.', phraseCovered ? 'good' : 'warn');
      }));
      state.listeners.push(await plugin.addListener('error', event => { state.listening = false; removeListeners(); $('recitationListenBtn').textContent = '● ابدأ التسميع الصوتي'; feedback(event?.fix ? `${event.message} — ${event.fix}` : (event?.message || 'تعذر تشغيل محرك التسميع.'), 'warn'); }));
      state.listeners.push(await plugin.addListener('ended', () => { state.listening = false; removeListeners(); $('recitationListenBtn').textContent = '● ابدأ التسميع الصوتي'; }));
      await plugin.start(); state.listening = true; $('recitationListenBtn').textContent = '■ إيقاف التسميع'; feedback('بدأ الاستماع. قد يطلب Android إذن الميكروفون الآن؛ والتفريغ الصوتي تقريبي.', 'good');
    } catch (error) { state.listening = false; removeListeners(); $('recitationListenBtn').textContent = '● ابدأ التسميع الصوتي'; feedback(error?.message || 'تعذر بدء التسميع. تحقّق من إذن الميكروفون والاتصال لأول تشغيل.', 'warn'); }
  }
  function stopListening() { state.listening = false; removeListeners(); const plugin = state.plugin || window.Capacitor?.Plugins?.QuranLab; if (plugin) plugin.stop().catch(() => {}); state.plugin = null; const button = $('recitationListenBtn'); if (button) button.textContent = '● ابدأ التسميع الصوتي'; }
  function moveAyah(delta) { if (!state.ayahs.length) return; state.ayahIndex = Math.max(0, Math.min(state.ayahs.length - 1, state.ayahIndex + delta)); renderVerse(); feedback(`الآية ${arabicDigits(state.ayahs[state.ayahIndex].number)}. حاول استظهارها قبل الكشف.`, ''); }
  function rateCurrent(rating) {
    const ayah = state.ayahs[state.ayahIndex]; if (!ayah) return;
    const reviews = readReviews(), key = itemKey(state.surahNumber, ayah.number), previous = reviews[key] || {}, days = rating === 'again' ? 0 : rating === 'good' ? Math.min(30, Math.max(2, (previous.interval || 1) * 2)) : Math.min(60, Math.max(4, (previous.interval || 2) * 3));
    const due = new Date(Date.now() + (rating === 'again' ? 10 * 60 * 1000 : days * 86400000));
    reviews[key] = {due:due.toISOString(), interval:days, updatedAt:new Date().toISOString()}; saveReviews(reviews); renderReviews(); feedback(rating === 'again' ? 'تم جدولة إعادة هذه الآية بعد ١٠ دقائق.' : `تم حفظ تقييمك؛ موعد المراجعة التالي ${due.toLocaleDateString('ar')}.`, 'good');
  }
  async function openReviewItem(key) {
    const [surah, ayah] = key.split(':').map(Number);
    try { stopListening(); state.surahNumber = surah; $('recitationSurahSelect').value = String(surah); state.ayahs = await loadSurah(surah); state.ayahIndex = Math.max(0, state.ayahs.findIndex(item => Number(item.number) === ayah)); state.mode = 'review'; state.revealed = false; showSession(); feedback('مراجعة مستحقة: حاول الاستظهار قبل كشف الآيات، ثم سجّل تقييمك.', ''); $('recitationSession').scrollIntoView({behavior:'smooth', block:'start'}); }
    catch (_) { feedback('تعذر تحميل هذه الآية. تأكد من تنزيل صفحات السورة أولاً.', 'warn'); }
  }
  function quiz(type) {
    if (!state.ayahs.length) { feedback('ابدأ جلسة واختر سورة أولاً لتفعيل الاختبار.', 'warn'); return; }
    const index = state.ayahIndex, current = state.ayahs[index], previous = state.ayahs[Math.max(0,index-1)], next = state.ayahs[Math.min(state.ayahs.length-1,index+1)], area = $('recitationQuizArea');
    let prompt = '', answer = '';
    if (type === 'next') { prompt = `تذكّر الآية التالية للآية ${arabicDigits(current.number)} قبل الكشف`; answer = next.text; }
    else if (type === 'previous') { prompt = `تذكّر الآية السابقة للآية ${arabicDigits(current.number)} قبل الكشف`; answer = previous.text; }
    else if (type === 'missing') { const list = words(current.text); const hidden = list[Math.floor(list.length / 2)] || ''; prompt = escapeHtml(current.text).replace(escapeHtml(hidden), 'ـــــــ'); answer = `الكلمة الناقصة: ${hidden}`; }
    else { prompt = `تذكّر بداية الآية ${arabicDigits(current.number)} في ${escapeHtml($('recitationSessionSurah').textContent)}`; answer = current.text.split(/\s+/).slice(0,5).join(' ') + '…'; }
    area.hidden = false; area.innerHTML = `<div>${prompt}</div><button type="button" data-recitation-reveal>إظهار الإجابة</button><div class="recitation-quiz-answer" hidden>${escapeHtml(answer)}</div>`; area.querySelector('[data-recitation-reveal]').onclick = event => { event.currentTarget.nextElementSibling.hidden = false; event.currentTarget.disabled = true; };
  }
  function pickSurahs() { const select = $('recitationSurahSelect'); if (!select || !Array.isArray(window.surahs)) return; select.innerHTML = window.surahs.map(s => `<option value="${s.n}">${s.n}. ${escapeHtml(typeof window.getSurahName === 'function' ? window.getSurahName(s) : s.name)}</option>`).join(''); select.value = String(state.surahNumber); }
  async function mount() {
    if (state.ready) { renderReviews(); return; }
    const mountPoint = $('recitationMount'); if (!mountPoint) return;
    try { const response = await fetch('features/tahfiz.html', {cache:'no-cache'}); if (!response.ok) throw new Error('fragment'); mountPoint.innerHTML = await response.text(); const link = document.createElement('link'); link.rel='stylesheet'; link.href='features/tahfiz.css'; document.head.appendChild(link); }
    catch (_) { mountPoint.innerHTML='<div class="empty-state"><div class="empty-state-title">تعذر تحميل قسم التحفيظ</div><div class="empty-state-desc">أعد فتح التطبيق لتحديث ملف القسم.</div></div>'; return; }
    await (window.__nativeStorageReady || Promise.resolve());
    state.ready=true; pickSurahs(); renderReviews();
    $('recitationStartBtn').onclick=start; $('recitationListenBtn').onclick=startListening; $('recitationRevealBtn').onclick=()=>{state.revealed=!state.revealed;renderVerse();}; $('recitationTajweedBtn').onclick=()=>{state.tajweed=!state.tajweed;renderVerse();}; $('recitationPrevBtn').onclick=()=>moveAyah(-1); $('recitationNextBtn').onclick=()=>moveAyah(1); $('recitationStopBtn').onclick=()=>{stopListening();$('recitationSession').hidden=true;};
    document.querySelectorAll('[data-recitation-mode]').forEach(button=>button.onclick=()=>{state.mode=button.dataset.recitationMode;document.querySelectorAll('[data-recitation-mode]').forEach(item=>item.classList.toggle('active',item===button));});
    document.querySelectorAll('[data-review-rating]').forEach(button=>button.onclick=()=>rateCurrent(button.dataset.reviewRating)); document.querySelectorAll('[data-recitation-quiz]').forEach(button=>button.onclick=()=>quiz(button.dataset.recitationQuiz));
  }
  window.QuranRecitation={mount,refresh:()=>{if(state.ready){pickSurahs();renderReviews();}}};
})();
