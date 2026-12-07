// تنزيلات مونتاج: Android يحفظها في مساحة ملفات التطبيق الدائمة، والمتصفح يستخدم Cache Storage كبديل.
const MONTAGE_AUDIO_CACHE = 'al-moshaf-montage-audio-v3';
const MONTAGE_AUDIO_INDEX = 'montage-audio-index-v1';
const MONTAGE_RECITERS = [
  ['ar.alafasy','مشاري راشد العفاسي'],
  ['ar.husary','محمود خليل الحصري'],
  ['ar.mahermuaiqly','ماهر المعيقلي'],
  ['ar.abdulsamad','عبدالباسط عبدالصمد'],
  ['ar.saoodshuraym','سعود الشريم'],
  ['ar.abdurrahmaansudais','عبدالرحمن السديس'],
  ['ar.muhammadjibreel','محمد جبريل']
];
const montageAudioPlugin = () => window.Capacitor?.Plugins?.MontageBridge || null;
const safeSurah = n => Number.isInteger(Number(n)) && Number(n) >= 1 && Number(n) <= 114;
const audioIndexRead = () => { try { const rows=JSON.parse(localStorage.getItem(MONTAGE_AUDIO_INDEX)||'[]'); return Array.isArray(rows)?rows:[]; } catch (_) { return []; } };
const audioIndexWrite = rows => localStorage.setItem(MONTAGE_AUDIO_INDEX, JSON.stringify(rows));
const reciterName = edition => MONTAGE_RECITERS.find(row=>row[0]===edition)?.[1] || edition;
const readableBytes = bytes => { const n=Number(bytes)||0; if(n<=0)return 'الحجم غير متاح'; return n>=1024*1024?`${(n/1024/1024).toFixed(1)} MB`:`${Math.max(1,Math.round(n/1024))} KB`; };
const audioSurahOptions = () => surahs.map(s => `<option value="${s.n}">${s.n}. ${escapeHtml(getSurahName(s))}</option>`).join('');
const audioEditionOptions = () => MONTAGE_RECITERS.map(r=>`<option value="${r[0]}">${r[1]}</option>`).join('');

async function downloadAudioSurah(edition, surah, onProgress) {
  edition=String(edition||'ar.alafasy'); surah=Number(surah);
  if(!MONTAGE_RECITERS.some(row=>row[0]===edition)) throw new Error('القارئ غير متاح في القائمة الموثقة');
  if(!safeSurah(surah)) throw new Error('رقم السورة غير صحيح');
  const plugin=montageAudioPlugin();
  let cachedAudioUrls=[];
  if(plugin?.downloadSurah){
    const listener=await plugin.addListener?.('audioDownloadProgress', event=>{
      if(event?.edition===edition&&Number(event?.surah)===surah) onProgress?.(Number(event.done)||0,Number(event.total)||0);
    });
    try { await plugin.downloadSurah({edition,surah}); }
    finally { listener?.remove?.(); }
  } else {
    if(!globalThis.caches) throw new Error('التخزين دون اتصال غير متاح في هذا المتصفح');
    const response=await fetch(`https://api.alquran.cloud/v1/surah/${surah}/${encodeURIComponent(edition)}`);
    if(!response.ok) throw new Error(`تعذر قراءة فهرس التلاوة (HTTP ${response.status})`);
    const ayahs=(await response.json())?.data?.ayahs;
    if(!Array.isArray(ayahs)||!ayahs.length) throw new Error('فهرس التلاوة فارغ');
    const cache=await caches.open(MONTAGE_AUDIO_CACHE); let done=0;
    for(const ayah of ayahs){
      const url=new URL(String(ayah.audio||''));
      if(url.protocol!=='https:'||url.hostname!=='cdn.islamic.network') throw new Error('رابط تلاوة غير موثق');
      if(!await cache.match(url.href)){const audio=await fetch(url.href);if(!audio.ok)throw new Error(`تعذر تنزيل الآية ${ayah.numberInSurah}`);await cache.put(url.href,audio);}
      cachedAudioUrls.push(url.href);
      done++; onProgress?.(done,ayahs.length);
    }
  }
  const rows=audioIndexRead().filter(item=>!(item.edition===edition&&Number(item.surah)===surah));
  rows.push({edition,surah,ayahCount:cachedAudioUrls.length,cachedUrls:cachedAudioUrls,updatedAt:Date.now()}); audioIndexWrite(rows);
  localStorage.setItem('mq_montage_selected_audio',JSON.stringify({edition,surah}));
  return {edition,surah};
}

