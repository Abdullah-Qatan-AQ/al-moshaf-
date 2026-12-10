// تنزيلات مونتاج: Android يحفظها في مساحة ملفات التطبيق الدائمة، والمتصفح يستخدم Cache Storage كبديل.
const MONTAGE_AUDIO_CACHE = 'al-moshaf-montage-audio-v3';
const MONTAGE_AUDIO_INDEX = 'montage-audio-index-v1';
const MONTAGE_RECITERS = [
  {key:'ar.alafasy',name:'مشاري راشد العفاسي',folder:'Alafasy_128kbps',edition:'ar.alafasy'},
  {key:'everyayah_dussary',name:'ياسر الدوسري',folder:'Yasser_Ad-Dussary_128kbps'},
  {key:'ar.mahermuaiqly',name:'ماهر المعيقلي',folder:'MaherAlMuaiqly128kbps',edition:'ar.mahermuaiqly'},
  {key:'everyayah_qatami',name:'ناصر القطامي',folder:'Nasser_Alqatami_128kbps'},
  {key:'ar.abdulsamad',name:'عبدالباسط عبدالصمد',folder:'Abdul_Basit_Murattal_192kbps',edition:'ar.abdulsamad'},
  {key:'ar.husary',name:'محمود خليل الحصري',folder:'Husary_128kbps',edition:'ar.husary'},
  {key:'everyayah_minshawi',name:'محمد صديق المنشاوي',folder:'Minshawy_Murattal_128kbps'},
  {key:'ar.saoodshuraym',name:'سعود الشريم',folder:'Saood_ash-Shuraym_128kbps',edition:'ar.saoodshuraym'},
  {key:'ar.abdurrahmaansudais',name:'عبدالرحمن السديس',folder:'Abdurrahmaan_As-Sudais_192kbps',edition:'ar.abdurrahmaansudais'},
  {key:'everyayah_ghamadi',name:'سعد الغامدي',folder:'Ghamadi_40kbps'},
  {key:'everyayah_fares_abbad',name:'فارس عباد',folder:'Fares_Abbad_64kbps'},
  {key:'ar.muhammadjibreel',name:'محمد جبريل',folder:'Muhammad_Jibreel_128kbps',edition:'ar.muhammadjibreel'}
];
const montageAudioPlugin = () => window.Capacitor?.Plugins?.MontageBridge || null;
const safeSurah = n => Number.isInteger(Number(n)) && Number(n) >= 1 && Number(n) <= 114;
const audioIndexRead = () => { try { const rows=JSON.parse(localStorage.getItem(MONTAGE_AUDIO_INDEX)||'[]'); return Array.isArray(rows)?rows:[]; } catch (_) { return []; } };
const audioIndexWrite = rows => localStorage.setItem(MONTAGE_AUDIO_INDEX, JSON.stringify(rows));
const reciterByKey = key => MONTAGE_RECITERS.find(row=>row.key===key) || null;
const reciterName = key => reciterByKey(key)?.name || key;
const readableBytes = bytes => { const n=Number(bytes)||0; if(n<=0)return 'الحجم غير متاح'; return n>=1024*1024?`${(n/1024/1024).toFixed(1)} MB`:`${Math.max(1,Math.round(n/1024))} KB`; };
const audioSurahOptions = () => surahs.map(s => `<option value="${s.n}">${s.n}. ${escapeHtml(getSurahName(s))}</option>`).join('');
const audioEditionOptions = () => MONTAGE_RECITERS.map(r=>`<option value="${r.key}">${r.name}</option>`).join('');

