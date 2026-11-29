// Native persistence bridge: Android uses Capacitor Preferences exclusively; browser storage is only a web fallback.
(function(){
  const browserStore = window.localStorage;
  const nativePrefs = window.Capacitor && window.Capacitor.Plugins && window.Capacitor.Plugins.Preferences;
  const memory = Object.create(null);
  let saveQueue = Promise.resolve();
  const persist = () => {
    if (!nativePrefs) return Promise.resolve();
    const snapshot = JSON.stringify(memory);
    saveQueue = saveQueue.catch(() => {}).then(() => nativePrefs.set({key:'mushaf_state', value:snapshot}));
    return saveQueue;
  };
  window.__nativeStorageFlush = () => saveQueue;
  const shim = {
    getItem(k){ return Object.prototype.hasOwnProperty.call(memory,k) ? memory[k] : (nativePrefs ? null : browserStore.getItem(k)); },
    setItem(k,v){ memory[k]=String(v); if(nativePrefs) persist(); else browserStore.setItem(k,String(v)); },
    removeItem(k){ delete memory[k]; if(nativePrefs) persist(); else browserStore.removeItem(k); },
    clear(){ Object.keys(memory).forEach(k=>delete memory[k]); if(nativePrefs) persist(); else browserStore.clear(); },
    key(i){ return Object.keys(memory)[i] || (nativePrefs ? null : browserStore.key(i)); },
    get length(){ return Object.keys(memory).length; }
  };
  try { Object.defineProperty(window,'localStorage',{configurable:true,value:shim}); } catch(e) { window.localStorage=shim; }
  window.__nativeStorageReady = nativePrefs ? nativePrefs.get({key:'mushaf_state'}).then(r=>{ if(r.value){ try{ Object.assign(memory,JSON.parse(r.value)||{}); }catch(e){} } }).catch(()=>{}) : Promise.resolve();
})();
// ==================== TRANSLATIONS (UI) ====================
const UI = {
ar: {
app_title: '📖 المصحف الإلكتروني',
main_title: '📖 المصحف الشريف',
search_surah: 'ابحث عن سورة...',
search_quran: 'ابحث في القرآن...',
search_athkar: 'الأذكار والأدعية',
search_counter: 'المسبحة الإلكترونية',
search_download: 'التحميل للعمل بدون نت',
search_settings: 'الإعدادات',
search_stats: 'الإحصائيات',
search_juz: 'الأجزاء',
search_tafsir: 'ابحث في التفسير...',
search_ruqyah: 'ابحث في الرقية...',
search_bookmarks: 'العلامات المرجعية',
online: 'متصل',
offline: 'بدون نت',
home: 'الرئيسية',
athkar: 'الأذكار',
bookmarks: 'المحفوظات',
search: 'بحث',
tafsir: 'التفسير',
ruqyah: 'الرقية',
settings: 'الإعدادات',
athkar_short: 'الأذكار',
counter_short: 'المسبحة',
juz_short: 'الأجزاء',
bookmarks_short: 'المحفوظات',
download_short: 'التحميل',
settings_short: 'الإعدادات',last_read: '📖 آخر قراءة',
page: 'صفحة',
page_of: 'من ٦٠٤',
page_of_num: 'من 604',
go_to: 'انتقال',
prev_page: 'الصفحة السابقة →',
next_page: '← الصفحة التالية',
save_page: '🔖 حفظ الصفحة',
loading: 'جاري التحميل...',
load_error: 'تعذر تحميل الصفحة - تحقق من الإنترنت',
load_fail: 'خطأ في التحميل',
retry: 'إعادة المحاولة',
makki: 'مكية',
madani: 'مدنية',
ayah: 'آية',
surah: 'سورة',
bookmark_saved: 'تم حفظ العلامة المرجعية 🔖',
bookmark_removed: 'تم إزالة العلامة المرجعية',
bookmark_deleted: 'تم حذف العلامة',
no_bookmarks: 'لا توجد علامات مرجعية',
no_bookmarks_desc: 'اضغط على "حفظ الصفحة" أثناء قراءة المصحف لإضافة علامة هنا',
no_results: 'لا توجد نتائج',
search_error: 'خطأ في البحث',
searching: 'جاري البحث...',
appearance: 'المظهر',
theme: 'الموضوع',
quran_font: 'خط المصحف',
notes: 'ملاحظاتي', note_title: 'عنوان الملاحظة', note_body: 'اكتب ملاحظتك هنا...', save_note: 'حفظ الملاحظة', delete_note: 'حذف', no_notes: 'لا توجد ملاحظات', add_first_note: 'أضف ملاحظتك الأولى', note_required: 'اكتب نص الملاحظة أولاً', note_saved: 'تم حفظ الملاحظة', note_title_default: 'ملاحظة', dhikr_item: 'الذكر', no_fixed_repeat: 'لا يوجد عدد محدد',
	general: 'عام',
	quran_reminders: 'تذكير بالقرآن', quran_reminders_desc: 'إشعار بآية عشوائية حسب الفترة التي تختارها', reminders_on: 'تشغيل التذكيرات', reminders_off: 'إيقاف التذكيرات', reminder_interval: 'تكرار الإشعار', reminder_10m: 'كل 10 دقائق', reminder_30m: 'كل 30 دقيقة', reminder_1h: 'كل ساعة', reminder_12h: 'كل 12 ساعة', reminder_24h: 'كل 24 ساعة', reminders_permission: 'اسمح للتطبيق بإرسال إشعارات تذكير القرآن.', reminders_saved: 'تم حفظ إعدادات تذكير القرآن', reminders_unavailable: 'الإشعارات غير متاحة في هذه النسخة',
clear_data: 'مسح جميع البيانات',
clear_data_desc: 'حذف التحميل والمحفوظات',
about: 'عن التطبيق',
  about_desc: 'المصحف الإلكتروني الشامل',
download_section: '📥 قسم التنزيلات',
download_section_desc: 'حمّل المحتوى للعمل بدون إنترنت',
download_quran_athkar: 'تحميل المصحف والأذكار',
download_quran_athkar_desc: 'تحميل جميع صفحات المصحف (٦٠٤) + الأذكار والأدعية للعمل بدون إنترنت',
download_all: '📥 تحميل الكل',
download_mega: '🌟 التحميل الشامل',
download_mega_desc: 'تنزيل كل شيء بكل اللغات (القرآن، الأذكار، التفاسير، الرقية)',
download_mega_btn: '🌟 تحميل كل شيء بكل اللغات',
downloading: '⏳ جاري التحميل...',
download_complete: '✅ تم التحميل بالكامل',
download_success: '🎉 يمكنك الآن قراءة القرآن والأذكار بدون إنترنت!',
download_error: '❌ حدث خطأ',
download_retry: '📥 إعادة المحاولة',
no_storage: '⚠️ متصفحك لا يدعم التخزين المحلي',
no_internet: '⚠️ لا يوجد اتصال بالإنترنت',
athkar_settings: 'إعدادات الأذكار',
reset_athkar: '↺ إعادة تعيين تقدم الأذكار',
reset_ruqyah: '↺ إعادة تعيين تقدم الرقية',
general_settings: '⚙️ إعدادات عامة',
athkar_reset_done: 'تم إعادة تعيين الأذكار',
ruqyah_reset_done: 'تم إعادة تعيين تقدم الرقية',
clear_confirm: 'هل تريد مسح جميع البيانات؟',
data_cleared: 'تم مسح جميع البيانات',
done: '✅ تم',
not_read: 'لم يُقرأ بعد',
done_short: 'تم ✅',
cancelled: 'تم الإلغاء',
times: 'مرات',
once: 'مرة واحدة',
repeat: 'التكرار',
source: '📚 المصدر',
juz: 'جزء',
surahs: 'سورة',
pages: 'صفحة',
cached_pages: 'صفحات محمّلة',
last_read_stat: 'آخر قراءة',
select_surah_tafsir: 'اختر سورة للتفسير...',
tafsir_download_title: 'تحميل التفسير للعمل بدون إنترنت',
tafsir_download_desc: 'تحميل جميع سور القرآن مع تفاسيرها (114 سورة) لتعمل محلياً دون الحاجة للإنترنت',
download_full_tafsir: '📥 تحميل التفسير كاملاً',
tafsir_load_error: 'تعذر تحميل التفسير',
tafsir_load_error_desc: 'تحقق من اتصال الإنترنت أو جرّب مصدر تفسير آخر',
tafsir_changed: 'تم تغيير مصدر التفسير إلى: ',
ruqyah_download_title: 'تحميل الرقية الشرعية للعمل بدون إنترنت',
ruqyah_download_desc: 'تحميل جميع أدعية وآيات الرقية للقراءة والعمل دون اتصال',
download_full_ruqyah: '📥 تحميل الرقية كاملاً',
ruqyah_title: '🕌 الرقية الشرعية',
ruqyah_meta: 'آيات وأدعية مأثورة للعلاج والحماية',
ruqyah: 'رقية',
required_repeat: 'التكرار المطلوب',
not_read_short: 'لم يُقرأ',
completed_repeat: '✨ أحسنت! أكملت التكرار المطلوب',
excellent: '✅ أحسنت! أكملت ',
current_phrase: 'الذكر الحالي',
target: 'الهدف:',
enter_valid_page: 'أدخل رقم صفحة صحيح (١-٦٠٤)',
basmala: 'بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ', show_arabic: 'إظهار النص العربي', show_translation: 'إظهار الترجمة',
sajdah: 'سجدة',
no_tafsir: 'لا يتوفر تفسير لهذه الآية حالياً',
no_tafsir_ayah: 'لا يتوفر تفسير لهذه الآية',
no_text: 'لا يوجد نص تفسير متاح',
search_tafsir_for: 'جاري البحث في التفسير عن "',results_found: 'نتائج البحث',
result: 'نتيجة',
about_word: 'عن',
try_different_words: 'جرب كلمات بحث مختلفة',
try_different_tafsir: 'أو تحقق من مصدر التفسير المحدد',
check_internet: 'تحقق من اتصال الإنترنت',
ruqyah_loaded: '✅ الرقية الشرعية محمّلة وجاهزة للعمل بدون إنترنت',
tafsir_loaded: '✅ التفسير محمّل وجاهز للعمل بدون إنترنت',
quran_athkar_loaded: '✅ المصحف والأذكار محمّلان بالكامل - يعمل بدون نت',
downloaded_pages: 'تم تحميل',
page_word: 'صفحة',
athkar_loaded: '✅ الأذكار محمّلة',
ruqyah_categories_loaded: 'فئة',
ruqyah_items_loaded: 'رقية',
ruqyah_offline: 'يمكنك الآن استخدامها بدون إنترنت!',
tafsir_offline: 'يمكنك الآن القراءة بدون إنترنت!',
surah_word: 'سورة',
with_tafsir: 'مع تفسير',
no_support_storage: '⚠️ لا يدعم متصفحك التخزين المحلي المتقدم',
no_support_storage_simple: '⚠️ لا يدعم متصفحك التخزين المحلي',
download_failed: '❌ فشل التحميل، حاول مرة أخرى',
download_failed_short: '❌ فشل التحميل',
tafsir_download_success: '🎉 تم تحميل التفسير بنجاح!',
ruqyah_download_success: '🎉 تم تحميل الرقية بنجاح!',
mega_download_success: '🎉 تم التحميل الشامل بنجاح! كل شيء جاهز بكل اللغات',
failed_surah: '⚠️ فشل تحميل سورة',
check_internet_try: '⚠️ تحقق من اتصال الإنترنت',
ayah_word: 'آية',
surah_with_name: 'سورة ',
open_juz: 'الأجزاء',
open_counter: 'المسبحة',
open_tafsir: 'التفسير',
open_ruqyah: 'الرقية',
open_athkar: 'الأذكار',
names_of_allah: 'أسماء الله الحسنى',
names_intro: 'تعرّف على أسماء الله الحسنى ومعانيها، واحفظ ما يلامس قلبك.',
names_license: 'كود هذا القسم مرخّص برخصة MIT.',
open_bookmarks: 'المحفوظات',
total_athkar_done: 'أذكار مكتملة',
total_ruqyah_done: 'رقية مكتملة',
total_tafsir_cached: 'تفاسير محمّلة',
all_langs: 'بكل اللغات',
},
en: {
app_title: '📖 Digital Quran',
main_title: '📖 Holy Quran',
search_surah: 'Search for a Surah...',
search_quran: 'Search the Quran...',
search_athkar: 'Remembrances & Duas',
search_counter: 'Digital Tasbih Counter',
search_download: 'Download for offline use',
search_settings: 'Settings',
search_stats: 'Statistics',search_juz: 'Juz (Parts)',
search_tafsir: 'Search in Tafsir...',
search_ruqyah: 'Search in Ruqyah...',
search_bookmarks: 'Bookmarks',
online: 'Online',
offline: 'Offline',
home: 'Home',
athkar: 'Athkar',
bookmarks: 'Bookmarks',
search: 'Search',
tafsir: 'Tafsir',
ruqyah: 'Ruqyah',
settings: 'Settings',
athkar_short: 'Athkar',
counter_short: 'Tasbih',
juz_short: 'Juz',
bookmarks_short: 'Bookmarks',
download_short: 'Download',
settings_short: 'Settings',
last_read: '📖 Last Read',
page: 'Page',
page_of: 'of 604',
page_of_num: 'of 604',
go_to: 'Go',
prev_page: '← Previous',
next_page: 'Next →',
save_page: '🔖 Save Page',
loading: 'Loading...',
load_error: 'Failed to load page - Check internet',
load_fail: 'Loading error',
retry: 'Retry',
makki: 'Makki',
madani: 'Madani',
ayah: 'Ayah',
surah: 'Surah',
bookmark_saved: 'Bookmark saved 🔖',
bookmark_removed: 'Bookmark removed',
bookmark_deleted: 'Bookmark deleted',
no_bookmarks: 'No bookmarks yet',
no_bookmarks_desc: 'Press "Save Page" while reading the Quran to add a bookmark here',
no_results: 'No results found',
search_error: 'Search error',
searching: 'Searching...',
appearance: 'Appearance',
theme: 'Theme',
quran_font: 'Quran Font',
notes: 'My Notes', note_title: 'Note title', note_body: 'Write your note...', save_note: 'Save note', delete_note: 'Delete', no_notes: 'No notes yet', add_first_note: 'Add your first note', note_required: 'Write a note first', note_saved: 'Note saved', note_title_default: 'Note', dhikr_item: 'Dhikr', no_fixed_repeat: 'No fixed count',
general: 'General',clear_data: 'Clear All Data',
clear_data_desc: 'Delete downloads and bookmarks',
about: 'About App',
  about_desc: 'Comprehensive Digital Quran',
download_section: '📥 Downloads Section',
download_section_desc: 'Download content for offline use',
download_quran_athkar: 'Download Quran & Athkar',
download_quran_athkar_desc: 'Download all Quran pages (604) + Athkar for offline use',
download_all: '📥 Download All',
download_mega: '🌟 Mega Download',
download_mega_desc: 'Download everything in all languages (Quran, Athkar, Tafsirs, Ruqyah)',
download_mega_btn: '🌟 Download Everything (All Languages)',
downloading: '⏳ Downloading...',
download_complete: '✅ Download Complete',
download_success: '🎉 You can now read Quran & Athkar offline!',
download_error: '❌ Error occurred',
download_retry: '📥 Retry',
no_storage: '⚠️ Your browser does not support local storage',
no_internet: '⚠️ No internet connection',
athkar_settings: 'Athkar Settings',
reset_athkar: '↺ Reset Athkar Progress',
reset_ruqyah: '↺ Reset Ruqyah Progress',
general_settings: '⚙️ General Settings',
athkar_reset_done: 'Athkar has been reset',
ruqyah_reset_done: 'Ruqyah progress has been reset',
clear_confirm: 'Do you want to clear all data?',
data_cleared: 'All data has been cleared',
done: '✅ Done',
not_read: 'Not read yet',
done_short: 'Done ✅',
cancelled: 'Cancelled',
times: 'times',
once: 'once',
repeat: 'Repeat',
source: '📚 Source',
juz: 'Juz',
surahs: 'Surahs',
pages: 'Pages',
cached_pages: 'Cached Pages',
last_read_stat: 'Last Read',
select_surah_tafsir: 'Select a Surah for Tafsir...',
tafsir_download_title: 'Download Tafsir for Offline',
tafsir_download_desc: 'Download all Quran surahs with tafsir (114 surahs) for offline use',
download_full_tafsir: '📥 Download Full Tafsir',
tafsir_load_error: 'Failed to load Tafsir',
tafsir_load_error_desc: 'Check your internet connection or try another Tafsir source',
tafsir_changed: 'Tafsir source changed to: ',
ruqyah_download_title: 'Download Ruqyah for Offline',
ruqyah_download_desc: 'Download all Ruqyah supplications and verses for reading and offline use',download_full_ruqyah: '📥 Download Full Ruqyah',
ruqyah_title: '🕌 Sharia Ruqyah',
ruqyah_meta: 'Authentic verses & supplications for healing and protection',
ruqyah: 'Ruqyah',
required_repeat: 'Required repetitions',
not_read_short: 'Not read',
completed_repeat: '✨ Well done! Required repetitions completed',
excellent: '✅ Well done! Completed ',
current_phrase: 'Current Phrase',
target: 'Target:',
enter_valid_page: 'Enter a valid page number (1-604)',
	basmala: 'In the name of Allah, the Most Gracious, the Most Merciful', show_arabic: 'Show Arabic text', show_translation: 'Show translation',
	quran_reminders: 'Quran reminders', quran_reminders_desc: 'A notification with a random ayah at your chosen interval', reminders_on: 'Turn reminders on', reminders_off: 'Turn reminders off', reminder_interval: 'Notification interval', reminder_10m: 'Every 10 minutes', reminder_30m: 'Every 30 minutes', reminder_1h: 'Every hour', reminder_12h: 'Every 12 hours', reminder_24h: 'Every 24 hours', reminders_permission: 'Allow Quran reminder notifications.', reminders_saved: 'Quran reminder settings saved', reminders_unavailable: 'Notifications are not available in this build',
		translation_notice: 'Notice: This translation is for understanding words and meanings only. The Quran must not be recited in prayer or elsewhere in a language other than Arabic. Please research and consult qualified scholars about the ruling on reciting the Quran in this language.',
sajdah: 'Prostration',
no_tafsir: 'No tafsir available for this verse currently',
no_tafsir_ayah: 'No tafsir available for this verse',
no_text: 'No tafsir text available',
search_tafsir_for: 'Searching tafsir for "',
results_found: 'Search Results',
result: 'results',
about_word: 'for',
try_different_words: 'Try different search words',
try_different_tafsir: 'or check the selected tafsir source',
check_internet: 'Check your internet connection',
ruqyah_loaded: '✅ Ruqyah is loaded and ready for offline use',
tafsir_loaded: '✅ Tafsir is loaded and ready for offline use',
quran_athkar_loaded: '✅ Quran & Athkar fully downloaded - works offline',
downloaded_pages: 'Downloaded',
page_word: 'pages',
athkar_loaded: '✅ Athkar loaded',
ruqyah_categories_loaded: 'categories',
ruqyah_items_loaded: 'ruqyah',
ruqyah_offline: 'You can now use it offline!',
tafsir_offline: 'You can now read offline!',
surah_word: 'Surah',
with_tafsir: 'with tafsir',
no_support_storage: '⚠️ Your browser does not support advanced local storage',
no_support_storage_simple: '⚠️ Your browser does not support local storage',
download_failed: '❌ Download failed, try again',
download_failed_short: '❌ Download failed',
tafsir_download_success: '🎉 Tafsir downloaded successfully!',
ruqyah_download_success: '🎉 Ruqyah downloaded successfully!',
mega_download_success: '🎉 Mega download successful! Everything ready in all languages',
failed_surah: '⚠️ Failed to load Surah',
check_internet_try: '⚠️ Check internet connection',
ayah_word: 'Ayah',
surah_with_name: 'Surah ',
open_juz: 'Juz',
open_counter: 'Tasbih',open_tafsir: 'Tafsir',
open_ruqyah: 'Ruqyah',
open_athkar: 'Athkar',
names_of_allah: 'Names of Allah',
names_intro: 'Explore the beautiful names of Allah and their meanings.',
names_license: 'The code for this section is licensed under MIT.',
open_bookmarks: 'Bookmarks',
total_athkar_done: 'Athkar Completed',
total_ruqyah_done: 'Ruqyah Completed',
total_tafsir_cached: 'Cached Tafsirs',
all_langs: 'All Languages',
},
id: {
app_title: '📖 Quran Digital',
main_title: '📖 Al-Quran Al-Karim',
search_surah: 'Cari Surah...',
search_quran: 'Cari dalam Al-Quran...',
search_athkar: 'Dzikir & Doa',
search_counter: 'Tasbih Digital',
search_download: 'Unduh untuk offline',
search_settings: 'Pengaturan',
search_stats: 'Statistik',
search_juz: 'Juz',
search_tafsir: 'Cari dalam Tafsir...',
search_ruqyah: 'Cari dalam Ruqyah...',
search_bookmarks: 'Penanda',
online: 'Tersambung',
offline: 'Offline',
home: 'Beranda',
athkar: 'Dzikir',
bookmarks: 'Penanda',
search: 'Cari',
tafsir: 'Tafsir',
ruqyah: 'Ruqyah',
settings: 'Pengaturan',
athkar_short: 'Dzikir',
counter_short: 'Tasbih',
juz_short: 'Juz',
bookmarks_short: 'Penanda',
download_short: 'Unduh',
settings_short: 'Pengaturan',
last_read: '📖 Terakhir Dibaca',
page: 'Halaman',
page_of: 'dari 604',
page_of_num: 'dari 604',
go_to: 'Pergi',
prev_page: '← Sebelumnya',
next_page: 'Berikutnya →',
save_page: '🔖 Simpan Halaman',
loading: 'Memuat...',
load_error: 'Gagal memuat halaman - Periksa internet',
load_fail: 'Kesalahan pemuatan',
retry: 'Coba Lagi',makki: 'Makkiyah',
madani: 'Madaniyah',
ayah: 'Ayat',
surah: 'Surah',
bookmark_saved: 'Penanda tersimpan 🔖',
bookmark_removed: 'Penanda dihapus',
bookmark_deleted: 'Penanda dihapus',
no_bookmarks: 'Belum ada penanda',
no_bookmarks_desc: 'Tekan "Simpan Halaman" saat membaca Al-Quran untuk menambahkan penanda di sini',
no_results: 'Tidak ada hasil',
search_error: 'Kesalahan pencarian',
searching: 'Mencari...',
appearance: 'Tampilan',
theme: 'Tema',
quran_font: 'Font Quran',
notes: 'Catatan Saya', note_title: 'Judul catatan', note_body: 'Tulis catatan Anda...', save_note: 'Simpan catatan', delete_note: 'Hapus', no_notes: 'Belum ada catatan', add_first_note: 'Tambahkan catatan pertama Anda', note_required: 'Tulis catatan terlebih dahulu', note_saved: 'Catatan tersimpan', note_title_default: 'Catatan', dhikr_item: 'Dzikir', no_fixed_repeat: 'Tanpa jumlah khusus',
general: 'Umum',
clear_data: 'Hapus Semua Data',
clear_data_desc: 'Hapus unduhan dan penanda',
about: 'Tentang Aplikasi',
about_desc: 'Quran Digital Lengkap',
download_section: '📥 Bagian Unduhan',
download_section_desc: 'Unduh konten untuk penggunaan offline',
download_quran_athkar: 'Unduh Quran & Dzikir',
download_quran_athkar_desc: 'Unduh semua halaman Quran (604) + Dzikir untuk penggunaan offline',
download_all: '📥 Unduh Semua',
download_mega: '🌟 Unduhan Mega',
download_mega_desc: 'Unduh semuanya dalam semua bahasa (Quran, Dzikir, Tafsir, Ruqyah)',
download_mega_btn: '🌟 Unduh Semuanya (Semua Bahasa)',
downloading: '⏳ Mengunduh...',
download_complete: '✅ Unduhan Selesai',
download_success: '🎉 Anda sekarang dapat membaca Quran & Dzikir secara offline!',
download_error: '❌ Terjadi kesalahan',
download_retry: '📥 Coba Lagi',
no_storage: '⚠️ Browser Anda tidak mendukung penyimpanan lokal',
no_internet: '⚠️ Tidak ada koneksi internet',
athkar_settings: 'Pengaturan Dzikir',
reset_athkar: '↺ Reset Progres Dzikir',
reset_ruqyah: '↺ Reset Progres Ruqyah',
general_settings: '⚙️ Pengaturan Umum',
athkar_reset_done: 'Dzikir telah direset',
ruqyah_reset_done: 'Progres ruqyah telah direset',
clear_confirm: 'Apakah Anda ingin menghapus semua data?',
data_cleared: 'Semua data telah dihapus',
done: '✅ Selesai',
not_read: 'Belum dibaca',
done_short: 'Selesai ✅',cancelled: 'Dibatalkan',
times: 'kali',
once: 'sekali',
repeat: 'Ulangi',
source: '📚 Sumber',
juz: 'Juz',
surahs: 'Surah',
pages: 'Halaman',
cached_pages: 'Halaman Tersimpan',
last_read_stat: 'Terakhir Dibaca',
select_surah_tafsir: 'Pilih Surah untuk Tafsir...',
tafsir_download_title: 'Unduh Tafsir untuk Offline',
tafsir_download_desc: 'Unduh semua surah Quran dengan tafsir (114 surah) untuk penggunaan offline',
download_full_tafsir: '📥 Unduh Tafsir Lengkap',
tafsir_load_error: 'Gagal memuat Tafsir',
tafsir_load_error_desc: 'Periksa koneksi internet atau coba sumber tafsir lain',
tafsir_changed: 'Sumber tafsir diubah ke: ',
ruqyah_download_title: 'Unduh Ruqyah untuk Offline',
ruqyah_download_desc: 'Unduh semua doa dan ayat ruqyah untuk membaca secara offline',
download_full_ruqyah: '📥 Unduh Ruqyah Lengkap',
ruqyah_title: '🕌 Ruqyah Syar\'iyyah',
ruqyah_meta: 'Ayat dan doa shahih untuk penyembuhan dan perlindungan',
ruqyah: 'Ruqyah',
required_repeat: 'Pengulangan yang diperlukan',
not_read_short: 'Belum dibaca',
completed_repeat: '✨ Bagus! Pengulangan yang diperlukan selesai',
excellent: '✅ Bagus! Selesai ',
current_phrase: 'Dzikir Saat Ini',
target: 'Target:',
enter_valid_page: 'Masukkan nomor halaman yang valid (1-604)',
	basmala: 'Dengan nama Allah Yang Maha Pengasih lagi Maha Penyayang', show_arabic: 'Tampilkan teks Arab', show_translation: 'Tampilkan terjemahan',
	quran_reminders: 'Pengingat Al-Quran', quran_reminders_desc: 'Notifikasi dengan ayat acak sesuai interval yang dipilih', reminders_on: 'Nyalakan pengingat', reminders_off: 'Matikan pengingat', reminder_interval: 'Interval notifikasi', reminder_10m: 'Setiap 10 menit', reminder_30m: 'Setiap 30 menit', reminder_1h: 'Setiap jam', reminder_12h: 'Setiap 12 jam', reminder_24h: 'Setiap 24 jam', reminders_permission: 'Izinkan notifikasi pengingat Al-Quran.', reminders_saved: 'Pengaturan pengingat Al-Quran tersimpan', reminders_unavailable: 'Notifikasi tidak tersedia pada versi ini',
		translation_notice: 'Pemberitahuan: Terjemahan ini hanya untuk memahami kata dan makna. Al-Quran tidak boleh dibaca dalam salat atau di tempat lain dengan bahasa selain bahasa Arab. Silakan mencari keterangan ulama tepercaya tentang hukum membaca Al-Quran dalam bahasa ini.',
sajdah: 'Sujud',
no_tafsir: 'Tafsir tidak tersedia untuk ayat ini saat ini',
no_tafsir_ayah: 'Tafsir tidak tersedia untuk ayat ini',
no_text: 'Tidak ada teks tafsir yang tersedia',
search_tafsir_for: 'Mencari tafsir untuk "',
results_found: 'Hasil Pencarian',
result: 'hasil',
about_word: 'tentang',
try_different_words: 'Coba kata pencarian yang berbeda',
try_different_tafsir: 'atau periksa sumber tafsir yang dipilih',
check_internet: 'Periksa koneksi internet Anda',
ruqyah_loaded: '✅ Ruqyah telah dimuat dan siap untuk offline',
tafsir_loaded: '✅ Tafsir telah dimuat dan siap untuk offline',
quran_athkar_loaded: '✅ Quran & Dzikir telah diunduh sepenuhnya - berfungsi offline',
downloaded_pages: 'Telah diunduh',
page_word: 'halaman',
athkar_loaded: '✅ Dzikir dimuat',ruqyah_categories_loaded: 'kategori',
ruqyah_items_loaded: 'ruqyah',
ruqyah_offline: 'Anda sekarang dapat menggunakannya secara offline!',
tafsir_offline: 'Anda sekarang dapat membaca secara offline!',
surah_word: 'Surah',
with_tafsir: 'dengan tafsir',
no_support_storage: '⚠️ Browser Anda tidak mendukung penyimpanan lokal lanjutan',
no_support_storage_simple: '⚠️ Browser Anda tidak mendukung penyimpanan lokal',
download_failed: '❌ Unduhan gagal, coba lagi',
download_failed_short: '❌ Unduhan gagal',
tafsir_download_success: '🎉 Tafsir berhasil diunduh!',
ruqyah_download_success: '🎉 Ruqyah berhasil diunduh!',
mega_download_success: '🎉 Unduhan mega berhasil! Semuanya siap dalam semua bahasa',
failed_surah: '⚠️ Gagal memuat Surah',
check_internet_try: '⚠️ Periksa koneksi internet',
ayah_word: 'Ayat',
surah_with_name: 'Surah ',
open_juz: 'Juz',
open_counter: 'Tasbih',
open_tafsir: 'Tafsir',
open_ruqyah: 'Ruqyah',
open_athkar: 'Dzikir',
names_of_allah: 'Asmaul Husna',
names_intro: 'Jelajahi nama-nama Allah yang indah dan maknanya.',
names_license: 'Kode bagian ini dilisensikan di bawah MIT.',
open_bookmarks: 'Penanda',
total_athkar_done: 'Dzikir Selesai',
total_ruqyah_done: 'Ruqyah Selesai',
total_tafsir_cached: 'Tafsir Tersimpan',
all_langs: 'Semua Bahasa',
}
};

function t(key) {
return (UI[currentLang] && UI[currentLang][key]) || UI.ar[key] || key;
}

function readStoredJSON(key, fallback) {
try {
const value = localStorage.getItem(key);
if (!value) return fallback;
const parsed = JSON.parse(value);
if (Array.isArray(fallback)) return Array.isArray(parsed) ? parsed : fallback;
return parsed && typeof parsed === 'object' && !Array.isArray(parsed) ? parsed : fallback;
} catch (e) { return fallback; }
}

function readStoredInteger(key, fallback, min = 0, max = Number.MAX_SAFE_INTEGER) {
const value = Number(localStorage.getItem(key));
return Number.isSafeInteger(value) && value >= min && value <= max ? value : fallback;
}

