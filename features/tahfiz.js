(function () {
  'use strict';
  const REVIEW_KEY = 'quranlab_tahfiz_reviews_v1';
  const state = {
    ready:false, mode:'memorize', surahNumber:1, ayahs:[], ayahIndex:0,
    listening:false, startingListening:false, cancelStartRequested:false, plugin:null, listeners:[],
    revealed:false, liveReveal:false, tajweed:false, attempted:false, repeatPlan:null,
    currentWord:0, positionKnown:false, positionWordComplete:false, positionTracker:null, stableTokenIds:[], positionHintShown:false, positionReferenceReady:false, noSpeechTimer:null, feedbackFlags:[], experimentalEnabled:true, speechSeen:false,
    evaluating:false, feedbackPromise:null, finishedHandled:false,
    takeStartIndex:0, takeAyahs:[], repeatAttemptCounted:false, endResultPending:false, finalChunk:false, lastScrolledAyahIndex:-1
  };
  const $ = id => document.getElementById(id);
  const arabicDigits = n => String(n).replace(/\d/g, d => '٠١٢٣٤٥٦٧٨٩'[d]);
  const evaluationTools = window.TahfizEvaluation;
  const experimentalClasses = ['vowel_sub','vowel_del','vowel_ins','short_to_long','long_to_short','cons_sub','cons_del'];
  const classLabels = {vowel_sub:'تغيير حركة محتمل',vowel_del:'حذف حركة محتمل',vowel_ins:'إضافة حركة محتملة',short_to_long:'مدّ محتمل بدل حركة قصيرة',long_to_short:'حركة قصيرة محتملة بدل مدّ',cons_sub:'تبديل حرف محتمل',cons_del:'حذف حرف محتمل'};
  const verseWords = text => evaluationTools.verseWords(text);
  const verseDisplayTokens = text => String(text || '').trim().split(/\s+/u).filter(Boolean);
  const isOrnament = token => /^[۞۩ۛ]+$/u.test(String(token || ''));
  const escapeHtml = value => String(value ?? '').replace(/[&<>"']/g, c => ({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c]));
  function feedback(text, type) { const el = $('recitationFeedback'); if (el) { el.textContent = text; el.className = `recitation-feedback ${type || ''}`; } }
  function setLiveStatus(text, type) { const el = $('recitationLiveStatus'), className = `recitation-live-status ${type || ''}`; if (el && (el.textContent !== text || el.className !== className)) { el.textContent = text; el.className = className; } }
  function setListeningVisual(active) { const wave = $('recitationWave'); if (wave) wave.classList.toggle('active', Boolean(active)); }
  function readReviews() { try { const value = JSON.parse(localStorage.getItem(REVIEW_KEY) || '{}'); return value && typeof value === 'object' && !Array.isArray(value) ? value : {}; } catch (_) { return {}; } }
  function saveReviews(data) { try { localStorage.setItem(REVIEW_KEY, JSON.stringify(data)); } catch (_) { feedback('تعذر حفظ خطة المراجعة على هذا الجهاز.', 'warn'); } }
  function itemKey(surah, ayah) { return `${Number(surah)}:${Number(ayah)}`; }
  function selectedSurah() { return window.surahs?.find(s => Number(s.n) === Number($('recitationSurahSelect')?.value)); }
  function populateAyahRange(preserve) {
    const surah = selectedSurah(), from = $('recitationFromAyah'), to = $('recitationToAyah');
    if (!surah || !from || !to) return;
    const oldFrom = preserve ? Number(from.value) : 1, oldTo = preserve ? Number(to.value) : Math.min(10, Number(surah.v));
    const options = Array.from({length:Number(surah.v)}, (_,i) => `<option value="${i+1}">الآية ${arabicDigits(i+1)}</option>`).join('');
    from.innerHTML = options; to.innerHTML = options;
    from.value = String(Math.min(Number(surah.v), Math.max(1, oldFrom || 1)));
    to.value = String(Math.min(Number(surah.v), Math.max(Number(from.value), oldTo || Number(surah.v))));
  }
  function renderRepeatControls() {
    const plan = state.repeatPlan, target = $('recitationRepeatAyah'), count = $('recitationRepeatCount');
    const begin = $('recitationBeginRepeatBtn'), log = $('recitationLogRepeatBtn'), cancel = $('recitationCancelRepeatBtn'), progress = $('recitationRepeatProgress');
    if (target) {
      target.innerHTML = state.ayahs.length ? state.ayahs.map((ayah,index) => `<option value="${index}">الآية ${arabicDigits(ayah.number)}</option>`).join('') : '<option value="">ابدأ الجلسة أولاً</option>';
      target.disabled = !state.ayahs.length || Boolean(plan?.active);
      if (state.ayahs.length) target.value = String(plan ? Math.max(0,state.ayahs.findIndex(a => Number(a.number) === plan.ayahNumber)) : state.ayahIndex);
    }
    if (begin) begin.disabled = !state.ayahs.length || Boolean(plan?.active);
    if (log) log.disabled = !plan?.active || state.repeatAttemptCounted;
    if (cancel) cancel.disabled = !plan?.active;
    if (count) count.disabled = Boolean(plan?.active);
    const bar=$('recitationRepeatBar');if(bar)bar.style.width=plan?.total?`${Math.round((plan.done/plan.total)*100)}%`:'0%';
    if (progress) {
      if (plan?.active) progress.textContent = `الآية ${arabicDigits(plan.ayahNumber)}: أتممت ${arabicDigits(plan.done)} من ${arabicDigits(plan.total)}. يُحتسب التسميع الصوتي عند إنهاء المحاولة؛ ويمكن تسجيل المحاولة يدوياً عند الحاجة.`;
      else if (plan?.done >= plan?.total && plan?.total) progress.textContent = `اكتمل تكرار الآية ${arabicDigits(plan.ayahNumber)} ${arabicDigits(plan.total)} مرات. اختر آية أخرى أو ابدأ من جديد.`;
      else progress.textContent = 'اختر آية وعدد مرات التسميع ثم ابدأ. يُحتسب كل تسجيل صوتي مكتمل تلقائياً، من دون مقارنة التفريغ بالآية.';
    }
  }
  function renderRatings() { document.querySelectorAll('[data-review-rating]').forEach(button => { button.disabled = !state.attempted; }); }
  function renderResults(summary, badge) {
    const panel = $('recitationResults'); if (!panel) return;
    panel.hidden = false;
    if ($('recitationResultTitle')) $('recitationResultTitle').textContent = 'مراجعة المحاولة';
    if ($('recitationResultBadge')) $('recitationResultBadge').textContent = badge || '';
    if ($('recitationResultSummary')) $('recitationResultSummary').textContent = summary;
    const list = $('recitationResultItems'); if (!list) return;
    const groups = new Map();
    for (const flag of state.feedbackFlags) {
      if (!groups.has(flag.ayahIndex)) groups.set(flag.ayahIndex, []);
      groups.get(flag.ayahIndex).push(flag);
    }
    list.innerHTML = Array.from(groups.entries()).map(([index, flags]) => {
      const labels = Array.from(new Set(flags.map(flag => classLabels[flag.className] || 'اختلاف صوتي محتمل')));
      const number = Number(state.ayahs[index]?.number) || index + 1;
      return `<div class="recitation-result-row has-flag"><span>الآية ${arabicDigits(number)}<br><small>${escapeHtml(labels.join('، '))}</small></span><button type="button" data-flag-ayah="${index}">تدرّب على الآية</button></div>`;
    }).join('');
    list.querySelectorAll('[data-flag-ayah]').forEach(button => button.addEventListener('click', () => prepareFlaggedRepeat(Number(button.dataset.flagAyah))));
  }
  async function prepareFlaggedRepeat(index) {
    if (!Number.isInteger(index) || !state.ayahs[index]) return;
    if (state.listening || state.feedbackPromise) await stopListening();
    const target = $('recitationRepeatAyah');
    if (target) target.value = String(index);
    await startRepeatPlan();
    $('recitationRepeatPanel')?.scrollIntoView({behavior:'smooth', block:'nearest'});
  }
  function renderVerse() {
    const verse = $('recitationVerse'); if (!verse) return;
    verse.innerHTML = state.ayahs.map((ayah,index) => {
      const parts = verseDisplayTokens(ayah.text);
      const isCurrentPlace = index === state.ayahIndex && state.positionKnown;
      const position = isCurrentPlace ? state.currentWord : -1;
      const liveTakeIndex = index - state.takeStartIndex;
      const live = state.liveReveal && state.positionKnown && liveTakeIndex >= 0 && liveTakeIndex < state.takeAyahs.length;
      const showBasmala = state.revealed || (live && index <= state.ayahIndex);
      const concealed = !state.revealed && !live;
      const renderWord = (part,wordIndex) => {
        const flags = state.feedbackFlags.filter(item => Number(item.ayahIndex) === index && Number(item.word) === wordIndex);
        const classes = `recitation-ayah-word${position === wordIndex ? ' current-place' : ''}${flags.length ? ' experimental-flag' : ''}`;
        const title = flags.map(item => classLabels[item.className] || 'اختلاف صوتي محتمل').join('؛ ');
        return `<span class="${classes}"${title ? ` title="${escapeHtml(title)}"` : ''}>${escapeHtml(part)}</span>`;
      };
      let wordIndex = 0;
      let text;
      if (state.revealed) text = parts.map(part => {
        if (isOrnament(part)) return `<span class="recitation-ayah-ornament" aria-hidden="true">${escapeHtml(part)}</span>`;
        return renderWord(part,wordIndex++);
      }).join(' ');
      else if (live) text = parts.map(part => {
        if (isOrnament(part)) return `<span class="recitation-ayah-ornament" aria-hidden="true">${escapeHtml(part)}</span>`;
        const currentWord = wordIndex++;
        const alreadyReached = index < state.ayahIndex || (index === state.ayahIndex && currentWord <= state.currentWord);
        return alreadyReached ? renderWord(part,currentWord) : '<span class="recitation-token pending" aria-hidden="true"></span>';
      }).join(' ');
      else text = '<span class="recitation-hidden-copy" aria-label="النص مخفي. سيظهر تدريجيًا مع القراءة."></span>';
      const basmala = showBasmala && ayah.separateBasmalaText ? `<div class="recitation-basmala${isCurrentPlace && state.currentWord === -1 ? ' current-place' : ''}">${escapeHtml(ayah.separateBasmalaText)}</div>` : '';
      return `<div class="recitation-page-ayah ${index===state.ayahIndex?'active':''} ${index<state.ayahIndex?'completed':''} ${state.repeatPlan?.active && Number(ayah.number)===Number(state.repeatPlan.ayahNumber)?'repeat-target':''}"><span class="recitation-ayah-number">${arabicDigits(ayah.number)}</span>${basmala}<span class="recitation-ayah-text ${concealed?'concealed':''}">${text}</span></div>`;
    }).join('');
      if (state.listening && state.lastScrolledAyahIndex !== state.ayahIndex) {
        verse.querySelector('.recitation-page-ayah.active')?.scrollIntoView({block:'nearest',behavior:'smooth'});
        state.lastScrolledAyahIndex = state.ayahIndex;
      }
    const current=state.ayahs[state.ayahIndex], percent=evaluationTools.calculateProgressPercent(state.ayahs.length,state.ayahIndex,state.currentWord,verseWords(current?.text).length,state.positionKnown);
    if ($('recitationCurrentWord')) $('recitationCurrentWord').textContent=current?(state.positionKnown?`موضع التعرّف: ${state.currentWord<0?'البسملة':`الكلمة ${arabicDigits(state.currentWord+1)}`} — مؤشر موقع فقط، لا حكم على التلاوة`:`الآية ${arabicDigits(current.number)} من ${arabicDigits(state.ayahs.length)}`):'';
    if ($('recitationProgress')) $('recitationProgress').textContent=`${arabicDigits(percent)}٪`;
    if ($('recitationProgressBar')) $('recitationProgressBar').style.width=`${percent}%`;
    const reveal=$('recitationRevealBtn'); if(reveal){reveal.textContent=state.revealed?'العودة للكشف التدريجي':'إظهار النص كاملًا';reveal.setAttribute('aria-pressed',String(state.revealed));}
    const tajweed=$('recitationTajweedBtn'); if(tajweed){tajweed.textContent=`وضع التجويد: ${state.tajweed?'مفعّل':'إيقاف'}`;tajweed.setAttribute('aria-pressed',String(state.tajweed));}
    if ($('recitationTajweedGuide')) $('recitationTajweedGuide').hidden=!state.tajweed;
    renderRepeatControls(); renderRatings();
  }
  function applyLivePosition(position) {
    if (!position || !Number.isInteger(position.ayahIndex) || position.ayahIndex < 0 || position.ayahIndex >= state.ayahs.length || !Number.isInteger(position.word)) return false;
    const nextAyah = position.ayahIndex, localWord = position.word;
    if (state.positionKnown && (nextAyah < state.ayahIndex || (nextAyah === state.ayahIndex && localWord < state.currentWord))) return false;
    state.liveReveal = true;
    state.positionWordComplete = position.wordComplete === true;
    if (!state.positionKnown || nextAyah !== state.ayahIndex || localWord !== state.currentWord) {
      state.ayahIndex = nextAyah;
      state.currentWord = localWord;
      state.positionKnown = true;
      renderVerse();
      feedback(`موضع التعرّف: الآية ${arabicDigits(state.ayahs[nextAyah].number)}، ${localWord < 0 ? 'البسملة' : `الكلمة ${arabicDigits(localWord + 1)}`}. مؤشر للموقع فقط، لا حكم على التلاوة.`, 'info');
    }
    setLiveStatus('تُعرض الكلمات من نصّ المصحف بحسب موضع القراءة؛ لا يصدر حكم على التلاوة أثناءها.', 'active');
    return true;
  }
  async function loadSurah(number) {
    const selected=window.surahs?.find(s=>Number(s.n)===Number(number)); if(!selected) throw new Error('surah');
    const pages=[];
    for(let page=Number(selected.sp);page<=Number(selected.ep);page+=1){
      const key=`page_ar_${page}`; let data=window.db?await window.dbGet('pages',key):null;
      if(!data&&navigator.onLine&&typeof window.fetchQuranPageData==='function'){
        const result=await window.fetchQuranPageData(page,'ar',window.quranEditions?.ar);
        if(result?.code===200&&result.data?.ayahs){data={schemaVersion:2,ayahs:result.data.ayahs,pageNum:key,lang:'ar'};if(window.db)await window.dbPut('pages',data);}
      }
      if(data?.ayahs)pages.push(...data.ayahs.filter(a=>Number(a.surah?.number)===Number(number)).map(a=>({...a,page})));
    }
    if(!pages.length)throw new Error('offline');
    return pages.map(a=>{
      const originalText=String(a.text||'');
      const numberInSurah=Number(a.numberInSurah);
      const displayText=text=>typeof window.displayAyahText==='function'
        ? window.displayAyahText({numberInSurah,surah:{number:Number(number)},text},'ar')
        : text;
      const prepared=window.QuranLabPosition?.prepareAyahText(originalText,number,numberInSurah,displayText)
        || {text:displayText(originalText),separateBasmalaText:''};
      const ayah={number:numberInSurah,text:prepared.text,page:a.page,separateBasmala:Number(a.numberInSurah)===1&&Number(number)!==1&&Number(number)!==9,separateBasmalaText:prepared.separateBasmalaText};
      return ayah;
    });
  }
  function requireRange(full, from, to) {
    const wanted=full.filter(a=>Number(a.number)>=from&&Number(a.number)<=to);
    if(wanted.length!==to-from+1||wanted.some((a,i)=>Number(a.number)!==from+i))throw new Error('incomplete');
    return wanted;
  }
  function renderReviews() {
    const records=readReviews();
    const all=Object.entries(records).map(([key,value])=>{const [surah,ayah]=key.split(':').map(Number);return {key,surah,ayah,...(value&&typeof value==='object'?value:{})};}).filter(item=>Number.isFinite(item.surah)&&Number.isFinite(item.ayah)).sort((a,b)=>String(a.due||'').localeCompare(String(b.due||'')));
    const now=Date.now(),due=all.filter(item=>!item.due||!Number.isFinite(Date.parse(item.due))||Date.parse(item.due)<=now);
    if($('recitationDueCount'))$('recitationDueCount').textContent=`${arabicDigits(due.length)} مستحقة`;
    if($('recitationReviewSummary'))$('recitationReviewSummary').textContent=all.length?(due.length?`لديك ${arabicDigits(due.length)} آية مستحقة للمراجعة. اختر آية للبدء.`:'أحسنت، لا توجد مراجعات مستحقة الآن. يمكنك متابعة حفظك.'):'ابدأ جلسة ثم قيّم الآيات؛ سيضع التطبيق موعد المراجعة التالية تلقائياً.';
    const list=$('recitationReviewList');if(!list)return;
    list.innerHTML=due.slice(0,8).map(item=>{const surah=window.surahs?.find(s=>Number(s.n)===item.surah),name=typeof window.getSurahName==='function'&&surah?window.getSurahName(surah):(surah?.name||`سورة ${item.surah}`);return `<button type="button" class="recitation-review-item" data-review-key="${escapeHtml(item.key)}">${escapeHtml(name)} — الآية ${arabicDigits(item.ayah)} <span>ابدأ</span></button>`;}).join('');
    list.querySelectorAll('[data-review-key]').forEach(button=>button.addEventListener('click',()=>openReviewItem(button.dataset.reviewKey)));
  }
  function showSession() {
    $('recitationSetup').hidden=true;$('recitationSession').hidden=false;if($('recitationResults'))$('recitationResults').hidden=true;const selected=window.surahs?.find(s=>Number(s.n)===state.surahNumber);
    $('recitationSessionSurah').textContent=selected?(typeof window.getSurahName==='function'?window.getSurahName(selected):selected.name):'السورة';
    $('recitationSessionLabel').textContent=state.mode==='review'?'مراجعة متباعدة':'جلسة الحفظ';renderVerse();setListeningVisual(false);setLiveStatus('الجلسة جاهزة؛ سيبدأ الميكروفون الآن عند بدء التسميع.');$('recitationSession').scrollIntoView({behavior:'smooth',block:'start'});
  }
  function resetTakeState() {
    state.currentWord=0;state.positionKnown=false;state.positionWordComplete=false;state.positionTracker=null;state.stableTokenIds=[];
    state.positionHintShown=false;state.positionReferenceReady=false;state.feedbackFlags=[];state.speechSeen=false;state.finalChunk=false;
    state.lastScrolledAyahIndex=-1;state.liveReveal=false;state.takeStartIndex=0;state.takeAyahs=[];state.finishedHandled=false;state.endResultPending=false;
    if(state.noSpeechTimer){clearTimeout(state.noSpeechTimer);state.noSpeechTimer=null;}
  }
  function setMode(mode) {
    if (!['memorize','review'].includes(mode)) return;
    if (state.listening || state.startingListening || state.feedbackPromise) void stopListening();
    resetTakeState();
    state.mode=mode;
    document.querySelectorAll('[data-recitation-mode]').forEach(button=>button.classList.toggle('active',button.dataset.recitationMode===mode));
  }
  async function start() {
    const btn=$('recitationStartBtn');if(state.listening||state.startingListening||state.feedbackPromise)await stopListening();state.surahNumber=Number($('recitationSurahSelect').value);const from=Number($('recitationFromAyah').value),to=Number($('recitationToAyah').value);
    if(from>to){feedback('اجعل رقم البداية أقل من رقم النهاية.', 'warn');return;}
    btn.disabled=true;btn.textContent='جارٍ تجهيز الآيات...';
    try{
      state.repeatPlan=null;state.attempted=false;resetTakeState();if($('recitationStopBtn'))$('recitationStopBtn').textContent='إنهاء الجلسة';if($('recitationResults'))$('recitationResults').hidden=true;if($('recitationQuizArea'))$('recitationQuizArea').hidden=true;
      if(state.mode==='review'){
        const records=readReviews(),due=Object.keys(records).map(key=>({key,due:records[key]?.due})).filter(item=>!item.due||!Number.isFinite(Date.parse(item.due))||Date.parse(item.due)<=Date.now()).sort((a,b)=>String(a.due||'').localeCompare(String(b.due||'')))[0];
        if(due){const [surah,ayah]=due.key.split(':').map(Number);state.surahNumber=surah;$('recitationSurahSelect').value=String(surah);populateAyahRange(false);const full=await loadSurah(surah);state.ayahs=requireRange(full,ayah,ayah);state.ayahIndex=0;$('recitationFromAyah').value=String(ayah);$('recitationToAyah').value=String(ayah);}
        else{const full=await loadSurah(state.surahNumber);state.ayahs=requireRange(full,from,to);state.ayahIndex=0;feedback('لا توجد آية مستحقة بعد؛ ابدأ من النطاق المختار ثم قيّم حفظك.','good');}
      }else{const full=await loadSurah(state.surahNumber);state.ayahs=requireRange(full,from,to);state.ayahIndex=0;}
      state.revealed=false;showSession();if(!$('recitationFeedback').textContent.startsWith('لا توجد'))feedback('بدأت الجلسة. حاول التسميع من الحفظ، وسيظهر نص المصحف تدريجيًا عند تحديد الموضع.','');await startListening();
    }catch(error){feedback(error.message==='offline'?'الآيات المطلوبة غير موجودة في التخزين المحلي. نزّل صفحات القرآن أولاً أو اتصل بالإنترنت مرة واحدة.':error.message==='incomplete'?'بعض الآيات في هذا النطاق غير متوفرة محلياً؛ نزّل الصفحات المطلوبة ثم أعد المحاولة.':'تعذر تجهيز السورة. حاول مرة أخرى.','warn');}
    finally{btn.disabled=false;btn.innerHTML='ابدأ التسميع <span>←</span>';}
  }
  function removeListeners(){if(state.noSpeechTimer){clearTimeout(state.noSpeechTimer);state.noSpeechTimer=null;}state.listeners.forEach(listener=>listener?.remove?.());state.listeners=[];}
  function evaluateInWorker(payload) {
    return new Promise((resolve, reject) => {
      let worker;
      try {
        worker = new Worker(new URL('features/quranlab-feedback-worker.js', document.baseURI));
        worker.onmessage = event => {
          worker.terminate();
          if (event.data?.ok) resolve(event.data.result);
          else reject(new Error(event.data?.error || 'engine_error'));
        };
        worker.onerror = event => {
          event.preventDefault?.(); worker?.terminate(); reject(new Error('worker_unavailable'));
        };
        worker.postMessage(payload);
      } catch (error) {
        worker?.terminate(); reject(error);
      }
    });
  }
  let directFeedbackEnginePromise = null;
  function loadFeedbackEngineDirect() {
    if (window.QuranLabFeedbackEngine) return Promise.resolve(window.QuranLabFeedbackEngine);
    if (directFeedbackEnginePromise) return directFeedbackEnginePromise;
    directFeedbackEnginePromise = new Promise((resolve, reject) => {
      const script = document.createElement('script');
      script.src = new URL('features/quranlab-feedback.js', document.baseURI).href;
      script.onload = () => window.QuranLabFeedbackEngine
        ? resolve(window.QuranLabFeedbackEngine)
        : reject(new Error('feedback_engine_unavailable'));
      script.onerror = () => reject(new Error('feedback_engine_unavailable'));
      document.head.appendChild(script);
    }).catch(error => {
      directFeedbackEnginePromise = null;
      throw error;
    });
    return directFeedbackEnginePromise;
  }
  async function evaluateFeedback(payload) {
    try {
      return await evaluateInWorker(payload);
    } catch (_) {
      const engine = await loadFeedbackEngineDirect();
      return engine.evaluate(payload);
    }
  }
  async function handleFinished(event) {
    state.listening = false;
    state.startingListening = false;
    setListeningVisual(false);
    state.revealed = true;
    state.liveReveal = false;
    if (event?.hadSpeech !== true) {
      renderVerse();
      state.feedbackFlags = [];
      renderResults('انتهى التسجيل، لكن لم يتعرّف المحرك على كلام في هذه المحاولة؛ لم تُقيّم ولم تُسجّل لها مؤشرات.', 'لا صوت ملتقط');
      feedback('لم يصنّف QuranLab هذا المقطع كلاماً؛ لم تُقيّم المحاولة ولم تظهر علامة خطأ.', 'info');
      return;
    }
    state.attempted = true;
    if (state.repeatPlan?.active && state.takeAyahs.length === 1 && Number(state.takeAyahs[0].number) === Number(state.repeatPlan.ayahNumber)) {
      state.repeatAttemptCounted = true;
      state.repeatPlan.done = Math.min(state.repeatPlan.total, state.repeatPlan.done + 1);
      if (state.repeatPlan.done >= state.repeatPlan.total) state.repeatPlan.active = false;
      renderRepeatControls();
    }
    renderRatings();
    renderVerse();
    if (!state.experimentalEnabled) {
      state.feedbackFlags = [];
      renderResults('انتهى التسجيل وعُرض النص الكامل للمراجعة. التنبيهات التجريبية متوقفة، لذلك لم يُجرَ فحص ولم تُعرض علامات.', 'التنبيهات متوقفة');
      feedback('انتهت المحاولة. التنبيهات التجريبية متوقفة؛ لم يصدر التطبيق حكماً أو علامة.', 'info');
      return;
    }
    const frameCounts = [event?.heads?.log_probs?.frames, event?.heads?.inter1_log_probs?.frames]
      .map(Number).filter(value => Number.isFinite(value) && value > 0);
    const frameBudget = frameCounts.length === 2 ? Math.min(...frameCounts) : 0;
    const evaluationRange = state.positionKnown ? evaluationTools.resolveTakeRangeForEvaluation({
      unitsByAyah: event?.unitsByAyah,
      startAyahIndex: state.takeStartIndex,
      reachedAyahIndex: state.ayahIndex,
      reachedWord: state.currentWord,
      currentWordComplete: state.positionWordComplete,
      finalChunk: state.finalChunk,
      frames: frameBudget
    }) : null;
    if (!evaluationRange) {
      state.feedbackFlags = [];
      renderVerse();
      const message = 'لم يتوفر نطاق مكتمل يمكن فحصه بأمان قبل التوقف؛ لم تُحتسب الآيات أو الكلمات التي لم يصل إليها موضع القراءة.';
      renderResults(message, 'النطاق غير مكتمل');
      feedback(message, 'info');
      return;
    }
    state.evaluating = true;
    if ($('recitationListenBtn')) $('recitationListenBtn').disabled = true;
    feedback('انتهت القراءة؛ جارٍ فحص المعايرة المطابقة على الجهاز. قد يستغرق ذلك بعض الوقت.', 'info');
    try {
      const result = await evaluateFeedback({
        calibrationSha256: event.calibrationSha256,
        calibration: event.calibration,
        context: event.context,
        units: evaluationRange.units,
        heads: event.heads,
        preset: $('recitationSensitivity')?.value || 'balanced',
        optIn: experimentalClasses
      });
      if (!result.available) {
        state.feedbackFlags = [];
        renderVerse();
        const message = result.reason === 'calibration_unmatched'
          ? 'لا توجد متجهات منشورة تطابق معايرة هذا النموذج؛ لم تظهر أي علامات.'
          : result.reason === 'reference_missing'
            ? 'مرجع الآية أو بيانات المعايرة غير متاحة؛ لم تظهر أي علامات.'
            : 'تعذر التحقق من المعايرة المطلوبة؛ لم تظهر أي علامات.';
        renderResults(`انتهى التسجيل وعُرض النص الكامل للمراجعة. ${message}`, 'الفحص غير متاح');
        feedback(message, 'info');
        return;
      }
      state.feedbackFlags = evaluationTools.mapFlagsToAyahWords(result.flagsByWord, evaluationRange.segments);
      renderVerse();
      if (state.feedbackFlags.length) {
        const details = `${arabicDigits(new Set(state.feedbackFlags.map(flag => flag.ayahIndex)).size)} آية عليها مؤشرات صوتية محتملة`;
        renderResults(`انتهى الفحص المعاير. ${details} للمراجعة؛ اختر آية لتبدأ خطة تكرارها. المؤشرات احتمالية وقد تخطئ.`, `${arabicDigits(state.feedbackFlags.length)} مؤشر`);
        feedback(`تنبيه تجريبي غير معتمد — مواضع محتملة للمراجعة: ${details}. لا يعد ذلك حكماً على التلاوة.`, 'experimental');
      } else {
        renderResults('انتهى الفحص التجريبي؛ لم تظهر علامة ضمن الفئات المختارة. هذا لا يثبت خلو التلاوة من الخطأ.', 'لا مؤشرات ظاهرة');
        feedback('انتهى الفحص التجريبي؛ لم تظهر علامة ضمن الفئات المختارة. هذا لا يثبت خلو التلاوة من الخطأ.', 'info');
      }
    } catch (_) {
      state.feedbackFlags = [];
      renderVerse();
      renderResults('انتهى التسجيل وعُرض النص الكامل للمراجعة، لكن تعذّر تشغيل الفحص التجريبي؛ لم تظهر أي علامات تخمينية.', 'الفحص غير متاح');
      feedback('تعذر تشغيل الفحص التجريبي؛ لم تظهر أي علامات تخمينية.', 'info');
    } finally {
      state.evaluating = false;
      if ($('recitationListenBtn')) $('recitationListenBtn').disabled = false;
    }
  }
  function queueFinished(event) {
    if (state.finishedHandled) return state.feedbackPromise || Promise.resolve();
    state.finishedHandled = true;
    const pending = handleFinished(event);
    state.feedbackPromise = pending;
    pending.then(() => { if (state.feedbackPromise === pending) state.feedbackPromise = null; }, () => { if (state.feedbackPromise === pending) state.feedbackPromise = null; });
    return pending;
  }
  async function startListening() {
    if (!state.ayahs.length) { setLiveStatus('اختر السورة وابدأ التسميع أولاً.', 'warn'); feedback('اختر السورة وابدأ التسميع أولاً قبل تشغيل الاستماع الصوتي.', 'warn'); return; }
    if (state.evaluating || state.feedbackPromise) { feedback('انتظر انتهاء فحص المحاولة السابقة أولاً.', 'info'); return; }
    if (state.listening || state.startingListening) { await stopListening(); return; }
    const plugin = window.Capacitor?.Plugins?.QuranLab;
    if (!plugin) { setLiveStatus('الاستماع الصوتي متاح داخل تطبيق Android فقط.', 'warn'); feedback('الاستماع الصوتي متاح داخل نسخة Android فقط.', 'warn'); return; }
    state.takeStartIndex = state.ayahIndex;
    state.takeAyahs = state.repeatPlan?.active
      ? [state.ayahs.find(ayah => Number(ayah.number) === Number(state.repeatPlan.ayahNumber))].filter(Boolean)
      : state.ayahs.slice(state.ayahIndex);
    if (!state.takeAyahs.length) { feedback('تعذر تحديد آيات المحاولة الحالية.', 'warn'); return; }
    state.plugin = plugin;
    state.startingListening = true;
    state.cancelStartRequested = false;
    state.finishedHandled = false;
    state.speechSeen = false;
    state.positionReferenceReady = false;
    state.positionWordComplete = false;
    if (state.noSpeechTimer) { clearTimeout(state.noSpeechTimer); state.noSpeechTimer = null; }
    state.currentWord = 0;
    state.positionKnown = false;
    state.positionTracker = null;
    state.stableTokenIds = [];
    state.positionHintShown = false;
    state.finalChunk = false;
    state.lastScrolledAyahIndex = -1;
    state.feedbackFlags = [];
    state.repeatAttemptCounted = false;
    state.revealed = false;
    state.liveReveal = false;
    state.attempted = false;
    if ($('recitationResults')) $('recitationResults').hidden = true;
    renderRatings();
    renderVerse();
    const button = $('recitationListenBtn');
    if (button) { button.disabled = true; button.textContent = 'جارٍ تهيئة الاستماع…'; }
    setLiveStatus('جارٍ تهيئة الميكروفون ومرجع الموضع…');
    try {
      state.listeners.push(await plugin.addListener('chunk', event => {
        if (event?.speech === true) {
          state.speechSeen = true;
          if (state.noSpeechTimer) { clearTimeout(state.noSpeechTimer); state.noSpeechTimer = null; }
        }
        state.finalChunk = event?.isFinal === true;
        state.stableTokenIds = window.QuranLabPosition?.mergeStableTokenIds(state.stableTokenIds, event) || state.stableTokenIds;
        if (!state.speechSeen) {
          setLiveStatus('الاستماع يعمل وينتظر التقاط صوت القراءة…');
          return;
        }
        const settledCount = Number.isFinite(Number(event?.settledCount))
          ? Math.max(0, Math.min(state.stableTokenIds.length, Math.floor(Number(event.settledCount))))
          : state.stableTokenIds.length;
        const position = state.positionTracker?.update(state.stableTokenIds, settledCount);
        if (!position) {
          if (!state.positionReferenceReady) setLiveStatus('يجري تجهيز مرجع الموضع…');
          else if (!state.positionTracker) setLiveStatus('تعذر تحميل مرجع الموضع؛ لن يظهر الكشف التدريجي في هذه المحاولة. تحقق من الاتصال ثم أعد المحاولة.', 'warn');
          else if (settledCount > 0) setLiveStatus('التقط التطبيق صوت القراءة، لكن لم يتحدد موضع مطابق بعد. هذا ليس حكمًا على التلاوة.');
          else setLiveStatus('التقط التطبيق صوت القراءة؛ ينتظر ثبات وحدات كافية لتحديد الموضع.');
          if (!state.positionKnown && !state.positionHintShown) {
            state.positionHintShown = true;
            feedback('صوت القراءة وصل إلى الجلسة؛ لم يُحدّد موضعه بعد. لا يصدر التطبيق حكمًا لحظيًا على التلاوة.', 'info');
          }
          return;
        }
        applyLivePosition(position);
      }));
      state.listeners.push(await plugin.addListener('finished', event => { void queueFinished(event); }));
      state.listeners.push(await plugin.addListener('error', () => {
        state.listening = false; state.startingListening = false; state.evaluating = false; setListeningVisual(false); removeListeners(); state.plugin = null;
        if (button) { button.disabled = false; button.textContent = '● ابدأ الاستماع والتسميع'; }
        setLiveStatus('تعذر بدء الاستماع. تحقق من إذن الميكروفون ثم أعد المحاولة.', 'warn');
        feedback('تعذر تشغيل محرك الاستماع. تحقق من إذن الميكروفون والاتصال ثم أعد المحاولة.', 'warn');
      }));
      state.listeners.push(await plugin.addListener('ended', () => {
        state.listening = false; state.startingListening = false; setListeningVisual(false); removeListeners(); state.plugin = null;
        if (button && !state.evaluating) { button.disabled = false; button.textContent = '● ابدأ الاستماع والتسميع'; }
      }));
      if (state.cancelStartRequested) throw new Error('start_cancelled');
      const started = await plugin.start({
        surah: state.surahNumber,
        ayah: Number(state.takeAyahs[0].number),
        ayahs: state.takeAyahs.map(ayah => Number(ayah.number)),
        separateBasmalaAyahs: state.takeAyahs.filter(ayah => ayah.separateBasmalaText).map(ayah => Number(ayah.number))
      });
      if (state.cancelStartRequested) {
        state.startingListening = false;
        state.listening = false;
        return;
      }
      state.positionTracker = window.QuranLabPosition?.createTracker(started?.positionReference, state.takeAyahs, state.takeStartIndex) || null;
      state.positionReferenceReady = true;
      state.startingListening = false;
      state.listening = true;
      setListeningVisual(true);
      if (button) { button.disabled = false; button.textContent = '■ إيقاف الاستماع'; }
      if (!state.positionTracker) {
        setLiveStatus('تعذر تحميل مرجع الموضع؛ لن يظهر الكشف التدريجي في هذه المحاولة. تحقق من الاتصال ثم أعد المحاولة.', 'warn');
      } else {
        setLiveStatus('الاستماع جاهز. سيظهر نص المصحف تدريجيًا عندما يتحدد موضع القراءة.');
        const bufferedPosition = state.positionTracker.update(state.stableTokenIds, state.stableTokenIds.length);
        if (bufferedPosition) applyLivePosition(bufferedPosition);
      }
      state.noSpeechTimer = setTimeout(() => {
        if (state.listening && state.positionTracker && !state.speechSeen) setLiveStatus('الاستماع يعمل، لكن لم يُلتقط صوت القراءة بعد. تأكد من التحدث قرب الميكروفون.', 'warn');
      }, 5000);
      feedback('بدأ الاستماع. يتحرك موضع القراءة بحسب الرموز المستقرة ومرجع الآيات؛ لا يصدر حكم لحظي على التلاوة.', 'info');
    } catch (error) {
      state.listening = false; state.startingListening = false; setListeningVisual(false); removeListeners(); state.plugin = null;
      if (button) { button.disabled = false; button.textContent = '● ابدأ الاستماع والتسميع'; }
      if (error?.message === 'start_cancelled') {
        setLiveStatus('أُلغيت تهيئة الاستماع قبل بدء التسجيل.');
        feedback('أُلغيت تهيئة الاستماع.', 'info');
      } else {
        setLiveStatus('تعذر بدء الاستماع. تحقق من إذن الميكروفون والاتصال ثم أعد المحاولة.', 'warn');
        feedback('تعذر بدء التسميع. تحقق من إذن الميكروفون والاتصال لأول تشغيل، ثم أعد المحاولة.', 'warn');
      }
    }
  }
  async function stopListening() {
    const plugin = state.plugin || window.Capacitor?.Plugins?.QuranLab;
    if (plugin && (state.listening || state.startingListening)) {
      if (state.startingListening) state.cancelStartRequested = true;
      feedback('جارٍ إنهاء المحاولة وحفظ نتيجة المحرك على الجهاز…', 'info');
      try {
        const result = await plugin.stop();
        if (result?.finished) await queueFinished(result.finished);
      }
      catch (_) { feedback('تعذر إنهاء المحاولة الآن. أوقف الاستماع ثم أعد المحاولة.', 'warn'); }
    }
    if (state.feedbackPromise) await state.feedbackPromise;
    state.listening = false;
    state.startingListening = false;
    setListeningVisual(false);
    if (state.plugin === plugin) { removeListeners(); state.plugin = null; }
    const button = $('recitationListenBtn');
    if (button && !state.evaluating) { button.disabled = false; button.textContent = '● ابدأ الاستماع والتسميع'; }
  }
  async function moveAyah(delta) {
    if(!state.ayahs.length)return;const next=Math.max(0,Math.min(state.ayahs.length-1,state.ayahIndex+delta));if(next===state.ayahIndex){feedback(delta<0?'هذه أول آية في النطاق المختار.':'هذه آخر آية في النطاق المختار.','');return;}
    if(state.listening||state.startingListening||state.feedbackPromise)await stopListening();if($('recitationQuizArea'))$('recitationQuizArea').hidden=true;state.ayahIndex=next;state.attempted=false;state.currentWord=0;state.positionKnown=false;state.positionWordComplete=false;state.feedbackFlags=[];if(state.repeatPlan?.active)state.repeatPlan.active=false;state.revealed=false;state.liveReveal=false;if($('recitationResults'))$('recitationResults').hidden=true;renderVerse();feedback(`الآية ${arabicDigits(state.ayahs[state.ayahIndex].number)}. حاول استظهارها قبل الكشف.`,'');
  }
  function setAttempted(){state.attempted=true;renderRatings();feedback('سُجّلت محاولة لهذه الآية. يمكنك الآن تقييم الحفظ أو تسجيلها ضمن خطة التكرار.','good');}
  async function startRepeatPlan(){
    if(!state.ayahs.length){feedback('ابدأ جلسة واختر آية قبل إنشاء خطة التكرار.','warn');return;}
    const total=Math.max(1,Math.min(99,Number.parseInt($('recitationRepeatCount').value,10)||1)),index=Number($('recitationRepeatAyah').value);
    if(!Number.isInteger(index)||!state.ayahs[index]){feedback('اختر آية صحيحة من القائمة.','warn');return;}
    if(state.listening||state.feedbackPromise)await stopListening();$('recitationRepeatCount').value=String(total);state.repeatPlan={ayahNumber:Number(state.ayahs[index].number),total,done:0,active:true};state.repeatAttemptCounted=false;state.ayahIndex=index;state.attempted=false;state.currentWord=0;state.positionKnown=false;state.feedbackFlags=[];state.revealed=false;state.liveReveal=false;if($('recitationResults'))$('recitationResults').hidden=true;renderVerse();feedback(`ابدأ تسميع الآية ${arabicDigits(state.repeatPlan.ayahNumber)} ${arabicDigits(total)} مرات؛ سيُحتسب كل تسجيل صوتي مكتمل.`,'good');
  }
  function logRepeat(){const plan=state.repeatPlan;if(!plan?.active)return;if(state.repeatAttemptCounted){feedback('احتُسبت هذه المحاولة الصوتية بالفعل. ابدأ تسميعاً جديداً للتكرار التالي.','info');return;}plan.done=Math.min(plan.total,plan.done+1);state.repeatAttemptCounted=true;setAttempted();if(plan.done>=plan.total){plan.active=false;feedback(`أتممت تكرار الآية ${arabicDigits(plan.ayahNumber)} ${arabicDigits(plan.total)} مرات.`,'good');}renderRepeatControls();}
  function cancelRepeat(){if(!state.repeatPlan?.active)return;state.repeatPlan.active=false;renderRepeatControls();feedback('أُلغيت خطة التكرار.','');}
  async function randomAyah(){if(state.ayahs.length<2){feedback('اختر نطاقاً يحوي آيتين على الأقل لاستخدام التحدي العشوائي.','warn');return;}if(state.listening||state.feedbackPromise)await stopListening();let index=state.ayahIndex;while(index===state.ayahIndex)index=Math.floor(Math.random()*state.ayahs.length);state.ayahIndex=index;state.currentWord=0;state.positionKnown=false;state.feedbackFlags=[];state.revealed=false;state.liveReveal=false;state.attempted=false;if($('recitationResults'))$('recitationResults').hidden=true;renderVerse();feedback(`تحدّي عشوائي: الآية ${arabicDigits(state.ayahs[index].number)}. حاول حفظها قبل كشف النص.`,'good');}
  function rateCurrent(rating){const ayah=state.ayahs[state.ayahIndex];if(!ayah)return;if(!state.attempted){feedback('سجّل محاولة تسميع أولاً قبل تقييم الحفظ.','warn');return;}const reviews=readReviews(),key=itemKey(state.surahNumber,ayah.number),previous=reviews[key]||{},days=rating==='again'?0:rating==='good'?Math.min(30,Math.max(2,(previous.interval||1)*2)):Math.min(60,Math.max(4,(previous.interval||2)*3)),due=new Date(Date.now()+(rating==='again'?10*60*1000:days*86400000));reviews[key]={due:due.toISOString(),interval:days,updatedAt:new Date().toISOString()};saveReviews(reviews);renderReviews();feedback(rating==='again'?'تم جدولة إعادة هذه الآية بعد ١٠ دقائق.':`تم حفظ تقييمك؛ موعد المراجعة التالي ${due.toLocaleDateString('ar')}.`,'good');}
  async function openReviewItem(key){const [surah,ayah]=key.split(':').map(Number);try{await stopListening();state.surahNumber=surah;$('recitationSurahSelect').value=String(surah);populateAyahRange(false);const full=await loadSurah(surah);state.ayahs=requireRange(full,ayah,ayah);state.ayahIndex=0;$('recitationFromAyah').value=String(ayah);$('recitationToAyah').value=String(ayah);state.mode='review';state.repeatPlan=null;state.attempted=false;state.revealed=false;showSession();feedback('مراجعة مستحقة: حاول الاستظهار، ثم سجّل المحاولة قبل تقييمها.','');$('recitationSession').scrollIntoView({behavior:'smooth',block:'start'});}catch(_){feedback('تعذر تحميل هذه الآية أو أن بياناتها غير مكتملة. تأكد من تنزيل صفحات السورة أولاً.','warn');}}
  function quiz(type){
    if(!state.ayahs.length){feedback('ابدأ جلسة واختر سورة أولاً لتفعيل الاختبار.','warn');return;}
    const index=state.ayahIndex,current=state.ayahs[index],area=$('recitationQuizArea');let prompt='',answer='';
    if(type==='next'||type==='previous'){
      const neighborIndex=index+(type==='next'?1:-1);if(neighborIndex<0||neighborIndex>=state.ayahs.length){feedback(type==='next'?'هذه آخر آية في النطاق المختار؛ وسّع النطاق للمتابعة.':'هذه أول آية في النطاق المختار؛ وسّع النطاق للرجوع.','');return;}
      prompt=type==='next'?`تذكّر الآية التالية للآية ${arabicDigits(current.number)} قبل الكشف`:`تذكّر الآية السابقة للآية ${arabicDigits(current.number)} قبل الكشف`;answer=state.ayahs[neighborIndex].text;
    }else if(type==='missing'){const quiz=evaluationTools.buildMissingWordQuiz(current.text,Math.floor(verseWords(current.text).length/2));prompt=escapeHtml(quiz.prompt);answer=quiz.answer;}
    else{prompt=`تذكّر بداية الآية ${arabicDigits(current.number)} في ${escapeHtml($('recitationSessionSurah').textContent)}`;answer=current.text.split(/\s+/).slice(0,5).join(' ')+'…';}
    area.hidden=false;area.innerHTML=`<div>${prompt}</div><button type="button" data-recitation-reveal>إظهار الإجابة</button><div class="recitation-quiz-answer" hidden>${escapeHtml(answer)}</div>`;area.querySelector('[data-recitation-reveal]').onclick=event=>{event.currentTarget.nextElementSibling.hidden=false;event.currentTarget.disabled=true;};
  }
  function pickSurahs(){const select=$('recitationSurahSelect');if(!select||!Array.isArray(window.surahs))return;select.innerHTML=window.surahs.map(s=>`<option value="${s.n}">${s.n}. ${escapeHtml(typeof window.getSurahName==='function'?window.getSurahName(s):s.name)}</option>`).join('');select.value=String(state.surahNumber);populateAyahRange(false);}
  async function mount(){
    if(state.ready){renderReviews();return;}const mountPoint=$('recitationMount');if(!mountPoint)return;
    try{const response=await fetch('features/tahfiz.html',{cache:'no-cache'});if(!response.ok)throw new Error('fragment');mountPoint.innerHTML=await response.text();const link=document.createElement('link');link.rel='stylesheet';link.href='features/tahfiz.css';document.head.appendChild(link);}
    catch(_){mountPoint.innerHTML='<div class="empty-state"><div class="empty-state-title">تعذر تحميل قسم التحفيظ</div><div class="empty-state-desc">أعد فتح التطبيق لتحديث ملف القسم.</div></div>';return;}
    await(window.__nativeStorageReady||Promise.resolve());state.ready=true;pickSurahs();renderReviews();
    $('recitationStartBtn').onclick=start;$('recitationListenBtn').onclick=startListening;$('recitationRevealBtn').onclick=()=>{state.revealed=!state.revealed;renderVerse();};$('recitationTajweedBtn').onclick=()=>{state.tajweed=!state.tajweed;renderVerse();};$('recitationPrevBtn').onclick=()=>moveAyah(-1);$('recitationNextBtn').onclick=()=>moveAyah(1);$('recitationStopBtn').onclick=async()=>{await stopListening();if(state.evaluating||state.feedbackPromise)return;const results=$('recitationResults'),button=$('recitationStopBtn');if(results&&!results.hidden&&!state.endResultPending){state.endResultPending=true;button.textContent='العودة إلى الإعدادات';results.scrollIntoView({behavior:'smooth',block:'center'});return;}state.endResultPending=false;button.textContent='إنهاء الجلسة';$('recitationSession').hidden=true;$('recitationSetup').hidden=false;setListeningVisual(false);$('recitationSetup').scrollIntoView({behavior:'smooth',block:'start'});};
    $('recitationExperimentalOptIn').onchange=event=>{state.experimentalEnabled=event.currentTarget.checked;feedback(state.experimentalEnabled?'ستظهر التنبيهات التجريبية بعد نهاية المحاولة فقط ومع تطابق المعايرة المنشورة.':'أُوقفت التنبيهات؛ سيبقى مؤشر الموضع التقريبي أثناء القراءة.','info');};
    $('recitationSurahSelect').onchange=()=>populateAyahRange(false);$('recitationFromAyah').onchange=()=>{if(Number($('recitationToAyah').value)<Number($('recitationFromAyah').value))$('recitationToAyah').value=$('recitationFromAyah').value;};$('recitationToAyah').onchange=()=>{if(Number($('recitationToAyah').value)<Number($('recitationFromAyah').value))$('recitationFromAyah').value=$('recitationToAyah').value;};
    $('recitationRandomBtn').onclick=randomAyah;$('recitationBeginRepeatBtn').onclick=startRepeatPlan;$('recitationLogRepeatBtn').onclick=logRepeat;$('recitationCancelRepeatBtn').onclick=cancelRepeat;$('recitationManualAttemptBtn').onclick=setAttempted;
    $('recitationRepeatAyah').onchange=async()=>{const index=Number($('recitationRepeatAyah').value);if(!Number.isInteger(index)||!state.ayahs[index])return;if(state.listening||state.feedbackPromise)await stopListening();if(state.repeatPlan?.active)state.repeatPlan.active=false;state.ayahIndex=index;state.attempted=false;state.currentWord=0;state.positionKnown=false;state.feedbackFlags=[];state.revealed=false;state.liveReveal=false;if($('recitationResults'))$('recitationResults').hidden=true;renderVerse();feedback(`تم اختيار الآية ${arabicDigits(state.ayahs[index].number)} للتدريب.`,'');};
    document.querySelectorAll('[data-recitation-mode]').forEach(button=>button.onclick=()=>setMode(button.dataset.recitationMode));
    document.querySelectorAll('[data-review-rating]').forEach(button=>button.onclick=()=>rateCurrent(button.dataset.reviewRating));document.querySelectorAll('[data-recitation-quiz]').forEach(button=>button.onclick=()=>quiz(button.dataset.recitationQuiz));
  }
  function stopForPageHide() {
    const plugin = state.plugin;
    if (state.startingListening) state.cancelStartRequested=true;
    if (plugin && (state.listening || state.startingListening || state.listeners.length)) {
      try { void Promise.resolve(plugin.stop()).catch(() => {}); } catch (_) { /* The webview is leaving. */ }
    }
    state.listening=false;setListeningVisual(false);removeListeners();state.plugin=null;resetTakeState();
  }
  window.QuranRecitation={mount,refresh:()=>{if(state.ready){pickSurahs();renderReviews();}}};
  window.addEventListener('pagehide',stopForPageHide);
})();
