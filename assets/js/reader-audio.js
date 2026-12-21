/* الاستماع من قارئ المصحف — يستخدم جسر Montage ومخزن التلاوات نفسه. */
(function () {
  'use strict';

  const TXT = {
    ar: {
      listen: 'استماع', title: 'استماع إلى القرآن', reciter: 'القارئ', scope: 'نطاق الاستماع',
      page: 'الصفحة الحالية', count: 'عدد محدد من الآيات', fullSurah: 'السورة كاملة',
      chooseSurah: 'اختر السورة', startAyah: 'ابدأ من الآية', ayahCount: 'عدد الآيات', repeat: 'التكرار',
      repeatOnce: 'مرة واحدة', repeatTwice: 'مرتان', repeatThree: '٣ مرات', repeatFive: '٥ مرات', repeatTen: '١٠ مرات', repeatForever: 'بلا توقف',
      play: '▶ بدء الاستماع', starting: 'جاري تجهيز التلاوة…', preparing: (i, n) => `جاري تجهيز الصوت ${i}/${n}`,
      loading: 'جاري بدء التشغيل…', playing: (r, s, a, i, n) => `${r} • ${getSurahNameByNumber(s)} — الآية ${a} (${i}/${n})`,
      repeatStatus: (cycle, count) => count === 0 ? `تكرار مستمر • الدورة ${cycle}` : count > 1 ? `الدورة ${cycle} من ${count}` : '',
      paused: 'التلاوة متوقفة مؤقتًا', stopped: 'تم إيقاف التلاوة', complete: 'اكتمل الاستماع',
      downloadError: detail => `تعذر تنزيل التلاوة. تحقق من الاتصال${detail ? ` (${detail})` : ''}.`, playerError: detail => `تعذر تشغيل التلاوة${detail ? ` (${detail})` : ''}.`,
      networkError: detail => `تعذر الاتصال بمصدر التلاوة${detail ? ` (${detail})` : ''}.`,
      busy: 'هناك تنزيل صوت جارٍ. انتظر اكتماله ثم أعد المحاولة.', invalidPage: 'تعذر تحديد آيات هذه الصفحة.',
      invalidRange: 'تحقق من رقم الآية وعدد الآيات.', browserOnly: 'الاستماع والتنزيل متاحان داخل تطبيق أندرويد.',
      pause: 'إيقاف مؤقت', resume: 'استئناف', stop: 'إيقاف التلاوة',
      note: 'يمكنك تشغيل الصفحة الحالية أو اختيار سورة وعدد الآيات أو تشغيل السورة كاملة. تُحفَظ التلاوات في مخزن مونتاج نفسه.'
    },
    en: {
      listen: 'Listen', title: 'Listen to Quran', reciter: 'Reciter', scope: 'Listen to',
      page: 'Current page', count: 'A number of ayahs', fullSurah: 'Full surah',
      chooseSurah: 'Choose surah', startAyah: 'Start at ayah', ayahCount: 'Number of ayahs', repeat: 'Repeat',
      repeatOnce: 'Once', repeatTwice: 'Twice', repeatThree: '3 times', repeatFive: '5 times', repeatTen: '10 times', repeatForever: 'Continuously',
      play: '▶ Start listening', starting: 'Preparing recitation…', preparing: (i, n) => `Preparing audio ${i}/${n}`,
      loading: 'Starting playback…', playing: (r, s, a, i, n) => `${r} • ${getSurahNameByNumber(s)} — ayah ${a} (${i}/${n})`,
      repeatStatus: (cycle, count) => count === 0 ? `Continuous • cycle ${cycle}` : count > 1 ? `Cycle ${cycle} of ${count}` : '',
      paused: 'Recitation paused', stopped: 'Recitation stopped', complete: 'Listening complete',
      downloadError: detail => `Could not download the recitation. Check your connection${detail ? ` (${detail})` : ''}.`, playerError: detail => `Could not play the recitation${detail ? ` (${detail})` : ''}.`,
      networkError: detail => `Could not connect to the recitation source${detail ? ` (${detail})` : ''}.`,
      busy: 'An audio download is in progress. Wait for it to finish and try again.', invalidPage: 'Could not identify the ayahs on this page.',
      invalidRange: 'Check the start ayah and ayah count.', browserOnly: 'Listening and downloads are available in the Android app.',
      pause: 'Pause', resume: 'Resume', stop: 'Stop recitation',
      note: 'Play the current page, choose a surah and ayah count, or play a full surah. Audio uses Montage’s shared store.'
    },
    id: {
      listen: 'Dengarkan', title: 'Dengarkan Al-Qur’an', reciter: 'Qari', scope: 'Dengarkan',
      page: 'Halaman ini', count: 'Jumlah ayat tertentu', fullSurah: 'Surah lengkap',
      chooseSurah: 'Pilih surah', startAyah: 'Mulai dari ayat', ayahCount: 'Jumlah ayat', repeat: 'Pengulangan',
      repeatOnce: 'Sekali', repeatTwice: 'Dua kali', repeatThree: '3 kali', repeatFive: '5 kali', repeatTen: '10 kali', repeatForever: 'Terus-menerus',
      play: '▶ Mulai mendengarkan', starting: 'Menyiapkan tilawah…', preparing: (i, n) => `Menyiapkan audio ${i}/${n}`,
      loading: 'Memulai pemutaran…', playing: (r, s, a, i, n) => `${r} • ${getSurahNameByNumber(s)} — ayat ${a} (${i}/${n})`,
      repeatStatus: (cycle, count) => count === 0 ? `Terus-menerus • putaran ${cycle}` : count > 1 ? `Putaran ${cycle} dari ${count}` : '',
      paused: 'Tilawah dijeda', stopped: 'Tilawah dihentikan', complete: 'Selesai mendengarkan',
      downloadError: detail => `Audio tilawah tidak dapat diunduh. Periksa koneksi${detail ? ` (${detail})` : ''}.`, playerError: detail => `Tilawah tidak dapat diputar${detail ? ` (${detail})` : ''}.`,
      networkError: detail => `Tidak dapat terhubung ke sumber tilawah${detail ? ` (${detail})` : ''}.`,
      busy: 'Unduhan audio sedang berlangsung. Tunggu sampai selesai lalu coba lagi.', invalidPage: 'Ayat pada halaman ini tidak dapat ditentukan.',
      invalidRange: 'Periksa ayat awal dan jumlah ayat.', browserOnly: 'Pemutaran dan unduhan tersedia di aplikasi Android.',
      pause: 'Jeda', resume: 'Lanjutkan', stop: 'Hentikan tilawah',
      note: 'Putar halaman ini, pilih surah dan jumlah ayat, atau putar seluruh surah. Audio memakai penyimpanan Montage yang sama.'
    }
  };
  const tx = () => TXT[typeof currentLang === 'string' && TXT[currentLang] ? currentLang : 'ar'];
  const el = id => document.getElementById(id);
  const escape = value => typeof escapeHtml === 'function' ? escapeHtml(value) : String(value).replace(/[&<>"']/g, c => ({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c]));
  const native = () => window.MontageNative;
  let listenerPromise = null;
  let state = 'idle';
  let reciterNames = {};

  function getSurahNameByNumber(number) {
    const item = (typeof surahs !== 'undefined' ? surahs : []).find(row => Number(row.n) === Number(number));
    return item ? getSurahName(item) : String(number);
  }

  function currentPageAyahs() {
    if (Number(window.__readerPageNumber) !== Number(currentPage)) return [];
    return Array.isArray(window.__readerPageAyahs) ? window.__readerPageAyahs : [];
  }

  function refreshLabels() {
    const button = el('readerAudioOpen');
    if (button) {
      button.innerHTML = `▶ <span>${escape(tx().listen)}</span>`;
      button.setAttribute('aria-label', tx().listen);
    }
    const toggle = el('readerAudioToggle');
    if (toggle) toggle.setAttribute('aria-label', state === 'paused' ? tx().resume : tx().pause);
    const stop = document.querySelector('.reader-audio-stop');
    if (stop) stop.setAttribute('aria-label', tx().stop);
  }

  function ensurePlaybackListener() {
    if (listenerPromise) return listenerPromise;
    const plugin = native()?.plugin?.();
    if (!plugin?.addListener) return Promise.resolve(false);
    listenerPromise = Promise.resolve()
      .then(() => plugin.addListener('readerPlaybackState', updatePlaybackState))
      .then(() => true)
      .catch(() => { listenerPromise = null; return false; });
    return listenerPromise;
  }

  function updatePlaybackState(event) {
    if (!event || !event.state) return;
    state = event.state;
    const bar = el('readerAudioBar'), status = el('readerAudioStatus'), progress = el('readerAudioProgress');
    const toggle = el('readerAudioToggle');
    if (!bar || !status || !progress || !toggle) return;
    bar.hidden = state === 'stopped';
    const name = reciterNames[event.reciter] || event.reciter || '';
    const cycle = Number(event.cycle) || 1;
    const repeatValue = Number(event.repeatCount);
    const repeatCount = Number.isFinite(repeatValue) ? repeatValue : 1;
    const repeatText = tx().repeatStatus(cycle, repeatCount);
    const detail = event.message ? String(event.message).slice(0, 160) : '';
    if (state === 'preparing') status.textContent = tx().preparing(Number(event.index) || 0, Number(event.total) || 0);
    else if (state === 'loading') status.textContent = tx().loading;
    else if (state === 'playing') status.textContent = [tx().playing(name, Number(event.surah), Number(event.ayah), Number(event.index), Number(event.total)), repeatText].filter(Boolean).join(' • ');
    else if (state === 'paused') status.textContent = tx().paused;
    else if (state === 'complete') status.textContent = tx().complete;
    else if (state === 'error') {
      if (event.code === 'busy' || event.message === 'busy') status.textContent = tx().busy;
      else if (event.code === 'playback') status.textContent = tx().playerError(detail);
      else if (event.code === 'network') status.textContent = tx().networkError(detail);
      else status.textContent = tx().downloadError(detail);
    }
    else if (state === 'stopped') status.textContent = tx().stopped;
    const total = Math.max(1, Number(event.total) || 1);
    const index = state === 'complete' ? total : Math.max(0, Number(event.index) || 0);
    progress.style.width = `${Math.max(0, Math.min(100, index * 100 / total))}%`;
    toggle.disabled = !['playing', 'paused'].includes(state);
    toggle.textContent = state === 'paused' ? '▶' : 'Ⅱ';
    toggle.setAttribute('aria-label', state === 'paused' ? tx().resume : tx().pause);
  }

  function showPicker(reciters) {
    const overlay = el('modalOverlay'), title = el('modalTitle'), content = el('modalContent');
    if (!overlay || !title || !content) return;
    const pageAyahs = currentPageAyahs();
    const pageSurahs = [...new Set(pageAyahs.map(item => Number(item.surah)))];
    const defaultSurah = pageSurahs[0] || Number(getSurahAtPage(currentPage)?.n) || 1;
    const defaultAyah = pageAyahs.find(item => Number(item.surah) === defaultSurah)?.ayah || 1;
    const savedId = localStorage.getItem('mq_montage_audio_reciter') || 'alafasy';
    reciterNames = Object.fromEntries(reciters.map(item => [item.id, currentLang === 'ar' ? item.name : (item.nameEn || item.name)]));
    title.textContent = tx().title;
    content.innerHTML = `<div class="reader-audio-picker" dir="${currentLang === 'ar' ? 'rtl' : 'ltr'}">
      <label>${escape(tx().reciter)}<select id="readerAudioReciter">${reciters.map(item => `<option value="${escape(item.id)}" ${item.id === savedId ? 'selected' : ''}>${escape(reciterNames[item.id] || item.name)}</option>`).join('')}</select></label>
      <label>${escape(tx().scope)}<select id="readerAudioScope">
        <option value="page">${escape(tx().page)}</option>
        <option value="count">${escape(tx().count)}</option>
        <option value="surah">${escape(tx().fullSurah)}</option>
      </select></label>
      <label class="reader-audio-surah-row" id="readerAudioSurahRow">${escape(tx().chooseSurah)}<select id="readerAudioSurah">${surahs.map(item => `<option value="${Number(item.n)}" ${Number(item.n) === defaultSurah ? 'selected' : ''}>${Number(item.n)}. ${escape(getSurahName(item))}</option>`).join('')}</select></label>
      <label class="reader-audio-range-row" id="readerAudioStartRow">${escape(tx().startAyah)}<input id="readerAudioStartAyah" type="number" min="1" max="286" inputmode="numeric" value="${defaultAyah}"></label>
      <label class="reader-audio-range-row" id="readerAudioCountRow">${escape(tx().ayahCount)}<input id="readerAudioCount" type="number" min="1" max="286" inputmode="numeric" value="10"></label>
      <label>${escape(tx().repeat)}<select id="readerAudioRepeat">
        <option value="1">${escape(tx().repeatOnce)}</option><option value="2">${escape(tx().repeatTwice)}</option>
        <option value="3">${escape(tx().repeatThree)}</option><option value="5">${escape(tx().repeatFive)}</option>
        <option value="10">${escape(tx().repeatTen)}</option><option value="0">${escape(tx().repeatForever)}</option>
      </select></label>
      <div class="reader-audio-picker-note">${escape(tx().note)}</div>
      <button class="download-btn" id="readerAudioStart">${escape(tx().play)}</button>
    </div>`;
    overlay.classList.add('active');
    const scopeNode = el('readerAudioScope'), surahNode = el('readerAudioSurah');
    const startAyahNode = el('readerAudioStartAyah'), countNode = el('readerAudioCount');
    const surahRow = el('readerAudioSurahRow'), startRow = el('readerAudioStartRow'), countRow = el('readerAudioCountRow');
    function refreshScope(updateDefaultAyah) {
      const mode = scopeNode.value;
      surahRow.hidden = mode === 'page';
      startRow.hidden = mode !== 'count';
      countRow.hidden = mode !== 'count';
      const item = surahs.find(row => Number(row.n) === Number(surahNode.value));
      const maxAyah = Number(item?.v) || 286;
      startAyahNode.max = String(maxAyah);
      if (updateDefaultAyah) {
        startAyahNode.value = String(Number(pageAyahs.find(row => Number(row.surah) === Number(surahNode.value))?.ayah) || 1);
      }
      const start = Math.max(1, Math.min(maxAyah, Number(startAyahNode.value) || 1));
      startAyahNode.value = String(start);
      countNode.max = String(maxAyah - start + 1);
      if (Number(countNode.value) > Number(countNode.max)) countNode.value = countNode.max;
    }
    scopeNode.onchange = () => refreshScope(false);
    surahNode.onchange = () => refreshScope(true);
    startAyahNode.onchange = () => refreshScope(false);
    refreshScope(false);
    el('readerAudioStart').onclick = async function () {
      const button = this;
      const mode = scopeNode.value, chosenSurah = Number(surahNode.value);
      const item = surahs.find(row => Number(row.n) === chosenSurah);
      let selection = [];
      if (mode === 'page') selection = pageAyahs.slice();
      else if (mode === 'surah') {
        selection = Array.from({length: Number(item?.v) || 0}, (_, index) => ({surah: chosenSurah, ayah: index + 1}));
      } else {
        const startAyah = Number(startAyahNode.value), count = Number(countNode.value), total = Number(item?.v) || 0;
        if (!item || !Number.isInteger(startAyah) || !Number.isInteger(count) || startAyah < 1 || count < 1 || startAyah + count - 1 > total) {
          showToast(tx().invalidRange);
          return;
        }
        selection = Array.from({length: count}, (_, index) => ({surah: chosenSurah, ayah: startAyah + index}));
      }
      if (!selection.length) { showToast(tx().invalidPage); return; }
      if (selection.length > 286) { showToast(tx().invalidRange); return; }
      const reciterId = el('readerAudioReciter').value;
      const repeatCount = Number(el('readerAudioRepeat').value);
      try { localStorage.setItem('mq_montage_audio_reciter', reciterId); } catch (_) {}
      reciterNames[reciterId] = reciterNames[reciterId] || reciters.find(item => item.id === reciterId)?.name || reciterId;
      button.disabled = true;
      button.textContent = tx().starting;
      try {
        await ensurePlaybackListener();
        await native().play(reciterId, selection, repeatCount);
        closeModal();
      } catch (error) {
        button.disabled = false;
        button.textContent = tx().play;
        const message = String(error?.message || '');
        showToast(message === 'busy' ? tx().busy : tx().downloadError(message));
      }
    };
  }

  window.openReaderAudioPicker = async function () {
    if (!native()?.available?.()) { showToast(tx().browserOnly); return; }
    try {
      await ensurePlaybackListener();
      const reciters = await native().reciters();
      if (!Array.isArray(reciters) || !reciters.length) { showToast(tx().downloadError('')); return; }
      showPicker(reciters);
    } catch (error) { showToast(tx().downloadError(String(error?.message || ''))); }
  };

  window.toggleReaderAudioPlayback = async function () {
    if (!native()?.available?.()) return;
    try {
      if (state === 'paused') await native().resume();
      else if (state === 'playing') await native().pause();
    } catch (_) { showToast(tx().playerError('')); }
  };

  window.stopReaderAudioPlayback = async function () {
    if (!native()?.available?.()) return;
    try { await native().stop(); } catch (_) { showToast(tx().playerError('')); }
  };

  window.QuranReaderAudio = {refreshLabels, ensurePlaybackListener};
  refreshLabels();
  ensurePlaybackListener();
})();