// ==================== QURAN EDITIONS ====================
const DATA_REPOSITORY_BASE = 'https://raw.githubusercontent.com/Abdullah-Qatan-AQ/al-moshaf-data/main';
const DATA_REPOSITORY_FALLBACK = 'https://cdn.jsdelivr.net/gh/Abdullah-Qatan-AQ/al-moshaf-data@main';
async function fetchRepositoryJSON(relativePath, expectedSha256 = '') {
const urls = [`${DATA_REPOSITORY_BASE}/${relativePath}`, `${DATA_REPOSITORY_FALLBACK}/${relativePath}`];
let lastError = null;
for (const url of urls) {
try {
const response = await fetch(url, {cache:'no-store'});
if (!response.ok) throw new Error(`Repository file unavailable (${response.status}): ${relativePath}`);
if (!expectedSha256) return await response.json();
if (!globalThis.crypto?.subtle) throw new Error('Secure SHA-256 verification is unavailable in this browser.');
const raw = await response.arrayBuffer();
const digest = await globalThis.crypto.subtle.digest('SHA-256', raw);
const actualSha256 = Array.from(new Uint8Array(digest), byte => byte.toString(16).padStart(2, '0')).join('');
if (actualSha256 !== expectedSha256.toLowerCase()) throw new Error(`Repository integrity verification failed: ${relativePath}`);
return JSON.parse(new TextDecoder().decode(raw));
} catch (e) { lastError = e; }
}
if (expectedSha256) throw lastError || new Error(`Repository file unavailable: ${relativePath}`);
return null;
}
async function fetchRepositoryText(relativePath) {
for (const base of [DATA_REPOSITORY_BASE, DATA_REPOSITORY_FALLBACK]) {
try {
const response = await fetch(`${base}/${relativePath}`, {cache:'no-store'});
if (response.ok) return await response.text();
} catch (e) { /* Try the next verified mirror. */ }
}
throw new Error(`Repository text unavailable: ${relativePath}`);
}
let arabicAyahTextMapPromise = null;
async function loadArabicAyahTextMap() {
if (!arabicAyahTextMapPromise) arabicAyahTextMapPromise = (async () => {
const rows = (await fetchRepositoryText('quran/uthmani-tanzil.txt')).split(/\r?\n/).filter(Boolean);
return new Map(rows.map(row => { const [surah, ayah, ...text] = row.split('|'); return [`${surah}:${ayah}`, text.join('|')]; }));
})().catch(error => { arabicAyahTextMapPromise = null; throw error; });
return arabicAyahTextMapPromise;
}
function isUsableQuranPageCache(value, lang) {
if (!value || value.schemaVersion !== 2 || value.lang !== lang || !Array.isArray(value.ayahs) || !value.ayahs.length) return false;
return value.ayahs.every(ayah => Number.isSafeInteger(Number(ayah?.surah?.number)) && Number.isSafeInteger(Number(ayah?.numberInSurah)) &&
(typeof ayah.text === 'string' && ayah.text.trim().length > 0) && (lang === 'ar' || typeof ayah.arabicText === 'string' && ayah.arabicText.trim().length > 0));
}
function isUsableTafsirCache(value, sourceId, surahNum) {
if (!value || value.schemaVersion !== 2 || value.source !== sourceId || Number(value.surahNum) !== Number(surahNum) || !Array.isArray(value.ayahs) || !value.ayahs.length) return false;
return value.ayahs.every(ayah => Number.isSafeInteger(Number(ayah.numberInSurah)) && (typeof ayah.tafsir === 'string' && ayah.tafsir.trim().length > 0 || typeof ayah.text === 'string' && ayah.text.trim().length > 0));
}
async function fetchQuranPageData(page, lang, edition) {
// Primary source: the unified public data repository.
if (['ar', 'en', 'id'].includes(lang)) {
const repositoryPage = await fetchRepositoryJSON(`quran/pages/ar/page-${String(page).padStart(3, '0')}.json`);
if (repositoryPage?.ayahs?.length) {
if (lang === 'ar') return {code:200, data:repositoryPage, source:'data-repository'};
const translations = await loadQuranTranslationDataset(lang);
const byKey = new Map(translations.map(item => [`${item.surah}:${item.ayah}`, item.text]));
const translatedAyahs = repositoryPage.ayahs.map(ayah => {
const text = byKey.get(`${ayah.surah.number}:${ayah.numberInSurah}`);
if (typeof text !== 'string' || !text.trim()) throw new Error(`Missing ${lang} translation for ${ayah.surah.number}:${ayah.numberInSurah}`);
return {...ayah, arabicText: ayah.text, text};
});
return {code:200, data:{...repositoryPage, lang, edition:quranEditions[lang], ayahs:translatedAyahs}, source:'data-repository'};
}
}
// Emergency fallback is Arabic-only; never silently show Arabic for a requested translation.
if (lang !== 'ar') throw new Error(`Translation data unavailable for ${lang}.`);
const response = await fetch(`https://api.alquran.cloud/v1/page/${page}/quran-uthmani`);
if (!response.ok) throw new Error(`Quran page unavailable in repository and emergency API (${response.status}).`);
const data = await response.json();
if (data.code !== 200 || !data.data?.ayahs?.length) throw new Error('Emergency Quran API returned an invalid page.');
return {...data, source:'emergency-api'};
}
function normalizeArabicSearch(value) {
return String(value ?? '').normalize('NFD')
.replace(/[\u0300-\u036f\u0610-\u061a\u064b-\u065f\u0670\u06d6-\u06ed]/g, '')
.replace(/[\u0640]/g, '')
.replace(/[أإآٱ]/g, 'ا').replace(/ؤ/g, 'و').replace(/ئ/g, 'ي').replace(/ى/g, 'ي')
.toLocaleLowerCase();
}

let quranSearchDatasetPromise = null;
async function loadQuranSearchDataset() {
if (!quranSearchDatasetPromise) quranSearchDatasetPromise = (async () => {
if (currentLang !== 'ar') {
const items = await loadQuranTranslationDataset(currentLang);
return items.map(row => ({surah:Number(row.surah), ayah:Number(row.ayah), text:row.text, normalizedText:String(row.text).toLocaleLowerCase()}));
}
return (await fetchRepositoryText('quran/uthmani-tanzil.txt')).split(/\r?\n/).filter(Boolean).map(row => { const [surah, ayah, ...text] = row.split('|'); const value = text.join('|'); return {surah:Number(surah), ayah:Number(ayah), text:value, normalizedText:normalizeArabicSearch(value)}; });
})();
return quranSearchDatasetPromise;
}
// ==================== QURAN EDITIONS ====================
const quranEditions = {ar: 'quran-uthmani', en: 'english_pickthall', id: 'indonesian_kemenag'};
const quranTranslationFiles = {en: 'en-pickthall', id: 'id-kemenag'};
let readerShowsArabic = false;
const translationDatasetPromises = {};
// Tanzil keeps the basmala in the first record of most surahs for data
// compatibility. It is displayed separately and is not treated as ayah text.
const BASMALA_AR = /^بِسْمِ\s+ٱ?للَّهِ\s+ٱ?لرَّحْمَـٰنِ\s+ٱ?لرَّحِيمِ\s*/;
const BASMALA_TRANSLATIONS = {
en: /^In the name of Allah, the Beneficent, the Merciful\.?\s*/i,
id: /^Dengan menyebut nama Allah Yang Maha Pemurah lagi Maha Penyayang\.?\s*/i
};
function displayAyahText(ayah, lang = currentLang, arabic = false) {
let text = String(arabic ? (ayah.arabicText || ayah.text || '') : (ayah.text || ''));
if (Number(ayah?.numberInSurah) === 1 && Number(ayah?.surah?.number) !== 1 && Number(ayah?.surah?.number) !== 9) {
const pattern = lang === 'ar' || arabic ? BASMALA_AR : BASMALA_TRANSLATIONS[lang];
if (pattern) text = text.replace(pattern, '');
}
return text.trim();
}
async function loadQuranTranslationDataset(lang = currentLang) {
if (lang === 'ar') return [];
if (!translationDatasetPromises[lang]) translationDatasetPromises[lang] = (async () => {
const edition = quranEditions[lang];
const file = quranTranslationFiles[lang] || edition;
const dataset = await fetchRepositoryJSON(`quran/translations/${file}.json`);
if (!dataset?.items?.length || dataset.language !== lang || dataset.edition !== edition || dataset.source !== 'Tanzil Project' || dataset.items.length !== 6236) throw new Error(`Translation data unavailable or invalid for ${lang}.`);
return dataset.items;
})();
return translationDatasetPromises[lang];
}

// ==================== TAFSIR SOURCES BY LANGUAGE ====================
const tafsirSourceConfigs = {
'ar-tafsir-al-mukhtasar': {file:'tafsir/ar-mukhtasar.json', language:'ar', provider:'tafsir-center', license:'CC BY 4.0', expectedCount:6236},
'en-tafsir-al-mukhtasar': {file:'tafsir/en-mukhtasar.json', language:'en', provider:'tafsir-center', license:'CC BY 4.0', expectedCount:6236},
'ar-tafsir-al-jami-al-wajiz': {directory:'tafsir/al-jami-al-wajiz', manifestFile:'tafsir/al-jami-al-wajiz/surah-manifest.json', manifestSha256:'98c8b2720ea546d012f632e53f84f8bad979cb23f197a7d5463466685d9388cd', sharded:true, language:'ar', provider:'al-jami-al-wajiz', license:'CC BY-ND 4.0', expectedCount:6236, hasSurahMetadata:true, hasHtml:true}
};
const tafsirSourcesByLang = {
ar: [
{id: 'ar-tafsir-al-mukhtasar', name: 'التفسير المختصر — مركز تفسير للدراسات القرآنية', provider:'tafsir-center'},
{id: 'ar-tafsir-al-jami-al-wajiz', name: 'الجامع الوجيز — الشيخ الدكتور أيمن فاتح آل عامر', provider:'al-jami-al-wajiz'}
],
en: [
{id: 'en-tafsir-al-mukhtasar', name: 'Concise Quran Commentary — Tafsir Center', provider:'tafsir-center'},
{id: 'ar-tafsir-al-jami-al-wajiz', name: 'Al-Jami Al-Wajiz — Arabic original (not translated)', provider:'al-jami-al-wajiz'}
],
id: [
{id: 'ar-tafsir-al-jami-al-wajiz', name: 'Al-Jami Al-Wajiz — teks Arab asli (tidak diterjemahkan)', provider:'al-jami-al-wajiz'}
]
};
const tafsirDatasetPromises = Object.create(null);
let jamiSurahManifestPromise = null;
async function loadJamiSurahManifest(config) {
if (!jamiSurahManifestPromise) jamiSurahManifestPromise = (async () => {
const manifest = await fetchRepositoryJSON(config.manifestFile, config.manifestSha256);
if (!manifest || manifest.schemaVersion !== 1 || manifest.edition !== 'ar-tafsir-al-jami-al-wajiz' || manifest.language !== 'ar' || manifest.author !== 'الشيخ الدكتور أيمن فاتح آل عامر' || manifest.license !== config.license || manifest.licenseUrl !== 'https://creativecommons.org/licenses/by-nd/4.0/' || !manifest.surahs || Object.keys(manifest.surahs).length !== 114) throw new Error('Al-Jami Al-Wajiz manifest failed its integrity or attribution checks.');
return manifest;
})().catch(error => { jamiSurahManifestPromise = null; throw error; });
return jamiSurahManifestPromise;
}
async function loadTafsirDataset(sourceId, surahNum = null) {
const config = tafsirSourceConfigs[sourceId];
if (!config) throw new Error('Unknown tafsir source.');
const surahNumber = config.sharded ? Number(surahNum) : null;
if (config.sharded && (!Number.isSafeInteger(surahNumber) || surahNumber < 1 || surahNumber > 114)) throw new Error('A valid surah number is required for this tafsir source.');
const cacheKey = config.sharded ? `${sourceId}:${surahNumber}` : sourceId;
if (!tafsirDatasetPromises[cacheKey]) tafsirDatasetPromises[cacheKey] = (async () => {
let dataset;
if (config.sharded) {
const manifest = await loadJamiSurahManifest(config);
const info = manifest.surahs[String(surahNumber)];
const expectedFile = `surahs/surah-${String(surahNumber).padStart(3, '0')}.json`;
if (!info || info.file !== expectedFile || info.itemCount !== surahs[surahNumber - 1].v || !Number.isSafeInteger(info.sizeBytes) || info.sizeBytes < 1 || !/^[0-9a-f]{64}$/.test(info.sha256 || '')) throw new Error(`Invalid integrity metadata for surah ${surahNumber}.`);
dataset = await fetchRepositoryJSON(`${config.directory}/${info.file}`, info.sha256);
if (!dataset || dataset.edition !== sourceId || dataset.language !== config.language || dataset.license !== config.license || dataset.licenseUrl !== 'https://creativecommons.org/licenses/by-nd/4.0/' || dataset.author !== 'الشيخ الدكتور أيمن فاتح آل عامر' || dataset.source !== manifest.source || dataset.sourceCommit !== manifest.sourceCommit || !dataset.surah || Number(dataset.surah.number) !== surahNumber || Number(dataset.surah.ayah_count) !== info.itemCount || !Array.isArray(dataset.items) || dataset.items.length !== info.itemCount) throw new Error(`Al-Jami Al-Wajiz shard failed its metadata or integrity checks: ${surahNumber}`);
if (!dataset.items.every((row, index) => Number(row.surah_number) === surahNumber && Number(row.ayah_number) === index + 1 && typeof row.tafsir_text === 'string' && typeof row.tafsir_html === 'string')) throw new Error(`Al-Jami Al-Wajiz shard has incomplete ayah records: ${surahNumber}`);
} else {
dataset = await fetchRepositoryJSON(config.file);
if (!dataset || dataset.license !== config.license || !Array.isArray(dataset.items) || dataset.items.length !== config.expectedCount) throw new Error(`Tafsir dataset failed its license or integrity checks: ${sourceId}`);
}
if (config.hasSurahMetadata && (dataset.edition !== sourceId || dataset.language !== config.language)) throw new Error(`Tafsir dataset metadata mismatch: ${sourceId}`);
return dataset;
})().catch(error => { delete tafsirDatasetPromises[cacheKey]; throw error; });
return tafsirDatasetPromises[cacheKey];
}
async function loadTafsirCenterDataset(language) { return loadTafsirDataset(language === 'en' ? 'en-tafsir-al-mukhtasar' : 'ar-tafsir-al-mukhtasar'); }
async function loadEnglishTafsirDataset() { return loadTafsirDataset('en-tafsir-al-mukhtasar'); }
async function loadArabicTafsirDataset() { return loadTafsirDataset('ar-tafsir-al-mukhtasar'); }
async function fetchTafsirSurahData(surahNum, sourceId, lang = currentLang) {
const dataset = await loadTafsirDataset(sourceId, surahNum);
const config = tafsirSourceConfigs[sourceId];
const items = dataset.items.filter(entry => Number(entry.surah ?? entry.surah_number) === Number(surahNum));
if (!items.length) throw new Error(`No tafsir entries were found for surah ${surahNum}.`);
const arabicAyahTextMap = await loadArabicAyahTextMap();
const result = items.map(entry => {
const numberInSurah = Number(entry.ayah ?? entry.ayah_number);
const key = `${surahNum}:${numberInSurah}`;
return {numberInSurah, text:entry.ayah_text || arabicAyahTextMap.get(key) || '', tafsir:entry.text ?? entry.tafsir_text ?? '', tafsirHtml:config.hasHtml ? entry.tafsir_html : '', sajdah:false};
});
if (config.hasSurahMetadata) result.surahMeta = config.sharded ? dataset.surah : dataset.surahs.find(entry => Number(entry.number) === Number(surahNum)) || null;
return result;
}
async function fetchTafsirAyahText(surahNum, ayahNum, sourceId, lang = currentLang) {
const dataset = await loadTafsirDataset(sourceId, surahNum);
const entry = dataset.items.find(row => Number(row.surah ?? row.surah_number) === Number(surahNum) && Number(row.ayah ?? row.ayah_number) === Number(ayahNum));
return entry?.text ?? entry?.tafsir_text ?? '';
}
function normalizeTafsirReferenceName(value) { return normalizeArabicSearch(String(value || '').replace(/[\s\-_]/g, '')); }
function resolveTafsirReference(book, chapter) {
const slug = String(book || '').replace(/^سورة-/, '').replace(/-/g, ' ');
const match = /^ayah-([1-9][0-9]*)$/.exec(String(chapter || ''));
if (!match) return null;
const targetName = normalizeTafsirReferenceName(slug);
const targetSurah = surahs.find(item => normalizeTafsirReferenceName(item.name) === targetName);
const ayahNumber = Number(match[1]);
return targetSurah && Number.isSafeInteger(ayahNumber) && ayahNumber <= targetSurah.v ? {surah:targetSurah.n, ayah:ayahNumber} : null;
}
const trustedTafsirTags = new Set(['p','em','strong','span','br','b','i','u','div','a']);
const trustedTafsirClasses = new Set(['para','q-cite','hadith-cite','qref-link','asbab-cite','qiraat-note','faida-title','faida-box']);
function sanitizeTafsirStyle(rawStyle) {
const safe = [];
for (const declaration of String(rawStyle || '').split(';')) {
const colon = declaration.indexOf(':');
if (colon < 1) continue;
const property = declaration.slice(0, colon).trim().toLowerCase();
const value = declaration.slice(colon + 1).trim();
const valid = property === 'color' && /^#[0-9a-f]{6}$/i.test(value) || property === 'font-weight' && /^(600|700)$/.test(value) || property === 'font-size' && value === '1.08em' || property === 'font-family' && /^'KFGQPC Uthman'\s*,\s*'Amiri Quran'\s*,\s*serif$/i.test(value);
if (valid) safe.push(`${property}:${value}`);
}
return safe.join(';');
}
function renderTrustedTafsirHtml(raw) {
if (!raw) return '';
const doc = new DOMParser().parseFromString(String(raw), 'text/html');
doc.body.querySelectorAll('*').forEach(node => {
const tag = node.tagName.toLowerCase();
if (!trustedTafsirTags.has(tag)) {
if (['script','style','iframe','object','embed','svg','math','template','noscript'].includes(tag)) { node.remove(); return; }
const parent = node.parentNode; if (parent) { while (node.firstChild) parent.insertBefore(node.firstChild, node); parent.removeChild(node); } return;
}
const reference = tag === 'a' ? resolveTafsirReference(node.getAttribute('data-book') || node.getAttribute('book'), node.getAttribute('data-chapter') || node.getAttribute('chapter')) : null;
Array.from(node.attributes).forEach(attr => {
if (attr.name === 'class') {
const classes = attr.value.split(/\s+/).filter(name => trustedTafsirClasses.has(name));
if (classes.length) { node.setAttribute('class', classes.join(' ')); return; }
}
if (attr.name === 'style') {
const safeStyle = sanitizeTafsirStyle(attr.value);
if (safeStyle) { node.setAttribute('style', safeStyle); return; }
}
node.removeAttribute(attr.name);
});
if (tag === 'a') {
if (!reference) { const span = doc.createElement('span'); while (node.firstChild) span.appendChild(node.firstChild); node.replaceWith(span); return; }
node.setAttribute('href', '#');
node.setAttribute('role', 'link');
node.setAttribute('tabindex', '0');
node.setAttribute('data-ref-surah', String(reference.surah));
node.setAttribute('data-ref-ayah', String(reference.ayah));
node.setAttribute('class', 'qref-link');
node.setAttribute('title', currentLang === 'ar' ? 'عرض تفسير الآية المرجعية' : currentLang === 'id' ? 'Lihat tafsir ayat rujukan' : 'Open the referenced ayah tafsir');
}
});
return doc.body.innerHTML;
}
// ==================== SURAHS WITH TRANSLATIONS ====================
const surahs = [
{n:1,name:"الفاتحة",name_en:"Al-Fatiha",name_id:"Al-Fatihah",v:7,type:"makki",j:1,sp:1,ep:1},
{n:2,name:"البقرة",name_en:"Al-Baqarah",name_id:"Al-Baqarah",v:286,type:"madani",j:1,sp:2,ep:49},
{n:3,name:"آل عمران",name_en:"Aal-Imran",name_id:"Ali 'Imran",v:200,type:"madani",j:3,sp:50,ep:76},
{n:4,name:"النساء",name_en:"An-Nisa",name_id:"An-Nisa'",v:176,type:"madani",j:4,sp:77,ep:106},
{n:5,name:"المائدة",name_en:"Al-Ma'idah",name_id:"Al-Ma'idah",v:120,type:"madani",j:6,sp:106,ep:127},
{n:6,name:"الأنعام",name_en:"Al-An'am",name_id:"Al-An'am",v:165,type:"makki",j:7,sp:128,ep:150},
{n:7,name:"الأعراف",name_en:"Al-A'raf",name_id:"Al-A'raf",v:206,type:"makki",j:8,sp:151,ep:176},
{n:8,name:"الأنفال",name_en:"Al-Anfal",name_id:"Al-Anfal",v:75,type:"madani",j:9,sp:177,ep:186},
{n:9,name:"التوبة",name_en:"At-Tawbah",name_id:"At-Taubah",v:129,type:"madani",j:10,sp:187,ep:207},
{n:10,name:"يونس",name_en:"Yunus",name_id:"Yunus",v:109,type:"makki",j:11,sp:208,ep:221},
{n:11,name:"هود",name_en:"Hud",name_id:"Hud",v:123,type:"makki",j:11,sp:221,ep:235},
{n:12,name:"يوسف",name_en:"Yusuf",name_id:"Yusuf",v:111,type:"makki",j:12,sp:235,ep:248},
{n:13,name:"الرعد",name_en:"Ar-Ra'd",name_id:"Ar-Ra'd",v:43,type:"madani",j:13,sp:249,ep:255},
{n:14,name:"إبراهيم",name_en:"Ibrahim",name_id:"Ibrahim",v:52,type:"makki",j:13,sp:255,ep:261},
{n:15,name:"الحجر",name_en:"Al-Hijr",name_id:"Al-Hijr",v:99,type:"makki",j:14,sp:262,ep:267},
{n:16,name:"النحل",name_en:"An-Nahl",name_id:"An-Nahl",v:128,type:"makki",j:14,sp:267,ep:281},
{n:17,name:"الإسراء",name_en:"Al-Isra",name_id:"Al-Isra'",v:111,type:"makki",j:15,sp:282,ep:293},
{n:18,name:"الكهف",name_en:"Al-Kahf",name_id:"Al-Kahf",v:110,type:"makki",j:15,sp:293,ep:304},
{n:19,name:"مريم",name_en:"Maryam",name_id:"Maryam",v:98,type:"makki",j:16,sp:305,ep:312},
{n:20,name:"طه",name_en:"Ta-Ha",name_id:"Taha",v:135,type:"makki",j:16,sp:312,ep:321},
{n:21,name:"الأنبياء",name_en:"Al-Anbiya",name_id:"Al-Anbiya'",v:112,type:"makki",j:17,sp:322,ep:331},
{n:22,name:"الحج",name_en:"Al-Hajj",name_id:"Al-Hajj",v:78,type:"madani",j:17,sp:332,ep:341},
{n:23,name:"المؤمنون",name_en:"Al-Mu'minun",name_id:"Al-Mu'minun",v:118,type:"makki",j:18,sp:342,ep:349},
{n:24,name:"النور",name_en:"An-Nur",name_id:"An-Nur",v:64,type:"madani",j:18,sp:350,ep:359},
{n:25,name:"الفرقان",name_en:"Al-Furqan",name_id:"Al-Furqan",v:77,type:"makki",j:18,sp:359,ep:366},
{n:26,name:"الشعراء",name_en:"Ash-Shu'ara",name_id:"Asy-Syu'ara'",v:227,type:"makki",j:19,sp:367,ep:377},
{n:27,name:"النمل",name_en:"An-Naml",name_id:"An-Naml",v:93,type:"makki",j:19,sp:377,ep:385},
{n:28,name:"القصص",name_en:"Al-Qasas",name_id:"Al-Qasas",v:88,type:"makki",j:20,sp:385,ep:396},
{n:29,name:"العنكبوت",name_en:"Al-Ankabut",name_id:"Al-'Ankabut",v:69,type:"makki",j:20,sp:396,ep:404},
{n:30,name:"الروم",name_en:"Ar-Rum",name_id:"Ar-Rum",v:60,type:"makki",j:21,sp:404,ep:410},
{n:31,name:"لقمان",name_en:"Luqman",name_id:"Luqman",v:34,type:"makki",j:21,sp:411,ep:414},
{n:32,name:"السجدة",name_en:"As-Sajdah",name_id:"As-Sajdah",v:30,type:"makki",j:21,sp:415,ep:417},
{n:33,name:"الأحزاب",name_en:"Al-Ahzab",name_id:"Al-Ahzab",v:73,type:"madani",j:21,sp:418,ep:427},
{n:34,name:"سبأ",name_en:"Saba",name_id:"Saba'",v:54,type:"makki",j:22,sp:428,ep:433},
{n:35,name:"فاطر",name_en:"Fatir",name_id:"Fatir",v:45,type:"makki",j:22,sp:434,ep:437},
{n:36,name:"يس",name_en:"Ya-Sin",name_id:"Yasin",v:83,type:"makki",j:22,sp:440,ep:445},
{n:37,name:"الصافات",name_en:"As-Saffat",name_id:"As-Saffat",v:182,type:"makki",j:23,sp:446,ep:452},
{n:38,name:"ص",name_en:"Sad",name_id:"Sad",v:88,type:"makki",j:23,sp:453,ep:458},
{n:39,name:"الزمر",name_en:"Az-Zumar",name_id:"Az-Zumar",v:75,type:"makki",j:23,sp:458,ep:467},{n:40,name:"غافر",name_en:"Ghafir",name_id:"Ghafir",v:85,type:"makki",j:24,sp:467,ep:476},
{n:41,name:"فصلت",name_en:"Fussilat",name_id:"Fussilat",v:54,type:"makki",j:24,sp:477,ep:482},
{n:42,name:"الشورى",name_en:"Ash-Shura",name_id:"Asy-Syura",v:53,type:"makki",j:25,sp:483,ep:489},
{n:43,name:"الزخرف",name_en:"Az-Zukhruf",name_id:"Az-Zukhruf",v:89,type:"makki",j:25,sp:489,ep:495},
{n:44,name:"الدخان",name_en:"Ad-Dukhan",name_id:"Ad-Dukhan",v:59,type:"makki",j:25,sp:496,ep:498},
{n:45,name:"الجاثية",name_en:"Al-Jathiyah",name_id:"Al-Jasiyah",v:37,type:"makki",j:25,sp:499,ep:502},
{n:46,name:"الأحقاف",name_en:"Al-Ahqaf",name_id:"Al-Ahqaf",v:35,type:"makki",j:26,sp:502,ep:506},
{n:47,name:"محمد",name_en:"Muhammad",name_id:"Muhammad",v:38,type:"madani",j:26,sp:507,ep:510},
{n:48,name:"الفتح",name_en:"Al-Fath",name_id:"Al-Fath",v:29,type:"madani",j:26,sp:511,ep:515},
{n:49,name:"الحجرات",name_en:"Al-Hujurat",name_id:"Al-Hujurat",v:18,type:"madani",j:26,sp:515,ep:517},
{n:50,name:"ق",name_en:"Qaf",name_id:"Qaf",v:45,type:"makki",j:26,sp:518,ep:520},
{n:51,name:"الذاريات",name_en:"Adh-Dhariyat",name_id:"Az-Zariyat",v:60,type:"makki",j:26,sp:520,ep:523},
{n:52,name:"الطور",name_en:"At-Tur",name_id:"At-Tur",v:49,type:"makki",j:27,sp:523,ep:525},
{n:53,name:"النجم",name_en:"An-Najm",name_id:"An-Najm",v:62,type:"makki",j:27,sp:526,ep:528},
{n:54,name:"القمر",name_en:"Al-Qamar",name_id:"Al-Qamar",v:55,type:"makki",j:27,sp:528,ep:531},
{n:55,name:"الرحمن",name_en:"Ar-Rahman",name_id:"Ar-Rahman",v:78,type:"madani",j:27,sp:531,ep:534},
{n:56,name:"الواقعة",name_en:"Al-Waqi'ah",name_id:"Al-Waqi'ah",v:96,type:"makki",j:27,sp:534,ep:537},
{n:57,name:"الحديد",name_en:"Al-Hadid",name_id:"Al-Hadid",v:29,type:"madani",j:27,sp:537,ep:541},
{n:58,name:"المجادلة",name_en:"Al-Mujadilah",name_id:"Al-Mujadilah",v:22,type:"madani",j:28,sp:542,ep:545},
{n:59,name:"الحشر",name_en:"Al-Hashr",name_id:"Al-Hasyr",v:24,type:"madani",j:28,sp:545,ep:548},
{n:60,name:"الممتحنة",name_en:"Al-Mumtahanah",name_id:"Al-Mumtahanah",v:13,type:"madani",j:28,sp:549,ep:551},
{n:61,name:"الصف",name_en:"As-Saff",name_id:"As-Saff",v:14,type:"madani",j:28,sp:551,ep:552},
{n:62,name:"الجمعة",name_en:"Al-Jumu'ah",name_id:"Al-Jumu'ah",v:11,type:"madani",j:28,sp:553,ep:554},
{n:63,name:"المنافقون",name_en:"Al-Munafiqun",name_id:"Al-Munafiqun",v:11,type:"madani",j:28,sp:554,ep:555},
{n:64,name:"التغابن",name_en:"At-Taghabun",name_id:"At-Tagabun",v:18,type:"madani",j:28,sp:556,ep:557},
{n:65,name:"الطلاق",name_en:"At-Talaq",name_id:"At-Talaq",v:12,type:"madani",j:28,sp:558,ep:559},
{n:66,name:"التحريم",name_en:"At-Tahrim",name_id:"At-Tahrim",v:12,type:"madani",j:28,sp:560,ep:561},
{n:67,name:"الملك",name_en:"Al-Mulk",name_id:"Al-Mulk",v:30,type:"makki",j:29,sp:562,ep:564},
{n:68,name:"القلم",name_en:"Al-Qalam",name_id:"Al-Qalam",v:52,type:"makki",j:29,sp:564,ep:566},
{n:69,name:"الحاقة",name_en:"Al-Haqqah",name_id:"Al-Haqqah",v:52,type:"makki",j:29,sp:566,ep:568},
{n:70,name:"المعارج",name_en:"Al-Ma'arij",name_id:"Al-Ma'arij",v:44,type:"makki",j:29,sp:568,ep:570},
{n:71,name:"نوح",name_en:"Nuh",name_id:"Nuh",v:28,type:"makki",j:29,sp:570,ep:571},
{n:72,name:"الجن",name_en:"Al-Jinn",name_id:"Al-Jinn",v:28,type:"makki",j:29,sp:572,ep:573},
{n:73,name:"المزمل",name_en:"Al-Muzzammil",name_id:"Al-Muzzammil",v:20,type:"makki",j:29,sp:574,ep:574},
{n:74,name:"المدثر",name_en:"Al-Muddaththir",name_id:"Al-Muddassir",v:56,type:"makki",j:29,sp:575,ep:576},
{n:75,name:"القيامة",name_en:"Al-Qiyamah",name_id:"Al-Qiyamah",v:40,type:"makki",j:29,sp:577,ep:577},
{n:76,name:"الإنسان",name_en:"Al-Insan",name_id:"Al-Insan",v:31,type:"madani",j:29,sp:578,ep:579},
{n:77,name:"المرسلات",name_en:"Al-Mursalat",name_id:"Al-Mursalat",v:50,type:"makki",j:29,sp:580,ep:581},
{n:78,name:"النبأ",name_en:"An-Naba",name_id:"An-Naba'",v:40,type:"makki",j:30,sp:582,ep:583},
{n:79,name:"النازعات",name_en:"An-Nazi'at",name_id:"An-Nazi'at",v:46,type:"makki",j:30,sp:583,ep:584},
{n:80,name:"عبس",name_en:"Abasa",name_id:"'Abasa",v:42,type:"makki",j:30,sp:585,ep:585},
{n:81,name:"التكوير",name_en:"At-Takwir",name_id:"At-Takwir",v:29,type:"makki",j:30,sp:586,ep:586},
{n:82,name:"الانفطار",name_en:"Al-Infitar",name_id:"Al-Infithar",v:19,type:"makki",j:30,sp:587,ep:587},
{n:83,name:"المطففين",name_en:"Al-Mutaffifin",name_id:"Al-Mutaffifin",v:36,type:"makki",j:30,sp:587,ep:588},
{n:84,name:"الانشقاق",name_en:"Al-Inshiqaq",name_id:"Al-Insyiqaq",v:25,type:"makki",j:30,sp:589,ep:589},
{n:85,name:"البروج",name_en:"Al-Buruj",name_id:"Al-Buruj",v:22,type:"makki",j:30,sp:590,ep:590},
{n:86,name:"الطارق",name_en:"At-Tariq",name_id:"At-Tariq",v:17,type:"makki",j:30,sp:591,ep:591},
{n:87,name:"الأعلى",name_en:"Al-A'la",name_id:"Al-A'la",v:19,type:"makki",j:30,sp:591,ep:591},
{n:88,name:"الغاشية",name_en:"Al-Ghashiyah",name_id:"Al-Gasyiyah",v:26,type:"makki",j:30,sp:592,ep:592},
{n:89,name:"الفجر",name_en:"Al-Fajr",name_id:"Al-Fajr",v:30,type:"makki",j:30,sp:593,ep:593},{n:90,name:"البلد",name_en:"Al-Balad",name_id:"Al-Balad",v:20,type:"makki",j:30,sp:594,ep:594},
{n:91,name:"الشمس",name_en:"Ash-Shams",name_id:"Asy-Syams",v:15,type:"makki",j:30,sp:595,ep:595},
{n:92,name:"الليل",name_en:"Al-Layl",name_id:"Al-Lail",v:21,type:"makki",j:30,sp:595,ep:595},
{n:93,name:"الضحى",name_en:"Ad-Duha",name_id:"Ad-Duha",v:11,type:"makki",j:30,sp:596,ep:596},
{n:94,name:"الشرح",name_en:"Ash-Sharh",name_id:"Asy-Syarh",v:8,type:"makki",j:30,sp:596,ep:596},
{n:95,name:"التين",name_en:"At-Tin",name_id:"At-Tin",v:8,type:"makki",j:30,sp:597,ep:597},
{n:96,name:"العلق",name_en:"Al-Alaq",name_id:"Al-'Alaq",v:19,type:"makki",j:30,sp:597,ep:597},
{n:97,name:"القدر",name_en:"Al-Qadr",name_id:"Al-Qadr",v:5,type:"makki",j:30,sp:598,ep:598},
{n:98,name:"البينة",name_en:"Al-Bayyinah",name_id:"Al-Bayyinah",v:8,type:"madani",j:30,sp:598,ep:598},
{n:99,name:"الزلزلة",name_en:"Az-Zalzalah",name_id:"Az-Zalzalah",v:8,type:"madani",j:30,sp:599,ep:599},
{n:100,name:"العاديات",name_en:"Al-Adiyat",name_id:"Al-'Adiyat",v:11,type:"makki",j:30,sp:599,ep:599},
{n:101,name:"القارعة",name_en:"Al-Qari'ah",name_id:"Al-Qari'ah",v:11,type:"makki",j:30,sp:600,ep:600},
{n:102,name:"التكاثر",name_en:"At-Takathur",name_id:"At-Takasur",v:8,type:"makki",j:30,sp:600,ep:600},
{n:103,name:"العصر",name_en:"Al-Asr",name_id:"Al-'Asr",v:3,type:"makki",j:30,sp:601,ep:601},
{n:104,name:"الهمزة",name_en:"Al-Humazah",name_id:"Al-Humazah",v:9,type:"makki",j:30,sp:601,ep:601},
{n:105,name:"الفيل",name_en:"Al-Fil",name_id:"Al-Fil",v:5,type:"makki",j:30,sp:601,ep:601},
{n:106,name:"قريش",name_en:"Quraysh",name_id:"Quraisy",v:4,type:"makki",j:30,sp:602,ep:602},
{n:107,name:"الماعون",name_en:"Al-Ma'un",name_id:"Al-Ma'un",v:7,type:"makki",j:30,sp:602,ep:602},
{n:108,name:"الكوثر",name_en:"Al-Kawthar",name_id:"Al-Kausar",v:3,type:"makki",j:30,sp:602,ep:602},
{n:109,name:"الكافرون",name_en:"Al-Kafirun",name_id:"Al-Kafirun",v:6,type:"makki",j:30,sp:603,ep:603},
{n:110,name:"النصر",name_en:"An-Nasr",name_id:"An-Nasr",v:3,type:"madani",j:30,sp:603,ep:603},
{n:111,name:"المسد",name_en:"Al-Masad",name_id:"Al-Lahab",v:5,type:"makki",j:30,sp:603,ep:603},
{n:112,name:"الإخلاص",name_en:"Al-Ikhlas",name_id:"Al-Ikhlas",v:4,type:"makki",j:30,sp:604,ep:604},
{n:113,name:"الفلق",name_en:"Al-Falaq",name_id:"Al-Falaq",v:5,type:"makki",j:30,sp:604,ep:604},
{n:114,name:"الناس",name_en:"An-Nas",name_id:"An-Nas",v:6,type:"makki",j:30,sp:604,ep:604}
];

