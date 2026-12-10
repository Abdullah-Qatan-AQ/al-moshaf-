/* قسم مونتاج: واجهة الويب المتوافقة مع تصميم المصحف، ومصدره هو قارئ القرآن نفسه. */
(function () {
  const state = {
    surah: 1, start: 1, end: 3, translation: 'ar', background: 'emerald', ratio: '9:16',
    fontSize: 25, overlay: 0.28, reciter: 'ar.alafasy', ayahs: [], loading: false, status: ''
  };
  const presets = {
    emerald: {label: 'زمردي', css: 'linear-gradient(145deg,#09261d,#1a6b4a 55%,#d4a843)'},
    night: {label: 'ليلي', css: 'linear-gradient(145deg,#080d1b,#17233d 55%,#8a6518)'},
    sand: {label: 'رملي', css: 'linear-gradient(145deg,#7c5b24,#e8c985 55%,#34270e)'},
    rose: {label: 'وردي هادئ', css: 'linear-gradient(145deg,#3e1726,#9b4d68 55%,#f0d078)'}
  };
  const reciters = (window.MONTAGE_RECITERS || []).map(reciter => [reciter.key, reciter.name]);
  const esc = value => typeof escapeHtml === 'function' ? escapeHtml(value) : String(value).replace(/[&<>"']/g, c => ({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c]));
  const selectedSurah = () => surahs.find(s => Number(s.n) === Number(state.surah)) || surahs[0];
  const el = id => document.getElementById(id);
  function pageRange() { const s = selectedSurah(); return {start: Number(s.sp), end: Number(s.ep)}; }
  function quranSelectHtml() { return surahs.map(s => `<option value="${s.n}" ${s.n === state.surah ? 'selected' : ''}>${s.n}. ${esc(getSurahName(s))}</option>`).join(''); }
  function render() {
    const root = el('montageContent'); if (!root) return;
    const s = selectedSurah();
    root.innerHTML = `
      <div class="montage-hero"><div class="montage-kicker">استوديو صناعة المقاطع القرآنية</div><h2>مونتاج</h2><p>صمّم مقطعًا قصيرًا بآيات موثقة من نفس مصدر المصحف والترجمات المعتمدة في التطبيق.</p><div class="montage-hero-actions"><button class="montage-btn primary" onclick="loadMontageAyahs()">${state.loading ? 'جاري التحميل…' : 'تحميل المعاينة'}</button><button class="montage-btn ghost" onclick="showMontageLicenses()">الحقوق والمصادر</button></div></div>
      <div class="montage-layout">
        <div class="montage-preview-card"><div id="montagePreview" class="montage-preview" style="background:${presets[state.background].css};aspect-ratio:${state.ratio.replace(':',' / ')}"><div class="montage-scrim" style="opacity:${state.overlay}"></div><div class="montage-preview-inner"><div class="montage-surah-label">${esc(getSurahName(s))}</div><div id="montagePreviewText" class="montage-preview-text">اختر سورة ثم اضغط «تحميل المعاينة»</div><div class="montage-footer">﴿ ${state.start}–${state.end} ﴾</div></div></div><div class="montage-preview-actions"><button class="montage-btn" onclick="copyMontageText()">نسخ النص والوصف</button><button class="montage-btn" onclick="exportMontageCover()">تصدير صورة الغلاف</button></div><div id="montageStatus" class="montage-status">${esc(state.status || '')}</div></div>
        <div class="montage-controls">
          <section class="montage-panel"><h3>المحتوى</h3><label>السورة<select id="montageSurah" onchange="changeMontageSurah(this.value)">${quranSelectHtml()}</select></label><div class="montage-fields"><label>من آية<input id="montageStart" type="number" min="1" max="${s.v}" value="${state.start}" onchange="updateMontageRange()"></label><label>إلى آية<input id="montageEnd" type="number" min="1" max="${s.v}" value="${state.end}" onchange="updateMontageRange()"></label></div><label>النص الظاهر<select id="montageTranslation" onchange="state.translation=this.value;loadMontageAyahs()"><option value="ar" ${state.translation==='ar'?'selected':''}>العربية</option><option value="en" ${state.translation==='en'?'selected':''}>العربية + Pickthall</option><option value="id" ${state.translation==='id'?'selected':''}>العربية + Kemenag</option><option value="both" ${state.translation==='both'?'selected':''}>العربية + الترجمتان</option></select></label></section>
          <section class="montage-panel"><h3>المظهر</h3><div class="montage-choice-grid">${Object.entries(presets).map(([key,p]) => `<button class="montage-choice ${state.background===key?'selected':''}" style="background:${p.css}" onclick="setMontageBackground('${key}')">${p.label}</button>`).join('')}</div><div class="montage-fields"><label>نسبة الفيديو<select onchange="state.ratio=this.value;render()"><option ${state.ratio==='9:16'?'selected':''}>9:16</option><option ${state.ratio==='1:1'?'selected':''}>1:1</option><option ${state.ratio==='16:9'?'selected':''}>16:9</option></select></label><label>حجم النص<input type="range" min="18" max="40" value="${state.fontSize}" oninput="state.fontSize=Number(this.value);updateMontagePreview()"></label></div><label>القارئ (للتنزيل المحلي)<select id="montageReciter">${reciters.map(r => `<option value="${r[0]}" ${r[0]===state.reciter?'selected':''}>${r[1]}</option>`).join('')}</select></label><button class="montage-btn secondary" onclick="downloadMontageSurahAudio()">تنزيل تلاوة السورة لهذا المشروع</button></section>
          <section class="montage-panel montage-checks"><label><input type="checkbox" id="montageIntro" checked> إظهار اسم السورة في الغلاف</label><label><input type="checkbox" id="montageOutro"> إضافة بطاقة ختامية بالمصادر</label><button class="montage-btn primary" onclick="saveMontageProject()">حفظ إعدادات المشروع</button></section>
        </div>
      </div>`;
    updateMontagePreview();
  }
  async function loadAyahs() {
    const s = selectedSurah(), range = pageRange(), found = [];
    const languages = state.translation === 'ar' ? ['ar'] : state.translation === 'en' ? ['ar','en'] : state.translation === 'id' ? ['ar','id'] : ['ar','en','id'];
    for (let page = range.start; page <= range.end; page++) {
      const results = await Promise.all(languages.map(lang => fetchQuranPageData(page, lang, quranEditions[lang])));
      const arabic = results[0].data.ayahs;
      arabic.forEach(a => { if (a.surah.number === s.n && a.numberInSurah >= state.start && a.numberInSurah <= state.end) {
        const item = {number:a.numberInSurah, arabic:displayAyahText(a,'ar',true)};
        for (let i=1;i<languages.length;i++) { const row=results[i].data.ayahs.find(x=>x.surah.number===a.surah.number&&x.numberInSurah===a.numberInSurah); item[languages[i]]=row ? displayAyahText(row,languages[i],false) : ''; }
        found.push(item);
      }});
      if (found.length >= state.end - state.start + 1) break;
    }
    state.ayahs = found.sort((a,b)=>a.number-b.number);
  }
  window.loadMontageAyahs = async function () { if (state.loading) return; state.loading=true; render(); try { await loadAyahs(); updateMontagePreview(); setMontageStatus(`تم تحميل ${state.ayahs.length} آية من مصدر المصحف الموحد.`); } catch(e) { setMontageStatus(`تعذر تحميل الآيات: ${e.message || 'تحقق من الاتصال'}`); } finally { state.loading=false; render(); } };
  window.changeMontageSurah = function (value) { state.surah=Number(value); state.start=1; state.end=Math.min(3,selectedSurah().v); render(); };
  window.updateMontageRange = function () { const s=selectedSurah(); state.start=Math.max(1,Math.min(s.v,Number(el('montageStart')?.value)||1)); state.end=Math.max(state.start,Math.min(s.v,Number(el('montageEnd')?.value)||state.start)); updateMontagePreview(); };
  window.setMontageBackground = function (key) { if (!presets[key]) return; state.background=key; render(); };
  function previewText() { if (!state.ayahs.length) return 'اختر سورة ثم اضغط «تحميل المعاينة»'; return state.ayahs.map(a => `﴿${a.number}﴾ ${a.arabic}${state.translation!=='ar' && a[state.translation==='both'?'en':state.translation] ? `\n${a[state.translation==='both'?'en':state.translation]}` : ''}${state.translation==='both' && a.id ? `\n${a.id}` : ''}`).join('\n\n'); }
  function updateMontagePreview() { const p=el('montagePreviewText'); if(p){p.textContent=previewText();p.style.fontSize=`${state.fontSize}px`;} const box=el('montagePreview'); if(box){box.style.background=presets[state.background].css;box.style.aspectRatio=state.ratio.replace(':',' / ');} }
  function setMontageStatus(message) { state.status=String(message || ''); const node=el('montageStatus'); if(node) node.textContent=state.status; }
  window.copyMontageText = async function () { const text=previewText()+`\n\n#قرآن #تلاوة #مونتاج\nسورة ${getSurahName(selectedSurah())}`; try { await navigator.clipboard.writeText(text); setMontageStatus('تم نسخ الآيات والوصف.'); } catch { setMontageStatus('تعذر النسخ تلقائيًا؛ حدّد النص من المعاينة.'); } };
  window.saveMontageProject = function () { localStorage.setItem('mq_montage_project',JSON.stringify({...state,updatedAt:Date.now(),ayahs:[]})); setMontageStatus('تم حفظ إعدادات مشروع مونتاج على الجهاز.'); };
  window.exportMontageCover = function () { const source=el('montagePreview'); if(!source) return; const canvas=document.createElement('canvas'), rect=source.getBoundingClientRect(), scale=2; canvas.width=rect.width*scale; canvas.height=rect.height*scale; const ctx=canvas.getContext('2d'); ctx.fillStyle=getComputedStyle(source).backgroundColor||'#123'; ctx.fillRect(0,0,canvas.width,canvas.height); ctx.scale(scale,scale); ctx.fillStyle='#fff'; ctx.textAlign='center'; ctx.font=`700 ${Math.max(18,state.fontSize)}px serif`; const lines=previewText().split('\n'); lines.slice(0,8).forEach((line,i)=>ctx.fillText(line.slice(0,80),rect.width/2,60+i*(state.fontSize+12))); const a=document.createElement('a'); a.download=`montage-${state.surah}-${state.start}-${state.end}.png`; a.href=canvas.toDataURL('image/png'); a.click(); setMontageStatus('تم تصدير صورة الغلاف.'); };
  window.showMontageLicenses = function () {
    const title = el('modalTitle'), content = el('modalContent'), overlay = el('modalOverlay');
    if (!title || !content || !overlay) return;
    title.textContent = 'تراخيص ومصادر مونتاج';
    content.innerHTML = `<div class="about-section">
      <div class="license-item"><strong>الآيات والترجمات</strong><p>النص العربي وصفحات المصحف والترجمتان Pickthall وKemenag من مستودع al-moshaf-data نفسه الذي يستخدمه قارئ الويب. عند اختيارها، يجلب الاستوديو التفسير الميسر وطبعات Sahih والفرنسية والإندونيسية من AlQuran.cloud.</p><p>يُحفظ النص العربي كما ورد في المصدر. راجع إشعارات THIRD_PARTY_NOTICES.md وملفات المصدر قبل إعادة التوزيع.</p></div>
      <div class="license-item"><strong>التلاوات عند الطلب</strong><p>يحاول التطبيق تنزيل الصوت من EveryAyah أولاً، ثم يستخدم Islamic Network CDN احتياطياً للقراء ذوي معرّف AlQuran.cloud المطابق. تضم قائمة الاستوديو 12 قارئاً، ولا تُضمّن ملفات الصوت في APK أو المستودع.</p><p>فهرس EveryAyah لا يعرض نص ترخيص لإعادة التوزيع. شروط AlQuran.cloud تخص خدماتها وتصف التنزيل للاستخدام الشخصي أو التعليمي؛ وهي لا تمنح إذناً تجارياً شاملاً. راجع <a href="https://www.everyayah.com/recitations_pages.html" target="_blank" rel="noopener noreferrer">فهرس EveryAyah</a> و<a href="https://alquran.cloud/terms-and-conditions" target="_blank" rel="noopener noreferrer">شروط AlQuran.cloud</a>.</p></div>
      <div class="license-item"><strong>الخطوط والمكتبات</strong><p>تجد الإشعارات ونصوص التراخيص في LICENSES/ وTHIRD_PARTY_NOTICES.md. تختلف شروط المكتبات والخطوط بحسب كل عنصر.</p></div>
      <div class="license-item"><strong>الخلفيات والوسائط</strong><p>تستخدم الخلفيات الافتراضية تدرجات مولدة محلياً. تأكد من حقوق الصور أو الفيديو الذي تختاره بنفسك.</p></div>
      <div class="license-item"><strong>حدود نسخة الويب الاحتياطية</strong><p>تدعم هذه الواجهة المعاينة ونسخ النص وتصدير صورة غلاف وتنزيل ملفات EveryAyah التي يسمح بها المتصفح وإدارتها في Cache Storage. قد يمنع CORS تنزيل CDN الاحتياطي. لا تصدّر فيديو MP4 مع صوت مثل استوديو Android الأصلي.</p></div>
    </div>`;
    overlay.classList.add('active');
  };
  window.downloadMontageSurahAudio = async function () { const edition=el('montageReciter')?.value||state.reciter; state.reciter=edition; const surah=state.surah; if(typeof downloadAudioSurah !== 'function'){setMontageStatus('وحدة تنزيل التلاوات غير متاحة.');return;} setMontageStatus('جاري تنزيل تلاوة السورة…'); try { await downloadAudioSurah(edition,surah,(done,total)=>setMontageStatus(`تلاوة السورة: ${done}/${total} آية`)); setMontageStatus('اكتمل تنزيل تلاوة السورة ويمكن لمونتاج استخدامها دون اتصال.'); } catch(e){setMontageStatus(`تعذر تنزيل التلاوة: ${e.message||'خطأ غير معروف'}`);} };
  window.renderMontage = function () { const saved=readStoredJSON('mq_montage_project',null); if(saved){Object.assign(state,saved);state.ayahs=[];} render(); };
})();