async function listAudioDownloads(){
  const plugin=montageAudioPlugin();
  if(plugin?.listDownloads){const result=await plugin.listDownloads();return Array.isArray(result?.items)?result.items:[];}
  const rows=audioIndexRead();
  if(!globalThis.caches)return rows;
  const cache=await caches.open(MONTAGE_AUDIO_CACHE), keys=await cache.keys();
  return rows.map(row=>{
    const urls=Array.isArray(row.cachedUrls)?row.cachedUrls:[];
    const match=urls.filter(url=>keys.some(request=>request.url===url));
    return {...row,ayahCount:match.length||Number(row.ayahCount)||0,bytes:0};
  }).filter(row=>row.ayahCount>0);
}

async function deleteAudioSurah(edition,surah){
  edition=String(edition||'');surah=Number(surah);
  if(!MONTAGE_RECITERS.some(row=>row[0]===edition)||!safeSurah(surah))throw new Error('اختيار التنزيل غير صالح');
  const plugin=montageAudioPlugin();
  if(plugin?.deleteSurah) await plugin.deleteSurah({edition,surah});
  else if(globalThis.caches){
    const cache=await caches.open(MONTAGE_AUDIO_CACHE);
    const entry=audioIndexRead().find(row=>row.edition===edition&&Number(row.surah)===surah);
    for(const url of entry?.cachedUrls||[]) await cache.delete(url);
  }
  audioIndexWrite(audioIndexRead().filter(row=>!(row.edition===edition&&Number(row.surah)===surah)));
  const selected=(()=>{try{return JSON.parse(localStorage.getItem('mq_montage_selected_audio')||'null');}catch(_){return null;}})();
  if(selected?.edition===edition&&Number(selected.surah)===surah)localStorage.removeItem('mq_montage_selected_audio');
  await refreshAudioDownloads();
}

async function deleteAllAudioDownloads(){
  const plugin=montageAudioPlugin();
  if(plugin?.deleteAllDownloads) await plugin.deleteAllDownloads();
  if(globalThis.caches) await caches.delete(MONTAGE_AUDIO_CACHE);
  audioIndexWrite([]); localStorage.removeItem('mq_montage_selected_audio');
}

function audioDownloadRowsHtml(rows){
  if(!rows.length)return '<p class="audio-empty-state">لا توجد تلاوات محفوظة على هذا الجهاز.</p>';
  return rows.map(item=>{
    const s=surahs.find(row=>Number(row.n)===Number(item.surah));
    return `<div class="audio-saved-row"><div><strong>${escapeHtml(reciterName(item.edition))} · ${item.surah}. ${escapeHtml(s?getSurahName(s):'سورة '+item.surah)}</strong><small>${Number(item.ayahCount)||0} آية · ${readableBytes(item.bytes)}</small></div><button type="button" class="audio-delete-btn" onclick="deleteAudioSurah('${item.edition}',${item.surah})" aria-label="حذف التلاوة">حذف</button></div>`;
  }).join('');
}

async function refreshAudioDownloads(){
  let rows=[]; try{rows=await listAudioDownloads();}catch(e){console.warn('تعذر قراءة التلاوات المحفوظة',e);}
  const list=document.getElementById('montageAudioSavedList'); if(list)list.innerHTML=audioDownloadRowsHtml(rows);
  const modalList=document.getElementById('audioSavedList'); if(modalList)modalList.innerHTML=audioDownloadRowsHtml(rows);
  return rows;
}