function getSurahName(s) {
if (currentLang === 'en') return s.name_en;
if (currentLang === 'id') return s.name_id;
return s.name;
}

// ==================== ATHKAR DATA ====================
const athkarData = {
    morning: {
        title: "أذكار الصباح", title_en: "Morning Remembrances", title_id: "Dzikir Pagi",
        icon: "🌅", color: "#f39c12",
        items: [
            {text:"أَصْبَحْنَا وَأَصْبَحَ الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ، لاَ إِلَٰهَ إِلاَّ اللهُ وَحْدَهُ لاَ شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ. رَبِّ أَسْأَلُكَ خَيْرَ مَا فِي هَٰذَا الْيَوْمِ وَخَيْرَ مَا بَعْدَهُ، وَأَعُوذُ بِكَ مِنْ شَرِّ مَا فِي هَٰذَا الْيَوْمِ وَشَرِّ مَا بَعْدَهُ",text_en:"We have reached the morning and the dominion belongs to Allah. Praise is to Allah. None has the right to be worshipped but Allah alone, having no partner. His is the dominion and His is the praise, and He is Able to do all things. My Lord, I ask You for the good of this day and the good of what follows it, and I seek refuge in You from the evil of this day and the evil of what follows it.",text_id:"Kami telah memasuki pagi hari dan kerajaan milik Allah, segala puji bagi Allah, tidak ada tuhan selain Allah Yang Maha Esa, tidak ada sekutu bagi-Nya. Bagi-Nya kerajaan dan bagi-Nya pujian, Dia Maha Kuasa atas segala sesuatu. Wahai Tuhanku, aku memohon kepada-Mu kebaikan hari ini dan kebaikan setelahnya, dan aku berlindung kepada-Mu dari kejahatan hari ini dan kejahatan setelahnya.",count:1,ref:"مسلم"},
            {text:"اللَّهُمَّ بِكَ أَصْبَحْنَا، وَبِكَ أَمْسَيْنَا، وَبِكَ نَحْيَا، وَبِكَ نَمُوتُ، وَإِلَيْكَ النُّشُورُ",text_en:"O Allah, by You we have reached the morning and by You we reach the evening, by You we live and by You we die, and to You is the resurrection.",text_id:"Ya Allah, dengan-Mu kami memasuki pagi, dengan-Mu kami memasuki sore, dengan-Mu kami hidup, dengan-Mu kami mati, dan kepada-Mu kebangkitan.",count:1,ref:"الترمذي"},
            {text:"سُبْحَانَ اللهِ وَبِحَمْدِهِ",text_en:"Glory is to Allah and praise is to Him.",text_id:"Maha Suci Allah dan segala puji bagi-Nya.",count:100,ref:"مسلم"},
            {text:"لاَ إِلَٰهَ إِلاَّ اللهُ وَحْدَهُ لاَ شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ",text_en:"None has the right to be worshipped but Allah alone, having no partner. His is the dominion and His is the praise, and He is Able to do all things.",text_id:"Tidak ada tuhan selain Allah Yang Maha Esa, tidak ada sekutu bagi-Nya. Bagi-Nya kerajaan dan bagi-Nya pujian, Dia Maha Kuasa atas segala sesuatu.",count:10,ref:"متفق عليه"},
            {text:"أَسْتَغْفِرُ اللهَ وَأَتُوبُ إِلَيْهِ",text_en:"I seek Allah's forgiveness and repent to Him.",text_id:"Aku memohon ampun kepada Allah dan bertaubat kepada-Nya.",count:100,ref:"متفق عليه"},
            {text:"اللَّهُمَّ أَنْتَ رَبِّي لاَ إِلَٰهَ إِلاَّ أَنْتَ، خَلَقْتَنِي وَأَنَا عبدُكَ، وَأَنَا عَلَى عَهْدِكَ وَوَعْدِكَ مَا اسْتَطَعْتُ، أَعُوذُ بِكَ مِنْ شَرِّ مَا صَنَعْتُ، أَبُوءُ لَكَ بِنِعْمَتِكَ عَلَيَّ وَأَبُوءُ بِذَنْبِي فَاغْفِرْ لِي فَإِنَّهُ لاَ يَغْفِرُ الذُّنُوبَ إِلاَّ أَنْتَ",text_en:"O Allah, You are my Lord, none has the right to be worshipped but You. You created me and I am Your servant, and I am faithful to Your covenant and my promise to You as much as I can. I seek refuge in You from the evil of what I have done. I acknowledge before You Your favor upon me and I acknowledge my sin, so forgive me, for there is none who can forgive sins except You.",text_id:"Ya Allah, Engkau adalah Tuhanku, tidak ada tuhan selain Engkau. Engkau telah menciptakanku dan aku adalah hamba-Mu, dan aku tetap pada janji dan ikrar-Mu semampuku. Aku berlindung kepada-Mu dari keburukan apa yang telah aku perbuat. Aku mengakui nikmat-Mu kepadaku dan aku mengakui dosaku, maka ampunilah aku, karena tidak ada yang mengampuni dosa kecuali Engkau.",count:1,ref:"البخاري - سيد الاستغفار"},
            {text:"اللَّهُمَّ إِنِّي أَسْأَلُكَ الْعَفْوَ وَالْعَافِيَةَ فِي الدُّنْيَا وَالآخِرَةِ، اللَّهُمَّ إِنِّي أَسْأَلُكَ الْعَفْوَ وَالْعَافِيَةَ فِي دِينِي وَدُنْيَايَ وَأَهْلِي وَمَالِي",text_en:"O Allah, I ask You for forgiveness and well-being in this world and the Hereafter. O Allah, I ask You for forgiveness and well-being in my religion, my worldly affairs, my family and my wealth.",text_id:"Ya Allah, aku memohon ampunan dan keselamatan di dunia dan akhirat. Ya Allah, aku memohon ampunan dan keselamatan dalam agamaku, duniaku, keluargaku, dan hartaku.",count:1,ref:"ابن ماجه وأبو داود"},
            {text:"اللَّهُمَّ عَافِنِي فِي بَدَنِي، اللَّهُمَّ عَافِنِي فِي سَمْعِي، اللَّهُمَّ عَافِنِي فِي بَصَرِي، لاَ إِلَٰهَ إِلاَّ أَنْتَ",text_en:"O Allah, grant me health in my body. O Allah, grant me health in my hearing. O Allah, grant me health in my sight. None has the right to be worshipped but You.",text_id:"Ya Allah, sehatkanlah badanku. Ya Allah, sehatkanlah pendengaranku. Ya Allah, sehatkanlah penglihatanku. Tidak ada tuhan selain Engkau.",count:3,ref:"أبو داود"},
            {text:"حَسْبِيَ اللهُ لاَ إِلَٰهَ إِلاَّ هُوَ عَلَيْهِ تَوَكَّلْتُ وَهُوَ رَبُّ الْعَرْشِ الْعَظِيمِ",text_en:"Allah is sufficient for me. None has the right to be worshipped but He. In Him I put my trust and He is the Lord of the Mighty Throne.",text_id:"Cukuplah Allah bagiku, tidak ada tuhan selain Dia. Kepada-Nya aku bertawakal dan Dia adalah Tuhan Arsy yang agung.",count:7,ref:"أبو داود"},
            {text:"بِسْمِ اللهِ الَّذِي لاَ يَضُرُّ مَعَ اسْمِهِ شَيْءٌ فِي الأَرْضِ وَلاَ فِي السَّمَاءِ وَهُوَ السَّمِيعُ الْعَلِيمُ",text_en:"In the name of Allah with whose name nothing is harmed on earth nor in heaven, and He is the All-Hearing, the All-Knowing.",text_id:"Dengan nama Allah yang dengan nama-Nya tidak ada sesuatu pun yang membahayakan di bumi maupun di langit, dan Dia Maha Mendengar lagi Maha Mengetahui.",count:3,ref:"أبو داود والترمذي"},
            {text:"اللَّهُمَّ إِنِّي أَصْبَحْتُ أُشْهِدُكَ وَأُشْهِدُ حَمَلَةَ عَرْشِكَ وَمَلائِكَتَكَ وَجَمِيعَ خَلْقِكَ أَنَّكَ أَنْتَ اللهُ لاَ إِلَٰهَ إِلاَّ أَنْتَ وَحْدَكَ لاَ شَرِيكَ لَكَ وَأَنَّ مُحَمَّدًا عَبْدُكَ وَرَسُولُكَ",text_en:"O Allah, I have reached the morning and I call You to witness, and I call the carriers of Your Throne, Your angels and all of Your creation to witness that You are Allah, none has the right to be worshipped but You alone, having no partner, and that Muhammad is Your servant and Your Messenger.",text_id:"Ya Allah, aku memasuki pagi hari dengan mempersaksikan-Mu dan mempersaksikan para pemikul Arsy-Mu, malaikat-malaikat-Mu dan seluruh makhluk-Mu, bahwa Engkau adalah Allah, tidak ada tuhan selain Engkau Yang Maha Esa, tidak ada sekutu bagi-Mu, dan bahwa Muhammad adalah hamba-Mu dan utusan-Mu.",count:4,ref:"أبو داود"}
        ]
    },
    evening: {
        title: "أذكار المساء", title_en: "Evening Remembrances", title_id: "Dzikir Petang",
        icon: "🌙", color: "#2c3e50",
        items: [
            {text:"أَمْسَيْنَا وَأَمْسَى الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ، لاَ إِلَٰهَ إِلاَّ اللهُ وَحْدَهُ لاَ شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ",text_en:"We have reached the evening and the dominion belongs to Allah. Praise is to Allah. None has the right to be worshipped but Allah alone, having no partner. His is the dominion and His is the praise, and He is Able to do all things.",text_id:"Kami telah memasuki sore hari dan kerajaan milik Allah, segala puji bagi Allah. Tidak ada tuhan selain Allah Yang Maha Esa, tidak ada sekutu bagi-Nya. Bagi-Nya kerajaan dan bagi-Nya pujian, Dia Maha Kuasa atas segala sesuatu.",count:1,ref:"مسلم"},
            {text:"أَعُوذُ بِكَلِمَاتِ اللهِ التَّامَّاتِ مِنْ شَرِّ مَا خَلَقَ",text_en:"I seek refuge in the perfect words of Allah from the evil of what He has created.",text_id:"Aku berlindung dengan kalimat-kalimat Allah yang sempurna dari kejahatan yang Dia ciptakan.",count:3,ref:"مسلم"},
            {text:"سُبْحَانَ اللهِ وَبِحَمْدِهِ",text_en:"Glory is to Allah and praise is to Him.",text_id:"Maha Suci Allah dan segala puji bagi-Nya.",count:100,ref:"مسلم"},
            {text:"أَسْتَغْفِرُ اللهَ وَأَتُوبُ إِلَيْهِ",text_en:"I seek Allah's forgiveness and repent to Him.",text_id:"Aku memohon ampun kepada Allah dan bertaubat kepada-Nya.",count:100,ref:"متفق عليه"},
            {text:"أَمْسَيْنَا وَأَمْسَى الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ، لاَ إِلَٰهَ إِلاَّ اللهُ وَحْدَهُ لاَ شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ. رَبِّ أَسْأَلُكَ خَيْرَ مَا فِي هَٰذِهِ اللَّيْلَةِ وَخَيْرَ مَا بَعْدَهَا، وَأَعُوذُ بِكَ مِنْ شَرِّ مَا فِي هَٰذِهِ اللَّيْلَةِ وَشَرِّ مَا بَعْدَهَا",text_en:"We have reached the evening and the dominion belongs to Allah. Praise is to Allah. None has the right to be worshipped but Allah alone, having no partner. His is the dominion and His is the praise, and He is Able to do all things. My Lord, I ask You for the good of this night and the good of what follows it, and I seek refuge in You from the evil of this night and the evil of what follows it.",text_id:"Kami telah memasuki sore hari dan kerajaan milik Allah, segala puji bagi Allah. Tidak ada tuhan selain Allah Yang Maha Esa, tidak ada sekutu bagi-Nya. Bagi-Nya kerajaan dan bagi-Nya pujian, Dia Maha Kuasa atas segala sesuatu. Wahai Tuhanku, aku memohon kepada-Mu kebaikan malam ini dan kebaikan setelahnya, dan aku berlindung kepada-Mu dari kejahatan malam ini dan kejahatan setelahnya.",count:1,ref:"مسلم"},
            {text:"اللَّهُمَّ بِكَ أَمْسَيْنَا، وَبِكَ أَصْبَحْنَا، وَبِكَ نَحْيَا، وَبِكَ نَمُوتُ، وَإِلَيْكَ الْمَصِيرُ",text_en:"O Allah, by You we reach the evening and by You we have reached the morning, by You we live and by You we die, and to You is the return.",text_id:"Ya Allah, dengan-Mu kami memasuki sore, dengan-Mu kami memasuki pagi, dengan-Mu kami hidup, dengan-Mu kami mati, dan kepada-Mu tempat kembali.",count:1,ref:"الترمذي"},
            {text:"اللَّهُمَّ أَنْتَ رَبِّي لاَ إِلَٰهَ إِلاَّ أَنْتَ، خَلَقْتَنِي وَأَنَا عَبْدُكَ، وَأَنَا عَلَى عَهْدِكَ وَوَعْدِكَ مَا اسْتَطَعْتُ، أَعُوذُ بِكَ مِنْ شَرِّ مَا صَنَعْتُ، أَبُوءُ لَكَ بِنِعْمَتِكَ عَلَيَّ وَأَبُوءُ بِذَنْبِي فَاغْفِرْ لِي فَإِنَّهُ لاَ يَغْفِرُ الذُّنُوبَ إِلاَّ أَنْتَ",text_en:"O Allah, You are my Lord, none has the right to be worshipped but You. You created me and I am Your servant, and I am faithful to Your covenant and my promise to You as much as I can. I seek refuge in You from the evil of what I have done. I acknowledge before You Your favor upon me and I acknowledge my sin, so forgive me, for there is none who can forgive sins except You.",text_id:"Ya Allah, Engkau adalah Tuhanku, tidak ada tuhan selain Engkau. Engkau telah menciptakanku dan aku adalah hamba-Mu, dan aku tetap pada janji dan ikrar-Mu semampuku. Aku berlindung kepada-Mu dari keburukan apa yang telah aku perbuat. Aku mengakui nikmat-Mu kepadaku dan aku mengakui dosaku, maka ampunilah aku, karena tidak ada yang mengampuni dosa kecuali Engkau.",count:1,ref:"البخاري"},
            {text:"لاَ إِلَٰهَ إِلاَّ اللهُ وَحْدَهُ لاَ شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ",text_en:"None has the right to be worshipped but Allah alone, having no partner. His is the dominion and His is the praise, and He is Able to do all things.",text_id:"Tidak ada tuhan selain Allah Yang Maha Esa, tidak ada sekutu bagi-Nya. Bagi-Nya kerajaan dan bagi-Nya pujian, Dia Maha Kuasa atas segala sesuatu.",count:10,ref:"متفق عليه"},
            {text:"اللَّهُمَّ إِنِّي أَمْسَيْتُ أُشْهِدُكَ وَأُشْهِدُ حَمَلَةَ عَرْشِكَ وَمَلائِكَتَكَ وَجَمِيعَ خَلْقِكَ أَنَّكَ أَنْتَ اللهُ لاَ إِلَٰهَ إِلاَّ أَنْتَ وَحْدَكَ لاَ شَرِيكَ لَكَ وَأَنَّ مُحَمَّدًا عَبْدُكَ وَرَسُولُكَ",text_en:"O Allah, I have reached the evening and I call You to witness, and I call the carriers of Your Throne, Your angels and all of Your creation to witness that You are Allah, none has the right to be worshipped but You alone, having no partner, and that Muhammad is Your servant and Your Messenger.",text_id:"Ya Allah, aku memasuki sore hari dengan mempersaksikan-Mu dan mempersaksikan para pemikul Arsy-Mu, malaikat-malaikat-Mu dan seluruh makhluk-Mu, bahwa Engkau adalah Allah, tidak ada tuhan selain Engkau Yang Maha Esa, tidak ada sekutu bagi-Mu, dan bahwa Muhammad adalah hamba-Mu dan utusan-Mu.",count:4,ref:"أبو داود"},
            {text:"اللَّهُمَّ عَافِنِي فِي بَدَنِي، اللَّهُمَّ عَافِنِي فِي سَمْعِي، اللَّهُمَّ عَافِنِي فِي بَصَرِي، لاَ إِلَٰهَ إِلاَّ أَنْتَ",text_en:"O Allah, grant me health in my body. O Allah, grant me health in my hearing. O Allah, grant me health in my sight. None has the right to be worshipped but You.",text_id:"Ya Allah, sehatkanlah badanku. Ya Allah, sehatkanlah pendengaranku. Ya Allah, sehatkanlah penglihatanku. Tidak ada tuhan selain Engkau.",count:3,ref:"أبو داود"},
            {text:"حَسْبِيَ اللهُ لاَ إِلَٰهَ إِلاَّ هُوَ عَلَيْهِ تَوَكَّلْتُ وَهُوَ رَبُّ الْعَرْشِ الْعَظِيمِ",text_en:"Allah is sufficient for me. None has the right to be worshipped but He. In Him I put my trust and He is the Lord of the Mighty Throne.",text_id:"Cukuplah Allah bagiku, tidak ada tuhan selain Dia. Kepada-Nya aku bertawakal dan Dia adalah Tuhan Arsy yang agung.",count:7,ref:"أبو داود"},
            {text:"بِسْمِ اللهِ الَّذِي لاَ يَضُرُّ مَعَ اسْمِهِ شَيْءٌ فِي الأَرْضِ وَلاَ فِي السَّمَاءِ وَهُوَ السَّمِيعُ الْعَلِيمُ",text_en:"In the name of Allah with whose name nothing is harmed on earth nor in heaven, and He is the All-Hearing, the All-Knowing.",text_id:"Dengan nama Allah yang dengan nama-Nya tidak ada sesuatu pun yang membahayakan di bumi maupun di langit, dan Dia Maha Mendengar lagi Maha Mengetahui.",count:3,ref:"أبو داود والترمذي"},
            {text:"رَضِيتُ بِاللَّهِ رَبًّا وَبِالإِسْلَامِ دِينًا وَبِمُحَمَّدٍ نَبِيًّا",text_en:"I am pleased with Allah as my Lord, with Islam as my religion, and with Muhammad as my Prophet.",text_id:"Aku ridha Allah sebagai Tuhanku, Islam sebagai agamaku, dan Muhammad sebagai nabiku.",count:1,ref:"الترمذي: 3389 (حسن غريب)"}
        ]
    },
    afterPrayer: {
        title: "أذكار بعد الصلاة", title_en: "After Prayer Remembrances", title_id: "Dzikir Setelah Shalat",
        icon: "🕌", color: "#27ae60",
        items: [
            {text:"أَسْتَغْفِرُ اللهَ (ثلاثاً) اللَّهُمَّ أَنْتَ السَّلاَمُ وَمِنْكَ السَّلاَمُ تَبَارَكْتَ يَا ذَا الْجَلاَلِ وَالإِكْرَامِ",text_en:"I seek Allah's forgiveness (three times). O Allah, You are Peace and from You is peace. Blessed are You, O Possessor of Majesty and Honor.",text_id:"Aku memohon ampun kepada Allah (tiga kali). Ya Allah, Engkau adalah As-Salam dan dari-Mu as-salam. Maha Suci Engkau, wahai Pemilik keagungan dan kemuliaan.",count:1,ref:"مسلم"},
            {text:"سُبْحَانَ اللهِ",text_en:"Glory is to Allah.",text_id:"Maha Suci Allah.",count:33,ref:"مسلم"},
            {text:"الْحَمْدُ لِلَّهِ",text_en:"Praise is to Allah.",text_id:"Segala puji bagi Allah.",count:33,ref:"مسلم"},
            {text:"اللهُ أَكْبَرُ",text_en:"Allah is the Greatest.",text_id:"Allah Maha Besar.",count:33,ref:"مسلم"},
            {text:"لاَ إِلَٰهَ إِلاَّ اللهُ وَحْدَهُ لاَ شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ، اللَّهُمَّ لاَ مَانِعَ لِمَا أَعْطَيْتَ وَلاَ مُعْطِيَ لِمَا مَنَعْتَ وَلاَ يَنْفَعُ ذَا الْجَدِّ مِنْكَ الْجَدُّ",text_en:"None has the right to be worshipped but Allah alone, having no partner. His is the dominion and His is the praise, and He is Able to do all things. O Allah, there is no preventer of what You give and no giver of what You prevent, and the wealth of a wealthy person cannot benefit him against You.",text_id:"Tidak ada tuhan selain Allah Yang Maha Esa, tidak ada sekutu bagi-Nya. Bagi-Nya kerajaan dan bagi-Nya pujian, Dia Maha Kuasa atas segala sesuatu. Ya Allah, tidak ada yang dapat menghalangi apa yang Engkau berikan, dan tidak ada yang dapat memberi apa yang Engkau halangi, dan kekayaan orang yang kaya tidak bermanfaat baginya di hadapan-Mu.",count:1,ref:"متفق عليه"},
            {text:"لاَ إِلَٰهَ إِلاَّ اللهُ وَحْدَهُ لاَ شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ (تمام المئة)",text_en:"None has the right to be worshipped but Allah alone, having no partner. His is the dominion and His is the praise, and He is Able to do all things. (to complete 100)",text_id:"Tidak ada tuhan selain Allah Yang Maha Esa, tidak ada sekutu bagi-Nya. Bagi-Nya kerajaan dan bagi-Nya pujian, Dia Maha Kuasa atas segala sesuatu. (untuk menggenapkan seratus)",count:1,ref:"مسلم"},
            {text:"لاَ حَوْلَ وَلاَ قُوَّةَ إِلاَّ بِاللهِ",text_en:"There is no power and no strength except with Allah.",text_id:"Tidak ada daya dan upaya kecuali dengan kekuatan Allah.",count:10,ref:"متفق عليه"}
        ]
    },
    sleep: {
        title: "أذكار النوم", title_en: "Before Sleep Remembrances", title_id: "Dzikir Sebelum Tidur",
        icon: "😴", color: "#8e44ad",
        items: [
            {text:"بِاسْمِكَ اللَّهُمَّ أَمُوتُ وَأَحْيَا",text_en:"In Your name, O Allah, I die and I live.",text_id:"Dengan nama-Mu ya Allah aku mati dan aku hidup.",count:1,ref:"البخاري"},
            {text:"سُبْحَانَ اللهِ (33) وَالْحَمْدُ لِلَّهِ (33) وَاللهُ أَكْبَرُ (34)",text_en:"Glory is to Allah (33), praise is to Allah (33), Allah is the Greatest (34).",text_id:"Maha Suci Allah (33), segala puji bagi Allah (33), Allah Maha Besar (34).",count:1,ref:"متفق عليه"},
            {text:"اللَّهُمَّ قِنِي عَذَابَكَ يَوْمَ تَبْعَثُ عِبَادَكَ",text_en:"O Allah, protect me from Your punishment on the Day You resurrect Your servants.",text_id:"Ya Allah, lindungilah aku dari azab-Mu pada hari Engkau membangkitkan hamba-hamba-Mu.",count:3,ref:"أبو داود والترمذي"},
            {text:"اللَّهُمَّ رَبَّ السَّمَاوَاتِ السَّبْعِ وَرَبَّ الْعَرْشِ الْعَظِيمِ، رَبَّنَا وَرَبَّ كُلِّ شَيْءٍ، فَالِقَ الْحَبِّ وَالنَّوَى، وَمُنْزِلَ التَّوْرَاةِ وَالإِنْجِيلِ وَالْفُرْقَانِ، أَعُوذُ بِكَ مِنْ شَرِّ كُلِّ شَيْءٍ أَنْتَ آخِذٌ بِنَاصِيَتِهِ",text_en:"O Allah, Lord of the seven heavens and Lord of the Mighty Throne, our Lord and Lord of everything, Splitter of the grain and the date-stone, Revealer of the Torah, the Gospel and the Criterion (Quran), I seek refuge in You from the evil of everything You take by the forelock.",text_id:"Ya Allah, Tuhan langit yang tujuh dan Tuhan Arsy yang agung, Tuhan kami dan Tuhan segala sesuatu, Yang membelah butir tumbuh-tumbuhan dan biji buah, Yang menurunkan Taurat, Injil dan Al-Furqan (Al-Quran), aku berlindung kepada-Mu dari kejahatan segala sesuatu yang Engkau pegang ubun-ubunnya.",count:1,ref:"مسلم"},
            {text:"اللَّهُمَّ إِنِّي أَسْلَمْتُ نَفْسِي إِلَيْكَ، وَوَجَّهْتُ وَجْهِي إِلَيْكَ، وَفَوَّضْتُ أَمْرِي إِلَيْكَ، وَأَلْجَأْتُ ظَهْرِي إِلَيْكَ، رَغْبَةً وَرَهْبَةً إِلَيْكَ، لاَ مَلْجَأَ وَلاَ مَنْجَا مِنْكَ إِلاَّ إِلَيْكَ، آمَنْتُ بِكِتَابِكَ الَّذِي أَنْزَلْتَ وَبِنَبِيِّكَ الَّذِي أَرْسَلْتَ",text_en:"O Allah, I submit myself to You, and I turn my face to You, and I entrust my affairs to You, and I rely on You, out of desire and fear of You. There is no refuge and no place of safety from You except with You. I believe in Your Book which You revealed and in Your Prophet whom You sent.",text_id:"Ya Allah, aku menyerahkan diriku kepada-Mu, aku menghadapkan wajahku kepada-Mu, aku menyerahkan urusanku kepada-Mu, dan aku menyandarkan punggungku kepada-Mu, karena berharap dan takut kepada-Mu. Tidak ada tempat berlindung dan menyelamatkan diri dari-Mu kecuali kepada-Mu. Aku beriman kepada kitab-Mu yang Engkau turunkan dan kepada nabi-Mu yang Engkau utus.",count:1,ref:"متفق عليه"}
        ]
    },
    wakeup: {
        title: "أذكار الاستيقاظ", title_en: "Upon Waking Remembrances", title_id: "Dzikir Bangun Tidur",
        icon: "⏰", color: "#e74c3c",
        items: [
            {text:"الْحَمْدُ لِلَّهِ الَّذِي أَحْيَانَا بَعْدَ مَا أَمَاتَنَا وَإِلَيْهِ النُّشُورُ",text_en:"Praise is to Allah who gave us life after He caused us to die, and to Him is the resurrection.",text_id:"Segala puji bagi Allah yang menghidupkan kami setelah mematikan kami, dan kepada-Nya kebangkitan.",count:1,ref:"البخاري"},
            {text:"لاَ إِلَٰهَ إِلاَّ اللهُ وَحْدَهُ لاَ شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ، سُبْحَانَ اللهِ وَالْحَمْدُ لِلَّهِ وَلاَ إِلَٰهَ إِلاَّ اللهُ وَاللهُ أَكْبَرُ وَلاَ حَوْلَ وَلاَ قُوَّةَ إِلاَّ بِاللهِ الْعَلِيِّ الْعَظِيمِ، رَبِّ اغْفِرْ لِي",text_en:"None has the right to be worshipped but Allah alone, having no partner. His is the dominion and His is the praise, and He is Able to do all things. Glory is to Allah, praise is to Allah, none has the right to be worshipped but Allah, and Allah is the Greatest. There is no power and no strength except with Allah, the Most High, the Supreme. My Lord, forgive me.",text_id:"Tidak ada tuhan selain Allah Yang Maha Esa, tidak ada sekutu bagi-Nya. Bagi-Nya kerajaan dan bagi-Nya pujian, Dia Maha Kuasa atas segala sesuatu. Maha Suci Allah, segala puji bagi Allah, tidak ada tuhan selain Allah, Allah Maha Besar, tidak ada daya dan upaya kecuali dengan kekuatan Allah Yang Maha Tinggi lagi Maha Agung. Wahai Tuhanku, ampunilah aku.",count:1,ref:"ابن ماجه"},
            {text:"الْحَمْدُ لِلَّهِ الَّذِي عَافَانِي فِي جَسَدِي وَرَدَّ عَلَيَّ رُوحِي وَأَذِنَ لِي بِذِكْرِهِ",text_en:"Praise is to Allah who healed me in my body, returned my soul to me and allowed me to remember Him.",text_id:"Segala puji bagi Allah yang telah menyehatkan badanku, mengembalikan ruhku kepadaku, dan mengizinkanku untuk berzikir kepada-Nya.",count:1,ref:"الترمذي"}
        ]
    },
    dua: {
        title: "أدعية متنوعة", title_en: "Various Supplications", title_id: "Doa-Doa Berbagai",
        icon: "🤲", color: "#3498db",
        items: [
            {text:"رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ",text_en:"Our Lord, give us in this world [that which is] good and in the Hereafter [that which is] good and protect us from the punishment of the Fire.",text_id:"Ya Tuhan kami, berilah kami kebaikan di dunia dan kebaikan di akhirat, dan lindungilah kami dari siksa api neraka.",count:1,ref:"البقرة: 201"},
            {text:"رَبِّ زِدْنِي عِلْمًا",text_en:"My Lord, increase me in knowledge.",text_id:"Ya Tuhanku, tambahkanlah ilmu kepadaku.",count:1,ref:"طه: 114"},
            {text:"رَبِّ اشْرَحْ لِي صَدْرِي وَيَسِّرْ لِي أَمْرِي وَاحْلُلْ عُقْدَةً مِنْ لِسَانِي يَفْقَهُوا قَوْلِي",text_en:"My Lord, expand for me my breast [with assurance] and ease for me my task and untie the knot from my tongue that they may understand my speech.",text_id:"Ya Tuhanku, lapangkanlah dadaku, dan mudahkanlah urusanku, dan lepaskanlah kekakuan dari lidahku, agar mereka mengerti perkataanku.",count:1,ref:"طه: 25-28"},
            {text:"رَبَّنَا لَا تُؤَاخِذْنَا إِنْ نَسِينَا أَوْ أَخْطَأْنَا رَبَّنَا وَلَا تَحْمِلْ عَلَيْنَا إِصْرًا كَمَا حَمَلْتَهُ عَلَى الَّذِينَ مِنْ قَبْلِنَا",text_en:"Our Lord, do not impose blame upon us if we have forgotten or erred. Our Lord, and lay not upon us a burden like that which You laid upon those before us.",text_id:"Ya Tuhan kami, janganlah Engkau hukum kami jika kami lupa atau kami melakukan kesalahan. Ya Tuhan kami, janganlah Engkau bebankan kepada kami beban yang berat sebagaimana Engkau bebankan kepada orang-orang sebelum kami.",count:1,ref:"البقرة: 286"},
            {text:"رَبِّ إِنِّي أَعُوذُ بِكَ أَنْ أَسْأَلُكَ مَا لَيْسَ لِي بِهِ عِلْمٌ وَإِلَّا تَغْفِرْ لِي وَتَرْحَمْنِي أَكُنْ مِنَ الْخَاسِرِينَ",text_en:"My Lord, I seek refuge in You from asking that of which I have no knowledge. And unless You forgive me and have mercy upon me, I will be among the losers.",text_id:"Ya Tuhanku, sesungguhnya aku berlindung kepada-Mu dari memohon kepada-Mu sesuatu yang aku tidak mengetahui (hakekat)nya. Dan sekiranya Engkau tidak memberi ampun kepadaku, dan (tidak) menaruh belas kasihan kepadaku, niscaya aku akan termasuk orang-orang yang merugi.",count:1,ref:"هود: 47"},
            {text:"اللَّهُمَّ إِنِّي أَسْأَلُكَ الْهُدَى وَالتُّقَى وَالْعَفَافَ وَالْغِنَى",text_en:"O Allah, I ask You for guidance, piety, chastity and wealth.",text_id:"Ya Allah, aku memohon kepada-Mu petunjuk, ketakwaan, kesucian diri, dan kekayaan.",count:1,ref:"مسلم"},
            {text:"اللَّهُمَّ إِنِّي أَعُوذُ بِكَ مِنَ الْهَمِّ وَالْحَزَنِ، وَأَعُوذُ بِكَ مِنَ الْعَجْزِ وَالْكَسَلِ، وَأَعُوذُ بِكَ مِنَ الْجُبْنِ وَالْبُخْلِ، وَأَعُوذُ بِكَ مِنْ غَلَبَةِ الدَّيْنِ وَقَهْرِ الرِّجَالِ",text_en:"O Allah, I seek refuge in You from anxiety and sorrow, and I seek refuge in You from inability and laziness, and I seek refuge in You from cowardice and miserliness, and I seek refuge in You from being overwhelmed by debt and from the oppression of men.",text_id:"Ya Allah, aku berlindung kepada-Mu dari kegalauan dan kesedihan, aku berlindung kepada-Mu dari kelemahan dan kemalasan, aku berlindung kepada-Mu dari sifat pengecut dan kikir, dan aku berlindung kepada-Mu dari lilitan hutang dan penindasan orang lain.",count:1,ref:"أبو داود"},
            {text:"اللَّهُمَّ اغْفِرْ لِي ذَنْبِي كُلَّهُ دِقَّهُ وَجِلَّهُ وَأَوَّلَهُ وَآخِرَهُ وَعَلاَنِيَتَهُ وَسِرَّهُ",text_en:"O Allah, forgive me all my sins, the small and the great, the first and the last, the open and the secret.",text_id:"Ya Allah, ampunilah seluruh dosaku, yang kecil maupun yang besar, yang awal maupun yang akhir, yang terang-terangan maupun yang tersembunyi.",count:1,ref:"مسلم"},
            {text:"رَبَّنَا هَبْ لَنَا مِنْ أَزْوَاجِنَا وَذُرِّيَّاتِنَا قُرَّةَ أَعْيُنٍ وَاجْعَلْنَا لِلْمُتَّقِينَ إِمَامًا",text_en:"Our Lord, grant us from among our wives and offspring comfort to our eyes and make us an example for the righteous.",text_id:"Ya Tuhan kami, anugerahkanlah kepada kami istri-istri kami dan keturunan kami sebagai penyenang hati (kami), dan jadikanlah kami imam bagi orang-orang yang bertakwa.",count:1,ref:"الفرقان: 74"},
            {text:"اللَّهُمَّ أَعِنِّي عَلَى ذِكْرِكَ وَشُكْرِكَ وَحُسْنِ عِبَادَتِكَ",text_en:"O Allah, help me to remember You, to give thanks to You, and to worship You in the best way.",text_id:"Ya Allah, tolonglah aku untuk senantiasa mengingat-Mu, bersyukur kepada-Mu, dan beribadah dengan baik kepada-Mu.",count:1,ref:"أبو داود والنسائي"},
            {text:"يَا مُقَلِّبَ الْقُلُوبِ ثَبِّتْ قَلْبِي عَلَى دِينِكَ",text_en:"O Turner of hearts, keep my heart firm upon Your religion.",text_id:"Wahai Dzat yang membolak-balikkan hati, teguhkanlah hatiku di atas agama-Mu.",count:1,ref:"الترمذي"},
            {text:"اللَّهُمَّ إِنِّي أَسْأَلُكَ مِنْ فَضْلِكَ وَرَحْمَتِكَ فَإِنَّهُ لاَ يَمْلِكُهَا إِلاَّ أَنْتَ",text_en:"O Allah, I ask You for Your bounty and Your mercy, for none possesses them but You.",text_id:"Ya Allah, aku memohon kepada-Mu karunia-Mu dan rahmat-Mu, karena tidak ada yang memilikinya kecuali Engkau.",count:1,ref:"الطبراني"},
            {text:"رَبَّنَا لَا تُزِغْ قُلُوبَنَا بَعْدَ إِذْ هَدَيْتَنَا وَهَبْ لَنَا مِن لَّدُنكَ رَحْمَةً إِنَّكَ أَنتَ الْوَهَّابُ",text_en:"Our Lord, let not our hearts deviate after You have guided us and grant us mercy from Yourself. Indeed, You are the Bestower.",text_id:"Ya Tuhan kami, janganlah Engkau jadikan hati kami condong kepada kesesatan setelah Engkau beri petunjuk kepada kami; karuniakanlah rahmat dari sisi-Mu. Sungguh, Engkaulah Maha Pemberi.",count:1,ref:"آل عمران: 8"},
            {text:"رَبِّ اشْرَحْ لِي صَدْرِي وَيَسِّرْ لِي أَمْرِي وَاحْلُلْ عُقْدَةً مِنْ لِسَانِي يَفْقَهُوا قَوْلِي",text_en:"My Lord, expand for me my breast, ease my task, and untie the knot from my tongue so that they may understand my speech.",text_id:"Ya Tuhanku, lapangkanlah dadaku, mudahkanlah urusanku, dan lepaskanlah kekakuan dari lidahku agar mereka mengerti perkataanku.",count:1,ref:"طه: 25-28"},
            {text:"رَبِّ أَعُوذُ بِكَ مِنْ هَمَزَاتِ الشَّيَاطِينِ وَأَعُوذُ بِكَ رَبِّ أَنْ يَحْضُرُونِ",text_en:"My Lord, I seek refuge in You from the incitements of the devils, and I seek refuge in You, my Lord, lest they be present with me.",text_id:"Ya Tuhanku, aku berlindung kepada-Mu dari bisikan-bisikan setan, dan aku berlindung kepada-Mu, ya Tuhanku, agar mereka tidak mendatangiku.",count:1,ref:"المؤمنون: 97-98"}
        ]
    },
    extra: {
        title: "أدعية مختارة", title_en: "Selected Supplications", title_id: "Doa Pilihan", icon: "✨", color: "#c08a24",
        items: [
            {text:"اللَّهُمَّ اهْدِنِي وَسَدِّدْنِي",text_en:"O Allah, guide me and make me steadfast.",text_id:"Ya Allah, berilah aku petunjuk dan keteguhan.",count:1,ref:"مسلم"},
            {text:"اللَّهُمَّ إِنِّي أَسْأَلُكَ الْعَفْوَ وَالْعَافِيَةَ فِي الدُّنْيَا وَالْآخِرَةِ",text_en:"O Allah, I ask You for pardon and well-being in this world and the Hereafter.",text_id:"Ya Allah, aku memohon ampunan dan keselamatan di dunia dan akhirat.",count:1,ref:"ابن ماجه"},
            {text:"رَبِّ أَعُوذُ بِكَ مِنْ هَمَزَاتِ الشَّيَاطِينِ وَأَعُوذُ بِكَ رَبِّ أَنْ يَحْضُرُونِ",text_en:"My Lord, I seek refuge in You from the incitements of the devils and their presence.",text_id:"يا رب أعوذ بك من همزات الشياطين وحضورهم.",count:1,ref:"المؤمنون: 97-98"}
        ]
    }
};

