/* الاستماع من قارئ المصحف — يستخدم جسر Montage ومخزن التلاوات نفسه. */
(function () {
  'use strict';

  const TXT = {
    ar: {
      listen: 'استماع', title: 'استماع إلى القرآن', reciter: 'القارئ', scope: 'نطاق الاستماع',
      page: 'الصفحة الحالية', surah: 'سورة', ayah: 'آية واحدة', chooseSurah: 'اختر السورة', chooseAyah: 'رقم الآية',
      play: '▶ بدء الاستماع', starting: 'جاري تجهيز التلاوة…', preparing: (i, n) => `جاري تجهيز الصوت ${i}/${n}`,
      loading: 'جاري بدء التشغيل…', playing: (r, s, a, i, n) => `${r} • ${getSurahNameByNumber(s)} — الآية ${a} (${i}/${n})`,
      paused: 'التلاوة متوقفة مؤقتًا', stopped: 'تم إيقاف التلاوة', complete: 'اكتمل الاستماع',
      downloadError: 'تعذر تجهيز صوت الآية. تحقق من الاتصال وحاول مرة أخرى.', playerError: 'تعذر تشغيل التلاوة.',
      busy: 'هناك تنزيل صوت جارٍ. انتظر اكتماله ثم أعد المحاولة.', invalidPage: 'تعذر تحديد آيات هذه الصفحة.',
      invalidAyah: 'تحقق من رقم السورة والآية.', browserOnly: 'الاستماع والتنزيل متاحان داخل تطبيق أندرويد.',
      pause: 'إيقاف مؤقت', resume: 'استئناف', stop: 'إيقاف التلاوة'
    },
    en: {
      listen: 'Listen', title: 'Listen to Quran', reciter: 'Reciter', scope: 'Listen to',
      page: 'Current page', surah: 'Surah', ayah: 'Single ayah', chooseSurah: 'Choose surah', chooseAyah: 'Ayah number',
      play: '▶ Start listening', starting: 'Preparing recitation…', preparing: (i, n) => `Preparing audio ${i}/${n}`,
      loading: 'Starting playback…', playing: (r, s, a, i, n) => `${r} • ${getSurahNameByNumber(s)} — ayah ${a} (${i}/${n})`,
      paused: 'Recitation paused', stopped: 'Recitation stopped', complete: 'Listening complete',
      downloadError: 'Could not prepare this recitation. Check your connection and try again.', playerError: 'Could not play the recitation.',
      busy: 'An audio download is in progress. Wait for it to finish and try again.', invalidPage: 'Could not identify the ayahs on this page.',
      invalidAyah: 'Check the surah and ayah numbers.', browserOnly: 'Listening and downloads are available in the Android app.',
      pause: 'Pause', resume: 'Resume', stop: 'Stop recitation'
    },
    id: {
      listen: 'Dengarkan', title: 'Dengarkan Al-Qur’an', reciter: 'Qari', scope: 'Dengarkan',
      page: 'Halaman ini', surah: 'Surah', ayah: 'Satu ayat', chooseSurah: 'Pilih surah', chooseAyah: 'Nomor ayat',
      play: '▶ Mulai mendengarkan', starting: 'Menyiapkan tilawah…', preparing: (i, n) => `Menyiapkan audio ${i}/${n}`,
      loading: 'Memulai pemutaran…', playing: (r, s, a, i, n) => `${r} • ${getSurahNameByNumber(s)} — ayat ${a} (${i}/${n})`,
      paused: 'Tilawah dijeda', stopped: 'Tilawah dihentikan', complete: 'Selesai mendengarkan',
      downloadError: 'Audio tilawah tidak dapat disiapkan. Periksa koneksi lalu coba lagi.', playerError: 'Tilawah tidak dapat diputar.',
      busy: 'Unduhan audio sedang berlangsung. Tunggu sampai selesai lalu coba lagi.', invalidPage: 'Ayat pada halaman ini tidak dapat ditentukan.',
      invalidAyah: 'Periksa nomor surah dan ayat.', browserOnly: 'Pemutaran dan unduhan tersedia di aplikasi Android.',
      pause: 'Jeda', resume: 'Lanjutkan', stop: 'Hentikan tilawah'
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
    listenerPromise = plugin.addListener('readerPlaybackState', updatePlaybackState)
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
    if (state === 'preparing') status.textContent = tx().preparing(Number(event.index) || 0, Number(event.total) || 0);
    else if (state === 'loading') status.textContent = tx().loading;
    else if (state === 'playing') status.textContent = tx().playing(name, Number(event.surah), Number(event.ayah), Number(event.index), Number(event.total));
    else if (state === 'paused') status.textContent = tx().paused;
    else if (state === 'complete') status.textContent = tx().complete;
    else if (state === 'error') status.textContent = event.message === 'busy' ? tx().busy : (event.message?.includes('playback') ? tx().playerError : tx().downloadError);
    else if (state === 'stopped') status.textContent = tx().stopped;
    const total = Math.max(1, Number(event.total) || 1);
    const index = state === 'complete' ? total : Math.max(0, Number(event.index) || 0);
    progress.style.width = `${Math.max(0, Math.min(100, index * 100 / total))}%`;
    toggle.disabled = !['playing', 'paused'].includes(state);
    toggle.textContent = state === 'paused' ? '▶' : 'Ⅱ';
    toggle.setAttribute('aria-label', state === 'paused' ? tx().resume : tx().pause);
  }

  function showPicker(selectedSurah, selectedAyah, reciters) {
    const overlay = el('modalOverlay'), title = el('modalTitle'), content = el('modalContent');
    if (!overlay || !title || !content) return;
    const pageAyahs = currentPageAyahs();
    const pageSurahs = [...new Set(pageAyahs.map(item => Number(item.surah)))];
    const defaultSurah = Number(selectedSurah) || pageSurahs[0] || getSurahAtPage(currentPage).n;
    const defaultAyah = Number(selectedAyah) || pageAyahs.find(item => item.surah === defaultSurah)?.ayah || 1;
    const savedId = localStorage.getItem('mq_montage_audio_reciter') || 'alafasy';
    reciterNames = Object.fromEntries(reciters.map(item => [item.id, currentLang === 'ar' ? item.name : (item.nameEn || item.name)]));
    const scope = selectedAyah ? 'ayah' : 'page';
    title.textContent = tx().title;
    content.innerHTML = `<div class="reader-audio-picker" dir="${currentLang === 'ar' ? 'rtl' : 'ltr'}">
      <label>${escape(tx().reciter)}<select id="readerAudioReciter">${reciters.map(item => `<option value="${escape(item.id)}" ${item.id === savedId ? 'selected' : ''}>${escape(reciterNames[item.id] || item.name)}</option>`).join('')}</select></label>
      <label>${escape(tx().scope)}<select id="readerAudioScope"><option value="page" ${scope === 'page' ? 'selected' : ''}>${escape(tx().page)}</option><option value="surah" ${scope === 'surah' ? 'selected' : ''}>${escape(tx().surah)}</option><option value="ayah" ${scope === 'ayah' ? 'selected' : ''}>${escape(tx().ayah)}</option></select></label>
      <label class="reader-audio-surah-row" id="readerAudioSurahRow">${escape(tx().chooseSurah)}<select id="readerAudioSurah">${surahs.map(item => `<option value="${Number(item.n)}" ${Number(item.n) === defaultSurah ? 'selected' : ''}>${Number(item.n)}. ${escape(getSurahName(item))}</option>`).join('')}</select></label>
      <label class="reader-audio-ayah-row" id="readerAudioAyahRow">${escape(tx().chooseAyah)}<input id="readerAudioAyah" type="number" min="1" max="${Number(surahs.find(item => Number(item.n) === defaultSurah)?.v) || 286}" inputmode="numeric" value="${defaultAyah}"></label>
      <div class="reader-audio-picker-note">${escape(currentLang === 'ar' ? 'تُحفَظ التلاوات في المسار نفسه الذي يستخدمه قسم مونتاج. تُنزَّل الآيات الناقصة عند بدء الاستماع.' : currentLang === 'id' ? 'Tilawah disimpan di lokasi yang sama dengan Montage. Ayat yang belum tersedia diunduh saat pemutaran dimulai.' : 'Recitations use Montage’s shared audio storage. Missing ayahs download when playback starts.')}</div>
      <button class="download-btn" id="readerAudioStart">${escape(tx().play)}</button>
    </div>`;
    overlay.classList.add('active');
    const scopeNode = el('readerAudioScope'), surahNode = el('readerAudioSurah'), ayahNode = el('readerAudioAyah');
    const surahRow = el('readerAudioSurahRow'), ayahRow = el('readerAudioAyahRow');
    function refreshScope() {
      const mode = scopeNode.value;
      surahRow.hidden = mode === 'page';
      ayahRow.hidden = mode !== 'ayah';
      const item = surahs.find(row => Number(row.n) === Number(surahNode.value));
      ayahNode.max = String(Number(item?.v) || 286);
      if (Number(ayahNode.value) > Number(ayahNode.max)) ayahNode.value = ayahNode.max;
    }
    scopeNode.onchange = refreshScope;
    surahNode.onchange = refreshScope;
    refreshScope();
    el('readerAudioStart').onclick = async function () {
      const button = this;
      const mode = scopeNode.value, chosenSurah = Number(surahNode.value), chosenAyah = Number(ayahNode.value);
      let selection = [];
      if (mode === 'page') selection = pageAyahs.slice();
      else if (mode === 'surah') {
        const item = surahs.find(row => Number(row.n) === chosenSurah);
        selection = Array.from({length: Number(item?.v) || 0}, (_, index) => ({surah: chosenSurah, ayah: index + 1}));
      } else {
        const item = surahs.find(row => Number(row.n) === chosenSurah);
        if (!item || !Number.isInteger(chosenAyah) || chosenAyah < 1 || chosenAyah > Number(item.v)) {
          showToast(tx().invalidAyah);
          return;
        }
        selection = [{surah: chosenSurah, ayah: chosenAyah}];
      }
      if (!selection.length) { showToast(tx().invalidPage); return; }
      const reciterId = el('readerAudioReciter').value;
      try { localStorage.setItem('mq_montage_audio_reciter', reciterId); } catch (_) {}
      reciterNames[reciterId] = reciterNames[reciterId] || reciters.find(item => item.id === reciterId)?.name || reciterId;
      button.disabled = true;
      button.textContent = tx().starting;
      try {
        await ensurePlaybackListener();
        await native().play(reciterId, selection);
        closeModal();
      } catch (error) {
        button.disabled = false;
        button.textContent = tx().play;
        showToast(error?.message === 'busy' ? tx().busy : tx().downloadError);
      }
    };
  }

  window.openReaderAudioPicker = async function (surah, ayah) {
    if (!native()?.available?.()) { showToast(tx().browserOnly); return; }
    try {
      await ensurePlaybackListener();
      const reciters = await native().reciters();
      if (!Array.isArray(reciters) || !reciters.length) { showToast(tx().downloadError); return; }
      showPicker(surah, ayah, reciters);
    } catch (_) { showToast(tx().downloadError); }
  };

  window.toggleReaderAudioPlayback = async function () {
    if (!native()?.available?.()) return;
    try {
      if (state === 'paused') await native().resume();
      else if (state === 'playing') await native().pause();
    } catch (_) { showToast(tx().playerError); }
  };

  window.stopReaderAudioPlayback = async function () {
    if (!native()?.available?.()) return;
    try { await native().stop(); } catch (_) { showToast(tx().playerError); }
  };

  window.QuranReaderAudio = {refreshLabels, ensurePlaybackListener};
  refreshLabels();
  ensurePlaybackListener();
})();
