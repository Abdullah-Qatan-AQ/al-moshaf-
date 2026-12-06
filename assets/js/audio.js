// تلاوات مونتاج: تنزيل عند الطلب إلى Cache Storage الخاص بالجهاز فقط.
const MONTAGE_AUDIO_CACHE = 'al-moshaf-montage-audio-v2';
const MONTAGE_RECITERS = [['ar.alafasy','مشاري العفاسي'],['ar.husary','محمود خليل الحصري'],['ar.minshawi','محمد صديق المنشاوي'],['ar.abdulbasitmurattal','عبد الباسط (مرتل)']];
async function downloadAudioSurah(edition, surah, onProgress) {
  edition = String(edition || 'ar.alafasy'); surah = Number(surah);
  if (!Number.isInteger(surah) || surah < 1 || surah > 114) throw new Error('رقم السورة غير صحيح');
  const response = await fetch(`https://api.alquran.cloud/v1/surah/${surah}/${encodeURIComponent(edition)}`);
  if (!response.ok) throw new Error(`تعذر قراءة فهرس التلاوة (HTTP ${response.status})`);
  const ayahs = (await response.json())?.data?.ayahs;
  if (!Array.isArray(ayahs) || !ayahs.length) throw new Error('فهرس التلاوة فارغ');
  const cache = await caches.open(MONTAGE_AUDIO_CACHE); let done = 0;
  for (const ayah of ayahs) {
    const url = new URL(String(ayah.audio || ''));
    if (url.protocol !== 'https:' || url.hostname !== 'cdn.islamic.network') throw new Error('رابط تلاوة غير موثق');
    if (!await cache.match(url.href)) { const audio = await fetch(url.href); if (!audio.ok) throw new Error(`تعذر تنزيل الآية ${ayah.numberInSurah}`); await cache.put(url.href, audio); }
    done++; onProgress?.(done, ayahs.length);
  }
  localStorage.setItem(`montage-audio:${edition}:${surah}`, String(Date.now()));
  localStorage.setItem('mq_montage_selected_audio', JSON.stringify({edition, surah}));
}
function audioSurahOptions() { return surahs.map(s => `<option value="${s.n}">${s.n}. ${escapeHtml(getSurahName(s))}</option>`).join(''); }
async function showAudioDownload() {
  const overlay=document.getElementById('modalOverlay'), title=document.getElementById('modalTitle'), content=document.getElementById('modalContent'); if(!overlay||!title||!content)return;
  title.textContent='تلاوة مونتاج دون اتصال';
  content.innerHTML=`<p>نزّل تلاوة السورة التي سيستخدمها مشروع «مونتاج» إلى مساحة التطبيق الخاصة. لا تُرفع التسجيلات إلى المستودع ولا تُعامل كرخصة مفتوحة.</p><label>القارئ<select id="audioEdition">${MONTAGE_RECITERS.map(x=>`<option value="${x[0]}">${x[1]}</option>`).join('')}</select></label><label>السورة<select id="audioSurah">${audioSurahOptions()}</select></label><button class="download-btn" id="audioDownloadButton">تنزيل تلاوة السورة</button><div class="download-progress active"><div class="progress-bar"><div class="progress-fill" id="audioProgressFill"></div></div><div class="progress-text" id="audioProgressText">لم يبدأ التنزيل</div></div><p class="translation-source-note">المصدر: Islamic Network عبر فهرس Al Quran Cloud. الحقوق للقراء أو أصحاب الحقوق. <a href="https://alquran.cloud/terms-and-conditions" target="_blank" rel="noopener noreferrer">الشروط الرسمية</a></p>`;
  overlay.classList.add('active'); document.getElementById('audioDownloadButton').onclick=downloadSelectedAudio;
}
async function downloadSelectedAudio() {
  const button=document.getElementById('audioDownloadButton'), fill=document.getElementById('audioProgressFill'), text=document.getElementById('audioProgressText'); if(!button)return; button.disabled=true;
  try { const edition=document.getElementById('audioEdition').value, surah=Number(document.getElementById('audioSurah').value); await downloadAudioSurah(edition,surah,(done,total)=>{fill.style.width=Math.round(done*100/total)+'%';text.textContent=`تم تنزيل ${done} من ${total} آية`;}); text.textContent='اكتمل التنزيل ويمكن لمونتاج استخدام التلاوة دون اتصال.'; showToast('اكتمل تنزيل تلاوة السورة'); } catch(e){text.textContent=`تعذر إكمال التنزيل: ${e.message||'خطأ غير معروف'}`;showToast('تعذر تنزيل التلاوة');} finally{button.disabled=false;}
}
function renderMontageAudioDownloadCard() {
  const host=document.getElementById('montageAudioDownloadCard'); if(!host)return;
  host.innerHTML=`<div class="download-card montage-download-card"><div class="download-icon">🎬</div><div class="download-title">تلاوات مونتاج</div><div class="download-desc">اختر قارئًا وسورة لتنزيل الصوت الذي سيستخدمه قسم مونتاج دون اتصال. لا تُنزّل التلاوات تلقائيًا.</div><button class="download-btn" onclick="showAudioDownload()">🎧 اختيار وتنزيل تلاوة سورة</button><div class="download-status active">التسجيلات تحفظ محليًا فقط وتبقى حقوقها لأصحابها.</div></div>`;
}
window.renderMontageAudioDownloadCard=renderMontageAudioDownloadCard;