const ruqyahData = {
    protection: {
        id: 'protection',
        title: 'رقية الحماية والتحصين', title_en: 'Ruqyah for Protection', title_id: 'Ruqyah untuk Perlindungan',
        icon: '🛡️',
        desc: 'آيات الحماية والتحصين العام', desc_en: 'Verses for general protection', desc_id: 'Ayat untuk perlindungan umum',
        color: '#2980b9',
        items: [
            {
                id: 'ayat_alkursi',
                title: 'آية الكرسي', title_en: 'Ayat Al-Kursi', title_id: 'Ayat Kursi',
                text: 'اللَّهُ لَا إِلَهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ لَا تَأْخُذُهُ سِنَةٌ وَلَا نَوْمٌ لَهُ مَا فِي السَّمَاوَاتِ وَمَا فِي الْأَرْضِ مَنْ ذَا الَّذِي يَشْفَعُ عِنْدَهُ إِلَّا بِإِذْنِهِ يَعْلَمُ مَا بَيْنَ أَيْدِيهِمْ وَمَا خَلْفَهُمْ وَلَا يُحِيطُونَ بِشَيْءٍ مِنْ عِلْمِهِ إِلَّا بِمَا شَاءَ وَسِعَ كُرْسِيُّهُ السَّمَاوَاتِ وَالْأَرْضِ وَلَا يَئُودُهُ حِفْظُهُمَا وَهُوَ الْعَلِيُّ الْعَظِيمُ',
                text_en: 'Allah - there is no deity except Him, the Ever-Living, the Sustainer of [all] existence. Neither drowsiness overtakes Him nor sleep. To Him belongs whatever is in the heavens and whatever is on the earth. Who is it that can intercede with Him except by His permission? He knows what is [presently] before them and what will be after them, and they encompass not a thing of His knowledge except for what He wills. His Kursi extends over the heavens and the earth, and their preservation tires Him not. And He is the Most High, the Most Great.',
                text_id: 'Allah, tidak ada tuhan selain Dia. Yang Maha Hidup, yang terus-menerus mengurus (makhluk-Nya), tidak mengantuk dan tidak tidur. Milik-Nya apa yang ada di langit dan apa yang ada di bumi. Tidak ada yang dapat memberi syafaat di sisi-Nya tanpa izin-Nya. Dia mengetahui apa yang di hadapan mereka dan apa yang di belakang mereka, dan mereka tidak mengetahui sesuatu apa pun tentang ilmu-Nya melainkan apa yang Dia kehendaki. Kursi-Nya meliputi langit dan bumi. Dan Dia tidak merasa berat memelihara keduanya, dan Dia Maha Tinggi, Maha Besar.',
                ref: 'البقرة: 255', repeat: 1
            },
            {
                id: 'al_ikhlas',
                title: 'سورة الإخلاص', title_en: 'Surah Al-Ikhlas', title_id: 'Surah Al-Ikhlas',
                text: 'قُلْ هُوَ اللَّهُ أَحَدٌ * اللَّهُ الصَّمَدُ * لَمْ يَلِدْ وَلَمْ يُولَدْ * وَلَمْ يَكُنْ لَهُ كُفُوًا أَحَدٌ',
                text_en: 'Say, \'He is Allah, [who is] One, Allah, the Eternal Refuge. He neither begets nor is born, Nor is there to Him any equivalent.\'',
                text_id: 'Katakanlah (Muhammad), \'Dialah Allah, Yang Maha Esa. Allah tempat meminta segala sesuatu. (Allah) tidak beranak dan tidak pula diperanakkan, Dan tidak ada sesuatu yang setara dengan Dia.\'',
                ref: 'الإخلاص', repeat: 3
            },
            {
                id: 'al_falaq',
                title: 'سورة الفلق', title_en: 'Surah Al-Falaq', title_id: 'Surah Al-Falaq',
                text: 'قُلْ أَعُوذُ بِرَبِّ الْفَلَقِ * مِنْ شَرِّ مَا خَلَقَ * وَمِنْ شَرِّ غَاسِقٍ إِذَا وَقَبَ * وَمِنْ شَرِّ النَّفَّاثَاتِ فِي الْعُقَدِ * وَمِنْ شَرِّ حَاسِدٍ إِذَا حَسَدَ',
                text_en: 'Say, \'I seek refuge in the Lord of daybreak From the evil of that which He created And from the evil of darkness when it settles And from the evil of the blowers in knots And from the evil of an envier when he envies.\'',
                text_id: 'Katakanlah, \'Aku berlindung kepada Tuhan yang menguasai subuh (fajar), dari kejahatan (makhluk yang) Dia ciptakan, dan dari kejahatan malam apabila telah gelap gulita, dan dari kejahatan (perempuan-perempuan) penyihir yang meniup pada buhul-buhul (talinya), dan dari kejahatan orang yang dengki apabila dia dengki.\'',
                ref: 'الفلق', repeat: 3
            },
            {
                id: 'an_nas',
                title: 'سورة الناس', title_en: 'Surah An-Nas', title_id: 'Surah An-Nas',
                text: 'قُلْ أَعُوذُ بِرَبِّ النَّاسِ * مَلِكِ النَّاسِ * إِلَهِ النَّاسِ * مِنْ شَرِّ الْوَسْوَاسِ الْخَنَّاسِ * الَّذِي يُوَسْوِسُ فِي صُدُورِ النَّاسِ * مِنَ الْجِنَّةِ وَالنَّاسِ',
                text_en: 'Say, \'I seek refuge in the Lord of mankind, The Sovereign of mankind, The God of mankind, From the evil of the retreating whisperer - Who whispers [evil] into the breasts of mankind - From among the jinn and mankind.\'',
                text_id: 'Katakanlah, \'Aku berlindung kepada Tuhannya manusia, Raja manusia, Sembahan manusia, dari kejahatan (bisikan) setan yang bersembunyi, yang membisikkan (kejahatan) ke dalam dada manusia, dari (golongan) jin dan manusia.\'',
                ref: 'الناس', repeat: 3
            },
            {
                id: 'amanar_rasul',
                title: 'خواتيم سورة البقرة', title_en: 'End of Surah Al-Baqarah', title_id: 'Akhir Surah Al-Baqarah',
                text: 'آمَنَ الرَّسُولُ بِمَا أُنزِلَ إِلَيْهِ مِن رَّبِّهِ وَالْمُؤْمِنُونَ ۚ كُلٌّ آمَنَ بِاللَّهِ وَمَلَائِكَتِهِ وَكُتُبِهِ وَرُسُلِهِ لَا نُفَرِّقُ بَيْنَ أَحَدٍ مِّن رُّسُلِهِ ۚ وَقَالُوا سَمِعْنَا وَأَطَعْنَا ۖ غُفْرَانَكَ رَبَّنَا وَإِلَيْكَ الْمَصِيرُ',
                text_en: 'The Messenger has believed in what was revealed to him from his Lord, and [so have] the believers. All of them have believed in Allah and His angels and His books and His messengers, [saying], \'We make no distinction between any of His messengers.\' And they say, \'We hear and we obey. [We seek] Your forgiveness, our Lord, and to You is the [final] destination.\'',
                text_id: 'Rasul (Muhammad) beriman kepada apa yang diturunkan kepadanya (Al-Qur\'an) dari Tuhannya, demikian pula orang-orang yang beriman. Semua beriman kepada Allah, malaikat-malaikat-Nya, kitab-kitab-Nya dan rasul-rasul-Nya. (Mereka berkata), \'Kami tidak membeda-bedakan seorang pun dari rasul-rasul-Nya.\' Dan mereka berkata, \'Kami dengar dan kami taat. Ampunilah kami, ya Tuhan kami, dan kepada-Mu tempat kembali.\'',
                ref: 'البقرة: 285', repeat: 1
            },
            {
                id: 'refuge_whispers', title: 'دعاء الاستعاذة من الوساوس', title_en: 'Prayer for Refuge from Whispers', title_id: 'Doa Berlindung dari Bisikan',
                text: 'وَقُلْ رَبِّ أَعُوذُ بِكَ مِنْ هَمَزَاتِ الشَّيَاطِينِ وَأَعُوذُ بِكَ رَبِّ أَنْ يَحْضُرُونِ',
                text_en: 'And say, My Lord, I seek refuge in You from the incitements of the devils, and I seek refuge in You, my Lord, lest they be present with me.',
                text_id: 'Dan katakanlah, Ya Tuhanku, aku berlindung kepada-Mu dari bisikan-bisikan setan, dan aku berlindung kepada-Mu, ya Tuhanku, agar mereka tidak mendatangiku.',
                ref: 'المؤمنون: 97-98', repeat: 0
            }
        ]
    },
    evil_eye: {
        id: 'evil_eye',
        title: 'رقية العين والحسد', title_en: 'Ruqyah for Evil Eye', title_id: 'Ruqyah untuk Ain dan Hasad',
        icon: '👁️',
        desc: 'آيات لعلاج العين والحسد', desc_en: 'Verses for treating evil eye and envy', desc_id: 'Ayat untuk mengobati ain dan hasad',
        color: '#e67e22',
        items: [
            {
                id: 'hasad_verse',
                title: 'آية الحسد', title_en: 'Verse of Envy', title_id: 'Ayat Hasad',
                text: 'وَدَّ كَثِيرٌ مِنْ أَهْلِ الْكِتَابِ لَوْ يَرُدُّونَهُمْ مِنْ بَعْدِ إِيمَانِكُمْ كُفَّارًا حَسَدًا مِنْ عِنْدِ أَنْفُسِهِمْ',
                text_en: 'Many of the People of the Scripture wish they could turn you back to disbelief after you have believed, out of envy from themselves.',
                text_id: 'Banyak di antara Ahli Kitab menginginkan sekiranya mereka dapat mengembalikan kamu setelah kamu beriman menjadi kafir kembali, karena rasa dengki dalam diri mereka.',
                ref: 'البقرة: 109', repeat: 0
            },
            {
                id: 'eye_verse',
                title: 'آية العين', title_en: 'Verse of Evil Eye', title_id: 'Ayat Ain',
                text: 'وَإِنْ يَكَادُ الَّذِينَ كَفَرُوا لَيُزْلِقُونَكَ بِأَبْصَارِهِمْ لَمَّا سَمِعُوا الذِّكْرَ وَيَقُولُونَ إِنَّهُ لَمَجْنُونٌ',
                text_en: 'And indeed, those who disbelieve would almost make you slip with their eyes when they hear the message, and they say, \'Indeed, he is mad.\'',
                text_id: 'Dan sesungguhnya orang-orang kafir itu hampir menggelincirkanmu dengan pandangan mata mereka, ketika mereka mendengar Al-Qur\'an dan mereka berkata, \'Dia (Muhammad) itu benar-benar orang gila.\'',
                ref: 'القلم: 51', repeat: 0
            },
            {
                id: 'tabarak_allah',
                title: 'آية البركة', title_en: 'Verse of Blessing', title_id: 'Ayat Berkah',
                text: 'وَلَوْلَا إِذْ دَخَلْتَ جَنَّتَكَ قُلْتَ مَا شَاءَ اللَّهُ لَا قُوَّةَ إِلَّا بِاللَّهِ',
                text_en: 'And why did you, when you entered your garden, not say, \'What Allah willed [has occurred]; there is no power except with Allah\'?',
                text_id: 'Dan mengapa kamu tidak mengatakan waktu kamu memasuki kebunmu \'Maasyaallaah, laa quwwata illaa billaah\' (Sungguh atas kehendak Allah semua ini terwujud, tiada kekuatan kecuali dengan pertolongan Allah).',
                ref: 'الكهف: 39', repeat: 0
            }
        ]
    },
    magic: {
        id: 'magic',
        title: 'رقية السحر', title_en: 'Ruqyah for Magic', title_id: 'Ruqyah untuk Sihir',
        icon: '🪄',
        desc: 'آيات إبطال السحر', desc_en: 'Verses to nullify magic', desc_id: 'Ayat untuk membatalkan sihir',
        color: '#8e44ad',
        items: [
            {
                id: 'magic_verse_1',
                title: 'آيات السحر - الأعراف', title_en: 'Magic Verses - Al-A\'raf', title_id: 'Ayat Sihir - Al-A\'raf',
                text: 'فَلَمَّا أَلْقَوْا سَحَرُوا أَعْيُنَ النَّاسِ وَاسْتَرْهَبُوهُمْ وَجَاءُوا بِسِحْرٍ عَظِيمٍ * وَأَوْحَيْنَا إِلَى مُوسَى أَنْ أَلْقِ عَصَاكَ فَإِذَا هِيَ تَلْقَفُ مَا يَأْفِكُونَ * فَوَقَعَ الْحَقُّ وَبَطَلَ مَا كَانُوا يَعْمَلُونَ',
                text_en: 'So when they threw, they bewitched the eyes of the people and struck them with fear, and they presented a great magic. And We inspired to Moses, \'Throw your staff,\' and at once it devoured what they were falsifying. So the truth was established, and abolished was what they were doing.',
                text_id: 'Maka setelah mereka melemparkan, mereka menyihir mata orang banyak dan menjadikan orang banyak itu takut, karena mereka memperlihatkan sihir yang besar (menakjubkan). Dan Kami wahyukan kepada Musa, \'Lemparkanlah tongkatmu!\' Maka tiba-tiba tongkat itu menelan apa yang mereka palsukan. Maka terjadilah kebenaran dan batallah apa yang telah mereka kerjakan.',
                ref: 'الأعراف: 116-118', repeat: 0
            },
            {
                id: 'magic_verse_2',
                title: 'آيات السحر - يونس', title_en: 'Magic Verses - Yunus', title_id: 'Ayat Sihir - Yunus',
                text: 'فَلَمَّا أَلْقَوْا قَالَ مُوسَى مَا جِئْتُمْ بِهِ السِّحْرُ إِنَّ اللَّهَ سَيُبْطِلُهُ إِنَّ اللَّهَ لَا يُصْلِحُ عَمَلَ الْمُفْسِدِينَ',
                text_en: 'When they had thrown, Moses said, \'What you have brought is [only] magic. Indeed, Allah will expose its worthlessness. Indeed, Allah does not amend the work of corrupters.\'',
                text_id: 'Setelah mereka melemparkan, Musa berkata, \'Apa yang kamu bawa itu adalah sihir, sesungguhnya Allah akan menjadikannya tidak berfaedah. Sesungguhnya Allah tidak membiarkan terus berlangsungnya pekerjaan orang-orang yang membuat kerusakan.\'',
                ref: 'يونس: 81', repeat: 0
            },
            {
                id: 'magic_verse_3',
                title: 'آيات السحر - طه', title_en: 'Magic Verses - Taha', title_id: 'Ayat Sihir - Taha',
                text: 'إِنَّمَا صَنَعُوا كَيْدُ سَاحِرٍ ۖ وَلَا يُفْلِحُ السَّاحِرُ حَيْثُ أَتَىٰ',
                text_en: 'What they have crafted is but the trick of a magician, and the magician will not succeed wherever he is.',
                text_id: 'Sesungguhnya apa yang mereka perbuat itu adalah tipu daya tukang sihir (belaka). Dan tidak akan menang tukang sihir itu, dari mana saja ia datang.',
                ref: 'طه: 69', repeat: 0
            }
        ]
    },
    illness: {
        id: 'illness',
        title: 'رقية الشفاء والمرض', title_en: 'Ruqyah for Illness', title_id: 'Ruqyah untuk Penyakit',
        icon: '🤒',
        desc: 'أدعية وآيات للشفاء من الأمراض', desc_en: 'Supplications and verses for healing', desc_id: 'Doa dan ayat untuk kesembuhan',
        color: '#27ae60',
        items: [
            {
                id: 'fatiha_healing',
                title: 'سورة الفاتحة (الشافية)', title_en: 'Surah Al-Fatiha (The Healer)', title_id: 'Surah Al-Fatihah (Asy-Syifa)',
                text: 'بِسْمِ اللَّهِ الرَّحْمَنِ الرَّحِيمِ * الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ * الرَّحْمَنِ الرَّحِيمِ * مَالِكِ يَوْمِ الدِّينِ * إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ * اهْدِنَا الصِّرَاطَ الْمُسْتَقِيمَ * صِرَاطَ الَّذِينَ أَنْعَمْتَ عَلَيْهِمْ غَيْرِ الْمَغْضُوبِ عَلَيْهِمْ وَلَا الضَّالِّينَ',
                text_en: 'In the name of Allah, the Entirely Merciful, the Especially Merciful. [All] praise is [due] to Allah, Lord of the worlds - The Entirely Merciful, the Especially Merciful, Sovereign of the Day of Recompense. It is You we worship and You we ask for help. Guide us to the straight path - The path of those upon whom You have bestowed favor, not of those who have evoked [Your] anger or of those who are astray.',
                text_id: 'Dengan nama Allah Yang Maha Pengasih, Maha Penyayang. Segala puji bagi Allah, Tuhan seluruh alam, Yang Maha Pengasih, Maha Penyayang, Pemilik hari pembalasan. Hanya kepada Engkaulah kami menyembah dan hanya kepada Engkaulah kami mohon pertolongan. Tunjukilah kami jalan yang lurus, (yaitu) jalan orang-orang yang telah Engkau beri nikmat kepadanya; bukan (jalan) mereka yang dimurkai, dan bukan (pula jalan) mereka yang sesat.',
                ref: 'الفاتحة', repeat: 7
            },
            {
                id: 'quran_healing', title: 'آية الشفاء والرحمة', title_en: 'Verse of Healing and Mercy', title_id: 'Ayat Kesembuhan dan Rahmat',
                text: 'وَنُنَزِّلُ مِنَ الْقُرْآنِ مَا هُوَ شِفَاءٌ وَرَحْمَةٌ لِلْمُؤْمِنِينَ وَلَا يَزِيدُ الظَّالِمِينَ إِلَّا خَسَارًا',
                text_en: 'We send down of the Quran that which is healing and mercy for the believers, but it does not increase the wrongdoers except in loss.',
                text_id: 'Kami turunkan dari Al-Qur’an sesuatu yang menjadi penawar dan rahmat bagi orang-orang yang beriman, sedangkan bagi orang-orang zalim hal itu hanya menambah kerugian.',
                ref: 'الإسراء: 82', repeat: 0
            },
            {
                id: 'dua_healing_1',
                title: 'دعاء النبي للشفاء', title_en: 'Prophet\'s Dua for Healing', title_id: 'Doa Nabi untuk Kesembuhan',
                text: 'أَذْهِبِ الْبَاسَ رَبَّ النَّاسِ، وَاشْفِ أَنْتَ الشَّافِي، لا شِفَاءَ إِلا شِفَاؤُكَ، شِفَاءً لا يُغَادِرُ سَقَمًا',
                text_en: 'Remove the harm, O Lord of mankind, and heal, for You are the Healer. There is no healing but Your healing, a healing that leaves no illness.',
                text_id: 'Hilangkanlah penyakit wahai Tuhan manusia, sembuhkanlah karena Engkaulah Maha Penyembuh, tidak ada kesembuhan kecuali kesembuhan-Mu, kesembuhan yang tidak meninggalkan penyakit.',
                ref: 'متفق عليه', repeat: 3
            },
            {
                id: 'dua_healing_2',
                title: 'بسم الله أرقيك', title_en: 'Bismillah Arqik', title_id: 'Bismillah Arqik',
                text: 'بِسْمِ اللهِ أَرْقِيكَ، مِنْ كُلِّ شَيْءٍ يُؤْذِيكَ، مِنْ شَرِّ كُلِّ نَفْسٍ أَوْ عَيْنِ حَاسِدٍ، اللهُ يَشْفِيكَ، بِسْمِ اللهِ أَرْقِيكَ',
                text_en: 'In the name of Allah I perform Ruqyah on you, from everything that harms you, from the evil of every soul or envious eye, may Allah heal you, in the name of Allah I perform Ruqyah on you.',
                text_id: 'Dengan nama Allah aku meruqyahmu, dari segala sesuatu yang menyakitimu, dari kejahatan setiap jiwa atau mata yang dengki, semoga Allah menyembuhkanmu, dengan nama Allah aku meruqyahmu.',
                ref: 'مسلم', repeat: 3
            },
            {
                id: 'dua_healing_3',
                title: 'دعاء الشفاء (7 مرات)', title_en: 'Healing Dua (7 times)', title_id: 'Doa Kesembuhan (7 kali)',
                text: 'أَسْأَلُ اللَّهَ الْعَظِيمَ رَبَّ الْعَرْشِ الْعَظِيمِ أَنْ يَشْفِيَكَ',
                text_en: 'I ask Allah the Almighty, Lord of the Mighty Throne, to heal you.',
                text_id: 'Aku memohon kepada Allah Yang Maha Agung, Tuhan Arsy yang agung, agar menyembuhkanmu.',
                ref: 'الترمذي وأبو داود', repeat: 7
            }
        ]
    }
};