async function downloadAudioSurah(edition, surah, onProgress) {
  edition=String(edition||'ar.alafasy'); surah=Number(surah);
  const reciter=reciterByKey(edition);
  if(!reciter) throw new Error('القارئ غير متاح في القائمة الموثقة');
  if(!safeSurah(surah)) throw new Error('رقم السورة غير صحيح');
  const plugin=montageAudioPlugin();
  let cachedAudioUrls=[];
  let nativeAyahCount=0;
  if(plugin?.downloadSurah){
    const listener=await plugin.addListener?.('audioDownloadProgress', event=>{
      if(event?.edition===edition&&Number(event?.surah)===surah) onProgress?.(Number(event.done)||0,Number(event.total)||0);
    });
    try { const result=await plugin.downloadSurah({edition,surah}); nativeAyahCount=Number(result?.ayahCount)||0; }
    finally { listener?.remove?.(); }
  } else {
    if(!globalThis.caches) throw new Error('التخزين دون اتصال غير متاح في هذا المتصفح');
    const editionForIndex=reciter.edition||'quran-uthmani';
    const response=await fetch(`https://api.alquran.cloud/v1/surah/${surah}/${encodeURIComponent(editionForIndex)}`);
    if(!response.ok) throw new Error(`تعذر قراءة فهرس الآيات (HTTP ${response.status})`);
    const ayahs=(await response.json())?.data?.ayahs;
    if(!Array.isArray(ayahs)||!ayahs.length) throw new Error('فهرس الآيات فارغ');
    const cache=await caches.open(MONTAGE_AUDIO_CACHE); let done=0;
    for(const ayah of ayahs){
      const fileName=`${String(surah).padStart(3,'0')}${String(ayah.numberInSurah).padStart(3,'0')}.mp3`;
      const everyAyahUrl=`https://everyayah.com/data/${reciter.folder}/${fileName}`;
      let savedUrl=null;
      if(!await cache.match(everyAyahUrl)){
        try { const audio=await fetch(everyAyahUrl); if(!audio.ok) throw new Error(`EveryAyah HTTP ${audio.status}`); await cache.put(everyAyahUrl,audio); savedUrl=everyAyahUrl; }
        catch(error){
          const fallback=String(ayah.audio||'');
          if(!reciter.edition||!fallback) throw error;
          const url=new URL(fallback);
          if(url.protocol!=='https:'||url.hostname!=='cdn.islamic.network') throw new Error('رابط تلاوة غير موثق');
          if(!await cache.match(url.href)){const audio=await fetch(url.href);if(!audio.ok)throw new Error(`تعذر تنزيل الآية ${ayah.numberInSurah}`);await cache.put(url.href,audio);}
          savedUrl=url.href;
        }
      } else savedUrl=everyAyahUrl;
      cachedAudioUrls.push(savedUrl);
      done++; onProgress?.(done,ayahs.length);
    }
  }
  const rows=audioIndexRead().filter(item=>!(item.edition===edition&&Number(item.surah)===surah));
  rows.push({edition,surah,ayahCount:cachedAudioUrls.length||nativeAyahCount,cachedUrls:cachedAudioUrls,updatedAt:Date.now()}); audioIndexWrite(rows);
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
  if(!reciterByKey(edition)||!safeSurah(surah))throw new Error('اختيار التنزيل غير صالح');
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
  content.innerHTML=`<p>اختر القارئ والسورة لتنزيلها داخل مساحة التطبيق الخاصة. لا يبدأ تنزيل أي تلاوة إلا بطلبك، وحقوق التسجيل لأصحابها.</p><div class="audio-download-form"><label>القارئ<select id="audioEdition">${audioEditionOptions()}</select></label><label>السورة<select id="audioSurah">${audioSurahOptions()}</select></label></div><button class="download-btn" id="audioDownloadButton">تنزيل تلاوة السورة</button><div class="download-progress active"><div class="progress-bar"><div class="progress-fill" id="audioProgressFill"></div></div><div class="progress-text" id="audioProgressText">لم يبدأ التنزيل</div></div><div class="audio-saved-list" id="audioSavedList"></div><p class="translation-source-note">المصدر: EveryAyah أولاً؛ وقد يتوفر CDN احتياطي لبعض القراء. لا تعرض صفحة EveryAyah ترخيص إعادة توزيع. <a href="https://alquran.cloud/terms-and-conditions" target="_blank" rel="noopener noreferrer">شروط AlQuran.cloud تخص خدمتها</a>.</p>`;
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

window.MONTAGE_RECITERS=MONTAGE_RECITERS;
window.downloadAudioSurah=downloadAudioSurah;
window.listAudioDownloads=listAudioDownloads;
window.deleteAudioSurah=deleteAudioSurah;
window.deleteAllAudioDownloads=deleteAllAudioDownloads;
window.showAudioDownload=showAudioDownload;
window.renderMontageAudioDownloadCard=renderMontageAudioDownloadCard;
