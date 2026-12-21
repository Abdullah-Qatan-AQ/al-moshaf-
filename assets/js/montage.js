/* قسم مونتاج / Montage / Montase
 * Android: صفحة إطلاق بتصميم التطبيق تفتح استوديو Compose الكامل (تصدير MP4) عبر إضافة Capacitor «Montage».
 * المتصفح: معاينة خفيفة بديلة (بلا تصدير فيديو) تقرأ الآيات من مسار القراءة نفسه.
 * النصوص (آيات/ترجمات/تفسير) مصدرها مستودع al-moshaf-data نفسه؛ التلاوات من Islamic Network عند الطلب فقط.
 */
(function () {
  'use strict';

  /* ---------- النصوص (ar / en / id) ---------- */
  const TXT = {
    ar: {
      kicker: 'استوديو صناعة المقاطع القرآنية', title: 'مونتاج',
      lead: 'صمّم مقطعًا قصيرًا بآيات من نفس مصدر المصحف والترجمات والتفسير في التطبيق، وصدّره فيديو MP4 جاهزًا للنشر.',
      openStudio: '🎬 فتح الاستوديو', opening: 'جاري الفتح…', openFail: 'تعذر فتح الاستوديو',
      quickStart: 'ابدأ بآيات محددة', surah: 'السورة', fromAyah: 'من آية', toAyah: 'إلى آية', startWith: 'افتح الاستوديو بهذه الآيات',
      sections: 'أقسام الاستوديو',
      sStudio: 'الاستوديو', sStudioD: 'اختيار الآيات والخلفية والصوت والتصدير',
      sBranding: 'الهوية', sBrandingD: 'الشعار واسم القناة والعلامة المائية',
      sLibrary: 'المكتبة', sLibraryD: 'الفيديوهات المحفوظة والمشاركة',
      sLicenses: 'التراخيص', sLicensesD: 'المصادر والشروط داخل الاستوديو',
      audioTitle: 'التلاوات دون اتصال', audioReciter: 'القارئ',
      audioHave: (a, t, size) => `${a.toLocaleString()} من ${t.toLocaleString()} آية${size ? ' • ' + size : ''}`,
      audioNone: 'لم تُنزَّل تلاوات لهذا القارئ بعد',
      audioManage: '⬇️ تنزيل أو حذف التلاوات', audioHint: 'يستخدم الاستوديو الملفات المنزّلة أولًا ولا يتصل بالإنترنت إلا للآيات الناقصة.',
      termsTitle: 'شروط وتراخيص مونتاج', termsBtn: 'عرض الشروط والتراخيص',
      termsLead: 'المعالجة محلية على جهازك؛ النصوص من مستودع المصحف نفسه؛ والتلاوات حقوقها لأصحابها.',
      webNotice: 'هذه معاينة خفيفة في المتصفح. استوديو MP4 الكامل (الشرائح والحركة والمؤثرات والهوية والمكتبة) يعمل داخل تطبيق أندرويد.',
      webLoad: 'تحميل المعاينة', webLoading: 'جاري التحميل…', webCopy: 'نسخ النص والوصف', webCover: 'تصدير صورة الغلاف',
      content: 'المحتوى', look: 'المظهر', visible: 'النص الظاهر',
      tAr: 'العربية', tTafsir: 'العربية + التفسير المختصر', tEn: 'العربية + Pickthall', tId: 'العربية + Kemenag',
      bgEmerald: 'زمردي', bgNight: 'ليلي', bgSand: 'رملي', bgRose: 'وردي هادئ',
      ratio: 'نسبة الفيديو', fontSize: 'حجم النص', pickPrompt: 'اختر سورة ثم اضغط «تحميل المعاينة»',
      loaded: n => `تم تحميل ${n} آية من مصدر المصحف الموحد.`, loadFail: m => `تعذر تحميل الآيات: ${m}`, checkNet: 'تحقق من الاتصال',
      copied: 'تم نسخ الآيات والوصف.', copyFail: 'تعذر النسخ تلقائيًا؛ حدّد النص من المعاينة.', coverDone: 'تم تصدير صورة الغلاف.',
      hashtag: '#قرآن #تلاوة #مونتاج', surahWord: 'سورة'
    },
    en: {
      kicker: 'Quran short-video studio', title: 'Montage',
      lead: 'Design a short clip with ayahs from the same Mushaf text, translations and tafsir used in the app, and export it as a ready-to-share MP4 video.',
      openStudio: '🎬 Open the studio', opening: 'Opening…', openFail: 'Could not open the studio',
      quickStart: 'Start with specific ayahs', surah: 'Surah', fromAyah: 'From ayah', toAyah: 'To ayah', startWith: 'Open the studio with these ayahs',
      sections: 'Studio sections',
      sStudio: 'Studio', sStudioD: 'Pick ayahs, background, audio and export',
      sBranding: 'Branding', sBrandingD: 'Logo, channel name and watermark',
      sLibrary: 'Library', sLibraryD: 'Saved videos and sharing',
      sLicenses: 'Licences', sLicensesD: 'Sources and terms inside the studio',
      audioTitle: 'Offline recitations', audioReciter: 'Reciter',
      audioHave: (a, t, size) => `${a.toLocaleString()} of ${t.toLocaleString()} ayahs${size ? ' • ' + size : ''}`,
      audioNone: 'No recitations downloaded for this reciter yet',
      audioManage: '⬇️ Download or delete recitations', audioHint: 'The studio uses downloaded files first and goes online only for missing ayahs.',
      termsTitle: 'Montage terms & licences', termsBtn: 'View terms & licences',
      termsLead: 'Processing is local on your device; texts come from the Mushaf data repository; recitation rights belong to their owners.',
      webNotice: 'This is a light browser preview. The full MP4 studio (slides, motion, effects, branding, library) runs inside the Android app.',
      webLoad: 'Load preview', webLoading: 'Loading…', webCopy: 'Copy text & caption', webCover: 'Export cover image',
      content: 'Content', look: 'Appearance', visible: 'Displayed text',
      tAr: 'Arabic', tTafsir: 'Arabic + Al-Mukhtasar tafsir', tEn: 'Arabic + Pickthall', tId: 'Arabic + Kemenag',
      bgEmerald: 'Emerald', bgNight: 'Night', bgSand: 'Sand', bgRose: 'Soft rose',
      ratio: 'Video ratio', fontSize: 'Text size', pickPrompt: 'Choose a surah, then tap “Load preview”',
      loaded: n => `Loaded ${n} ayah(s) from the unified Mushaf source.`, loadFail: m => `Could not load the ayahs: ${m}`, checkNet: 'check your connection',
      copied: 'Ayahs and caption copied.', copyFail: 'Could not copy automatically; select the text in the preview.', coverDone: 'Cover image exported.',
      hashtag: '#Quran #Recitation #Montage', surahWord: 'Surah'
    },
    id: {
      kicker: 'Studio video pendek Al-Qur’an', title: 'Montage',
      lead: 'Rancang klip pendek dengan ayat dari sumber mushaf, terjemahan, dan tafsir yang sama di aplikasi, lalu ekspor sebagai video MP4 siap bagikan.',
      openStudio: '🎬 Buka studio', opening: 'Membuka…', openFail: 'Studio tidak dapat dibuka',
      quickStart: 'Mulai dengan ayat tertentu', surah: 'Surah', fromAyah: 'Dari ayat', toAyah: 'Sampai ayat', startWith: 'Buka studio dengan ayat ini',
      sections: 'Bagian studio',
      sStudio: 'Studio', sStudioD: 'Pilih ayat, latar, audio, dan ekspor',
      sBranding: 'Identitas', sBrandingD: 'Logo, nama kanal, dan watermark',
      sLibrary: 'Pustaka', sLibraryD: 'Video tersimpan dan berbagi',
      sLicenses: 'Lisensi', sLicensesD: 'Sumber dan ketentuan di dalam studio',
      audioTitle: 'Tilawah offline', audioReciter: 'Qari',
      audioHave: (a, t, size) => `${a.toLocaleString()} dari ${t.toLocaleString()} ayat${size ? ' • ' + size : ''}`,
      audioNone: 'Belum ada tilawah yang diunduh untuk qari ini',
      audioManage: '⬇️ Unduh atau hapus tilawah', audioHint: 'Studio memakai berkas yang sudah diunduh lebih dulu dan hanya online untuk ayat yang kurang.',
      termsTitle: 'Ketentuan & lisensi Montage', termsBtn: 'Lihat ketentuan & lisensi',
      termsLead: 'Pemrosesan dilakukan lokal di perangkat Anda; teks berasal dari repositori data mushaf; hak tilawah milik pemiliknya.',
      webNotice: 'Ini pratinjau ringan di peramban. Studio MP4 lengkap (slide, gerak, efek, identitas, pustaka) berjalan di aplikasi Android.',
      webLoad: 'Muat pratinjau', webLoading: 'Memuat…', webCopy: 'Salin teks & keterangan', webCover: 'Ekspor gambar sampul',
      content: 'Konten', look: 'Tampilan', visible: 'Teks yang ditampilkan',
      tAr: 'Arab', tTafsir: 'Arab + Tafsir Al-Mukhtasar', tEn: 'Arab + Pickthall', tId: 'Arab + Kemenag',
      bgEmerald: 'Zamrud', bgNight: 'Malam', bgSand: 'Pasir', bgRose: 'Mawar lembut',
      ratio: 'Rasio video', fontSize: 'Ukuran teks', pickPrompt: 'Pilih surah lalu ketuk “Muat pratinjau”',
      loaded: n => `${n} ayat dimuat dari sumber mushaf terpadu.`, loadFail: m => `Gagal memuat ayat: ${m}`, checkNet: 'periksa koneksi',
      copied: 'Ayat dan keterangan disalin.', copyFail: 'Tidak dapat menyalin otomatis; pilih teks di pratinjau.', coverDone: 'Gambar sampul diekspor.',
      hashtag: '#Quran #Tilawah #Montage', surahWord: 'Surah'
    }
  };
  const tx = () => TXT[typeof currentLang === 'string' && TXT[currentLang] ? currentLang : 'ar'];
  const esc = value => typeof escapeHtml === 'function' ? escapeHtml(value) : String(value).replace(/[&<>"']/g, c => ({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c]));
  const el = id => document.getElementById(id);
  const toast = m => { try { showToast(m); } catch (_) {} };

  /* ---------- جسر أندرويد (إضافة Capacitor: Montage) ---------- */
  const Native = {
    plugin() {
      try {
        const cap = window.Capacitor;
        if (!cap || cap.getPlatform?.() !== 'android') return null;
        return cap.Plugins?.Montage || cap.registerPlugin?.('Montage') || null;
      } catch (_) { return null; }
    },
    available() { return !!this.plugin(); },
    themeName() {
      const name = (typeof settings === 'object' && settings && settings.theme) || 'gold';
      return name === 'light' ? 'default' : name;
    },
    async open(extra) {
      const p = this.plugin(); if (!p) throw new Error('not-android');
      return p.open({lang: typeof currentLang === 'string' ? currentLang : 'ar', theme: this.themeName(), ...(extra || {})});
    },
    async reciters() {
      const p = this.plugin(); if (!p) return FALLBACK_RECITERS;
      try { const r = await p.getReciters(); return Array.isArray(r?.reciters) && r.reciters.length ? r.reciters : FALLBACK_RECITERS; }
      catch (_) { return FALLBACK_RECITERS; }
    },
    async status(reciter) { const p = this.plugin(); if (!p) return null; try { return await p.audioStatus(reciter ? {reciter} : {}); } catch (_) { return null; } },
    async download(reciter, surahs, onProgress) {
      const p = this.plugin(); if (!p) throw new Error('not-android');
      let handle = null;
      try {
        if (onProgress && p.addListener) handle = await p.addListener('audioProgress', onProgress);
        return await p.downloadAudio({reciter, surahs});
      } finally { try { await handle?.remove(); } catch (_) {} }
    },
    async play(reciter, ayahs, repeatCount = 1) { const p = this.plugin(); if (!p) throw new Error('not-android'); return p.playRecitation({reciter, ayahs, repeatCount}); },
    async pause() { const p = this.plugin(); if (p) return p.pauseRecitation(); },
    async resume() { const p = this.plugin(); if (p) return p.resumeRecitation(); },
    async stop() { const p = this.plugin(); if (p) return p.stopRecitation(); },
    async cancel() { const p = this.plugin(); if (p) { try { await p.cancelAudioDownload(); } catch (_) {} } },
    async remove(reciter, surah) { const p = this.plugin(); if (!p) return {freedBytes: 0}; return p.deleteAudio(surah ? {reciter, surah} : {reciter}); }
  };
  // نفس قائمة القرّاء في الاستوديو (Islamic Network). تُستبدل بالقائمة الفعلية من الإضافة عند توفرها.
  const FALLBACK_RECITERS = [
    {id:'alafasy', name:'مشاري راشد العفاسي', nameEn:'Mishary Rashid Alafasy'},
    {id:'muaiqly', name:'ماهر المعيقلي', nameEn:'Maher Al-Muaiqly'},
    {id:'abdulbasit', name:'عبدالباسط عبدالصمد', nameEn:'Abdul Basit Abdus-Samad'},
    {id:'husary', name:'محمود خليل الحصري', nameEn:'Mahmoud Khalil Al-Husary'},
    {id:'minshawi', name:'محمد صديق المنشاوي', nameEn:'Mohamed Siddiq Al-Minshawi'},
    {id:'shuraym', name:'سعود الشريم', nameEn:'Saud Al-Shuraim'},
    {id:'sudais', name:'عبدالرحمن السديس', nameEn:'Abdurrahman As-Sudais'},
    {id:'jibreel', name:'محمد جبريل', nameEn:'Muhammad Jibreel'}
  ];
  const reciterLabel = r => (typeof currentLang === 'string' && currentLang !== 'ar' && r.nameEn) ? r.nameEn : r.name;
  const isolate = s => s ? '\u2066' + s + '\u2069' : s; // LRI…PDI: يحفظ ترتيب الرقم والوحدة داخل نص عربي
  const formatBytes = n => { n = Number(n) || 0; if (n < 1024 * 1024) return n > 0 ? isolate(Math.max(1, Math.round(n / 1024)) + ' KB') : ''; if (n < 1024 ** 3) return isolate((n / 1024 / 1024).toFixed(0) + ' MB'); return isolate((n / 1024 ** 3).toFixed(2) + ' GB'); };
  window.MontageNative = Native;
  window.MontageHelpers = {FALLBACK_RECITERS, reciterLabel, formatBytes, TXT};

  const selectedSurah = n => surahs.find(s => Number(s.n) === Number(n)) || surahs[0];
  const surahOptions = selected => surahs.map(s => `<option value="${s.n}" ${Number(s.n) === Number(selected) ? 'selected' : ''}>${s.n}. ${esc(getSurahName(s))}</option>`).join('');

  /* ---------- صفحة أندرويد: إطلاق الاستوديو الكامل ---------- */
  const launch = {surah: 1, from: 1, to: 3};
  async function renderNative() {
    const root = el('montageContent'); if (!root) return;
    const T = tx(), s = selectedSurah(launch.surah);
    const recId = localStorage.getItem('mq_montage_audio_reciter') || 'alafasy';
    const recs = await Native.reciters();
    root.innerHTML = `
      <div class="montage-hero"><div class="montage-kicker">${esc(T.kicker)}</div><h2>${esc(T.title)}</h2><p>${esc(T.lead)}</p>
        <div class="montage-hero-actions"><button class="montage-btn primary" id="montageOpenBtn" onclick="openMontageStudio('studio')">${esc(T.openStudio)}</button></div></div>
      <section class="montage-panel montage-block"><h3>${esc(T.quickStart)}</h3>
        <label>${esc(T.surah)}<select id="montageLaunchSurah" onchange="changeMontageLaunchSurah(this.value)">${surahOptions(launch.surah)}</select></label>
        <div class="montage-fields"><label>${esc(T.fromAyah)}<input id="montageLaunchFrom" type="number" inputmode="numeric" min="1" max="${s.v}" value="${launch.from}" onchange="updateMontageLaunchRange()"></label><label>${esc(T.toAyah)}<input id="montageLaunchTo" type="number" inputmode="numeric" min="1" max="${s.v}" value="${launch.to}" onchange="updateMontageLaunchRange()"></label></div>
        <button class="montage-btn secondary" onclick="openMontageStudio('studio',true)">${esc(T.startWith)}</button></section>
      <section class="montage-panel montage-block"><h3>${esc(T.sections)}</h3><div class="montage-tiles">
        ${[['studio',svgIcon('video'),T.sStudio,T.sStudioD],['branding',svgIcon('sparkle'),T.sBranding,T.sBrandingD],['library',svgIcon('library'),T.sLibrary,T.sLibraryD]].map(x => `<button class="montage-tile" onclick="openMontageStudio('${x[0]}')"><span class="montage-tile-icon">${x[1]}</span><strong>${esc(x[2])}</strong><small>${esc(x[3])}</small></button>`).join('')}
      </div></section>
      <section class="montage-panel montage-block"><h3>${svgIcon('audio')} ${esc(T.audioTitle)}</h3>
        <label>${esc(T.audioReciter)}<select id="montageLaunchReciter" onchange="changeMontageLaunchReciter(this.value)">${recs.map(r => `<option value="${esc(r.id)}" ${r.id === recId ? 'selected' : ''}>${esc(reciterLabel(r))}</option>`).join('')}</select></label>
        <div class="montage-status" id="montageLaunchAudioStatus">…</div>
        <div class="montage-hint">${esc(T.audioHint)}</div>
        <button class="montage-btn secondary" onclick="showPage('download')">${esc(T.audioManage)}</button></section>
      <section class="montage-panel montage-block"><h3>${esc(T.termsTitle)}</h3><p class="montage-hint">${esc(T.termsLead)}</p>
        <button class="montage-btn ghost-solid" onclick="showAbout('montage')">${esc(T.termsBtn)}</button></section>`;
    refreshLaunchAudioStatus(recId);
  }
  async function refreshLaunchAudioStatus(recId) {
    const node = el('montageLaunchAudioStatus'); if (!node) return;
    const T = tx(), st = await Native.status(recId);
    if (!el('montageLaunchAudioStatus')) return;
    if (!st || !st.ayahsHave) { node.textContent = T.audioNone; return; }
    node.textContent = T.audioHave(st.ayahsHave, st.ayahsTotal || 6236, formatBytes(st.bytes));
  }
  window.changeMontageLaunchSurah = value => { launch.surah = Number(value) || 1; const s = selectedSurah(launch.surah); launch.from = 1; launch.to = Math.min(3, s.v); renderNative(); };
  window.updateMontageLaunchRange = () => {
    const s = selectedSurah(launch.surah);
    launch.from = Math.max(1, Math.min(s.v, Number(el('montageLaunchFrom')?.value) || 1));
    launch.to = Math.max(launch.from, Math.min(s.v, Number(el('montageLaunchTo')?.value) || launch.from));
    const f = el('montageLaunchFrom'), t = el('montageLaunchTo'); if (f) f.value = launch.from; if (t) t.value = launch.to;
  };
  window.changeMontageLaunchReciter = id => { try { localStorage.setItem('mq_montage_audio_reciter', id); } catch (_) {} refreshLaunchAudioStatus(id); };
  window.openMontageFromApp = async function () {
    const readerPage = el('readerPage');
    if (readerPage?.classList.contains('active')) window.stopReaderAudioPlayback?.();
    if (Native.available()) {
      try { await Native.open({section: 'studio'}); return; }
      catch (_) { toast(tx().openFail); return; }
    }
    showPage('montage');
  };
  window.openMontageStudio = async function (section, withRange) {
    const T = tx(), btn = el('montageOpenBtn');
    try {
      if (btn) { btn.disabled = true; btn.textContent = T.opening; }
      const extra = {section: section || 'studio'};
      if (withRange) { window.updateMontageLaunchRange(); extra.surah = launch.surah; extra.fromAyah = launch.from; extra.toAyah = launch.to; }
      await Native.open(extra);
    } catch (e) { toast(`${T.openFail}${e && e.message ? ': ' + e.message : ''}`); }
    finally { const b = el('montageOpenBtn'); if (b) { b.disabled = false; b.textContent = T.openStudio; } }
  };

  /* ---------- بديل المتصفح: معاينة خفيفة بنفس مسار القراءة ---------- */
  const web = {surah: 1, start: 1, end: 3, translation: 'ar', background: 'emerald', ratio: '9:16', fontSize: 25, overlay: 0.28, ayahs: [], loading: false, status: ''};
  const presets = {
    emerald: 'linear-gradient(145deg,#09261d,#1a6b4a 55%,#d4a843)',
    night: 'linear-gradient(145deg,#080d1b,#17233d 55%,#8a6518)',
    sand: 'linear-gradient(145deg,#7c5b24,#e8c985 55%,#34270e)',
    rose: 'linear-gradient(145deg,#3e1726,#9b4d68 55%,#f0d078)'
  };
  const bgLabel = key => ({emerald: tx().bgEmerald, night: tx().bgNight, sand: tx().bgSand, rose: tx().bgRose})[key];
  function renderWeb() {
    const root = el('montageContent'); if (!root) return;
    const T = tx(), s = selectedSurah(web.surah);
    root.innerHTML = `
      <div class="montage-hero"><div class="montage-kicker">${esc(T.kicker)}</div><h2>${esc(T.title)}</h2><p>${esc(T.lead)}</p>
        <div class="montage-notice">${esc(T.webNotice)}</div>
        <div class="montage-hero-actions"><button class="montage-btn primary" onclick="loadMontageAyahs()">${web.loading ? esc(T.webLoading) : esc(T.webLoad)}</button><button class="montage-btn ghost" onclick="showAbout('montage')">${esc(T.termsBtn)}</button></div></div>
      <div class="montage-layout">
        <div class="montage-preview-card"><div id="montagePreview" class="montage-preview" style="background:${presets[web.background]};aspect-ratio:${web.ratio.replace(':', ' / ')}"><div class="montage-scrim" style="opacity:${web.overlay}"></div><div class="montage-preview-inner"><div class="montage-surah-label">${esc(getSurahName(s))}</div><div id="montagePreviewText" class="montage-preview-text">${esc(T.pickPrompt)}</div><div class="montage-footer">﴿ ${web.start}–${web.end} ﴾</div></div></div>
          <div class="montage-preview-actions"><button class="montage-btn" onclick="copyMontageText()">${esc(T.webCopy)}</button><button class="montage-btn" onclick="exportMontageCover()">${esc(T.webCover)}</button></div><div id="montageStatus" class="montage-status">${esc(web.status || '')}</div></div>
        <div class="montage-controls">
          <section class="montage-panel"><h3>${esc(T.content)}</h3><label>${esc(T.surah)}<select id="montageSurah" onchange="changeMontageSurah(this.value)">${surahOptions(web.surah)}</select></label>
            <div class="montage-fields"><label>${esc(T.fromAyah)}<input id="montageStart" type="number" inputmode="numeric" min="1" max="${s.v}" value="${web.start}" onchange="updateMontageRange()"></label><label>${esc(T.toAyah)}<input id="montageEnd" type="number" inputmode="numeric" min="1" max="${s.v}" value="${web.end}" onchange="updateMontageRange()"></label></div>
            <label>${esc(T.visible)}<select id="montageTranslation" onchange="setMontageTranslation(this.value)"><option value="ar" ${web.translation === 'ar' ? 'selected' : ''}>${esc(T.tAr)}</option><option value="en" ${web.translation === 'en' ? 'selected' : ''}>${esc(T.tEn)}</option><option value="id" ${web.translation === 'id' ? 'selected' : ''}>${esc(T.tId)}</option></select></label></section>
          <section class="montage-panel"><h3>${esc(T.look)}</h3><div class="montage-choice-grid">${Object.keys(presets).map(key => `<button class="montage-choice ${web.background === key ? 'selected' : ''}" style="background:${presets[key]}" onclick="setMontageBackground('${key}')">${esc(bgLabel(key))}</button>`).join('')}</div>
            <div class="montage-fields"><label>${esc(T.ratio)}<select onchange="setMontageRatio(this.value)"><option ${web.ratio === '9:16' ? 'selected' : ''}>9:16</option><option ${web.ratio === '1:1' ? 'selected' : ''}>1:1</option><option ${web.ratio === '16:9' ? 'selected' : ''}>16:9</option></select></label><label>${esc(T.fontSize)}<input type="range" min="18" max="40" value="${web.fontSize}" oninput="setMontageFontSize(this.value)"></label></div></section>
        </div>
      </div>`;
    updatePreview();
  }
  async function loadAyahs() {
    const s = selectedSurah(web.surah), found = [];
    const languages = web.translation === 'ar' ? ['ar'] : ['ar', web.translation];
    for (let page = Number(s.sp); page <= Number(s.ep); page++) {
      const results = await Promise.all(languages.map(lang => fetchQuranPageData(page, lang, quranEditions[lang])));
      results[0].data.ayahs.forEach(a => {
        if (a.surah.number === s.n && a.numberInSurah >= web.start && a.numberInSurah <= web.end) {
          const item = {number: a.numberInSurah, arabic: displayAyahText(a, 'ar', true), extra: ''};
          if (languages.length > 1) { const row = results[1].data.ayahs.find(x => x.surah.number === a.surah.number && x.numberInSurah === a.numberInSurah); item.extra = row ? displayAyahText(row, languages[1], false) : ''; }
          found.push(item);
        }
      });
      if (found.length >= web.end - web.start + 1) break;
    }
    web.ayahs = found.sort((a, b) => a.number - b.number);
  }
  function previewText() {
    if (!web.ayahs.length) return tx().pickPrompt;
    return web.ayahs.map(a => `﴿${a.number}﴾ ${a.arabic}${a.extra ? '\n' + a.extra : ''}`).join('\n\n');
  }
  function updatePreview() {
    const p = el('montagePreviewText'); if (p) { p.textContent = previewText(); p.style.fontSize = `${web.fontSize}px`; }
    const box = el('montagePreview'); if (box) { box.style.background = presets[web.background]; box.style.aspectRatio = web.ratio.replace(':', ' / '); }
  }
  function setStatus(message) { web.status = String(message || ''); const node = el('montageStatus'); if (node) node.textContent = web.status; }
  window.loadMontageAyahs = async function () {
    if (web.loading) return; web.loading = true; renderWeb();
    try { await loadAyahs(); updatePreview(); setStatus(tx().loaded(web.ayahs.length)); }
    catch (e) { setStatus(tx().loadFail(e.message || tx().checkNet)); }
    finally { web.loading = false; renderWeb(); }
  };
  window.changeMontageSurah = v => { web.surah = Number(v); web.start = 1; web.end = Math.min(3, selectedSurah(web.surah).v); web.ayahs = []; renderWeb(); };
  window.updateMontageRange = () => { const s = selectedSurah(web.surah); web.start = Math.max(1, Math.min(s.v, Number(el('montageStart')?.value) || 1)); web.end = Math.max(web.start, Math.min(s.v, Number(el('montageEnd')?.value) || web.start)); web.ayahs = []; updatePreview(); };
  window.setMontageTranslation = v => { web.translation = v; web.ayahs = []; renderWeb(); };
  window.setMontageBackground = key => { if (presets[key]) { web.background = key; renderWeb(); } };
  window.setMontageRatio = v => { web.ratio = v; updatePreview(); };
  window.setMontageFontSize = v => { web.fontSize = Number(v) || 25; updatePreview(); };
  window.copyMontageText = async function () {
    const T = tx(), text = previewText() + `\n\n${T.hashtag}\n${T.surahWord} ${getSurahName(selectedSurah(web.surah))}`;
    try { await navigator.clipboard.writeText(text); setStatus(T.copied); } catch (_) { setStatus(T.copyFail); }
  };
  window.exportMontageCover = function () {
    const source = el('montagePreview'); if (!source) return;
    const canvas = document.createElement('canvas'), rect = source.getBoundingClientRect(), scale = 2;
    canvas.width = rect.width * scale; canvas.height = rect.height * scale;
    const ctx = canvas.getContext('2d'); ctx.fillStyle = '#123'; ctx.fillRect(0, 0, canvas.width, canvas.height); ctx.scale(scale, scale);
    ctx.fillStyle = '#fff'; ctx.textAlign = 'center'; ctx.font = `700 ${Math.max(18, web.fontSize)}px serif`;
    previewText().split('\n').slice(0, 8).forEach((line, i) => ctx.fillText(line.slice(0, 80), rect.width / 2, 60 + i * (web.fontSize + 12)));
    const a = document.createElement('a'); a.download = `montage-${web.surah}-${web.start}-${web.end}.png`; a.href = canvas.toDataURL('image/png'); a.click(); setStatus(tx().coverDone);
  };

  /* ---------- نقطة الدخول ---------- */
  window.renderMontage = function () { if (Native.available()) renderNative(); else renderWeb(); };
  window.renderMontageAfterLanguageChange = function () { if (document.getElementById('montagePage')?.classList.contains('active')) window.renderMontage(); };
})();