function getAthkarText(item) {
if (currentLang === 'en') return item.text_en || item.text;
if (currentLang === 'id') return item.text_id || item.text;
return item.text;
}

function getAthkarTitle(cat) {
if (currentLang === 'en') return cat.title_en || cat.title;
if (currentLang === 'id') return cat.title_id || cat.title;
return cat.title;
}

function getRuqyahText(item) {
if (currentLang === 'en') return item.text_en || item.text;
if (currentLang === 'id') return item.text_id || item.text;
return item.text;
}

function getRuqyahTitle(item) {
if (currentLang === 'en') return item.title_en || item.title;
if (currentLang === 'id') return item.title_id || item.title;
return item.title;
}

function getRuqyahCatTitle(cat) {
if (currentLang === 'en') return cat.title_en || cat.title;
if (currentLang === 'id') return cat.title_id || cat.title;
return cat.title;
}

function getRuqyahCatDesc(cat) {
if (currentLang === 'en') return cat.desc_en || cat.desc;
if (currentLang === 'id') return cat.desc_id || cat.desc;
return cat.desc;
}

// ==================== COUNTER PHRASES ====================
const counterPhrases = [{ar:'سبحان الله', en:'SubhanAllah', id:'SubhanAllah'},
{ar:'الحمد لله', en:'Alhamdulillah', id:'Alhamdulillah'},
{ar:'الله أكبر', en:'Allahu Akbar', id:'Allahu Akbar'},
{ar:'لا إله إلا الله', en:'La ilaha illallah', id:'La ilaha illallah'},
{ar:'أستغفر الله', en:'Astaghfirullah', id:'Astaghfirullah'},
{ar:'لا حول ولا قوة إلا بالله', en:'La hawla wala quwwata', id:'La hawla wala quwwata'}
];
function getCounterPhrase(phrase) {
const p = counterPhrases.find(x => x.ar === phrase);
if (!p) return phrase;
if (currentLang === 'en') return p.en;
if (currentLang === 'id') return p.id;
return p.ar;
}

// ==================== STATE ====================
let currentLang = 'ar';
let currentPage = 1;
let bookmarks = readStoredJSON('mq_bk', []);
let settings = readStoredJSON('mq_settings', {});
let lastRead = readStoredJSON('mq_lastRead', null);
let notes = readStoredJSON('mq_notes', []);
let searchTimeout = null;
let tafsirSearchTimeout = null;
let isOnline = navigator.onLine;
let athkarProgress = readStoredJSON('mq_athkarProgress', {});
let counterCount = readStoredInteger('mq_counterCount', 0);
let counterPhrase = localStorage.getItem('mq_counterPhrase') || 'سبحان الله';
let counterTarget = readStoredInteger('mq_counterTarget', 33, 1);
let ruqyahProgress = readStoredJSON('mq_ruqyahProgress', {});
let ruqyahCounters = readStoredJSON('mq_ruqyahCounters', {});
let ruqyahSearchTimeout = null;
let currentTafsirSource = localStorage.getItem('mq_tafsirSource') || '';
let focusMode = false;
let currentAyahText = '';
let readingPositions = readStoredJSON('mq_readingPositions', {});
function saveReadingPosition(kind, value) {
  readingPositions[kind] = {...value, updatedAt: Date.now()};
  localStorage.setItem('mq_readingPositions', JSON.stringify(readingPositions));
}
const defaultSettings = {theme:'gold',fontSize:26,quranReminders:false,quranReminderMinutes:60};
settings = {...defaultSettings, ...settings};

// ==================== LOCAL CONTENT STORAGE ====================
// Android uses Capacitor Filesystem/Directory.Data (private app storage). IndexedDB is
// retained only for the browser build, where no native filesystem plugin exists.
let db;
const nativeFilesystem = window.Capacitor?.Plugins?.Filesystem || null;
const nativeDataDirectory = 'DATA';
const nativeDbRoot = 'mushaf-data';

function encodeStorageKey(value) {
return btoa(unescape(encodeURIComponent(String(value)))).replace(/[^a-zA-Z0-9_-]/g, '_');
}
function nativeRecordPath(store, key) {
return `${nativeDbRoot}/${store}/${encodeStorageKey(key)}.json`;
}
function nativeRecordKey(store, data) {
if (store === 'pages') return data.pageNum;
if (store === 'surahs') return data.n;
return data.key;
}
async function nativeDbPut(store, data) {
const key = nativeRecordKey(store, data);
if (key === undefined || key === null) throw new Error(`Missing native storage key for ${store}`);
await nativeFilesystem.writeFile({
path: nativeRecordPath(store, key),
directory: nativeDataDirectory,
data: JSON.stringify(data),
encoding: 'utf8',
recursive: true
});
}
async function nativeDbGet(store, key) {
try {
const result = await nativeFilesystem.readFile({path: nativeRecordPath(store, key), directory: nativeDataDirectory, encoding: 'utf8'});
return JSON.parse(result.data);
} catch (e) { return null; }
}
async function nativeDbGetAll(store) {
try {
const result = await nativeFilesystem.readdir({path: `${nativeDbRoot}/${store}`, directory: nativeDataDirectory});
const entries = Array.isArray(result.files) ? result.files : [];
return (await Promise.all(entries.filter(entry => typeof entry === 'string' ? entry.endsWith('.json') : entry.name?.endsWith('.json')).map(entry => {
const name = typeof entry === 'string' ? entry : entry.name;
return nativeFilesystem.readFile({path: `${nativeDbRoot}/${store}/${name}`, directory: nativeDataDirectory, encoding: 'utf8'}).then(file => JSON.parse(file.data)).catch(() => null);
}))).filter(Boolean);
} catch (e) { return []; }
}
async function nativeDbClear(store) {
try {
const result = await nativeFilesystem.readdir({path: `${nativeDbRoot}/${store}`, directory: nativeDataDirectory});
const entries = Array.isArray(result.files) ? result.files : [];
await Promise.all(entries.map(entry => {
const name = typeof entry === 'string' ? entry : entry.name;
return name ? nativeFilesystem.deleteFile({path: `${nativeDbRoot}/${store}/${name}`, directory: nativeDataDirectory}) : null;
}));
} catch (e) { /* Empty or missing native directory. */ }
}

function openDB() {
if (nativeFilesystem) {
db = {native: true};
return Promise.resolve(db);
}
return new Promise((resolve, reject) => {
if (typeof indexedDB === 'undefined') { reject(new Error('No local storage backend available')); return; }
const request = indexedDB.open('MushafDB', 4);
request.onupgradeneeded = (e) => {
const d = e.target.result;
if (!d.objectStoreNames.contains('pages')) d.createObjectStore('pages', {keyPath:'pageNum'});
if (!d.objectStoreNames.contains('athkar')) d.createObjectStore('athkar', {keyPath:'key'});
if (!d.objectStoreNames.contains('surahs')) d.createObjectStore('surahs', {keyPath:'n'});
if (!d.objectStoreNames.contains('tafsir')) d.createObjectStore('tafsir', {keyPath:'key'});
if (!d.objectStoreNames.contains('ruqyah')) d.createObjectStore('ruqyah', {keyPath:'key'});};
request.onsuccess = (e) => { db = e.target.result; resolve(db); };
request.onerror = (e) => reject(e);
});}

function dbPut(store, data) {
if (!db) return Promise.resolve();
if (db.native) return nativeDbPut(store, data);
return new Promise((resolve, reject) => {
const tx = db.transaction(store, 'readwrite');
tx.objectStore(store).put(data);
tx.oncomplete = () => resolve();
tx.onerror = (e) => reject(e);
});
}

function dbGet(store, key) {
if (!db) return Promise.resolve(null);
if (db.native) return nativeDbGet(store, key);
return new Promise((resolve, reject) => {
const tx = db.transaction(store, 'readonly');
const req = tx.objectStore(store).get(key);
req.onsuccess = () => resolve(req.result);
req.onerror = () => resolve(null);
});
}

function dbGetAll(store) {
if (!db) return Promise.resolve([]);
if (db.native) return nativeDbGetAll(store);
return new Promise((resolve, reject) => {
const tx = db.transaction(store, 'readonly');
const req = tx.objectStore(store).getAll();
req.onsuccess = () => resolve(req.result || []);
req.onerror = () => resolve([]);
});
}

function dbClear(store) {
if (!db) return Promise.resolve();
if (db.native) return nativeDbClear(store);
return new Promise((resolve, reject) => {
const tx = db.transaction(store, 'readwrite');
tx.objectStore(store).clear();
tx.oncomplete = () => resolve();
tx.onerror = () => reject();
});
}

// ==================== LANGUAGE ====================
function setLanguage(lang) {
const setText = (id, value) => { const element = document.getElementById(id); if (element) element.textContent = value; };
const setPlaceholder = (id, value) => { const element = document.getElementById(id); if (element) element.placeholder = value; };
lang = ['ar', 'en', 'id'].includes(lang) ? lang : 'ar';
const languageChanged = currentLang !== lang;
if (languageChanged && typeof pageLoadToken === 'number') pageLoadToken++;
if (languageChanged && typeof tafsirLoadToken === 'number') tafsirLoadToken++;
if (languageChanged && typeof ayahTafsirToken === 'number') ayahTafsirToken++;
if (languageChanged && typeof tafsirSearchToken === 'number') tafsirSearchToken++;
if (languageChanged && typeof quranSearchToken === 'number') { quranSearchToken++; quranSearchDatasetPromise = null; }
const selectedTafsirSurah = document.getElementById('tafsirSurahSelect')?.value || '';
const activePageId = document.querySelector('.page.active')?.id;
const activeAthkarKey = readingPositions?.athkar?.key;
const activeRuqyahCatId = activeRuqyahCategory;
currentLang = lang;
document.documentElement.lang = lang;
document.documentElement.dir = lang === 'ar' ? 'rtl' : 'ltr';
localStorage.setItem('mq_language', lang);
const sources = tafsirSourcesByLang[lang] || [];
if (!sources.length) { currentTafsirSource = ''; localStorage.setItem('mq_tafsirSource', ''); }
else if (!sources.find(s => s.id === currentTafsirSource)) {currentTafsirSource = sources[0].id;localStorage.setItem('mq_tafsirSource', currentTafsirSource);
}
applySettings();
renderSurahList();
renderLastReadCard();
renderQuickActions();
renderJuzGrid();
renderBookmarks();
renderAthkarCategories();
renderCounter();
renderBottomNav();
renderSettings();
renderStats();
renderNotes();
initTafsirPage();
const tafsirSurahSelect = document.getElementById('tafsirSurahSelect');
if (tafsirSurahSelect && selectedTafsirSurah && [...tafsirSurahSelect.options].some(o => o.value === selectedTafsirSurah)) tafsirSurahSelect.value = selectedTafsirSurah;
if (languageChanged && tafsirSurahSelect?.value && document.getElementById('tafsirPage')?.classList.contains('active')) loadTafsirSurah();
initRuqyahPage();
if (languageChanged && activePageId === 'athkarReaderPage' && activeAthkarKey && athkarData[activeAthkarKey]) openAthkar(activeAthkarKey);
if (languageChanged && activePageId === 'ruqyahPage' && activeRuqyahCatId && ruqyahData[activeRuqyahCatId]) openRuqyahCategory(activeRuqyahCatId);
updateOnlineStatus();
updateDownloadStatus();
updateTafsirDownloadStatus();
updateRuqyahDownloadStatus();
updateMegaDownloadStatus();
if (languageChanged && document.getElementById('readerPage')?.classList.contains('active')) openPage(currentPage);
if (window.QuranRecitation) window.QuranRecitation.refresh();
setText('statusBarTitle', t('app_title'));
setText('mainHeaderTitle', t('main_title'));
setPlaceholder('homeSearch', t('search_surah'));
setPlaceholder('bookmarksSearchInput', t('search_bookmarks'));
setPlaceholder('athkarSearchInput', t('search_athkar'));
setPlaceholder('counterSearchInput', t('search_counter'));
setPlaceholder('downloadSearchInput', t('search_download'));
setPlaceholder('settingsSearchInput', t('search_settings'));
setPlaceholder('statsSearchInput', t('search_stats'));
setPlaceholder('juzSearchInput', t('search_juz'));
setPlaceholder('tafsirSearch', t('search_tafsir'));
setPlaceholder('ruqyahSearch', t('search_ruqyah'));
setPlaceholder('notesSearchInput', t('notes'));
setPlaceholder('noteTitle', t('note_title'));
setPlaceholder('noteBody', t('note_body'));
	setText('saveNoteBtn', t('save_note'));
	if (languageChanged && settings.quranReminders && typeof scheduleQuranReminders === 'function') scheduleQuranReminders();
setPlaceholder('searchInput', t('search_quran'));
setText('pageLabel', t('page') + ':');
setText('goToPageBtn', t('go_to'));
setText('loadingText', t('loading'));
setText('prevPageBtn', t('prev_page'));
setText('nextPageBtn', t('next_page'));
setText('bookmarkPageLabel', t('page'));
setText('bookmarkPageBtn', t('save_page'));
setText('downloadAllTitle', t('download_mega'));
setText('downloadAllDesc', t('download_mega_desc'));
setText('downloadAllBtn', t('download_mega_btn'));
setText('downloadTitle', t('download_quran_athkar'));
setText('downloadDesc', t('download_quran_athkar_desc'));
setText('downloadBtn', t('download_all'));
setText('tafsirDownloadTitle', t('tafsir_download_title'));
setText('tafsirDownloadDesc', t('tafsir_download_desc'));
setText('downloadTafsirBtn', t('download_full_tafsir'));
setText('ruqyahDownloadTitle', t('ruqyah_download_title'));setText('ruqyahDownloadDesc', t('ruqyah_download_desc'));
setText('downloadRuqyahBtn', t('download_full_ruqyah'));
setText('counterPhraseLabel', t('current_phrase'));
setText('counterTargetLabel', t('target'));
setPlaceholder('goToPageInput', currentLang === 'ar' ? '١-٦٠٤' : '1-604');
const athkarBackBtn = document.getElementById('athkarBackBtn');
if (athkarBackBtn) {
athkarBackBtn.textContent = currentLang === 'ar' ? '→' : '←';
athkarBackBtn.setAttribute('aria-label', currentLang === 'ar' ? 'العودة إلى قائمة الأذكار' : currentLang === 'id' ? 'Kembali ke daftar zikir' : 'Back to remembrance list');
}
document.getElementById('langSelector').classList.remove('active');
}

function toggleLangSelector() {
document.getElementById('langSelector').classList.toggle('active');
}

// ==================== APPLICATION SHELL ====================
async function loadAppLayout() {
  const mount = document.getElementById('appShell');
  if (!mount) throw new Error('Missing appShell mount');
  const response = await fetch('features/layout.html', {cache:'no-cache'});
  if (!response.ok) throw new Error('Unable to load application layout');
  mount.innerHTML = await response.text();
}
// ==================== PAGE FRAGMENTS ====================
const appPageFragments = ['home','reader','bookmarks','search','athkar','names','athkarReader','counter','download','notes','settings','stats','juz','tafsir','recitation','ruqyah'];
async function loadAppSections() {
  const mount = document.getElementById('appSections');
  if (!mount) throw new Error('Missing appSections mount');
  const fragments = await Promise.all(appPageFragments.map(async name => {
    const response = await fetch(`features/pages/${name}.html`, {cache:'no-cache'});
    if (!response.ok) throw new Error(`Unable to load page fragment: ${name}`);
    return response.text();
  }));
  mount.innerHTML = fragments.join('\n');
  if (window.QuranRecitation) await window.QuranRecitation.mount();
}
// ==================== INIT ====================
async function init() {
await (window.__nativeStorageReady || Promise.resolve());
bookmarks = readStoredJSON('mq_bk', []).filter(b => b && Number.isInteger(Number(b.page)) && Number(b.page) >= 1 && Number(b.page) <= 604).map(b => ({...b, page:Number(b.page), surahNames:String(b.surahNames || '')}));
settings = {...defaultSettings, ...readStoredJSON('mq_settings', {})};
	if (!['gold','light','dark','sepia','blue','rose','midnight'].includes(settings.theme)) settings.theme = defaultSettings.theme;
	settings.fontSize = Math.max(18, Math.min(44, Number(settings.fontSize) || defaultSettings.fontSize));
	if (!reminderMinutes[Number(settings.quranReminderMinutes)]) settings.quranReminderMinutes = defaultSettings.quranReminderMinutes;
lastRead = readStoredJSON('mq_lastRead', null);
if (!lastRead || !Number.isInteger(Number(lastRead.page)) || Number(lastRead.page) < 1 || Number(lastRead.page) > 604) lastRead = null; else lastRead = {...lastRead, page:Number(lastRead.page)};
notes = readStoredJSON('mq_notes', []).filter(note => note && typeof note === 'object');
readingPositions = readStoredJSON('mq_readingPositions', {});
athkarProgress = Object.fromEntries(Object.entries(readStoredJSON('mq_athkarProgress', {})).filter(([, value]) => Array.isArray(value)));
ruqyahProgress = Object.fromEntries(Object.entries(readStoredJSON('mq_ruqyahProgress', {})).filter(([, value]) => Array.isArray(value)));
ruqyahCounters = readStoredJSON('mq_ruqyahCounters', {});
counterCount = readStoredInteger('mq_counterCount', 0);
counterTarget = readStoredInteger('mq_counterTarget', 33, 1);
currentTafsirSource = localStorage.getItem('mq_tafsirSource') || '';
const storedLang = localStorage.getItem('mq_language') || 'ar';
const savedLang = ['ar', 'en', 'id'].includes(storedLang) ? storedLang : 'ar';
try {
if (nativeFilesystem || typeof indexedDB !== 'undefined') {
await openDB();
}
} catch(e) {
console.log('Local content storage is unavailable', e);
}
	setLanguage(savedLang);
	if (settings.quranReminders) scheduleQuranReminders();
window.addEventListener('online', updateOnlineStatus);
window.addEventListener('offline', updateOnlineStatus);
document.addEventListener('keydown', e => { if (e.key === 'Escape') closeModal(); });
}

function applySettings() {
document.body.setAttribute('data-theme', settings.theme);
document.documentElement.style.setProperty('--fs', settings.fontSize + 'px');
const slider = document.getElementById('fontSizeSlider');
const value = document.getElementById('fontSizeValue');
const preview = document.getElementById('fontSizePreview');
if(slider) slider.value = settings.fontSize;
if(value) value.textContent = settings.fontSize;
if(preview) preview.style.fontSize = settings.fontSize + 'px';
document.querySelectorAll('.theme-opt').forEach(el => {
el.classList.toggle('active', el.dataset.theme === settings.theme);
});
}

function setTheme(theme) {
const allowedThemes = ['gold','light','dark','sepia','blue','rose','midnight'];
if (!allowedThemes.includes(theme)) return;
settings.theme = theme;
localStorage.setItem('mq_settings', JSON.stringify(settings));
applySettings();
}

function changeFontSize(value) {
const parsed = Number.parseInt(value, 10);
if (!Number.isFinite(parsed)) return;
settings.fontSize = Math.max(18, Math.min(44, parsed));
localStorage.setItem('mq_settings', JSON.stringify(settings));
applySettings();
}

function toggleAthkarSettings() {
if (!window.confirm(t('reset_athkar') + '?')) return;
athkarProgress = {};
localStorage.setItem('mq_athkarProgress', '{}');
renderAthkarCategories();
renderStats();
showToast(t('athkar_reset_done'));
}

function updateOnlineStatus() {
isOnline = navigator.onLine;
const dot = document.getElementById('onlineDot');const text = document.getElementById('onlineText');
if(dot) dot.classList.toggle('offline', !isOnline);
if(text) text.textContent = isOnline ? t('online') : t('offline');
}

let toastTimer = null;
function showToast(message) {
const toast = document.getElementById('toast');
if (!toast) return;
toast.textContent = String(message ?? '');
toast.classList.add('show');
clearTimeout(toastTimer);
toastTimer = setTimeout(() => toast.classList.remove('show'), 2400);
}

async function updateCachedCount() {
try {
const pages = await dbGetAll('pages');
const stat = document.getElementById('statCached');
if(stat) stat.textContent = pages ? pages.length : 0;} catch(e) {
const stat = document.getElementById('statCached');
if(stat) stat.textContent = '0';
}
}

// ==================== RENDER ====================
function renderSurahList(filter='') {
const list = document.getElementById('surahList');
if(!list) return;
const f = surahs.filter(s => {
const name = getSurahName(s);
return name.toLowerCase().includes(filter.toLowerCase()) || s.n.toString().includes(filter) || s.name.includes(filter);
});
list.innerHTML = f.map((s) => `
<div class="surah-item" onclick="openPage(${s.sp})">
<div class="surah-num"><span>${s.n}</span></div>
<div class="surah-info">
<div class="surah-name-ar">${getSurahName(s)}</div>
<div class="surah-meta">${s.v} ${t('ayah')} • ${s.type==='makki'?t('makki'):t('madani')}</div>
</div>
<span class="surah-badge ${s.type}">${s.type==='makki'?t('makki'):t('madani')}</span>
</div>
`).join('');
}

function renderJuzGrid() {
const grid = document.getElementById('juzGrid');
if(!grid) return;
grid.innerHTML = Array.from({length:30},(_,i)=>{
const jp = Math.floor(i * 604 / 30) + 1;
return `<div class="juz-item" onclick="openPage(${jp})"><span>${i+1}</span><small>${t('juz')}</small></div>`;
}).join('');
}

function renderLastReadCard() {
const c = document.getElementById('lastReadCard');
if(!c) return;
if (lastRead && lastRead.page) {
const surah = getSurahAtPage(lastRead.page);
c.innerHTML = `<div class="last-read-card" onclick="openPage(${lastRead.page})"><div class="last-read-label">${t('last_read')}</div><div class="last-read-surah">${t('surah_with_name')}${getSurahName(surah)}</div><div class="last-read-detail">${t('page')} ${lastRead.page} ${t('page_of')}</div></div>`;} else {
c.innerHTML = '';
}
}

function renderQuickActions() {
const c = document.getElementById('quickActions');
if(!c) return;
c.innerHTML = `
<div class="quick-action" onclick="showPage('recitation')"><div class="quick-action-icon"><svg viewBox="0 0 24 24"><path d="M12 14a3 3 0 0 0 3-3V5a3 3 0 0 0-6 0v6a3 3 0 0 0 3 3zm5.3-3a5.3 5.3 0 0 1-10.6 0H5a7 7 0 0 0 6 6.92V21H8v2h8v-2h-3v-3.08A7 7 0 0 0 19 11h-1.7z"/></svg></div><span>التحفيظ</span></div>
<div class="quick-action" onclick="showPage('juz')">
<div class="quick-action-icon"><svg viewBox="0 0 24 24"><path d="M18 2H6c-1.1 0-2 .9-2 2v16c0 1.1.9 2 2 2h12c1.1 0 2-.9 2-2V4c0-1.1-.9-2-2-2zM6 4h5v8l-2.5-1.5L6 12V4z"/></svg></div>
<span>${t('open_juz')}</span>
</div>
<div class="quick-action" onclick="showPage('counter')">
<div class="quick-action-icon"><svg viewBox="0 0 24 24"><path d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm-2 15l-5-5 1.41-1.41L10 14.17l7.59-7.59L19 8l-9 9z"/></svg></div>
<span>${t('open_counter')}</span>
</div>
<div class="quick-action" onclick="showPage('tafsir')">
<div class="quick-action-icon"><svg viewBox="0 0 24 24"><path d="M18 2H6c-1.1 0-2 .9-2 2v16c0 1.1.9 2 2 2h12c1.1 0 2-.9 2-2V4c0-1.1-.9-2-2-2zM6 4h5v8l-2.5-1.5L6 12V4z"/></svg></div>
<span>${t('open_tafsir')}</span>
</div>
<div class="quick-action" onclick="showPage('ruqyah')">
<div class="quick-action-icon"><svg viewBox="0 0 24 24"><path d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2z"/></svg></div>
<span>${t('open_ruqyah')}</span>
</div>
<div class="quick-action" onclick="showPage('athkar')">
<div class="quick-action-icon"><svg viewBox="0 0 24 24"><path d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm-2 15l-5-5 1.41-1.41L10 14.17l7.59-7.59L19 8l-9 9z"/></svg></div>
<span>${t('open_athkar')}</span>
</div>
<div class="quick-action" onclick="showPage('names')">
<div class="names-section-icon" aria-hidden="true">الله</div><span>${t('names_of_allah')}</span>
</div>
<div class="quick-action" onclick="showPage('bookmarks')">
<div class="quick-action-icon"><svg viewBox="0 0 24 24"><path d="M17 3H7c-1.1 0-1.99.9-1.99 2L5 21l7-3 7 3V5c0-1.1-.9-2-2-2z"/></svg></div>
<span>${t('open_bookmarks')}</span>
</div>
`;
}

function getSurahAtPage(p) {
for (let i = surahs.length-1; i >= 0; i--) if (p >= surahs[i].sp) return surahs[i];
return surahs[0];
}

function getSurahsOnPage(p) { return surahs.filter(s => p >= s.sp && p <= s.ep); }

function toArabicNum(n) {
if (currentLang !== 'ar') return n.toString();
const a = ['٠','١','٢','٣','٤','٥','٦','٧','٨','٩'];return n.toString().split('').map(d => a[parseInt(d)] || d).join('');
}

// ==================== PAGE LOADING ====================
let pageLoadToken = 0;
async function openPage(p) {if (p < 1 || p > 604) return;
const loadToken = ++pageLoadToken;
const requestLang = currentLang;
currentPage = p;
document.querySelectorAll('.page').forEach(pg => pg.classList.remove('active'));
const readerPage = document.getElementById('readerPage');
if(readerPage) readerPage.classList.add('active');
const loading = document.getElementById('pageLoading');
const mushafPage = document.getElementById('mushafPage');
const pageNav = document.getElementById('pageNav');
const bookmarkBar = document.getElementById('bookmarkBar');
if(loading) loading.style.display = 'flex';
if(mushafPage) mushafPage.style.display = 'none';
if(pageNav) pageNav.style.display = 'none';
if(bookmarkBar) bookmarkBar.style.display = 'none';
const surahsOnPage = getSurahsOnPage(p);
const readerTitle = document.getElementById('readerTitle');
if(readerTitle) readerTitle.textContent = surahsOnPage.map(s => t('surah_with_name') + getSurahName(s)).join(' • ') || 'القرآن الكريم';
const goToInput = document.getElementById('goToPageInput');
if(goToInput) goToInput.value = p;
const edition = quranEditions[requestLang] || quranEditions.ar;
try {
let pageData = null;
const cacheKey = `page_${requestLang}_${p}`;
if (db) {
pageData = await dbGet('pages', cacheKey);
if (!isUsableQuranPageCache(pageData, requestLang)) pageData = null;
}
if (!pageData && isOnline) {
const data = await fetchQuranPageData(p, requestLang, edition);
if (data.code === 200 && data.data && data.data.ayahs) {
pageData = {schemaVersion:2, pageNum: cacheKey, lang: requestLang, ayahs: data.data.ayahs, timestamp: Date.now()};
if (db) {
await dbPut('pages', pageData);
updateCachedCount();
}
}
}
if (loadToken !== pageLoadToken) return;
if (pageData && pageData.ayahs) {
renderPage(pageData);
lastRead = {page: p, timestamp: Date.now()};
localStorage.setItem('mq_lastRead', JSON.stringify(lastRead));
renderLastReadCard();
} else {
if(loading) loading.innerHTML = `<div class="loading-text">${t('load_error')}</div><button onclick="openPage(${p})" style="margin-top:12px;padding:8px 20px;background:var(--p);color:#fff;border:none;border-radius:8px;cursor:pointer">${t('retry')}</button>`;
}
} catch(e) {
if (loadToken !== pageLoadToken) return;
console.error('Error loading page:', e);
if(loading) loading.innerHTML = `<div class="loading-text">${t('load_fail')}</div><button onclick="openPage(${p})" style="margin-top:12px;padding:8px 20px;background:var(--p);color:#fff;border:none;border-radius:8px;cursor:pointer">${t('retry')}</button>`;
}
}

function renderPage(pageData) {const ayahs = pageData.ayahs;
const surahsOnPage = getSurahsOnPage(currentPage);
const pageSurahTitle = document.getElementById('pageSurahTitle');
if(pageSurahTitle) pageSurahTitle.textContent = surahsOnPage.map(s => getSurahName(s)).join(' - ');
const modeButton = document.getElementById('readerModeBtn');
const sourceNote = document.getElementById('translationSourceNote');
if (modeButton) { modeButton.style.display = currentLang === 'ar' ? 'none' : 'block'; modeButton.textContent = readerShowsArabic ? t('show_translation') : t('show_arabic'); }
	if (sourceNote) { sourceNote.style.display = currentLang === 'ar' ? 'none' : 'block'; sourceNote.textContent = `${currentLang === 'en' ? 'Tanzil — Mohammed Marmaduke William Pickthall' : 'Tanzil — Kementerian Agama Republik Indonesia (Kemenag)'}\n${t('translation_notice')}`; }
const isLTR = currentLang !== 'ar';
let html = '';
ayahs.forEach((ayah, idx) => {
	if (currentLang === 'ar' && ayah.numberInSurah === 1 && ayah.surah.number !== 1 && ayah.surah.number !== 9) {
	html += `<div class="basmala">${t('basmala')}</div>`;
	}
	const text = displayAyahText(ayah, currentLang, isLTR && readerShowsArabic);
html += `<span${isLTR?' class="ltr-text"':''} onclick="showAyahTafsir(${ayah.surah.number},${ayah.numberInSurah})" title="${t('open_tafsir')}" style="cursor:pointer">${escapeHtml(text)}</span>`;
if (ayah.sajdah) html += ` <span class="sajdah-tag">${t('sajdah')}</span>`;
html += ` <span class="ayah-marker" dir="ltr" aria-label="${t('ayah')} ${ayah.numberInSurah}">﴿<span class="ayah-num-inline">${ayah.numberInSurah}</span>﴾</span> `;
});
const ayahContent = document.getElementById('ayahContent');
if(ayahContent) {
ayahContent.innerHTML = html;
ayahContent.classList.toggle('ltr', isLTR);
}
const loading = document.getElementById('pageLoading');
const mushafPage = document.getElementById('mushafPage');
const pageNav = document.getElementById('pageNav');
const bookmarkBar = document.getElementById('bookmarkBar');
const pageNumDisp = document.getElementById('pageNumDisp');
const bookmarkPageNum = document.getElementById('bookmarkPageNum');
const prevBtn = document.getElementById('prevPageBtn');
const nextBtn = document.getElementById('nextPageBtn');
const pageNumLabel = document.getElementById('pageNumLabel');
if(loading) loading.style.display = 'none';
if(mushafPage) mushafPage.style.display = 'block';
if(pageNav) pageNav.style.display = 'flex';
if(bookmarkBar) bookmarkBar.style.display = 'flex';
if(pageNumDisp) pageNumDisp.textContent = toArabicNum(currentPage);
if(bookmarkPageNum) bookmarkPageNum.textContent = toArabicNum(currentPage);
if(pageNumLabel) pageNumLabel.textContent = t('page_of');
if(prevBtn) prevBtn.disabled = currentPage <= 1;
if(nextBtn) nextBtn.disabled = currentPage >= 604;
if(mushafPage) mushafPage.scrollTop = 0;
preloadAdjacentPages();
}

