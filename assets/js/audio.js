/* تلاوات مونتاج دون اتصال — شاشة التنزيلات + التنزيل الشامل.
 * التنزيل والحفظ ينفذه الجزء الأصلي (إضافة Capacitor «Montage») في مساحة التطبيق الخاصة:
 *   filesDir/montage_audio/<edition>/<SSS>/<AAA>.mp3  — ويقرؤها الاستوديو أولًا ولا يتصل إلا بالآيات الناقصة.
 * المصدر الوحيد: Islamic Network CDN (فهرس Al Quran Cloud). الحقوق للقرّاء/أصحاب الحقوق وليست رخصة مفتوحة.
 * يعمل التنزيل داخل تطبيق أندرويد فقط؛ في المتصفح تُعرض بطاقة توضيحية.
 */
(function () {
  'use strict';

  const TXT = {
    ar: {
      title: 'تلاوات مونتاج دون إنترنت',
      desc: 'نزّل تلاوة قارئ لسورة واحدة أو للمصحف كاملًا ليعمل استوديو مونتاج بلا اتصال. لا يبدأ أي تنزيل إلا بضغطتك.',
      reciter: 'القارئ', surah: 'السورة', scopeSurah: 'سورة واحدة', scopeAll: 'القرآن كاملًا',
      statNone: 'لم تُنزَّل تلاوات لهذا القارئ بعد',
      stat: (a, t, s, size) => `${a.toLocaleString()} من ${t.toLocaleString()} آية • ${s} سورة مكتملة${size ? ' • ' + size : ''}`,
      statSurah: (n, have, total) => `${n}: ${have}/${total} آية${have >= total ? ' ✓' : ''}`,
      dlSurah: '⬇️ تنزيل السورة', dlAll: '⬇️ تنزيل القرآن كاملًا', resume: '⬇️ إكمال التنزيل', cancel: '✖ إيقاف', del: '🗑️ حذف تلاوات القارئ',
      confirmAll: (name, size) => `سيُنزَّل صوت المصحف كاملًا للقارئ «${name}» (قد يصل إلى نحو ${size}). يُفضَّل استخدام Wi‑Fi. هل تريد المتابعة؟`,
      confirmDel: name => `سيتم حذف كل تلاوات «${name}» المنزّلة من جهازك (يمكنك تنزيلها لاحقًا). متابعة؟`,
      idle: 'لم يبدأ التنزيل', starting: 'جاري التحضير…',
      progress: (done, total, pct, surah) => `سورة ${surah} • ${done.toLocaleString()} / ${total.toLocaleString()} آية (${pct}%)`,
      done: 'اكتمل التنزيل ويمكن لمونتاج استخدام التلاوة دون اتصال.',
      partial: (n) => `انتهى التنزيل مع ${n} آية ناقصة (تحقق من الاتصال ثم اضغط «إكمال التنزيل»).`,
      cancelled: 'أُوقف التنزيل. ما نُزّل يبقى محفوظًا ويمكنك الإكمال لاحقًا.',
      busy: 'يوجد تنزيل تلاوات جارٍ بالفعل.', failed: 'تعذر إكمال التنزيل', deleted: 'تم حذف التلاوات',
      browserOnly: 'تنزيل تلاوات مونتاج دون إنترنت متاح داخل تطبيق أندرويد (حيث يعمل استوديو التصدير الكامل).',
      note: 'المصدر: Islamic Network عبر فهرس Al Quran Cloud. حقوق التسجيلات للقرّاء أو أصحاب الحقوق وليست رخصة مفتوحة؛ الاستخدام شخصي أو تعليمي ولا يجوز إعادة استضافتها.',
      terms: 'شروط مونتاج',
      megaLabel: name => `تضمين تلاوات مونتاج (القارئ: ${name})`,
      megaHint: size => `حجم كبير (قد يصل إلى ${size}) — يُفضَّل Wi‑Fi. يمكن تغيير القارئ من بطاقة «تلاوات مونتاج» أدناه.`,
      megaPhase: pct => `تلاوات مونتاج ${pct}%`,
      megaAudioIncomplete: 'اكتملت النصوص، وبقيت بعض التلاوات ناقصة — أكملها من بطاقة «تلاوات مونتاج».',
      megaAudioDone: 'وتلاوات مونتاج كاملة للعمل دون إنترنت.', megaConfirm: (name, size) => `التنزيل الشامل يتضمن صوت المصحف كاملًا للقارئ «${name}» (قد يصل إلى نحو ${size}). متابعة؟ (يمكنك إلغاء خيار التلاوات.)`
    },
    en: {
      title: 'Montage offline recitations',
      desc: 'Download a reciter’s audio for one surah or the whole Quran so the Montage studio works offline. Nothing downloads until you tap.',
      reciter: 'Reciter', surah: 'Surah', scopeSurah: 'One surah', scopeAll: 'Whole Quran',
      statNone: 'No recitations downloaded for this reciter yet',
      stat: (a, t, s, size) => `${a.toLocaleString()} of ${t.toLocaleString()} ayahs • ${s} surahs complete${size ? ' • ' + size : ''}`,
      statSurah: (n, have, total) => `${n}: ${have}/${total} ayahs${have >= total ? ' ✓' : ''}`,
      dlSurah: '⬇️ Download this surah', dlAll: '⬇️ Download the whole Quran', resume: '⬇️ Resume download', cancel: '✖ Stop', del: '🗑️ Delete this reciter’s audio',
      confirmAll: (name, size) => `This will download the whole Quran audio for “${name}” (up to about ${size}). Wi‑Fi is recommended. Continue?`,
      confirmDel: name => `All downloaded recitations of “${name}” will be deleted from your device (you can download them again later). Continue?`,
      idle: 'Not started', starting: 'Preparing…',
      progress: (done, total, pct, surah) => `Surah ${surah} • ${done.toLocaleString()} / ${total.toLocaleString()} ayahs (${pct}%)`,
      done: 'Download complete. Montage can use this recitation offline.',
      partial: n => `Finished with ${n} missing ayah(s). Check your connection, then tap “Resume download”.`,
      cancelled: 'Download stopped. What was downloaded is kept; you can resume later.',
      busy: 'A recitation download is already running.', failed: 'Could not complete the download', deleted: 'Recitations deleted',
      browserOnly: 'Offline Montage recitations can be downloaded inside the Android app (where the full export studio runs).',
      note: 'Source: Islamic Network via the Al Quran Cloud index. Recording rights belong to the reciters or rightsholders and are not an open licence; personal/educational use only, no re-hosting.',
      terms: 'Montage terms',
      megaLabel: name => `Include Montage recitations (reciter: ${name})`,
      megaHint: size => `Large (up to ${size}) — Wi‑Fi recommended. Change the reciter from the “Montage recitations” card below.`,
      megaPhase: pct => `Montage recitations ${pct}%`,
      megaAudioIncomplete: 'Texts finished; some recitations are still missing — finish them from the “Montage recitations” card.',
      megaAudioDone: 'and Montage recitations are complete for offline use.', megaConfirm: (name, size) => `The comprehensive download includes the whole Quran audio for “${name}” (up to about ${size}). Continue? (You can untick the recitations option.)`
    },
    id: {
      title: 'Tilawah Montage offline',
      desc: 'Unduh audio seorang qari untuk satu surah atau seluruh Al-Qur’an agar studio Montage berjalan offline. Tidak ada yang diunduh sebelum Anda mengetuk.',
      reciter: 'Qari', surah: 'Surah', scopeSurah: 'Satu surah', scopeAll: 'Seluruh Al-Qur’an',
      statNone: 'Belum ada tilawah yang diunduh untuk qari ini',
      stat: (a, t, s, size) => `${a.toLocaleString()} dari ${t.toLocaleString()} ayat • ${s} surah lengkap${size ? ' • ' + size : ''}`,
      statSurah: (n, have, total) => `${n}: ${have}/${total} ayat${have >= total ? ' ✓' : ''}`,
      dlSurah: '⬇️ Unduh surah ini', dlAll: '⬇️ Unduh seluruh Al-Qur’an', resume: '⬇️ Lanjutkan unduhan', cancel: '✖ Hentikan', del: '🗑️ Hapus audio qari ini',
      confirmAll: (name, size) => `Audio seluruh Al-Qur’an untuk “${name}” akan diunduh (hingga sekitar ${size}). Disarankan memakai Wi‑Fi. Lanjutkan?`,
      confirmDel: name => `Semua tilawah “${name}” yang diunduh akan dihapus dari perangkat (dapat diunduh lagi nanti). Lanjutkan?`,
      idle: 'Belum dimulai', starting: 'Menyiapkan…',
      progress: (done, total, pct, surah) => `Surah ${surah} • ${done.toLocaleString()} / ${total.toLocaleString()} ayat (${pct}%)`,
      done: 'Unduhan selesai. Montage dapat memakai tilawah ini secara offline.',
      partial: n => `Selesai dengan ${n} ayat yang kurang. Periksa koneksi lalu ketuk “Lanjutkan unduhan”.`,
      cancelled: 'Unduhan dihentikan. Yang sudah diunduh tetap tersimpan; Anda bisa melanjutkan nanti.',
      busy: 'Unduhan tilawah sedang berjalan.', failed: 'Unduhan tidak dapat diselesaikan', deleted: 'Tilawah dihapus',
      browserOnly: 'Tilawah Montage offline dapat diunduh di aplikasi Android (tempat studio ekspor lengkap berjalan).',
      note: 'Sumber: Islamic Network melalui indeks Al Quran Cloud. Hak rekaman milik qari atau pemegang hak dan bukan lisensi terbuka; hanya untuk penggunaan pribadi/edukasi, tidak boleh di-host ulang.',
      terms: 'Ketentuan Montage',
      megaLabel: name => `Sertakan tilawah Montage (qari: ${name})`,
      megaHint: size => `Ukuran besar (hingga ${size}) — disarankan Wi‑Fi. Ganti qari di kartu “Tilawah Montage” di bawah.`,
      megaPhase: pct => `Tilawah Montage ${pct}%`,
      megaAudioIncomplete: 'Teks selesai; sebagian tilawah masih kurang — lengkapi dari kartu “Tilawah Montage”.',
      megaAudioDone: 'dan tilawah Montage lengkap untuk penggunaan offline.', megaConfirm: (name, size) => `Unduhan menyeluruh menyertakan audio seluruh Al-Qur’an untuk “${name}” (hingga sekitar ${size}). Lanjutkan? (Anda dapat mencentang opsi tilawah.)`
    }
  };
  const tx = () => TXT[typeof currentLang === 'string' && TXT[currentLang] ? currentLang : 'ar'];
  const esc = v => typeof escapeHtml === 'function' ? escapeHtml(v) : String(v).replace(/[&<>"']/g, c => ({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c]));
  const el = id => document.getElementById(id);
  const toast = m => { try { showToast(m); } catch (_) {} };
  const native = () => window.MontageNative;
  const helpers = () => window.MontageHelpers || {FALLBACK_RECITERS: [], reciterLabel: r => r.name, formatBytes: n => String(n)};
  const WHOLE_QURAN_SIZE = '\u20661 GB\u2069'; // معزول الاتجاه كي لا ينقلب في النص العربي
  const RECITER_KEY = 'mq_montage_audio_reciter', INCLUDE_KEY = 'mq_montage_include_audio_in_mega', MEGA_AUDIO_KEY = 'mq_montage_mega_audio_done';

  let recitersCache = null;
  let job = null; // {reciter, pct, text} بينما يجري تنزيل
  const readReciterId = () => localStorage.getItem(RECITER_KEY) || 'alafasy';
  async function getReciters() { if (!recitersCache) recitersCache = await native().reciters(); return recitersCache; }
  const reciterById = (list, id) => list.find(r => r.id === id) || list[0];
  const surahName = n => { const s = surahs.find(x => Number(x.n) === Number(n)); return s ? getSurahName(s) : String(n); };

  /* ---------- بطاقة شاشة التنزيلات ---------- */
  async function renderCard() {
    const host = el('montageAudioDownloadCard'); if (!host) return;
    const T = tx();
    if (!native() || !native().available()) {
      host.innerHTML = `<div class="download-card montage-download-card"><div class="download-icon">${svgIcon('video')}</div><div class="download-title">${esc(T.title)}</div><div class="download-desc">${esc(T.browserOnly)}</div></div>`;
      return;
    }
    const recs = await getReciters(), current = reciterById(recs, readReciterId());
    const surahSel = Number(host.dataset.surah) || 1, scope = host.dataset.scope === 'all' ? 'all' : 'surah';
    host.innerHTML = `<div class="download-card montage-download-card">
      <div class="download-icon">${svgIcon('video')}</div><div class="download-title">${esc(T.title)}</div><div class="download-desc">${esc(T.desc)}</div>
      <label class="mqa-field">${esc(T.reciter)}<select id="mqaReciter">${recs.map(r => `<option value="${esc(r.id)}" ${r.id === current.id ? 'selected' : ''}>${esc(helpers().reciterLabel(r))}</option>`).join('')}</select></label>
      <div class="mqa-stat" id="mqaStat">…</div>
      <div class="mqa-scope" role="radiogroup"><label><input type="radio" name="mqaScope" value="surah" ${scope === 'surah' ? 'checked' : ''}> ${esc(T.scopeSurah)}</label><label><input type="radio" name="mqaScope" value="all" ${scope === 'all' ? 'checked' : ''}> ${esc(T.scopeAll)}</label></div>
      <label class="mqa-field" id="mqaSurahWrap" ${scope === 'all' ? 'hidden' : ''}>${esc(T.surah)}<select id="mqaSurah">${surahs.map(s => `<option value="${s.n}" ${Number(s.n) === surahSel ? 'selected' : ''}>${s.n}. ${esc(getSurahName(s))}</option>`).join('')}</select></label>
      <div class="mqa-actions"><button class="download-btn" id="mqaStart"></button><button class="download-btn mqa-cancel" id="mqaCancel" hidden>${esc(T.cancel)}</button></div>
      <div class="download-progress ${job ? 'active' : ''}" id="mqaProgress"><div class="progress-bar"><div class="progress-fill" id="mqaFill" style="width:${job ? job.pct : 0}%"></div></div><div class="progress-text" id="mqaText">${esc(job ? job.text : T.idle)}</div></div>
      <button class="mqa-link-btn" id="mqaDelete">${esc(T.del)}</button>
      <div class="download-status active mqa-note">${esc(T.note)} <a href="#" onclick="showAbout('montage');return false">${esc(T.terms)}</a></div></div>`;
    el('mqaReciter').onchange = e => { try { localStorage.setItem(RECITER_KEY, e.target.value); } catch (_) {} refreshStat(); window.renderMegaAudioOption?.(); };
    el('mqaSurah').onchange = e => { host.dataset.surah = e.target.value; refreshStat(); };
    host.querySelectorAll('input[name="mqaScope"]').forEach(r => r.onchange = e => { host.dataset.scope = e.target.value; const w = el('mqaSurahWrap'); if (w) w.hidden = e.target.value === 'all'; refreshStat(); });
    el('mqaStart').onclick = startFromCard; el('mqaCancel').onclick = () => native().cancel(); el('mqaDelete').onclick = deleteFromCard;
    setBusyUi(!!job); refreshStat();
  }
  function setBusyUi(busy) {
    ['mqaReciter', 'mqaSurah', 'mqaDelete'].forEach(id => { const n = el(id); if (n) n.disabled = busy; });
    document.querySelectorAll('input[name="mqaScope"]').forEach(n => n.disabled = busy);
    const start = el('mqaStart'), cancel = el('mqaCancel'); if (start) start.hidden = busy; if (cancel) cancel.hidden = !busy;
  }
  async function refreshStat() {
    const stat = el('mqaStat'); if (!stat) return;
    const T = tx(), host = el('montageAudioDownloadCard'), id = el('mqaReciter')?.value || readReciterId();
    const st = await native().status(id); if (!el('mqaStat')) return;
    const scope = host?.dataset.scope === 'all' ? 'all' : 'surah', surahNo = Number(el('mqaSurah')?.value) || 1;
    let line = T.statNone, resumeNeeded = false, surahDone = false;
    if (st && st.ayahsHave) line = T.stat(st.ayahsHave, st.ayahsTotal || 6236, st.surahsComplete || 0, helpers().formatBytes(st.bytes));
    if (st && scope === 'surah' && st.surahs?.[surahNo]) { const x = st.surahs[surahNo]; line += `\n${T.statSurah(surahName(surahNo), x.have, x.total)}`; resumeNeeded = x.have > 0 && x.have < x.total; surahDone = x.have >= x.total; }
    if (st && scope === 'all') resumeNeeded = (st.ayahsHave || 0) > 0 && (st.ayahsHave || 0) < (st.ayahsTotal || 6236);
    stat.textContent = line; stat.style.whiteSpace = 'pre-line';
    const start = el('mqaStart'); if (start) { start.textContent = resumeNeeded ? T.resume : (scope === 'all' ? T.dlAll : T.dlSurah); start.disabled = surahDone && scope === 'surah'; }
    const del = el('mqaDelete'); if (del) del.hidden = !(st && st.ayahsHave);
  }
  function progressHandler(fill, text) {
    return ev => {
      if (!ev) return; const total = ev.ayahsTotal || 1, pct = Math.min(100, Math.round((ev.ayahsDone || 0) * 100 / total));
      const msg = tx().progress(ev.ayahsDone || 0, total, pct, surahName(ev.surah));
      job = job ? {...job, pct, text: msg} : job;
      const f = el(fill), t = el(text); if (f) f.style.width = pct + '%'; if (t) t.textContent = msg;
    };
  }
  async function startFromCard() {
    const T = tx(), host = el('montageAudioDownloadCard'); if (job) { toast(T.busy); return; }
    const id = el('mqaReciter').value, recs = await getReciters(), rec = reciterById(recs, id), name = helpers().reciterLabel(rec);
    const all = host.dataset.scope === 'all', surahNo = Number(el('mqaSurah').value) || 1;
    if (all && !window.confirm(T.confirmAll(name, WHOLE_QURAN_SIZE))) return;
    job = {reciter: id, pct: 0, text: T.starting};
    const progress = el('mqaProgress'); progress?.classList.add('active'); el('mqaFill').style.width = '0%'; el('mqaText').textContent = T.starting; setBusyUi(true);
    let outcome = '';
    try {
      const res = await native().download(id, all ? 'all' : [surahNo], progressHandler('mqaFill', 'mqaText'));
      if (res?.cancelled) outcome = T.cancelled; else if (res?.failed) outcome = T.partial(res.failed); else { outcome = T.done; localStorage.removeItem(MEGA_AUDIO_KEY); }
      toast(res?.cancelled ? T.cancelled : (res?.failed ? T.partial(res.failed) : T.done));
    } catch (e) { outcome = (e && e.message === 'busy') ? T.busy : `${T.failed}: ${e && e.message ? e.message : ''}`; toast(T.failed); }
    finally { job = null; if (el('mqaText')) el('mqaText').textContent = outcome; setBusyUi(false); refreshStat(); }
  }
  async function deleteFromCard() {
    const T = tx(), id = el('mqaReciter').value, recs = await getReciters(), name = helpers().reciterLabel(reciterById(recs, id));
    if (!window.confirm(T.confirmDel(name))) return;
    try { await native().remove(id); localStorage.removeItem(MEGA_AUDIO_KEY); toast(T.deleted); } catch (e) { toast(`${T.failed}${e && e.message ? ': ' + e.message : ''}`); }
    refreshStat();
  }

  /* ---------- خيار التنزيل الشامل ---------- */
  async function renderMegaOption() {
    const box = el('megaAudioOption'); if (!box) return;
    if (!native() || !native().available()) { box.hidden = true; return; }
    const T = tx(), recs = await getReciters(), rec = reciterById(recs, readReciterId());
    const on = localStorage.getItem(INCLUDE_KEY) !== 'false';
    box.hidden = false;
    box.innerHTML = `<label class="mega-audio-label"><input type="checkbox" id="megaAudioCheck" ${on ? 'checked' : ''}> <span>${esc(T.megaLabel(helpers().reciterLabel(rec)))}</span></label><div class="mega-audio-hint">${esc(T.megaHint(WHOLE_QURAN_SIZE))}</div>`;
    el('megaAudioCheck').onchange = e => { try { localStorage.setItem(INCLUDE_KEY, e.target.checked ? 'true' : 'false'); } catch (_) {} };
  }
  const megaAudio = {
    available: () => !!(native() && native().available()),
    included: () => !!(native() && native().available()) && localStorage.getItem(INCLUDE_KEY) !== 'false',
    busy: () => !!job,
    async confirm() {
      const recs = await getReciters(), rec = reciterById(recs, readReciterId());
      return window.confirm(tx().megaConfirm(helpers().reciterLabel(rec), WHOLE_QURAN_SIZE));
    },
    /** يُنزّل صوت القرآن كاملًا للقارئ المختار؛ يعيد {ok, failed, cancelled}. onPercent(0..100) للتقدم داخل مرحلة الصوت. */
    async run(onPercent) {
      const id = readReciterId(); job = {reciter: id, pct: 0, text: tx().starting};
      try {
        const res = await native().download(id, 'all', ev => { if (ev && ev.ayahsTotal) onPercent?.(Math.min(100, Math.round(ev.ayahsDone * 100 / ev.ayahsTotal))); });
        const ok = !!res && !res.failed && !res.cancelled;
        if (ok) { try { localStorage.setItem(MEGA_AUDIO_KEY, id); } catch (_) {} } else localStorage.removeItem(MEGA_AUDIO_KEY);
        return {ok, failed: res?.failed || 0, cancelled: !!res?.cancelled};
      } catch (e) { localStorage.removeItem(MEGA_AUDIO_KEY); return {ok: false, failed: -1, cancelled: false, error: e}; }
      finally { job = null; refreshStat(); }
    },
    text: () => tx()
  };

  window.renderMontageAudioDownloadCard = renderCard;
  window.renderMegaAudioOption = renderMegaOption;
  window.MegaAudio = megaAudio;
})();