async function showAudioDownload(){
  const overlay=document.getElementById('modalOverlay'),title=document.getElementById('modalTitle'),content=document.getElementById('modalContent');if(!overlay||!title||!content)return;
  title.textContent='التلاوات دون اتصال';
  content.innerHTML=`<p>اختر القارئ والسورة لتنزيلها داخل مساحة التطبيق الخاصة. لا يبدأ تنزيل أي تلاوة إلا بطلبك، وحقوق التسجيل لأصحابها.</p><div class="audio-download-form"><label>القارئ<select id="audioEdition">${audioEditionOptions()}</select></label><label>السورة<select id="audioSurah">${audioSurahOptions()}</select></label></div><button class="download-btn" id="audioDownloadButton">تنزيل تلاوة السورة</button><div class="download-progress active"><div class="progress-bar"><div class="progress-fill" id="audioProgressFill"></div></div><div class="progress-text" id="audioProgressText">لم يبدأ التنزيل</div></div><div class="audio-saved-list" id="audioSavedList"></div><p class="translation-source-note">المصدر: AlQuran.cloud وIslamic Network CDN. راجع <a href="https://alquran.cloud/terms-and-conditions" target="_blank" rel="noopener noreferrer">الشروط الرسمية</a>.</p>`;
  overlay.classList.add('active'); document.getElementById('audioDownloadButton').onclick=downloadSelectedAudio; await refreshAudioDownloads();
}

async function downloadSelectedAudio(){
  const button=document.getElementById('audioDownloadButton'),fill=document.getElementById('audioProgressFill'),text=document.getElementById('audioProgressText');if(!button)return;button.disabled=true;
  try{
    const edition=document.getElementById('audioEdition').value,surah=Number(document.getElementById('audioSurah').value);
    text.textContent='جارٍ تنزيل التلاوة إلى ملفات التطبيق…';
    await downloadAudioSurah(edition,surah,(done,total)=>{if(fill&&total)fill.style.width=Math.round(done*100/total)+'%';if(text&&total)text.textContent=`تم تنزيل ${done} من ${total} آية`;});
    if(text)text.textContent='اكتمل التنزيل؛ التلاوة جاهزة للاستخدام دون اتصال.';showToast('اكتمل تنزيل التلاوة');await refreshAudioDownloads();
  }catch(e){if(text)text.textContent=`تعذر إكمال التنزيل: ${e.message||'خطأ غير معروف'}`;showToast('تعذر تنزيل التلاوة');}
  finally{button.disabled=false;}
}

function renderMontageAudioDownloadCard(){
  const host=document.getElementById('montageAudioDownloadCard');if(!host)return;
  host.innerHTML=`<div class="download-card montage-download-card"><div class="download-icon">🎧</div><div class="download-title">التلاوات دون اتصال</div><div class="download-desc">نزّل سورة واحدة للقارئ الذي تختاره. تُحفظ على الجهاز ولا تُنزّل مكتبة كاملة تلقائيًا.</div><button class="download-btn" type="button" onclick="showAudioDownload()">اختيار تلاوة وتنزيلها</button><div class="audio-saved-list" id="montageAudioSavedList"><p class="audio-empty-state">جارٍ فحص التنزيلات…</p></div><div class="download-status active">تسجيلات القراء لا تُعامل كرخصة مفتوحة.</div></div>`;
  void refreshAudioDownloads();
  initializeMegaAudioSelectors();
}

function initializeMegaAudioSelectors(){
  const edition=document.getElementById('megaAudioEdition'),surah=document.getElementById('megaAudioSurah');
  if(edition&&!edition.options.length)edition.innerHTML=audioEditionOptions();
  if(surah&&!surah.options.length)surah.innerHTML=audioSurahOptions();
  const toggle=document.getElementById('includeMontageAudio'),settings=document.getElementById('megaAudioSelection');
  if(toggle&&settings){const update=()=>{settings.hidden=!toggle.checked;};toggle.onchange=update;update();}
}

window.downloadAudioSurah=downloadAudioSurah;
window.listAudioDownloads=listAudioDownloads;
window.deleteAudioSurah=deleteAudioSurah;
window.deleteAllAudioDownloads=deleteAllAudioDownloads;
window.showAudioDownload=showAudioDownload;
window.renderMontageAudioDownloadCard=renderMontageAudioDownloadCard;