function toggleReaderArabic() { readerShowsArabic = !readerShowsArabic; openPage(currentPage); }
function nextPage() { if (currentPage < 604) openPage(currentPage + 1); }
function prevPage() { if (currentPage > 1) openPage(currentPage - 1); }
function setupReaderSwipe() {
const page = document.getElementById('mushafPage'); if (!page || page.dataset.swipeReady) return; page.dataset.swipeReady = '1';
let startX=0, startY=0;
page.addEventListener('touchstart', e => { const t=e.changedTouches[0]; startX=t.clientX; startY=t.clientY; }, {passive:true});
page.addEventListener('touchend', e => { const t=e.changedTouches[0]; const dx=t.clientX-startX, dy=t.clientY-startY; if (Math.abs(dx)<60 || Math.abs(dx)<Math.abs(dy)*1.2) return; if (dx<0) nextPage(); else prevPage(); }, {passive:true});
}
function goToPage() {
const input = document.getElementById('goToPageInput');
if(!input) return;const n = parseInt(input.value);
if (n >= 1 && n <= 604) openPage(n);
else showToast(t('enter_valid_page'));
}
async function preloadAdjacentPages() {
if (!isOnline || !db) return;
const requestLang = currentLang;
const basePage = currentPage;
const edition = quranEditions[requestLang] || quranEditions.ar;
const pages = [basePage-1, basePage+1, basePage-2, basePage+2];
for (const p of pages) {
if (p >= 1 && p <= 604) {
const cacheKey = `page_${requestLang}_${p}`;
try {
const cached = await dbGet('pages', cacheKey);
if (!isUsableQuranPageCache(cached, requestLang)) {
fetchQuranPageData(p, requestLang, edition).then(data => {
if (data.code === 200 && data.data && data.data.ayahs) {
dbPut('pages', {schemaVersion:2, pageNum: cacheKey, lang: requestLang, ayahs: data.data.ayahs, timestamp: Date.now()});
updateCachedCount();
}
}).catch(() => {});
}
} catch(e) {}
}
}
}

// ==================== BOOKMARKS ====================
function bookmarkCurrentPage() {
const idx = bookmarks.findIndex(b => b.page === currentPage);
if (idx > -1) {
bookmarks.splice(idx, 1);
showToast(t('bookmark_removed'));
} else {
const surahsOnPage = getSurahsOnPage(currentPage);
const surahNames = surahsOnPage.map(s => getSurahName(s)).join(' - ');
bookmarks.push({
page: currentPage,
surahNames: surahNames,
timestamp: Date.now()
});
showToast(t('bookmark_saved'));
}
localStorage.setItem('mq_bk', JSON.stringify(bookmarks));
renderBookmarks();
}

function renderBookmarks() {
const list = document.getElementById('bookmarksList');
if(!list) return;
if (!bookmarks.length) {
list.innerHTML = `<div class="empty-state"><div class="empty-state-icon">🔖</div><div class="empty-state-title">${t('no_bookmarks')}</div><div class="empty-state-desc">${t('no_bookmarks_desc')}</div></div>`;return;
}list.innerHTML = [...bookmarks].reverse().map(b => `
<div class="bookmark-item" onclick="openPage(${b.page})">
<div class="bookmark-icon-box">🔖</div>
<div class="bookmark-info">
<div class="bookmark-surah">${escapeHtml(b.surahNames)}</div>
<div class="bookmark-detail">${t('page')} ${b.page} ${t('page_of')}</div>
</div>
<button class="bookmark-del" onclick="event.stopPropagation();removeBookmark(${b.page})">🗑️</button>
</div>
`).join('');
const statBk = document.getElementById('statBk');
if(statBk) statBk.textContent = bookmarks.length;
}

function removeBookmark(page) {
bookmarks = bookmarks.filter(b => b.page !== page);
localStorage.setItem('mq_bk', JSON.stringify(bookmarks));
renderBookmarks();
showToast(t('bookmark_deleted'));
}

// ==================== NAMES OF ALLAH ====================
const namesOfAllah = [
['الرَّحْمَن','The Most Merciful','Yang Maha Pengasih'],['الرَّحِيم','The Especially Merciful','Yang Maha Penyayang'],['الْمَلِك','The King','Raja'],['الْقُدُّوس','The Most Holy','Yang Mahasuci'],['السَّلَام','The Source of Peace','Sumber Kedamaian'],['الْمُؤْمِن','The Granter of Security','Pemberi Keamanan'],['الْمُهَيْمِن','The Guardian','Yang Memelihara'],['الْعَزِيز','The Almighty','Yang Mahaperkasa'],['الْجَبَّار','The Compeller','Yang Maha Memaksa'],['الْمُتَكَبِّر','The Supreme','Yang Mahabesar'],['الْخَالِق','The Creator','Sang Pencipta'],['الْبَارِئ','The Originator','Yang Mengadakan'],['الْمُصَوِّر','The Fashioner','Yang Membentuk'],['الْغَفَّار','The Ever-Forgiving','Yang Maha Pengampun'],['الْقَهَّار','The Subduer','Yang Maha Menundukkan'],['الْوَهَّاب','The Bestower','Yang Maha Pemberi'],['الرَّزَّاق','The Provider','Pemberi Rezeki'],['الْفَتَّاح','The Opener','Yang Maha Pembuka'],['الْعَلِيم','The All-Knowing','Yang Maha Mengetahui'],['الْقَابِض','The Withholder','Yang Menyempitkan'],['الْبَاسِط','The Expander','Yang Melapangkan'],['الْخَافِض','The Abaser','Yang Merendahkan'],['الرَّافِع','The Exalter','Yang Meninggikan'],['الْمُعِزّ','The Honorer','Yang Memuliakan'],['المُذِلّ','The Humiliator','Yang Menghinakan'],['السَّمِيع','The All-Hearing','Yang Maha Mendengar'],['الْبَصِير','The All-Seeing','Yang Maha Melihat'],['الْحَكَم','The Judge','Yang Menetapkan Hukum'],['الْعَدْل','The Utterly Just','Yang Mahaadil'],['اللَّطِيف','The Subtle','Yang Maha Lembut'],['الْخَبِير','The All-Aware','Yang Maha Mengetahui'],['الْحَلِيم','The Forbearing','Yang Maha Penyantun'],['الْعَظِيم','The Magnificent','Yang Maha Agung'],['الْغَفُور','The Forgiving','Yang Maha Pengampun'],['الشَّكُور','The Appreciative','Yang Maha Mensyukuri'],['الْعَلِيّ','The Most High','Yang Mahatinggi'],['الْكَبِير','The Most Great','Yang Mahabesar'],['الْحَفِيظ','The Preserver','Yang Maha Memelihara'],['المُقِيت','The Sustainer','Yang Maha Memberi Kecukupan'],['الْحَسِيب','The Reckoner','Yang Maha Menghitung'],['الْجَلِيل','The Majestic','Yang Mahamulia'],['الْكَرِيم','The Generous','Yang Mahamulia'],['الرَّقِيب','The Watchful','Yang Maha Mengawasi'],['الْمُجِيب','The Responsive','Yang Maha Mengabulkan'],['الْوَاسِع','The All-Encompassing','Yang Mahaluas'],['الْحَكِيم','The Wise','Yang Mahabijaksana'],['الْوَدُود','The Loving','Yang Maha Mencintai'],['الْمَجِيد','The Glorious','Yang Mahamulia'],['الْبَاعِث','The Resurrector','Yang Membangkitkan'],['الشَّهِيد','The Witness','Yang Maha Menyaksikan'],['الْحَقّ','The Truth','Yang Mahabenar'],['الْوَكِيل','The Trustee','Yang Maha Memelihara'],['الْقَوِيّ','The Strong','Yang Mahakuat'],['الْمَتِين','The Firm','Yang Mahakokoh'],['الْوَلِيّ','The Protecting Friend','Pelindung'],['الْحَمِيد','The Praiseworthy','Yang Maha Terpuji'],['الْمُحْصِي','The Enumerator','Yang Maha Menghitung'],['الْمُبْدِئ','The Originator','Yang Maha Memulai'],['الْمُعِيد','The Restorer','Yang Maha Mengembalikan'],['الْمُحْيِي','The Giver of Life','Yang Maha Menghidupkan'],['الْمُمِيت','The Bringer of Death','Yang Maha Mematikan'],['الْحَيّ','The Ever-Living','Yang Maha Hidup'],['الْقَيُّوم','The Sustainer','Yang Maha Berdiri Sendiri'],['الْوَاجِد','The Finder','Yang Maha Menemukan'],['الْمَاجِد','The Noble','Yang Mahamulia'],['الْوَاحِد','The One','Yang Maha Esa'],['الْأَحَد','The Unique','Yang Maha Tunggal'],['الصَّمَد','The Eternal Refuge','Tempat Bergantung'],['الْقَادِر','The Capable','Yang Mahakuasa'],['الْمُقْتَدِر','The Omnipotent','Yang Mahakuasa'],['الْمُقَدِّم','The Expediter','Yang Mendahulukan'],['الْمُؤَخِّر','The Delayer','Yang Mengakhirkan'],['الْأَوَّل','The First','Yang Awal'],['الْآخِر','The Last','Yang Akhir'],['الظَّاهِر','The Manifest','Yang Zahir'],['الْبَاطِن','The Hidden','Yang Batin'],['الْوَالِي','The Governor','Yang Memerintah'],['الْمُتَعَالِي','The Most Exalted','Yang Mahatinggi'],['الْبَرّ','The Source of Goodness','Sumber Kebajikan'],['التَّوَّاب','The Ever-Returning','Yang Maha Penerima Tobat'],['الْمُنْتَقِم','The Avenger','Yang Maha Membalas'],['العَفُوّ','The Pardoner','Yang Maha Pemaaf'],['الرَّؤُوف','The Kind','Yang Maha Penyantun'],['مَالِكُ الْمُلْك','Master of the Kingdom','Pemilik Kerajaan'],['ذُو الْجَلَالِ وَالْإِكْرَام','Possessor of Majesty and Honor','Pemilik Keagungan dan Kemuliaan'],['الْمُقْسِط','The Equitable','Yang Mahaadil'],['الْجَامِع','The Gatherer','Yang Maha Mengumpulkan'],['الْغَنِيّ','The Self-Sufficient','Yang Mahakaya'],['الْمُغْنِي','The Enricher','Yang Maha Memberi Kekayaan'],['الْمَانِع','The Preventer','Yang Maha Mencegah'],['الضَّارّ','The Distresser','Yang Menimpakan Mudharat'],['النَّافِع','The Benefactor','Yang Memberi Manfaat'],['النُّور','The Light','Cahaya'],['الْهَادِي','The Guide','Yang Maha Memberi Petunjuk'],['الْبَدِيع','The Incomparable Originator','Yang Maha Pencipta'],['الْبَاقِي','The Everlasting','Yang Maha Kekal'],['الْوَارِث','The Inheritor','Yang Maha Mewarisi'],['الرَّشِيد','The Guide to the Right Path','Yang Maha Membimbing'],['الصَّبُور','The Patient','Yang Maha Sabar']
];
function renderNames(filter='') {
const grid = document.getElementById('namesGrid'); const intro = document.getElementById('namesIntro');
if (!grid) return;
if (intro) intro.innerHTML = `<h3>✨ ${t('names_of_allah')}</h3><p>${t('names_intro')}</p><small>${t('names_license')}</small>`;
const q = String(filter || '').trim().toLowerCase();
grid.innerHTML = namesOfAllah.map((item, index) => ({item,index})).filter(({item,index}) => !q || item.join(' ').toLowerCase().includes(q) || String(index+1).includes(q)).map(({item,index}) => `<article class="name-card"><div class="name-number">${index+1}</div><div class="name-ar">${item[0]}</div><div class="name-translit">${currentLang === 'ar' ? '' : item[1]}</div><div class="name-meaning">${currentLang === 'id' ? item[2] : currentLang === 'en' ? item[1] : item[0]}</div></article>`).join('') || `<div class="empty-state" style="grid-column:1/-1">${t('no_results')}</div>`;
}
function filterNames(value) { renderNames(value); }
// ==================== ATHKAR ====================
function renderAthkarCategories() {
const c = document.getElementById('athkarContent');
if(!c) return;
c.innerHTML = `<div class="athkar-categories"><div class="athkar-cat" onclick="showPage('names')"><div class="names-section-icon" aria-hidden="true">الله</div><div class="athkar-cat-info"><div class="athkar-cat-title">${t('names_of_allah')}</div><div class="athkar-cat-count">${t('names_intro')}</div></div><span style="color:var(--txm)">${currentLang==='ar'?'←':'→'}</span></div>` +
Object.entries(athkarData).map(([key, cat]) => {
const doneCount = getAthkarDoneCount(key);
const totalCount = cat.items.length;
return `
<div class="athkar-cat" onclick="openAthkar('${key}')">
<div class="athkar-cat-icon" style="background:${cat.color}22;color:${cat.color}">${cat.icon}</div>
<div class="athkar-cat-info">
<div class="athkar-cat-title">${getAthkarTitle(cat)}</div>
<div class="athkar-cat-count">${totalCount} • ${t('done')}: ${doneCount}/${totalCount}</div>
</div>
<span style="color:var(--txm)">${currentLang==='ar'?'←':'→'}</span>
</div>`;
}).join('') +
`</div>`;
}

function getAthkarDoneCount(catKey) {
if (!athkarProgress[catKey]) return 0;
return athkarProgress[catKey].filter(d => d).filter(Boolean).length;
}

function openAthkar(key) {
const cat = athkarData[key];
if(!cat) return;
saveReadingPosition('athkar', {key});
const title = document.getElementById('athkarReaderTitle');
if(title) title.textContent = getAthkarTitle(cat);document.querySelectorAll('.page').forEach(p => p.classList.remove('active'));
const readerPage = document.getElementById('athkarReaderPage');
if(readerPage) readerPage.classList.add('active');
const progress = athkarProgress[key] || new Array(cat.items.length).fill(false);
const content = document.getElementById('athkarReaderContent');
if(!content) return;
const isLTR = currentLang !== 'ar';
content.innerHTML = cat.items.map((item, i) => `
<div class="athkar-card">
<div class="athkar-card-header" onclick="toggleAthkarCard(this)">
<div>
<div class="athkar-card-title">${t('dhikr_item')} ${i + 1}</div>
<div class="athkar-card-count">${item.ref} • ${t('repeat')}: ${item.count > 1 ? item.count + ' ' + t('times') : t('once')}</div>
</div>
<span style="font-size:18px;color:var(--txm)">▼</span>
</div>
<div class="athkar-card-body ${i < 3 ? 'open' : ''}">
<div class="athkar-text${isLTR?' ltr':''}">${getAthkarText(item)}</div>
<div class="athkar-meta">
<div class="athkar-repeat">${t('repeat')}: ${item.count} ${item.count > 1 ? t('times') : t('once')}</div>
<button class="athkar-done-btn ${progress[i] ? 'done' : ''}" onclick="toggleAthkarDone('${key}', ${i}, this)">
${progress[i] ? t('done') : t('not_read')}
</button>
</div>
</div>
</div>
`).join('');
}

function toggleAthkarCard(header) {
const body = header.nextElementSibling;
if(!body) return;
body.classList.toggle('open');
const span = header.querySelector('span');
if(span) span.textContent = body.classList.contains('open') ? '▲' : '▼';
}

function toggleAthkarDone(catKey, itemIdx, btn) {
if (!athkarProgress[catKey]) athkarProgress[catKey] = new Array(athkarData[catKey].items.length).fill(false);
athkarProgress[catKey][itemIdx] = !athkarProgress[catKey][itemIdx];
localStorage.setItem('mq_athkarProgress', JSON.stringify(athkarProgress));
if(btn) {
btn.textContent = athkarProgress[catKey][itemIdx] ? t('done') : t('not_read');
btn.classList.toggle('done');
}
renderAthkarCategories();
showToast(athkarProgress[catKey][itemIdx] ? t('done_short') : t('cancelled'));
}
function showAthkarList() {
showPage('athkar');
}

function showRuqyahList() {
activeRuqyahCategory = null;
showPage('ruqyah');
}

// ==================== COUNTER ====================
function renderCounter() {
const display = document.getElementById('counterDisplay');
if(!display) return;
display.textContent = counterCount;
display.style.color = '#55efc4';
// Dynamic font size for infinite count
if (counterCount.toString().length > 6) {
    display.style.fontSize = '30px';
} else if (counterCount.toString().length > 9) {
    display.style.fontSize = '22px';
} else {
    display.style.fontSize = '40px';
}
const label = document.getElementById('counterLabel');
if(label) label.textContent = getCounterPhrase(counterPhrase);
const phrases = document.getElementById('counterPhrases');
if(phrases) {
phrases.innerHTML = counterPhrases.map(p => {
const display = currentLang === 'en' ? p.en : currentLang === 'id' ? p.id : p.ar;
return `<button class="counter-phrase-btn" onclick="setCounterPhrase('${p.ar}')">${display}</button>`;
}).join('');
}
}

function countTasbih() {
counterCount++;
localStorage.setItem('mq_counterCount', counterCount);
renderCounter();
if (counterCount === counterTarget) {
showToast(t('excellent') + counterTarget);
if (navigator.vibrate) navigator.vibrate([100, 50, 100]);
}
if (navigator.vibrate) navigator.vibrate(30);
}

function resetCounter() {
counterCount = 0;
localStorage.setItem('mq_counterCount', '0');
renderCounter();
}

function setCounterPhrase(phrase) {
counterPhrase = phrase;
counterCount = 0;
localStorage.setItem('mq_counterPhrase', phrase);
localStorage.setItem('mq_counterCount', '0');
renderCounter();
}

function updateCounterTarget() {
const input = document.getElementById('counterTarget');
const text = document.getElementById('counterTargetText');if(!input || !text) return;
counterTarget = parseInt(input.value) || 33;
localStorage.setItem('mq_counterTarget', counterTarget);
text.textContent = counterTarget;
}

// ==================== SEARCH ====================
function openSearch() { showPage('search'); setTimeout(() => {
const input = document.getElementById('searchInput');
if(input) input.focus();
}, 300); }

let quranSearchToken = 0;
async function searchQuran(query) {
const searchToken = ++quranSearchToken;
 query = String(query || '').trim();
 const normalizedQuery = normalizeArabicSearch(query);
 if (normalizedQuery.length < 2) {const results = document.getElementById('searchResults'); if(results) results.innerHTML = ''; return;}
clearTimeout(searchTimeout);
searchTimeout = setTimeout(async () => {
const r = document.getElementById('searchResults'); if(!r) return;
r.innerHTML = `<div class="loading"><div class="spinner"></div><div class="loading-text">${t('searching')}</div></div>`;
try {
let matches;
try {
const rows = await loadQuranSearchDataset(currentLang);
 matches = rows.filter(row => row.normalizedText.includes(normalizedQuery)).slice(0, 50).map(row => ({surah:{number:row.surah}, numberInSurah:row.ayah, text:row.text}));
} catch (repositoryError) { throw repositoryError; }
if (searchToken !== quranSearchToken) return;
if (matches.length) {r.innerHTML = matches.map(m => {
const surahNumber = typeof m.surah === 'object' ? m.surah.number : m.surah;
const ayahNumber = m.numberInSurah ?? m.ayah;
const surah = surahs.find(x => x.n === surahNumber);
const hl = highlightHtml(m.text, query, 'hl');
return `<div class="search-result-item" onclick="openPage(${surah?.sp || 1})"><div class="search-result-header"><span class="search-result-surah">${t('surah_with_name')}${escapeHtml(getSurahName(surah||surahs[0]))}</span><span class="search-result-ayah-num">${t('ayah_word')} ${ayahNumber}</span></div><div class="search-result-text">${hl}</div></div>`;
}).join('');} else {r.innerHTML = `<div class="empty-state"><div class="empty-state-icon">🔍</div><div class="empty-state-title">${t('no_results')}</div></div>`;}
} catch(e) {if (searchToken !== quranSearchToken) return; r.innerHTML = `<div class="empty-state"><div class="empty-state-icon">⚠️</div><div class="empty-state-title">${t('search_error')}</div></div>`;}
}, 600);
}
function filterSurahs(q) { renderSurahList(q); }

// ==================== DOWNLOADS ====================
async function startDownload() {
const btn = document.getElementById('downloadBtn');
const progress = document.getElementById('downloadProgress');
const fill = document.getElementById('progressFill');
const text = document.getElementById('progressText');
const status = document.getElementById('downloadStatus');
if(!btn || !progress || !fill || !text || !status) return;
btn.disabled = true;
btn.textContent = t('downloading');
progress.classList.add('active');
status.classList.remove('active');
let downloaded = 0;
let failures = 0;
const totalPages = 604;
const edition = quranEditions[currentLang] || quranEditions.ar;
try {
if (!db) {
text.textContent = t('no_storage');
btn.disabled = false;
btn.textContent = t('download_all');
return;
}
for (let i = 1; i <= totalPages; i++) {
const cacheKey = `page_${currentLang}_${i}`;
const cached = await dbGet('pages', cacheKey);
if (isUsableQuranPageCache(cached, currentLang)) {
downloaded++;
} else if (!isOnline) {
failures++;
} else {
try {
const data = await fetchQuranPageData(i, currentLang, edition);
if (data?.code === 200 && Array.isArray(data.data?.ayahs) && data.data.ayahs.length) {
await dbPut('pages', {pageNum: cacheKey, lang: currentLang, ayahs: data.data.ayahs, timestamp: Date.now()});
downloaded++;
} else {
failures++;
}
} catch(e) {
failures++;
console.warn('Failed to download Quran page', i, e);
}
}
const pct = Math.round((i / totalPages) * 100);
fill.style.width = pct + '%';
text.textContent = `${t('downloading')} ${downloaded}/${totalPages} (${pct}%)`;
if (i % 50 === 0) updateCachedCount();
}
if (failures || downloaded < totalPages) {
const summary = `${t('download_failed')} (${downloaded}/${totalPages})`;
text.textContent = summary;
status.textContent = summary;
status.classList.add('active');
btn.disabled = false;
btn.textContent = t('download_retry');
showToast(t('download_failed'));
return;
}
await dbPut('athkar', {key: 'all_' + currentLang, data: athkarData, timestamp: Date.now()});
fill.style.width = '100%';
text.textContent = t('download_complete');
status.textContent = t('download_success');
status.classList.add('active');
btn.textContent = t('download_complete');
btn.style.background = 'var(--p)';
updateCachedCount();
} catch(e) {
console.error('Download error:', e);
text.textContent = t('download_error');
btn.disabled = false;
btn.textContent = t('download_retry');
}
}
async function updateDownloadStatus() {
const btn = document.getElementById('downloadBtn');
const status = document.getElementById('downloadStatus');
if (!btn || !status) return;
btn.textContent = t('download_all');
btn.disabled = false;
btn.style.background = '';
status.classList.remove('active');
if (!db) return;
try {
const cached = await dbGetAll('pages') || [];
const prefix = `page_${currentLang}_`;
const pageNumbers = new Set();
for (const page of cached) {
if (!isUsableQuranPageCache(page, currentLang)) continue;
const key = String(page.pageNum ?? '');
let pageNumber = null;
if (key.startsWith(prefix)) pageNumber = Number(key.slice(prefix.length));
else if (page.lang === currentLang) pageNumber = Number(key);
if (Number.isInteger(pageNumber) && pageNumber >= 1 && pageNumber <= 604) pageNumbers.add(pageNumber);
}
const count = pageNumbers.size;
if (count >= 604) {
btn.textContent = t('download_complete');
btn.disabled = true;
btn.style.background = 'var(--p)';
status.textContent = t('download_success');
status.classList.add('active');
} else if (count > 0) {
status.textContent = `${t('cached_pages')}: ${count}/604`;
status.classList.add('active');
}
} catch (e) {
console.warn('Unable to read Quran download status:', e);
}
}
async function startMegaDownload() {
const btn = document.getElementById('downloadAllBtn');
const progress = document.getElementById('downloadAllProgress');
const fill = document.getElementById('progressAllFill');
const text = document.getElementById('progressAllText');
const status = document.getElementById('downloadAllStatus');
if(!btn || !progress || !fill || !text || !status) return;
btn.disabled = true;
btn.textContent = t('downloading');
progress.classList.add('active');
status.classList.remove('active');
const langs = ['ar', 'en', 'id'];
const editions = {ar:'quran-uthmani', en:'english_pickthall', id:'indonesian_kemenag'};
try {
if (!db) {
text.textContent = t('no_storage');
btn.disabled = false;
btn.textContent = t('download_mega_btn');
return;
}
const tafsirSourceCount = Object.values(tafsirSourcesByLang).reduce((sum, sources) => sum + sources.length, 0);
const totalSteps = 604 * langs.length + 114 * tafsirSourceCount + langs.length;
let currentStep = 0;
let failures = 0;
const updateProgress = (label) => {
currentStep++;
const pct = Math.min(100, Math.round((currentStep / totalSteps) * 100));
fill.style.width = pct + '%';
text.textContent = `${t('downloading')} ${pct}% - ${label}`;
};
for (const lang of langs) {
const edition = editions[lang];
for (let i = 1; i <= 604; i++) {
const cacheKey = `page_${lang}_${i}`;
const cached = await dbGet('pages', cacheKey);
if (!isUsableQuranPageCache(cached, lang)) {
if (!isOnline) {
failures++;
} else {
try {
const data = await fetchQuranPageData(i, lang, edition);
if (data?.code === 200 && Array.isArray(data.data?.ayahs) && data.data.ayahs.length) {
await dbPut('pages', {schemaVersion:2, pageNum: cacheKey, lang, ayahs: data.data.ayahs, timestamp: Date.now()});
} else failures++;
} catch(e) { failures++; }
}
}
updateProgress(lang.toUpperCase());
}
await dbPut('athkar', {key: 'all_' + lang, data: athkarData, timestamp: Date.now()});
}
for (const lang of langs) {
const sources = tafsirSourcesByLang[lang] || [];
for (const src of sources) {
let sourceComplete = true;
for (let i = 1; i <= 114; i++) {
const cacheKey = `tafsir_${src.id}_${i}`;
const cached = await dbGet('tafsir', cacheKey);
if (!isUsableTafsirCache(cached, src.id, i)) {
if (!isOnline) {
failures++;
sourceComplete = false;
} else {
try {
const ayahs = await fetchTafsirSurahData(i, src.id, lang);
if (Array.isArray(ayahs) && ayahs.length) {
await dbPut('tafsir', {schemaVersion:2, key: cacheKey, surahNum: i, source: src.id, ayahs, timestamp: Date.now()});
} else {
failures++;
sourceComplete = false;
}
} catch(e) { failures++; sourceComplete = false; }
}
}
updateProgress(`Tafsir ${lang.toUpperCase()}`);
}
const flag = 'mq_tafsirDownloaded_' + src.id;
if (sourceComplete) localStorage.setItem(flag, 'true');
else localStorage.removeItem(flag);
}
}
for (const lang of langs) {
await dbPut('ruqyah', {key: 'all_' + lang, data: ruqyahData, timestamp: Date.now()});
updateProgress('Ruqyah');
}
localStorage.setItem('mq_ruqyahDownloaded', 'true');
if (failures) {
localStorage.removeItem('mq_megaDownloaded');
localStorage.removeItem('mq_megaDownloadSchema');
const summary = `${t('download_failed')} (${failures})`;
fill.style.width = Math.min(100, Math.round((currentStep / totalSteps) * 100)) + '%';
text.textContent = summary;
status.textContent = summary;
status.classList.add('active');
btn.disabled = false;
btn.textContent = t('download_mega_btn');
showToast(t('download_failed'));
return;
}
localStorage.setItem('mq_megaDownloadSchema', '2');
localStorage.setItem('mq_megaDownloaded', 'true');
fill.style.width = '100%';
text.textContent = t('download_complete');
status.textContent = t('mega_download_success');
status.classList.add('active');
btn.textContent = t('download_complete');
btn.style.background = 'var(--p)';
updateCachedCount();
showToast(t('mega_download_success'));
} catch(e) {
console.error('Mega download error:', e);
localStorage.removeItem('mq_megaDownloaded');
localStorage.removeItem('mq_megaDownloadSchema');
text.textContent = t('download_error');
btn.disabled = false;
btn.textContent = t('download_mega_btn');
showToast(t('download_failed'));
}
}
function updateMegaDownloadStatus() {
const btn = document.getElementById('downloadAllBtn');const status = document.getElementById('downloadAllStatus');
if(!btn || !status) return;
if(localStorage.getItem('mq_megaDownloaded') === 'true' && localStorage.getItem('mq_megaDownloadSchema') === '2') {
btn.textContent = t('download_complete');
btn.disabled = true;
btn.style.background = 'var(--p)';
status.innerHTML = `✅ ${t('download_complete')} - ${t('all_langs')}`;
status.classList.add('active');
} else {
if (localStorage.getItem('mq_megaDownloaded') === 'true') {
localStorage.removeItem('mq_megaDownloaded');
localStorage.removeItem('mq_megaDownloadSchema');
}
btn.textContent = t('download_mega_btn');
btn.disabled = false;
btn.style.background = '';
status.classList.remove('active');
}
}

// ==================== NAVIGATION ====================
function renderBottomNav() {
const nav = document.getElementById('bottomNav');
if(!nav) return;
const items = [
{id:'recitation', icon:'<svg viewBox="0 0 24 24"><path d="M12 14a3 3 0 0 0 3-3V5a3 3 0 0 0-6 0v6a3 3 0 0 0 3 3zm5.3-3a5.3 5.3 0 0 1-10.6 0H5a7 7 0 0 0 6 6.92V21H8v2h8v-2h-3v-3.08A7 7 0 0 0 19 11h-1.7z"/></svg>', label:'التسميع'},
{id:'home', icon:'<svg viewBox="0 0 24 24"><path d="M10 20v-6h4v6h5v-8h3L12 3 2 12h3v8z"/></svg>', label:t('home')},
{id:'counter', icon:'<svg viewBox="0 0 24 24"><path d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm-2 15l-5-5 1.41-1.41L10 14.17l7.59-7.59L19 8l-9 9z"/></svg>', label:t('counter_short')},
{id:'athkar', icon:'<svg viewBox="0 0 24 24"><path d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm-2 15l-5-5 1.41-1.41L10 14.17l7.59-7.59L19 8l-9 9z"/></svg>', label:t('athkar_short')},
{id:'notes', icon:'<svg viewBox="0 0 24 24"><path d="M4 4h16v13H7l-3 3V4zm3 3v2h10V7H7zm0 4v2h7v-2H7z"/></svg>', label:t('notes')},
{id:'bookmarks', icon:'<svg viewBox="0 0 24 24"><path d="M17 3H7c-1.1 0-1.99.9-1.99 2L5 21l7-3 7 3V5c0-1.1-.9-2-2-2z"/></svg>', label:t('bookmarks_short')},
{id:'search', icon:'<svg viewBox="0 0 24 24"><path d="M15.5 14h-.79l-.28-.27C15.41 12.59 16 11.11 16 9.5 16 5.91 13.09 3 9.5 3S3 5.91 3 9.5 5.91 16 9.5 16c1.61 0 3.09-.59 4.23-1.57l.27.28v.79l5 4.99L20.49 19l-4.99-5zm-6 0C7.01 14 5 11.99 5 9.5S7.01 5 9.5 5 14 7.01 14 9.5 11.99 14 9.5 14z"/></svg>', label:t('search')},
{id:'tafsir', icon:'<svg viewBox="0 0 24 24"><path d="M18 2H6c-1.1 0-2 .9-2 2v16c0 1.1.9 2 2 2h12c1.1 0 2-.9 2-2V4c0-1.1-.9-2-2-2zM6 4h5v8l-2.5-1.5L6 12V4z"/></svg>', label:t('tafsir')},
{id:'ruqyah', icon:'<svg viewBox="0 0 24 24"><path d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2z"/></svg>', label:t('ruqyah')},
{id:'settings', icon:'<svg viewBox="0 0 24 24"><path d="M19.14 12.94c.04-.3.06-.61.06-.94 0-.32-.02-.64-.07-.94l2.03-1.58c.18-.14.23-.41.12-.61l-1.92-3.32c-.12-.22-.37-.29-.59-.22l-2.39.96c-.5-.38-1.03-.7-1.62-.94l-.36-2.54c-.04-.24-.24-.41-.48-.41h-3.84c-.24 0-.43.17-.47.41l-.36 2.54c-.59.24-1.13.57-1.62.94l-2.39-.96c-.22-.08-.47 0-.59.22L3.16 8.87c-.12.21-.08.47.12.61l2.03 1.58c-.05.3-.09.63-.09.94s.02.64.07.94l-2.03 1.58c-.18.14-.23.41-.12.61l1.92 3.32c.12.22.37.29.59.22l2.39-.96c.5.38 1.03.7 1.62.94l.36 2.54c.05.24.24.41.48.41h3.84c.24 0 .44-.17.47-.41l.36-2.54c.59-.24 1.13-.56 1.62-.94l2.39.96c.22.08.47 0 .59-.22l1.92-3.32c.12-.22.07-.47-.12-.61l-2.01-1.58zM12 15.6c-1.98 0-3.6-1.62-3.6-3.6s1.62-3.6 3.6-3.6 3.6 1.62 3.6 3.6-1.62 3.6-3.6 3.6z"/></svg>', label:t('settings_short')}
];
const activePage = document.querySelector('.page.active');
const activeId = activePage ? activePage.id.replace('Page','') : 'home';nav.innerHTML = items.map(it => `
<button class="nav-item ${it.id===activeId?'active':''}" onclick="showPage('${it.id}')" data-page="${it.id}" aria-label="${it.label}">
<span class="nav-icon">${it.icon}</span>
<span>${it.label}</span>
</button>
`).join('');
const activeItem = nav.querySelector('.nav-item.active');
if (activeItem) activeItem.scrollIntoView({block:'nearest',inline:'nearest',behavior:'smooth'});
}

function showPage(page) {
activeRuqyahCategory = null;
if (typeof pageLoadToken === 'number') pageLoadToken++;
document.querySelectorAll('.page').forEach(p => p.classList.remove('active'));
const map = {
home:'homePage',juz:'juzPage',bookmarks:'bookmarksPage',notes:'notesPage',
search:'searchPage',recitation:'recitationPage',settings:'settingsPage',download:'downloadPage',
stats:'statsPage',athkar:'athkarPage',names:'namesPage',counter:'counterPage',
tafsir:'tafsirPage', ruqyah:'ruqyahPage'
};
const pageId = map[page];
if (pageId) {
const el = document.getElementById(pageId);if(el) el.classList.add('active');
}
renderBottomNav();
if (page === 'recitation' && window.QuranRecitation) window.QuranRecitation.mount();
if (page === 'bookmarks') renderBookmarks();
if (page === 'notes') renderNotes();
if (page === 'stats') renderStats();
if (page === 'download') { updateDownloadStatus(); updateTafsirDownloadStatus(); updateRuqyahDownloadStatus(); updateMegaDownloadStatus(); }
if (page === 'athkar') {
renderAthkarCategories();
}
if (page === 'names') {
renderNames();
}
if (page === 'settings') renderSettings();
if (page === 'tafsir') {
initTafsirPage();
const savedTafsir = readingPositions.tafsir;
if (savedTafsir?.surahNum) {
const select = document.getElementById('tafsirSurahSelect');
if (select) { select.value = String(savedTafsir.surahNum); loadTafsirSurah(); }
}
updateTafsirDownloadStatus();
}
if (page === 'ruqyah') {
initRuqyahPage();
updateRuqyahDownloadStatus();
}
window.scrollTo(0, 0);
}

function goBack() { showPage('home'); }

function renderStats() {
const grid = document.getElementById('statsGrid');
if(!grid) return;
const totalAthkar = Object.values(athkarProgress).reduce((sum, arr) => sum + (Array.isArray(arr) ? arr.filter(Boolean).length : 0), 0);
const totalRuqyah = Object.values(ruqyahProgress).reduce((sum, arr) => sum + (Array.isArray(arr) ? arr.filter(Boolean).length : 0), 0);
grid.innerHTML = `
<div class="stat-card"><div class="stat-value">114</div><div class="stat-label">${t('surahs')}</div></div>
<div class="stat-card"><div class="stat-value">604</div><div class="stat-label">${t('pages')}</div></div>
<div class="stat-card"><div class="stat-value">30</div><div class="stat-label">${t('juz')}</div></div>
<div class="stat-card"><div class="stat-value" id="statBk">${bookmarks.length}</div><div class="stat-label">${t('bookmarks')}</div></div>
<div class="stat-card"><div class="stat-value" id="statCached">0</div><div class="stat-label">${t('cached_pages')}</div></div>
<div class="stat-card"><div class="stat-value" id="statLastPage">${lastRead ? lastRead.page : '-'}</div><div class="stat-label">${t('last_read_stat')}</div></div>
<div class="stat-card"><div class="stat-value">${totalAthkar}</div><div class="stat-label">${t('total_athkar_done')}</div></div>
<div class="stat-card"><div class="stat-value">${totalRuqyah}</div><div class="stat-label">${t('total_ruqyah_done')}</div></div>
`;
updateCachedCount();
}

// ==================== QURAN REMINDERS ====================
const localNotifications = window.Capacitor?.Plugins?.LocalNotifications || null;
const REMINDER_IDS = Array.from({length: 120}, (_, i) => 41000 + i);
const reminderMinutes = {10:10, 30:30, 60:60, 720:720, 1440:1440};
function reminderIntervalLabel(minutes) {
return t(minutes === 10 ? 'reminder_10m' : minutes === 30 ? 'reminder_30m' : minutes === 60 ? 'reminder_1h' : minutes === 720 ? 'reminder_12h' : 'reminder_24h');
}
async function getRandomQuranReminder() {
try {
let item;
if (currentLang === 'ar') {
const map = await loadArabicAyahTextMap();
const entries = [...map.entries()].filter(([key]) => /^([1-9]|[1-9][0-9]|1[01][0-9]):[1-9][0-9]*$/.test(key));
const [key, text] = entries[Math.floor(Math.random() * entries.length)];
const [surah, ayah] = key.split(':').map(Number); item = {surah, ayah, text};
} else { const items = await loadQuranTranslationDataset(currentLang); item = items[Math.floor(Math.random() * items.length)]; }
const surah = surahs.find(s => Number(s.n) === Number(item.surah));
const fakeAyah = {numberInSurah:item.ayah, surah:{number:item.surah}, text:item.text};
return {title:t('quran_reminders'), body:`${displayAyahText(fakeAyah, currentLang)}\n— ${surah ? getSurahName(surah) : t('quran_reminders')}`};
} catch (e) { return {title:t('quran_reminders'),body:currentLang === 'ar' ? 'وَقُلْ رَبِّ زِدْنِي عِلْمًا' : currentLang === 'id' ? 'Dan katakanlah: Ya Tuhanku, tambahkanlah kepadaku ilmu.' : 'And say: My Lord, increase me in knowledge.'}; }
}
async function setQuranRemindersEnabled(enabled) {
settings.quranReminders = Boolean(enabled); localStorage.setItem('mq_settings', JSON.stringify(settings));
await scheduleQuranReminders(); renderSettings(); showToast(enabled ? t('reminders_saved') : t('reminders_off'));
}
async function updateQuranReminderInterval(value) {
settings.quranReminderMinutes = reminderMinutes[Number(value)] ? Number(value) : 60; localStorage.setItem('mq_settings', JSON.stringify(settings));
if (settings.quranReminders) await scheduleQuranReminders(); renderSettings(); showToast(t('reminders_saved'));
}
async function scheduleQuranReminders() {
if (!localNotifications) { if (settings.quranReminders) showToast(t('reminders_unavailable')); return; }
try {
const permission = await localNotifications.requestPermissions();
if (settings.quranReminders && permission.display !== 'granted') { settings.quranReminders = false; localStorage.setItem('mq_settings', JSON.stringify(settings)); showToast(t('reminders_permission')); return; }
await localNotifications.cancel({notifications:REMINDER_IDS.map(id => ({id}))}); if (!settings.quranReminders) return;
await localNotifications.createChannel({id:'quran-reminders',name:t('quran_reminders'),description:t('quran_reminders_desc'),importance:4,sound:'default',vibration:true,visibility:1});
const interval = reminderMinutes[Number(settings.quranReminderMinutes)] || 60; const notifications = [];
for (let i=0;i<REMINDER_IDS.length;i++) { const verse=await getRandomQuranReminder(); notifications.push({id:REMINDER_IDS[i],title:verse.title,body:verse.body,channelId:'quran-reminders',sound:'default',schedule:{at:new Date(Date.now()+(i+1)*interval*60000),allowWhileIdle:true},extra:{type:'quran-reminder'}}); }
await localNotifications.schedule({notifications});
} catch (e) { console.warn('Quran reminders unavailable',e); showToast(t('reminders_unavailable')); }
}

function renderSettings() {
const content = document.getElementById('settingsContent');
if(!content) return;
content.innerHTML = `
<div class="settings-title">${t('appearance')}</div>
<div class="settings-card">
<div class="settings-item">
<div class="settings-item-right">
<div class="settings-icon" style="background:rgba(26,107,74,0.1)">
<svg viewBox="0 0 24 24"><path d="M12 3c-4.97 0-9 4.03-9 9s4.03 9 9 9 9-4.03 9-9c0-.46-.04-.92-.1-1.36-.98 1.37-2.58 2.26-4.4 2.26-2.98 0-5.4-2.42-5.4-5.4 0-1.81.89-3.42 2.26-4.4-.44-.06-.9-.1-1.36-.1z"/></svg>
</div><div><div class="settings-label">${t('theme')}</div></div>
</div>
<div class="theme-sel">
<div class="theme-opt theme-gold ${settings.theme==='gold'?'active':''}" onclick="setTheme('gold')" data-theme="gold">🏵️</div><div class="theme-opt theme-light ${settings.theme==='light'?'active':''}" onclick="setTheme('light')" data-theme="light">☀️</div>
<div class="theme-opt theme-dark ${settings.theme==='dark'?'active':''}" onclick="setTheme('dark')" data-theme="dark">🌙</div>
<div class="theme-opt theme-sepia ${settings.theme==='sepia'?'active':''}" onclick="setTheme('sepia')" data-theme="sepia">📜</div><div class="theme-opt theme-blue ${settings.theme==='blue'?'active':''}" onclick="setTheme('blue')" data-theme="blue">🔵</div><div class="theme-opt theme-rose ${settings.theme==='rose'?'active':''}" onclick="setTheme('rose')" data-theme="rose">🌹</div><div class="theme-opt theme-midnight ${settings.theme==='midnight'?'active':''}" onclick="setTheme('midnight')" data-theme="midnight">🌌</div>
</div>
</div>
</div>
<div class="settings-title">${t('quran_font')}</div>
<div class="settings-card">
<div class="font-ct">
<div style="text-align:center;font-family:var(--qf);color:var(--p);margin-bottom:10px" id="fontSizePreview">بِسْمِ اللَّهِ</div>
<input type="range" class="font-slider" id="fontSizeSlider" min="18" max="44" value="${settings.fontSize}" oninput="changeFontSize(this.value)">
<div class="font-labels"><span>${currentLang==='ar'?'صغير':currentLang==='id'?'Kecil':'Small'}</span><span id="fontSizeValue">${settings.fontSize}</span><span>${currentLang==='ar'?'كبير':currentLang==='id'?'Besar':'Large'}</span></div>
</div>
</div>
<div class="settings-title">${t('download_section')}</div>
<div class="settings-card">
<div class="settings-item" onclick="showPage('download')">
<div class="settings-item-right">
<div class="settings-icon" style="background:rgba(139,0,0,0.1);color:#8b0000">
<svg viewBox="0 0 24 24"><path d="M19 9h-4V3H9v6H5l7 7 7-7zM5 18v2h14v-2H5z"/></svg>
</div>
<div><div class="settings-label">${t('download_mega')}</div><div class="settings-desc">${t('download_mega_desc')}</div></div>
</div>
<span style="color:var(--txm)">${currentLang==='ar'?'←':'→'}</span>
</div>
<div class="settings-item" onclick="showPage('download')"><div class="settings-item-right">
<div class="settings-icon" style="background:rgba(26,107,74,0.1)">
<svg viewBox="0 0 24 24"><path d="M19 9h-4V3H9v6H5l7 7 7-7zM5 18v2h14v-2H5z"/></svg>
</div>
<div><div class="settings-label">${t('download_quran_athkar')}</div></div>
</div>
<span style="color:var(--txm)">${currentLang==='ar'?'←':'→'}</span>
</div>
<div class="settings-item" onclick="showPage('download')">
<div class="settings-item-right">
<div class="settings-icon" style="background:rgba(44,62,80,0.1);color:#2c3e50">
<svg viewBox="0 0 24 24"><path d="M19 9h-4V3H9v6H5l7 7 7-7zM5 18v2h14v-2H5z"/></svg>
</div>
<div><div class="settings-label">${t('tafsir_download_title')}</div></div>
</div>
<span style="color:var(--txm)">${currentLang==='ar'?'←':'→'}</span>
</div>
<div class="settings-item" onclick="showPage('download')">
<div class="settings-item-right">
<div class="settings-icon" style="background:rgba(139,0,0,0.1);color:#8b0000">
<svg viewBox="0 0 24 24"><path d="M19 9h-4V3H9v6H5l7 7 7-7zM5 18v2h14v-2H5z"/></svg>
</div>
<div><div class="settings-label">${t('ruqyah_download_title')}</div></div>
</div>
<span style="color:var(--txm)">${currentLang==='ar'?'←':'→'}</span>
	</div>
	</div>
	<div class="settings-title">${t('general')}</div><div class="settings-card">
	<div class="settings-item">
	<div class="settings-item-right"><div class="settings-icon" style="background:rgba(212,168,67,0.14)">🔔</div><div><div class="settings-label">${t('quran_reminders')}</div><div class="settings-desc">${t('quran_reminders_desc')}</div></div></div>
	<button class="reader-mode-btn" style="margin:0" onclick="setQuranRemindersEnabled(!settings.quranReminders)">${settings.quranReminders ? t('reminders_off') : t('reminders_on')}</button>
	</div>
	<div class="settings-item"><div class="settings-item-right"><div class="settings-icon" style="background:rgba(26,107,74,0.1)">⏱️</div><div><div class="settings-label">${t('reminder_interval')}</div></div></div><select onchange="updateQuranReminderInterval(this.value)" style="padding:8px;border:1px solid var(--bd);border-radius:8px;background:var(--bgc);color:var(--tx)">
	${[[10,'reminder_10m'],[30,'reminder_30m'],[60,'reminder_1h'],[720,'reminder_12h'],[1440,'reminder_24h']].map(([v,k])=>`<option value="${v}" ${Number(settings.quranReminderMinutes||60)===v?'selected':''}>${t(k)}</option>`).join('')}
	</select></div>
	<div class="settings-item" onclick="toggleAthkarSettings()">
<div class="settings-item-right">
<div class="settings-icon" style="background:rgba(26,107,74,0.1)">
<svg viewBox="0 0 24 24"><path d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm-2 15l-5-5 1.41-1.41L10 14.17l7.59-7.59L19 8l-9 9z"/></svg>
</div>
<div><div class="settings-label">${t('reset_athkar')}</div></div>
</div>
</div>
<div class="settings-item" onclick="resetRuqyahProgress()">
<div class="settings-item-right">
<div class="settings-icon" style="background:rgba(139,0,0,0.1);color:#8b0000">
<svg viewBox="0 0 24 24"><path d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm-2 15l-5-5 1.41-1.41L10 14.17l7.59-7.59L19 8l-9 9z"/></svg>
</div>
<div><div class="settings-label">${t('reset_ruqyah')}</div></div>
</div>
</div>
<div class="settings-item" onclick="clearAllData()">
<div class="settings-item-right">
<div class="settings-icon" style="background:rgba(231,76,60,0.1)">
<svg viewBox="0 0 24 24"><path d="M6 19c0 1.1.9 2 2 2h8c1.1 0 2-.9 2-2V7H6v12zM19 4h-3.5l-1-1h-5l-1 1H5v2h14V4z"/></svg>
</div>
<div><div class="settings-label">${t('clear_data')}</div><div class="settings-desc">${t('clear_data_desc')}</div></div></div>
</div>
<div class="settings-item" onclick="showAbout()" role="button" tabindex="0" onkeydown="if(event.key==='Enter'||event.key===' '){event.preventDefault();showAbout()}">
<div class="settings-item-right">
<div class="settings-icon" style="background:rgba(26,107,74,0.1)">
<svg viewBox="0 0 24 24"><path d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm1 15h-2v-6h2v6zm0-8h-2V7h2v2z"/></svg>
</div>
<div><div class="settings-label">${t('about')}</div><div class="settings-desc">${t('about_desc')}</div></div>
</div>
</div>
</div>
</div>
`;
}

function showAbout() {
const overlay = document.getElementById('modalOverlay');
const title = document.getElementById('modalTitle');
const content = document.getElementById('modalContent');
if (!overlay || !title || !content) return;
const copy = {
ar: {title:'عن التطبيق والتراخيص', intro:'المصحف الإلكتروني', owner:'كود التطبيق MIT © 2026 Abdullah Qatan. يسمح بالاستخدام والتعديل والتوزيع التجاري مع إبقاء إشعار حقوق النشر ونص الرخصة.', licenses:[['MIT — كود التطبيق','يسمح بالاستخدام والتعديل والتوزيع التجاري مع إبقاء إشعار حقوق النشر ونص الرخصة.'],['CC BY 3.0 — نص القرآن العربي','المصدر Tanzil Project؛ يسمح بالتوزيع الحرفي مع الإسناد، ولا يسمح بتغيير النص.'],['CC BY 4.0 — بيانات Tafsir Center','التفسير العربي والإنجليزي يجلبهما التطبيق من مستودع البيانات الموحد، وهما مرخصان CC BY 4.0 مع الإسناد ورابط الرخصة وبيان التغيير؛ وبعد التنزيل تُخزّن البيانات محليًا للعمل دون اتصال. يتوفر التفسير العربي المختصر والجامع الوجيز؛ الجامع الوجيز مرخص CC BY-ND 4.0 ويُعرض حرفياً دون تعديل.'],['لا يوجد صوت أو قرّاء','أزيلت وظائف الصوت والقرّاء ومساراتها من هذه النسخة.']], deps:'التبعيات المفتوحة موثقة في THIRD_PARTY_NOTICES.md.', data:'يستمد التطبيق القرآن والتفسير العربي والإنجليزي من مستودع البيانات. عند اختيار Bahasa Indonesia لا يعرض تفسيرًا إندونيسيًا غير موجود أو نصًا بلغة خاطئة.'},
en: {title:'About the app & licenses', intro:'Al-Moshaf digital Quran', owner:'Application code is MIT © 2026 Abdullah Qatan. Commercial redistribution is permitted with the copyright notice and license text.', licenses:[['MIT — application code','Commercial use, modification, and redistribution are permitted with the copyright notice and license text.'],['CC BY 3.0 — Arabic Quran text','Tanzil Project source; preserve attribution and distribute the text verbatim without changing it.'],['CC BY 4.0 — Tafsir Center data','The Arabic and English tafsir datasets are fetched from the unified data repository and are CC BY 4.0 with attribution, license link, and change notice. After download, the selected tafsir is cached privately for offline use. Arabic Al-Mukhtasar and Al-Jami Al-Wajiz are available; Al-Jami Al-Wajiz is CC BY-ND 4.0 and is displayed verbatim without modification.'],['No audio or reciters','Audio, reciter controls, and audio paths were removed from this release.']], deps:'Open dependencies are documented in THIRD_PARTY_NOTICES.md.', data:'The app reads Quran text and Arabic/English tafsir from the unified data repository. Al-Jami Al-Wajiz remains the original Arabic text when the English or Indonesian interface is selected; it is not presented as a translation.'},
id: {title:'Tentang aplikasi & lisensi', intro:'Al-Moshaf Quran digital', owner:'Kode aplikasi berlisensi MIT © 2026 Abdullah Qatan. Distribusi komersial diizinkan dengan pemberitahuan hak cipta dan teks lisensi.', licenses:[['MIT — kode aplikasi','Penggunaan komersial, perubahan, dan distribusi diizinkan dengan pemberitahuan hak cipta dan teks lisensi.'],['CC BY 3.0 — teks Quran Arab','Sumber Tanzil Project; pertahankan atribusi dan distribusikan teks tanpa mengubahnya.'],['CC BY 4.0 — data tafsir Tafsir Center','Data tafsir Arab dan Inggris yang dibundel menggunakan CC BY 4.0 dengan atribusi, tautan lisensi, dan keterangan perubahan. Tafsir Arab Al-Mukhtasar dan Al-Jami Al-Wajiz tersedia; Al-Jami Al-Wajiz berlisensi CC BY-ND 4.0 dan ditampilkan tanpa perubahan.'],['Tanpa audio atau qari','Fungsi audio, kontrol qari, dan jalur audio telah dihapus dari rilis ini.']], deps:'Dependensi terbuka tercantum di THIRD_PARTY_NOTICES.md.', data:'Aplikasi membaca teks Quran dan tafsir Arab/Inggris dari repositori data terpadu. Al-Jami Al-Wajiz tetap ditampilkan dalam teks Arab asli saat antarmuka Indonesia dipilih; tidak disajikan sebagai terjemahan.'}
};
copy.ar.licenses[2][1] = 'التفسير المختصر العربي والإنجليزي من مركز تفسير للدراسات القرآنية مرخص CC BY 4.0 مع الإسناد والرابط وبيان التغييرات. بعد التنزيل تُخزّن البيانات في مساحة التطبيق الخاصة للعمل دون اتصال. الجامع الوجيز مصدر مستقل برخصة CC BY-ND 4.0، وله روابط إسناد ورخصة وإشعار تغييرات منفصلة أدناه.';
copy.en.licenses[2][1] = 'The Arabic and English Al-Mukhtasar datasets from Tafsir Center are CC BY 4.0 with attribution, license link, and change notice; downloaded data is stored privately for offline use. Al-Jami Al-Wajiz is a separate CC BY-ND 4.0 source with its own attribution and change notice below.';
copy.id.licenses[2][1] = 'Data Al-Mukhtasar Arab dan Inggris dari Tafsir Center berlisensi CC BY 4.0 dengan atribusi, tautan lisensi, dan keterangan perubahan; data yang diunduh disimpan secara privat untuk penggunaan offline. Al-Jami Al-Wajiz adalah sumber terpisah berlisensi CC BY-ND 4.0 dengan atribusi dan keterangan perubahan di bawah.';
const text = copy[currentLang] || copy.ar;
const tahfizCopy = {
  ar: 'قسم التحفيظ يستخدم نص صفحات المصحف نفسها المخزنة في التطبيق، ولا يحمّل مصدرًا منفصلًا للآيات. بعد تنزيل صفحات المصحف من قسم التحميل يمكن استخدام التحفيظ دون اتصال.',
  en: 'Tahfiz uses the same Quran page text stored by the app and does not download a separate verse source. After downloading Quran pages from Downloads, it can be used offline.',
  id: 'Bagian Tahfiz menggunakan teks halaman Quran yang sama yang disimpan aplikasi dan tidak mengunduh sumber ayat terpisah. Setelah halaman Quran diunduh dari Unduhan, fitur ini dapat digunakan offline.'
};
const tahfizText = tahfizCopy[currentLang] || tahfizCopy.ar;
const jamiAttribution = currentLang === 'en' ? {heading:'Al-Jami Al-Wajiz attribution', notice:'Author: Sheikh Dr. Ayman Fath Al-Amer. The source wording is preserved; HTML is safely filtered and files are split by surah for delivery.', source:'Upstream source', license:'CC BY-ND 4.0 license'} : currentLang === 'id' ? {heading:'Atribusi Al-Jami Al-Wajiz', notice:'Penulis: Syekh Dr. Ayman Fath Al-Amer. Redaksi sumber dipertahankan; HTML disaring dengan aman dan berkas dibagi per surah untuk pengiriman.', source:'Sumber asli', license:'Lisensi CC BY-ND 4.0'} : {heading:'إسناد الجامع الوجيز', notice:'المؤلف: الشيخ الدكتور أيمن فاتح آل عامر. ألفاظ المصدر محفوظة؛ تُنقّى علامات HTML لأمان العرض وتُقسّم الملفات حسب السورة للنقل.', source:'المصدر الأصلي', license:'رخصة CC BY-ND 4.0'};
const quranLabAttribution = currentLang === 'en' ? {heading:'Quran Lab TajweedFormer SDK', notice:'The Android app uses Quran Lab TajweedFormer 4.0.5 on the learner’s device. It shows what the model heard, does not present a religious ruling, and may ask the learner through Quran Lab’s own sheet about sharing a recording. Anonymous SDK analytics are enabled by the SDK.', source:'SDK documentation', license:'NPL-1.3 licence'} : currentLang === 'id' ? {heading:'Quran Lab TajweedFormer SDK', notice:'Aplikasi Android menggunakan Quran Lab TajweedFormer 4.0.5 di perangkat pelajar. Aplikasi menampilkan apa yang didengar model, tidak menyajikan putusan agama, dan SDK dapat menanyakan melalui lembarannya sendiri tentang berbagi rekaman. Analitik anonim SDK aktif.', source:'Dokumentasi SDK', license:'Lisensi NPL-1.3'} : {heading:'Quran Lab TajweedFormer SDK', notice:'يستخدم تطبيق Android إصدار Quran Lab TajweedFormer 4.0.5 على جهاز المتعلم. يعرض التطبيق ما سمعه النموذج، ولا يقدمه حكمًا دينيًا، وقد يسأل Quran Lab المتعلم من خلال ورقته الخاصة عن مشاركة التسجيل. تحليلات SDK المجهولة مفعّلة بواسطة SDK.', source:'توثيق SDK', license:'رخصة NPL-1.3'};
title.textContent = text.title;
content.innerHTML = `<div class="about-intro"><h3>${text.intro}</h3><p>${text.owner}</p></div><div class="about-section"><h4>${currentLang==='ar'?'التراخيص':currentLang==='id'?'Lisensi':'Licenses'}</h4>${text.licenses.map(x=>`<div class="license-item"><strong>${x[0]}</strong><p>${x[1]}</p></div>`).join('')}<div class="license-item"><strong>${jamiAttribution.heading}</strong><p>${jamiAttribution.notice}</p><p class="license-source-links"><a href="https://github.com/yamanamr/quran-tafsir-jami-wajiz" target="_blank" rel="noopener noreferrer">${jamiAttribution.source}</a><a href="https://creativecommons.org/licenses/by-nd/4.0/" target="_blank" rel="noopener noreferrer">${jamiAttribution.license}</a></p></div><div class="license-item"><strong>${quranLabAttribution.heading}</strong><p>${quranLabAttribution.notice}</p><p class="license-source-links"><a href="https://sdk.quranlab.ai/docs" target="_blank" rel="noopener noreferrer">${quranLabAttribution.source}</a><a href="https://github.com/Quran-Lab/tajweedformer-android/blob/4.0.5/README.md" target="_blank" rel="noopener noreferrer">${quranLabAttribution.license}</a></p></div></div><div class="about-section"><h4>${currentLang==='ar'?'البيانات':currentLang==='id'?'Data':'Data'}</h4><p>${text.data}</p><div class="license-item"><strong>${currentLang==='ar'?'التحفيظ':currentLang==='id'?'Tahfiz':'Tahfiz'}</strong><p>${tahfizText}</p></div><p>${text.deps}</p></div>`;
overlay.classList.add('active');
}

function closeModal(event) {
const overlay = document.getElementById('modalOverlay');
if (!overlay || (event && event.target !== overlay)) return;
overlay.classList.remove('active');
const title = document.getElementById('modalTitle');
const content = document.getElementById('modalContent');
if (title) title.textContent = '';
if (content) content.textContent = '';
}

async function clearAllData() {
if (!window.confirm(t('clear_confirm'))) return;
try {
await Promise.all(['pages','athkar','surahs','tafsir','ruqyah'].map(store => dbClear(store)));
localStorage.clear();
await window.__nativeStorageFlush?.();
bookmarks = [];
settings = {...defaultSettings};
lastRead = null;
notes = [];
athkarProgress = {};
ruqyahProgress = {};
ruqyahCounters = {};
readingPositions = {};
counterCount = 0;
counterPhrase = 'سبحان الله';
counterTarget = 33;
currentPage = 1;
currentTafsirSource = '';
focusMode = false;
activeRuqyahCategory = null;
localStorage.setItem('mq_settings', JSON.stringify(settings));
setLanguage('ar');
closeModal();
await window.__nativeStorageFlush?.();
showToast(t('data_cleared'));
} catch (e) {
console.error('Clear data error:', e);
showToast(t('download_error'));
}
}

// ==================== TAFSIR ====================
let tafsirLoadToken = 0;
let ayahTafsirToken = 0;
function initTafsirPage() {
const select = document.getElementById('tafsirSurahSelect');
if (!select) return;
select.innerHTML = `<option value="">${t('select_surah_tafsir')}</option>` +
surahs.map(s => `<option value="${s.n}">${s.n}. ${getSurahName(s)} (${s.v} ${t('ayah')})</option>`).join('');
const sourceSelect = document.getElementById('tafsirSource');
if (sourceSelect) {
const sources = tafsirSourcesByLang[currentLang] || tafsirSourcesByLang.ar;
sourceSelect.innerHTML = sources.length ? sources.map(s => `<option value="${s.id}" ${s.id===currentTafsirSource?'selected':''}>${s.name}</option>`).join('') : `<option value="">${currentLang === 'ar' ? 'تعذر تحميل مصدر التفسير العربي حاليًا' : currentLang === 'id' ? 'Sumber tafsir Indonesia sedang tidak tersedia' : 'The selected tafsir source is temporarily unavailable'}</option>`;
}
const content = document.getElementById('tafsirContent');
if (content && !content.dataset.referenceHandlers) {
const activateReference = link => {
const surahNumber = Number(link.dataset.refSurah);
const ayahNumber = Number(link.dataset.refAyah);
if (Number.isSafeInteger(surahNumber) && Number.isSafeInteger(ayahNumber)) showAyahTafsir(surahNumber, ayahNumber);
};
content.addEventListener('click', event => {
const target = event.target instanceof Element ? event.target : null;
const link = target?.closest('a.qref-link[data-ref-surah][data-ref-ayah]');
if (!link || !content.contains(link)) return;
event.preventDefault();
activateReference(link);
});
content.addEventListener('keydown', event => {
if (event.key !== 'Enter' && event.key !== ' ') return;
const target = event.target instanceof Element ? event.target : null;
const link = target?.closest('a.qref-link[data-ref-surah][data-ref-ayah]');
if (!link || !content.contains(link)) return;
event.preventDefault();
activateReference(link);
});
content.dataset.referenceHandlers = 'ready';
}
}

function changeTafsirSource() {
const sourceSelect = document.getElementById('tafsirSource');
if(!sourceSelect) return;
currentTafsirSource = sourceSelect.value;
localStorage.setItem('mq_tafsirSource', currentTafsirSource);
const surahNum = document.getElementById('tafsirSurahSelect')?.value;
if (surahNum) loadTafsirSurah();
const sources = tafsirSourcesByLang[currentLang] || tafsirSourcesByLang.ar;
const sourceName = sources.find(t=>t.id===currentTafsirSource)?.name || currentTafsirSource;
showToast(t('tafsir_changed') + sourceName);
}

async function loadTafsirSurah() {
const surahSelect = document.getElementById('tafsirSurahSelect');
const content = document.getElementById('tafsirContent');
if(!surahSelect || !content) return;
const surahNum = surahSelect.value;
if (!surahNum) return;
const requestToken = ++tafsirLoadToken;
const requestSource = currentTafsirSource;
const requestLang = currentLang;
const availableSources = tafsirSourcesByLang[requestLang] || [];
if (!requestSource || !availableSources.some(source => source.id === requestSource)) {
content.innerHTML = `<div class="empty-state"><div class="empty-state-icon">ℹ️</div><div class="empty-state-title">${t('tafsir_load_error')}</div><div class="empty-state-desc">${requestLang === 'ar' ? 'تعذر تحميل التفسير العربي من Tafsir Center حاليًا.' : requestLang === 'id' ? 'Tafsir Arab dari Tafsir Center sedang tidak tersedia.' : 'The selected tafsir source is temporarily unavailable.'}</div></div>`;
return;
}
saveReadingPosition('tafsir', {surahNum: parseInt(surahNum), source: requestSource});
const surah = surahs.find(s => s.n === parseInt(surahNum));
const sources = tafsirSourcesByLang[requestLang] || tafsirSourcesByLang.ar;
const sourceName = sources.find(t=>t.id===requestSource)?.name || requestSource;
content.innerHTML = `<div class="loading"><div class="spinner"></div><div class="loading-text">${t('loading')} ${t('surah_with_name')}${escapeHtml(getSurahName(surah||surahs[0]))} - ${escapeHtml(sourceName)}...</div></div>`;
try {
let tafsirData = null;const cacheKey = `tafsir_${requestSource}_${surahNum}`;
if (db) {
tafsirData = await dbGet('tafsir', cacheKey);
if (!isUsableTafsirCache(tafsirData, requestSource, surahNum)) tafsirData = null;
}
if (!tafsirData && isOnline) {
if (requestToken !== tafsirLoadToken || requestLang !== currentLang || requestSource !== currentTafsirSource) return;
const ayahs = await fetchTafsirSurahData(surahNum, requestSource, requestLang);
if (Array.isArray(ayahs) && ayahs.length) {
tafsirData = {
key: cacheKey,
surahNum: parseInt(surahNum),
source: requestSource,
ayahs,
surahMeta: ayahs.surahMeta || null,
timestamp: Date.now()
};
if (db) await dbPut('tafsir', tafsirData);
}
}
if (requestToken !== tafsirLoadToken || requestLang !== currentLang || requestSource !== currentTafsirSource) return;
if (tafsirData?.ayahs) {
renderTafsir(tafsirData);
} else {
content.innerHTML = `<div class="empty-state"><div class="empty-state-icon">⚠️</div><div class="empty-state-title">${t('tafsir_load_error')}</div><div class="empty-state-desc">${t('tafsir_load_error_desc')}</div></div>`;
}
} catch(e) {
if (requestToken !== tafsirLoadToken || requestLang !== currentLang || requestSource !== currentTafsirSource) return;
console.error('Tafsir error:', e);
content.innerHTML = `<div class="empty-state"><div class="empty-state-icon">❌</div><div class="empty-state-title">${t('load_fail')}</div><div class="empty-state-desc">${escapeHtml(e.message || t('retry'))}</div></div>`;
}
}

function renderTafsir(data) {
const surah = surahs.find(s => s.n === data.surahNum);
const content = document.getElementById('tafsirContent');
if(!content) return;
const sources = tafsirSourcesByLang[currentLang] || tafsirSourcesByLang.ar;
const sourceName = sources.find(t => t.id === data.source)?.name || data.source;
const surahMeta = data.surahMeta;
const isLTR = currentLang !== 'ar';
let html = `
<div class="tafsir-header">
<h3>📖 ${t('surah_with_name')}${escapeHtml(getSurahName(surah||surahs[0]))}</h3>
<div class="meta">${escapeHtml(sourceName)} • ${surah?.v || 0} ${t('ayah')} • ${surah?.type==='makki'?t('makki'):t('madani')}</div>
</div>${surahMeta ? `<div class="tafsir-surah-meta"><strong>${escapeHtml(surahMeta.meta_text || '')}</strong><div>${surahMeta.content_html ? renderTrustedTafsirHtml(surahMeta.content_html) : escapeHtml(surahMeta.content_text || '')}</div></div>` : ''}`;
data.ayahs.forEach(ayah => {
const tafsirText = ayah.tafsir || ayah.text || t('no_tafsir');
const tafsirMarkup = ayah.tafsirHtml ? renderTrustedTafsirHtml(ayah.tafsirHtml) : escapeHtml(tafsirText).replace(/\n/g, '<br>');
html += `<div class="tafsir-ayah-card">
<div class="tafsir-ayah-header" onclick="this.nextElementSibling.classList.toggle('open');this.querySelector('.toggle-icon').textContent=this.nextElementSibling.classList.contains('open')?'▲':'▼'"><div style="flex:1">
<div style="display:flex;align-items:center;gap:8px;flex-wrap:wrap;margin-bottom:8px">
<span class="tafsir-ayah-num">${t('ayah_word')} ${ayah.numberInSurah}</span>
${ayah.sajdah ? `<span class="tafsir-badge">${t('sajdah')}</span>` : ''}
</div>
<div class="tafsir-ayah-text${isLTR?' ltr':''}">${escapeHtml(ayah.text)}</div></div>
<span class="toggle-icon" style="font-size:18px;color:var(--txm);transition:transform 0.2s">▼</span>
</div>
<div class="tafsir-ayah-body open">
<div class="tafsir-ayah-tafsir">${tafsirMarkup}</div>
<div class="tafsir-ayah-source">${t('source')}: ${escapeHtml(sourceName)}</div>
</div>
</div>`;
});
content.innerHTML = html;
}

async function showAyahTafsir(surahNum, ayahNum) {
const overlay = document.getElementById('modalOverlay');
const title = document.getElementById('modalTitle');
const content = document.getElementById('modalContent');
if(!overlay || !title || !content) return;
const surah = surahs.find(s => s.n === Number(surahNum));
const requestToken = ++ayahTafsirToken;
const requestLang = currentLang;
title.textContent = `${t('open_tafsir')}: ${getSurahName(surah || surahs[0])} - ${t('ayah_word')} ${ayahNum}`;
content.innerHTML = `<div class="loading"><div class="spinner"></div><div class="loading-text">${t('loading')}...</div></div>`;
overlay.classList.add('active');
const sources = tafsirSourcesByLang[requestLang] || tafsirSourcesByLang.ar;
const results = await Promise.all(sources.map(async source => {
  const cacheKey = `ayah_tafsir_${source.id}_${surahNum}_${ayahNum}`;
  let text = db ? (await dbGet('tafsir', cacheKey))?.text : null;
  // Full downloads are stored per surah. Reuse that record when the modal
  // opens an ayah, so downloaded tafsir works without an internet connection.
  if (!text && db) {
    const surahCache = await dbGet('tafsir', `tafsir_${source.id}_${surahNum}`);
    const cachedAyah = surahCache?.ayahs?.find(item => Number(item.numberInSurah) === Number(ayahNum));
    text = cachedAyah?.tafsir || cachedAyah?.text || '';
  }
  if (!text && isOnline) {
    try {
      text = await fetchTafsirAyahText(surahNum, ayahNum, source.id, requestLang);
      if (text && db) await dbPut('tafsir', {key: cacheKey, text, source: source.id, surahNum, ayahNum, timestamp: Date.now()});
    } catch(e) { text = ''; }
  }
  return {name: source.name, text: text || t('no_tafsir_ayah')};
}));
if (requestToken !== ayahTafsirToken || requestLang !== currentLang) return;
let englishVerse = '';
content.innerHTML = englishVerse + results.map(r => `<section style="padding:12px 0;border-bottom:1px solid var(--bd)"><h4 style="color:var(--p);margin-bottom:6px">${escapeHtml(r.name)}</h4><p style="line-height:1.9;color:var(--tx2);white-space:pre-wrap">${escapeHtml(r.text)}</p></section>`).join('');
saveReadingPosition('tafsir', {surahNum: Number(surahNum), ayahNum: Number(ayahNum), source: currentTafsirSource});
}
let tafsirSearchToken = 0;
async function searchTafsir(query) {
const searchToken = ++tafsirSearchToken;
query = String(query || '').trim();
if (query.length < 3) {
const content = document.getElementById('tafsirContent');
if(content) content.innerHTML = '';
return;
}
clearTimeout(tafsirSearchTimeout);
tafsirSearchTimeout = setTimeout(async () => {
const content = document.getElementById('tafsirContent');
if(!content) return;
content.innerHTML = `<div class="loading"><div class="spinner"></div><div class="loading-text">${t('search_tafsir_for')}${escapeHtml(query)}"...</div></div>`;
try {
let matches;
try {
const rows = await loadQuranSearchDataset(currentLang);
matches = rows.filter(row => row.text.toLocaleLowerCase().includes(query.toLocaleLowerCase())).slice(0, 10).map(row => ({surah:{number:row.surah}, numberInSurah:row.ayah, text:row.text}));
} catch (repositoryError) { throw repositoryError; }
if (searchToken !== tafsirSearchToken) return;
if (matches.length > 0) {
let html = `<div style="margin-bottom:16px;padding:12px;background:var(--bgc);border-radius:var(--rs);border:1px solid var(--bd);font-size:13px;color:var(--tx2)">
🔍 ${t('results_found')}: <strong>${matches.length}</strong> ${t('result')} ${t('about_word')} "<strong>${escapeHtml(query)}</strong>"
</div>`;
const grouped = {};
matches.forEach(m => {
if (!grouped[m.surah.number]) grouped[m.surah.number] = [];
grouped[m.surah.number].push(m);
});
for (const [sNum, matches] of Object.entries(grouped)) {
const surah = surahs.find(s => s.n === parseInt(sNum));
html += `<div style="margin-bottom:24px">
<h4 style="font-family:var(--qf);color:var(--p);margin-bottom:12px;font-size:19px;border-bottom:2px solid var(--ac);padding-bottom:8px">
📖 ${t('surah_with_name')}${escapeHtml(getSurahName(surah||surahs[0]))}
</h4>`;
const tafsirResults = await Promise.all(matches.map(async m => {
let tafsirText = t('no_tafsir_ayah');
if (isOnline) {try { tafsirText = await fetchTafsirAyahText(m.surah.number, m.numberInSurah, currentTafsirSource, currentLang) || tafsirText; } catch(e) { /* Keep the search result usable if a Tafsir source is unavailable. */ }}
return {m, tafsirText};
}));
if (searchToken !== tafsirSearchToken) return;
for (const {m, tafsirText} of tafsirResults) {
const hl = highlightHtml(tafsirText, query, 'tafsir-search-highlight');
html += `
<div class="search-result-item" onclick="document.getElementById('tafsirSurahSelect').value='${sNum}';loadTafsirSurah();window.scrollTo({top:0,behavior:'smooth'})" style="margin-bottom:10px">
<div style="display:flex;align-items:center;gap:8px;margin-bottom:6px">
<span class="tafsir-ayah-num">${t('ayah_word')} ${m.numberInSurah}</span>
</div>
<div style="font-family:var(--qf);font-size:17px;margin-bottom:10px;line-height:2">${escapeHtml(m.text)}</div>
<div style="font-size:14px;color:var(--tx2);text-align:justify;line-height:1.8">${hl || `<span style="color:var(--txm)">${t('no_text')}</span>`}</div>
</div>`;
}
html += `</div>`;
}
content.innerHTML = html;
} else {
content.innerHTML = `<div class="empty-state"><div class="empty-state-icon">🔍</div><div class="empty-state-title">${t('no_results')}</div><div class="empty-state-desc">${t('try_different_words')} ${t('try_different_tafsir')}</div></div>`;
}
} catch(e) {
if (searchToken !== tafsirSearchToken) return;
content.innerHTML = `<div class="empty-state"><div class="empty-state-icon">⚠️</div><div class="empty-state-title">${t('search_error')}</div><div class="empty-state-desc">${escapeHtml(e.message || t('check_internet'))}</div></div>`;
}
}, 500);
}

async function startTafsirDownload() {
const btn = document.getElementById('downloadTafsirBtn');
const progress = document.getElementById('tafsirDownloadProgress');
const fill = document.getElementById('tafsirProgressFill');
const text = document.getElementById('tafsirProgressText');
const status = document.getElementById('tafsirDownloadStatus');
if(!btn || !progress || !fill || !text || !status) return;
const availableSources = tafsirSourcesByLang[currentLang] || [];
if (!currentTafsirSource || !availableSources.some(source => source.id === currentTafsirSource)) { showToast(t('tafsir_load_error')); return; }
btn.disabled = true;
btn.textContent = t('downloading');
progress.style.display = 'block';
status.classList.remove('active');
let downloaded = 0;
const totalSurahs = 114;
try {
if (!db) {
text.textContent = t('no_support_storage');
btn.disabled = false;
btn.textContent = t('download_full_tafsir');
showToast(t('no_support_storage'));return;
}
for (let i = 1; i <= 114; i++) {
const cacheKey = `tafsir_${currentTafsirSource}_${i}`;
const cached = await dbGet('tafsir', cacheKey);
if (isUsableTafsirCache(cached, currentTafsirSource, i)) {downloaded++;
updateTafsirProgress(downloaded, totalSurahs, fill, text);
continue;
}
if (!isOnline) {
text.textContent = t('no_internet');
btn.disabled = false;
btn.textContent = t('download_full_tafsir');
showToast(t('check_internet_try'));
return;
}
try {
const ayahs = await fetchTafsirSurahData(i, currentTafsirSource, currentLang);
if (Array.isArray(ayahs) && ayahs.length) {
await dbPut('tafsir', {
schemaVersion: 2,
key: cacheKey,
surahNum: i,
source: currentTafsirSource,
ayahs,
surahMeta: ayahs.surahMeta || null,
timestamp: Date.now()
});
}
} catch(e) {
console.log(`${t('failed_surah')} ${i}`);
}
downloaded++;
updateTafsirProgress(downloaded, totalSurahs, fill, text);
if (downloaded % 10 === 0) {
await new Promise(resolve => setTimeout(resolve, 50));
}
}
localStorage.setItem('mq_tafsirDownloaded_' + currentTafsirSource, 'true');
fill.style.width = '100%';
text.textContent = t('download_complete');
const sources = tafsirSourcesByLang[currentLang] || tafsirSourcesByLang.ar;
const sourceName = sources.find(t=>t.id===currentTafsirSource)?.name || currentTafsirSource;
status.innerHTML = `🎉 <strong>${t('download_complete')} ${totalSurahs} ${t('surahs')}</strong> ${t('with_tafsir')} <strong>${sourceName}</strong><br>${t('tafsir_offline')}`;
status.classList.add('active');
btn.textContent = t('download_complete');
btn.style.background = 'var(--p)';
showToast(t('tafsir_download_success'));
} catch(e) {
console.error('Tafsir download error:', e);
text.textContent = t('download_error');btn.disabled = false;
btn.textContent = t('download_retry');
showToast(t('download_failed'));
}
}

function updateTafsirProgress(downloaded, total, fill, text) {
if(!fill || !text) return;
const pct = Math.round((downloaded / total) * 100);
fill.style.width = pct + '%';
text.textContent = `${t('downloading')} ${downloaded}/${total} (${pct}%)`;
}

function isTafsirDownloaded(source) {
return localStorage.getItem('mq_tafsirDownloaded_' + source) === 'true';
}

function updateTafsirDownloadStatus() {
const btn = document.getElementById('downloadTafsirBtn');
const status = document.getElementById('tafsirDownloadStatus');
if (!btn || !status) return;
if (isTafsirDownloaded(currentTafsirSource)) {
btn.textContent = t('download_complete');
btn.disabled = true;
btn.style.background = 'var(--p)';
status.innerHTML = t('tafsir_loaded');
status.classList.add('active');
} else {
btn.textContent = t('download_full_tafsir');
btn.disabled = false;
btn.style.background = '';
status.classList.remove('active');
}
}

// ==================== RUQYAH ====================
let activeRuqyahCategory = null;
function initRuqyahPage() {
const content = document.getElementById('ruqyahContent');
if(!content) return;
content.innerHTML = `
<div class="ruqyah-header">
<h3>${t('ruqyah_title')}</h3>
<div class="meta">${t('ruqyah_meta')}</div>
</div>
<div class="ruqyah-categories">
${Object.values(ruqyahData).map(cat => `
<div class="ruqyah-cat" onclick="openRuqyahCategory('${cat.id}')">
<div class="ruqyah-cat-icon">${cat.icon}</div>
<div class="ruqyah-cat-info">
<div class="ruqyah-cat-title">${getRuqyahCatTitle(cat)}</div><div class="ruqyah-cat-desc">${getRuqyahCatDesc(cat)}</div>
</div>
<span class="ruqyah-cat-count">${getRuqyahDoneCount(cat.id)}/${cat.items.length}</span>
</div>
`).join('')}
</div>
`;
}

function getRuqyahDoneCount(catId) {if(!ruqyahProgress[catId]) return 0;
return ruqyahProgress[catId].filter(d => d).filter(Boolean).length;
}

function openRuqyahCategory(catId) {
const cat = ruqyahData[catId];
if(!cat) return;
activeRuqyahCategory = catId;
saveReadingPosition('ruqyah', {catId});
document.querySelectorAll('.page').forEach(p => p.classList.remove('active'));
const ruqyahPage = document.getElementById('ruqyahPage');
if(ruqyahPage) ruqyahPage.classList.add('active');
const content = document.getElementById('ruqyahContent');
if(!content) return;
const progress = ruqyahProgress[catId] || new Array(cat.items.length).fill(false);
const isLTR = currentLang !== 'ar';
content.innerHTML = `
<div class="ruqyah-header" style="background:linear-gradient(135deg,${cat.color},#8b0000)">
<div style="display:flex;align-items:center;gap:10px;margin-bottom:8px"><button class="reader-back" onclick="showRuqyahList()" aria-label="${currentLang==='ar'?'العودة إلى قائمة الرقية':currentLang==='id'?'Kembali ke daftar ruqyah':'Back to ruqyah list'}">${currentLang==='ar'?'→':'←'}</button><h3 style="flex:1;margin:0">${cat.icon} ${getRuqyahCatTitle(cat)}</h3></div>
<div class="meta">${getRuqyahCatDesc(cat)} • ${cat.items.length} ${t('ruqyah')}</div>
</div>
<div class="ruqyah-reader">
${cat.items.map((item, i) => {
const counter = ruqyahCounters[`${catId}_${item.id}`] || 0;
return `
<div class="ruqyah-card">
<div class="ruqyah-card-header" onclick="toggleRuqyahCard(this)">
<div>
<div class="ruqyah-card-title">${getRuqyahTitle(item)}</div>
<div class="ruqyah-card-ref">${item.ref}</div>
</div>
<div class="ruqyah-card-actions">

<span style="font-size:18px;color:var(--txm)">▼</span>
</div>
</div>
<div class="ruqyah-card-body ${i < 2 ? 'open' : ''}">
<div class="ruqyah-text${isLTR?' ltr':''}">${getRuqyahText(item)}</div>
<div class="ruqyah-meta">
<div class="ruqyah-repeat-ct">
<button class="ruqyah-repeat-btn" onclick="event.stopPropagation();decreaseRuqyahCount('${catId}', '${item.id}')">−</button>
<span class="ruqyah-repeat-count" id="count_${catId}_${item.id}">${counter}</span>
<button class="ruqyah-repeat-btn" onclick="event.stopPropagation();increaseRuqyahCount('${catId}', '${item.id}')">+</button><span style="font-size:11px;color:var(--txm);margin-right:4px">${item.repeat > 0 ? `${t('required_repeat')}: ${item.repeat}x` : t('no_fixed_repeat')}</span>
</div>
<div style="display:flex;align-items:center;gap:8px">
<button class="ruqyah-done-btn ${progress[i] ? 'done' : ''}" onclick="event.stopPropagation();toggleRuqyahDone('${catId}', ${i}, this)">
${progress[i] ? t('done') : t('not_read_short')}
</button>
</div>
</div>
${item.repeat > 0 && counter >= item.repeat ? `<div style="margin-top:8px;font-size:11px;color:#27ae60;font-weight:600">${t('completed_repeat')}</div>` : ''}
</div></div>
`}).join('')}
</div>
`;
}

function toggleRuqyahCard(header) {
const body = header.nextElementSibling;
if(!body) return;
body.classList.toggle('open');
const span = header.querySelector('.ruqyah-card-actions span');
if(span) span.textContent = body.classList.contains('open') ? '▲' : '▼';
}

function toggleRuqyahDone(catId, itemIdx, btn) {
if(!ruqyahProgress[catId]) ruqyahProgress[catId] = new Array(ruqyahData[catId].items.length).fill(false);
ruqyahProgress[catId][itemIdx] = !ruqyahProgress[catId][itemIdx];
localStorage.setItem('mq_ruqyahProgress', JSON.stringify(ruqyahProgress));
if(btn) {
btn.textContent = ruqyahProgress[catId][itemIdx] ? t('done') : t('not_read_short');
btn.classList.toggle('done');
}
initRuqyahPage();
showToast(ruqyahProgress[catId][itemIdx] ? t('done_short') : t('cancelled'));
}

function increaseRuqyahCount(catId, itemId) {
const key = `${catId}_${itemId}`;
ruqyahCounters[key] = (ruqyahCounters[key] || 0) + 1;
localStorage.setItem('mq_ruqyahCounters', JSON.stringify(ruqyahCounters));
const el = document.getElementById(`count_${key}`);
if(el) el.textContent = ruqyahCounters[key];
const item = ruqyahData[catId].items.find(i => i.id === itemId);
if(item && item.repeat > 0 && ruqyahCounters[key] === item.repeat) {
if(navigator.vibrate) navigator.vibrate([100,50,100]);
showToast(t('completed_repeat'));
}
if(navigator.vibrate) navigator.vibrate(20);
}

function decreaseRuqyahCount(catId, itemId) {const key = `${catId}_${itemId}`;
if(ruqyahCounters[key] > 0) {
ruqyahCounters[key]--;
localStorage.setItem('mq_ruqyahCounters', JSON.stringify(ruqyahCounters));
const el = document.getElementById(`count_${key}`);
if(el) el.textContent = ruqyahCounters[key];
}
}

async function searchRuqyah(query) {
if(query.length < 3) {
const content = document.getElementById('ruqyahContent');
if(content) initRuqyahPage();
return;
}
clearTimeout(ruqyahSearchTimeout);
ruqyahSearchTimeout = setTimeout(() => {
const content = document.getElementById('ruqyahContent');
if(!content) return;
let results = [];
Object.entries(ruqyahData).forEach(([catKey, cat]) => {
cat.items.forEach(item => {
const text = getRuqyahText(item);
const title = getRuqyahTitle(item);
if(text.includes(query) || title.includes(query) || item.ref.includes(query)) {
results.push({
category: getRuqyahCatTitle(cat),
categoryIcon: cat.icon,
categoryColor: cat.color,
item: item,
catId: catKey
});
}
});});
if(results.length > 0) {
let html = `<div style="margin-bottom:16px;padding:12px;background:var(--bgc);border-radius:var(--rs);border:1px solid var(--bd);font-size:13px;color:var(--tx2)">
🔍 ${t('results_found')}: <strong>${results.length}</strong> ${t('result')} ${t('about_word')} "<strong>${escapeHtml(query)}</strong>"
</div>`;
results.forEach(r => {
const hl = highlightHtml(getRuqyahText(r.item), query, 'ruqyah-highlight');
const counter = ruqyahCounters[`${r.catId}_${r.item.id}`] || 0;
html += `
<div class="ruqyah-search-item" onclick="openRuqyahCategory('${r.catId}')">
<div class="ruqyah-search-category">${r.categoryIcon} ${r.category}</div>
<div style="font-weight:600;color:var(--p);margin-bottom:4px">${getRuqyahTitle(r.item)}</div>
<div class="ruqyah-search-text">${hl}</div>
<div style="margin-top:8px;font-size:11px;color:var(--txm);display:flex;align-items:center;gap:8px"><span>${r.item.ref}</span>
<span>•</span>
<span>${t('repeat')}: ${r.item.repeat > 0 ? `${counter}/${r.item.repeat}` : counter}</span>
</div>
</div>`;
});
content.innerHTML = html;
} else {
content.innerHTML = `<div class="empty-state"><div class="empty-state-icon">🔍</div><div class="empty-state-title">${t('no_results')}</div><div class="empty-state-desc">${t('try_different_words')}</div></div>`;
}
}, 400);
}

async function startRuqyahDownload() {
const btn = document.getElementById('downloadRuqyahBtn');
const progress = document.getElementById('ruqyahDownloadProgress');
const fill = document.getElementById('ruqyahProgressFill');
const text = document.getElementById('ruqyahProgressText');
const status = document.getElementById('ruqyahDownloadStatus');
if(!btn || !progress || !fill || !text || !status) return;
btn.disabled = true;
btn.textContent = t('downloading');
progress.style.display = 'block';
status.classList.remove('active');
let downloaded = 0;
const totalItems = Object.values(ruqyahData).reduce((sum, cat) => sum + cat.items.length, 0);
try {
if(!db) {
text.textContent = t('no_support_storage');
btn.disabled = false;
btn.textContent = t('download_full_ruqyah');
showToast(t('no_support_storage_simple'));
return;
}
await dbPut('ruqyah', {
key: 'all_' + currentLang,
data: ruqyahData,timestamp: Date.now()
});
downloaded = totalItems;
fill.style.width = '100%';
text.textContent = t('download_complete');
status.innerHTML = `🎉 <strong>${t('download_complete')} ${totalItems} ${t('ruqyah_items_loaded')}</strong> ${t('ruqyah_categories_loaded')} ${Object.keys(ruqyahData).length}<br>${t('ruqyah_offline')}`;
status.classList.add('active');
btn.textContent = t('download_complete');
btn.style.background = '#8b0000';
localStorage.setItem('mq_ruqyahDownloaded', 'true');
showToast(t('ruqyah_download_success'));
} catch(e) {
console.error('Ruqyah download error:', e);
text.textContent = t('download_error');
btn.disabled = false;
btn.textContent = t('download_retry');
showToast(t('download_failed_short'));
}
}

function updateRuqyahDownloadStatus() {
const btn = document.getElementById('downloadRuqyahBtn');
const status = document.getElementById('ruqyahDownloadStatus');
if(!btn || !status) return;
if(localStorage.getItem('mq_ruqyahDownloaded') === 'true') {
btn.textContent = t('download_complete');
btn.disabled = true;
btn.style.background = '#8b0000';
status.innerHTML = t('ruqyah_loaded');
status.classList.add('active');
} else {
btn.textContent = t('download_full_ruqyah');
btn.disabled = false;
btn.style.background = '';
status.classList.remove('active');
}
}

function resetRuqyahProgress() {
ruqyahProgress = {};
ruqyahCounters = {};
localStorage.setItem('mq_ruqyahProgress', '{}');
localStorage.setItem('mq_ruqyahCounters', '{}');
showToast(t('ruqyah_reset_done'));
initRuqyahPage();
}


// ==================== NOTES ====================
function renderNotes(){
 const list=document.getElementById('notesList'); if(!list)return;
 if(!notes.length){list.innerHTML=`<div class="empty-state"><div class="empty-state-icon">📝</div><div class="empty-state-title">${t('no_notes')}</div><div class="empty-state-desc">${t('add_first_note')}</div></div>`;return;}
 list.innerHTML=notes.map(n=>`<article class="note-card"><h4>${escapeHtml(n.title||t('note_title_default'))}</h4><p>${escapeHtml(n.body||'')}</p><div class="note-actions"><small>${new Date(n.updatedAt || Date.now()).toLocaleString(currentLang==='ar'?'ar':currentLang==='id'?'id-ID':'en')}</small><button class="delete" data-note-delete="${escapeHtml(n.id)}">${t('delete_note')}</button></div></article>`).join('');
 list.querySelectorAll('[data-note-delete]').forEach(button=>button.addEventListener('click',()=>deleteNote(button.dataset.noteDelete)));
}
function escapeHtml(v){return String(v ?? '').replace(/[&<>"']/g,c=>({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c]));}
function escapeRegExp(v){return String(v).replace(/[.*+?^${}()|[\]\\]/g,'\\$&');}
function highlightHtml(text, query, className){const safe=escapeHtml(text);const q=String(query||'').trim();return q ? safe.replace(new RegExp(`(${escapeRegExp(q)})`,'gi'), `<span class="${className}">$1</span>`) : safe;}
function saveNote(){const title=document.getElementById('noteTitle'),body=document.getElementById('noteBody');if(!body||!body.value.trim())return showToast(t('note_required'));notes.unshift({id:(globalThis.crypto?.randomUUID?.() || String(Date.now())),title:title.value.trim()||t('note_title_default'),body:body.value.trim(),updatedAt:Date.now()});localStorage.setItem('mq_notes',JSON.stringify(notes));title.value='';body.value='';renderNotes();showToast(t('note_saved'));}
function deleteNote(id){notes=notes.filter(n=>n.id!==id);localStorage.setItem('mq_notes',JSON.stringify(notes));renderNotes();}

// ==================== START ====================
Object.defineProperty(window, 'db', { configurable:true, get:() => db });
window.surahs = surahs;
window.quranEditions = quranEditions;
window.getSurahName = getSurahName;
window.fetchQuranPageData = fetchQuranPageData;
window.dbGet = dbGet;
window.dbPut = dbPut;
window.addEventListener('load', async () => {
  try {
    await loadAppLayout();
    await loadAppSections();
    await init();
    setupReaderSwipe();
  } catch (error) {
    console.error('Application sections failed to load:', error);
    const mount = document.getElementById('appSections');
    if (mount) mount.innerHTML = '<div class="empty-state"><div class="empty-state-title">تعذر تحميل واجهة التطبيق</div><div class="empty-state-desc">تحقق من ملفات التطبيق ثم أعد فتحه.</div></div>';
  }
});
