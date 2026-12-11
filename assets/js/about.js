/* «عن التطبيق» — مرتّب في تبويبات بدل صفحة طويلة واحدة:
 * نبذة · المصادر · الشروط (ومنها شروط مونتاج) · التراخيص · الخصوصية.
 * showAbout('montage') يفتح تبويب الشروط عند قسم مونتاج مباشرة.
 */
(function () {
  'use strict';
  const REPO = 'https://github.com/Abdullah-Qatan-AQ/al-moshaf-';
  const DATA_REPO = 'https://github.com/Abdullah-Qatan-AQ/al-moshaf-data';
  const doc = name => `${REPO}/blob/main/${name}`;
  const TABS = ['about', 'sources', 'terms', 'licenses', 'privacy'];

  const A = {
    ar: {
      title: 'عن التطبيق',
      tabs: {about: 'نبذة', sources: 'المصادر', terms: 'الشروط', licenses: 'التراخيص', privacy: 'الخصوصية'},
      aboutH: 'المصحف الإلكتروني',
      aboutP: ['مصحف إلكتروني يعمل دون اتصال، مع التفسير والترجمات والأذكار والرقية الشرعية واستوديو «مونتاج» لصناعة مقاطع قرآنية قصيرة.',
        'كود التطبيق مرخّص MIT © 2026 Abdullah Qatan. تُحفظ نصوص القرآن والتفسير والتلاوات بشروط مصادرها المذكورة في تبويبَي «المصادر» و«التراخيص».'],
      linkLabels: {repo: 'مستودع التطبيق', data: 'مستودع البيانات', issues: 'الدعم والبلاغات'},
      sources: [
        ['نص القرآن العربي', 'من Tanzil Project (CC BY 3.0). يُعرض النص دون تغيير مع الإسناد، ويُقرأ من مستودع al-moshaf-data ثم يُخزَّن محليًا للعمل دون اتصال.'],
        ['الترجمات', 'ترجمة Pickthall الإنجليزية وترجمة Kemenag الإندونيسية من Tanzil، وتُعرض بشروط المصدر (الإسناد وعدم التعديل). تُعرض اللغة المختارة فقط.'],
        ['التفسير', 'التفسير المختصر (عربي/إنجليزي) من مركز تفسير للدراسات القرآنية (CC BY 4.0)، والجامع الوجيز للشيخ الدكتور أيمن فاتح آل عامر (CC BY-ND 4.0) ويبقى بنصه العربي الأصلي عند اختيار لغة أخرى.'],
        ['الأذكار والأسماء والرقية', 'مواد أنشأها المشروع داخليًا تحت رخصة MIT.'],
        ['التلاوات', 'من Islamic Network عبر فهرس Al Quran Cloud، وتُنزَّل عند طلبك فقط إلى مساحة التطبيق الخاصة. حقوقها للقرّاء أو أصحاب الحقوق وليست رخصة مفتوحة.'],
        ['مونتاج', 'يقرأ الاستوديو الآيات والترجمات والتفسير من المسار نفسه الذي يستخدمه قارئ المصحف: ملفاتك المحفوظة على الجهاز أولًا، ثم مستودع al-moshaf-data، ثم نسخته على jsDelivr.']
      ],
      termsGeneralH: 'شروط الاستخدام العامة',
      termsGeneral: [
        ['الترخيص والشراء', 'شراء التطبيق من Google Play يمنحك حق تثبيته واستخدامه وفق شروط Google Play وهذه الشروط، ولا ينقل إليك ملكية الكود أو المحتوى. كود المشروع مرخّص MIT، ولا يغيّر ذلك شروط المحتوى الخارجي أو رخص الخطوط والمكتبات.'],
        ['المحتوى ومصادره', 'يجب أن يبقى نص القرآن مطابقًا للمصدر، وتبقى الإسنادات والروابط وإشعارات الرخص ظاهرة. السماح بتوزيع التطبيق تجاريًا لا يجعل كل نص خارجي مرخّصًا MIT.'],
        ['الاستخدام المقبول', 'لا يجوز تحريف النصوص عمدًا، ولا إزالة الإسنادات، ولا الادعاء بأن المحتوى الخارجي من تأليف المطوّر، ولا استخراج خدمات الطرف الثالث بما يخالف شروطها.'],
        ['الضمان والمسؤولية', 'يُقدَّم التطبيق «كما هو». رغم العناية بالمصادر قد توجد أخطاء في المحتوى أو انقطاع في الخدمات الخارجية؛ يُرجى الرجوع إلى مصحف مطبوع ومراجع موثوقة في الأمور الشرعية المهمة.'],
        ['التحديثات والدعم', 'قد تتغير المصادر أو رخصها أو الخدمات الخارجية، وقد يتطلب ذلك تحديث التطبيق. للدعم استخدم GitHub Issues ولا ترسل أسرارًا أو بيانات دفع.']
      ],
      montageH: 'شروط قسم مونتاج',
      montage: [
        'المعالجة محلية: يُنتَج الفيديو على جهازك ولا يُرسَل إلى المطوّر ولا إلى أي خادم؛ الاتصال بالإنترنت يقتصر على جلب النصوص والترجمات والتلاوات عند الحاجة.',
        'نص القرآن والترجمات والتفسير المعروضة في الفيديو تأتي من مستودع al-moshaf-data نفسه (Tanzil CC BY 3.0، Tafsir Center CC BY 4.0)؛ يُعرض نص الآية دون تغيير ويبقى الإسناد.',
        'التلاوات تُنزَّل من Islamic Network CDN عند طلبك، وحقوقها للقرّاء أو أصحاب الحقوق وليست رخصة مفتوحة؛ الاستخدام شخصي أو تعليمي، وأي نشر عام أو تربّح يتطلب مراجعة الشروط الرسمية (alquran.cloud/terms-and-conditions) والحصول على إذن عند الحاجة.',
        'يجب أن يبقى اسم القارئ صحيحًا في الفيديو ووصفه؛ لا يجوز نسبة تسجيل إلى قارئ آخر.',
        'الصور والفيديوهات والشعارات التي تضيفها بنفسك مسؤوليتك وحقوقها عليك.',
        'ملفات الصوت المنزّلة للعمل دون إنترنت تبقى في مساحة التطبيق الخاصة، ويمكنك حذفها في أي وقت من شاشة التنزيلات؛ لا يجوز إعادة استضافتها أو توزيعها كمكتبة.',
        'لا يجوز استخدام الاستوديو لتحريف الآيات أو الإساءة إلى القرآن أو إلى القرّاء، أو لإزالة الإسناد.',
        'المؤثرات الصوتية الخلفية (مطر، رياح، أمواج، نهر) وصدى المسجد مولَّدة برمجيًا داخل التطبيق دون ملفات صوتية خارجية.',
        'الخطوط المدمجة مرخّصة SIL OFL 1.1، والمكتبات Apache-2.0؛ وتفاصيلها في تبويب «التراخيص» وفي مجلد LICENSES.'
      ],
      licensesLead: 'اضغط على أي بند لعرض تفاصيله. النصوص الكاملة للرخص في مجلد LICENSES بالمستودع.',
      licenses: [
        ['MIT — كود التطبيق وCapacitor', 'يسمح بالاستخدام والتعديل والتوزيع التجاري مع إبقاء إشعار حقوق النشر ونص الرخصة. إطار Capacitor وإضافاته مرخّصة MIT أيضًا.'],
        ['CC BY 3.0 — نص القرآن (Tanzil)', 'يجب إبقاء الإسناد والرابط وتوزيع النص دون تغيير.'],
        ['الترجمات (Tanzil)', 'Pickthall (الإنجليزية) وKemenag (الإندونيسية): تُعرض بشروط المصدر مع الإسناد وعدم التعديل.'],
        ['CC BY 4.0 — التفسير المختصر (Tafsir Center)', 'البيانات العربية والإنجليزية من مركز تفسير للدراسات القرآنية مع الإسناد والرابط وبيان التغييرات (إعادة تنسيق JSON). بعد التنزيل تُخزَّن في مساحة التطبيق الخاصة.'],
        ['SIL OFL 1.1 — الخطوط', 'Amiri وNoto Naskh Arabic وHarmattan (واجهة التطبيق)، وAmiri وCairo وReem Kufi وScheherazade New (استوديو مونتاج). تُستخدم كما هي دون بيعها منفردة.'],
        ['Apache-2.0 — مكتبات الاستوديو', 'AndroidX (Compose وActivity وLifecycle وNavigation وDataStore) وKotlin Coroutines وOkHttp وCoil. مكتبات AndroidX/Capacitor Android وفق إشعارات الحزمة المولَّدة.'],
        ['التلاوات (Islamic Network)', 'ليست رخصة مفتوحة: الحقوق للقرّاء أو أصحاب الحقوق. لا تُضمَّن الملفات في المستودع أو في APK، ولا يجوز إعادة استضافتها.'],
        ['خلفيات الاستوديو والمؤثرات', 'أربع صور خلفية مرفقة مع مصدر الاستوديو (صحراء الفجر، زخرفة إسلامية، مسجد ليلي، جبال الضباب) وتُستخدم ضمن التطبيق؛ والمؤثرات الصوتية الخلفية مولَّدة برمجيًا دون ملفات صوتية.']
      ],
      jami: {heading: 'إسناد الجامع الوجيز', notice: 'المؤلف: الشيخ الدكتور أيمن فاتح آل عامر. ألفاظ المصدر محفوظة؛ تُنقّى علامات HTML لأمان العرض وتُقسّم الملفات حسب السورة للنقل.', source: 'المصدر الأصلي', license: 'رخصة CC BY-ND 4.0'},
      docsH: 'الوثائق الكاملة',
      docs: [['THIRD_PARTY_NOTICES.md', 'إشعارات الطرف الثالث'], ['LICENSES', 'نصوص الرخص'], ['TERMS_OF_USE.md', 'شروط الاستخدام'], ['PRIVACY_POLICY.md', 'سياسة الخصوصية'], ['QURAN_AUDIO.md', 'شروط التلاوات']],
      privacy: [
        ['لا حساب ولا تتبّع', 'لا يوجد تسجيل دخول ولا إعلانات ولا تحليلات. لا يطلب التطبيق الاسم أو البريد أو الموقع أو جهات الاتصال أو الكاميرا أو الميكروفون.'],
        ['ما يُحفظ على جهازك', 'الإعدادات والعلامات والملاحظات والعدّادات والمحتوى المنزَّل (الصفحات والتفاسير)، وتلاوات مونتاج والفيديوهات التي تنتجها. يبقى كل ذلك في مساحة التطبيق الخاصة.'],
        ['الاتصالات الخارجية', 'مستودع al-moshaf-data (raw.githubusercontent.com ونسخة jsDelivr) لجلب النصوص والتفاسير والترجمات؛ وخطوط Google Fonts لواجهة التطبيق؛ وAl Quran Cloud احتياطًا لنص الصفحة العربي وفهرس التلاوات؛ وIslamic Network CDN للتلاوات عند طلبك أو عند نقصها في مونتاج. تظهر لهذه الخدمات عناوين IP كأي اتصال إنترنت.'],
        ['مونتاج والخصوصية', 'يُنتَج الفيديو على جهازك ولا يُرفع. الصور والشعارات التي تختارها تُقرأ محليًا فقط، ولا تُشارك إلا بإجراء منك عبر قائمة المشاركة في أندرويد.'],
        ['الحذف', 'من الإعدادات ← مسح البيانات تُحذف بيانات التطبيق، ومن شاشة التنزيلات تحذف تلاوات مونتاج، وإزالة التطبيق تحذف كل شيء ضمن حدود النظام.']
      ]
    },
    en: {
      title: 'About the app',
      tabs: {about: 'About', sources: 'Sources', terms: 'Terms', licenses: 'Licences', privacy: 'Privacy'},
      aboutH: 'Al-Moshaf digital Quran',
      aboutP: ['An offline Quran app with tafsir, translations, athkar, ruqyah and the “Montage” studio for making short Quran videos.',
        'Application code is MIT © 2026 Abdullah Qatan. Quran text, tafsir and recitations keep the terms of their sources, listed under “Sources” and “Licences”.'],
      linkLabels: {repo: 'App repository', data: 'Data repository', issues: 'Support & issues'},
      sources: [
        ['Arabic Quran text', 'From the Tanzil Project (CC BY 3.0). The text is shown unchanged with attribution, read from the al-moshaf-data repository and cached locally for offline use.'],
        ['Translations', 'Pickthall (English) and Kemenag (Indonesian) from Tanzil, shown under the source terms (attribution, no modification). Only the selected language is displayed.'],
        ['Tafsir', 'Al-Mukhtasar tafsir (Arabic/English) from Tafsir Center for Quranic Studies (CC BY 4.0), and Al-Jami Al-Wajiz by Sheikh Dr. Ayman Fath Al-Amer (CC BY-ND 4.0), kept in its original Arabic when another language is selected.'],
        ['Athkar, Names and Ruqyah', 'Material created by the project, under the MIT licence.'],
        ['Recitations', 'From Islamic Network via the Al Quran Cloud index, downloaded only when you ask, into private app storage. Rights belong to the reciters or rightsholders; this is not an open licence.'],
        ['Montage', 'The studio reads ayahs, translations and tafsir from the same path as the Mushaf reader: your on-device saved files first, then the al-moshaf-data repository, then its jsDelivr mirror.']
      ],
      termsGeneralH: 'General terms of use',
      termsGeneral: [
        ['Licence and purchase', 'Buying the app on Google Play lets you install and use it under Google Play’s terms and these terms; it does not transfer ownership of the code or content. The project code is MIT, which does not change the terms of external content or font/library licences.'],
        ['Content and sources', 'The Quran text must stay identical to its source, and attributions, links and licence notices must remain visible. Permission to distribute the app commercially does not make every external text MIT.'],
        ['Acceptable use', 'Do not deliberately distort the texts, remove attributions, claim external content as the developer’s own, or extract third-party services in breach of their terms.'],
        ['Warranty and liability', 'The app is provided “as is”. Despite care with the sources, content may contain errors or external services may be unavailable; consult a printed Mushaf and trusted references for important religious matters.'],
        ['Updates and support', 'Sources, their licences or external services may change and may require an app update. For support use GitHub Issues; never post secrets or payment details.']
      ],
      montageH: 'Montage terms',
      montage: [
        'Processing is local: the video is produced on your device and is not sent to the developer or any server; internet access is limited to fetching texts, translations and recitations when needed.',
        'The Quran text, translations and tafsir shown in the video come from the al-moshaf-data repository itself (Tanzil CC BY 3.0, Tafsir Center CC BY 4.0); the ayah text is shown unchanged and attribution stays.',
        'Recitations are downloaded from the Islamic Network CDN when you ask. Their rights belong to the reciters or rightsholders and are not an open licence; use is personal or educational, and any public posting or monetisation requires reviewing the official terms (alquran.cloud/terms-and-conditions) and getting permission where needed.',
        'The reciter’s name must stay correct in the video and its description; a recording must never be attributed to another reciter.',
        'Images, videos and logos you add yourself are your responsibility and their rights are yours to clear.',
        'Audio files downloaded for offline use stay in the app’s private storage and you can delete them any time from the Downloads screen; they must not be re-hosted or distributed as a library.',
        'The studio must not be used to distort ayahs, insult the Quran or reciters, or strip attribution.',
        'Background sound effects (rain, wind, waves, river) and mosque reverb are generated in code inside the app, with no external audio files.',
        'Bundled fonts are SIL OFL 1.1 and libraries are Apache-2.0; details are under “Licences” and in the LICENSES folder.'
      ],
      licensesLead: 'Tap an item for details. Full licence texts are in the repository’s LICENSES folder.',
      licenses: [
        ['MIT — app code and Capacitor', 'Commercial use, modification and redistribution are allowed with the copyright notice and licence text. The Capacitor framework and plugins are MIT too.'],
        ['CC BY 3.0 — Quran text (Tanzil)', 'Keep the attribution and link, and distribute the text unchanged.'],
        ['Translations (Tanzil)', 'Pickthall (English) and Kemenag (Indonesian): shown under the source terms with attribution and without modification.'],
        ['CC BY 4.0 — Al-Mukhtasar tafsir (Tafsir Center)', 'Arabic and English data from Tafsir Center for Quranic Studies with attribution, link and change notice (JSON reformatting). After download it is stored in private app storage.'],
        ['SIL OFL 1.1 — fonts', 'Amiri, Noto Naskh Arabic and Harmattan (app interface); Amiri, Cairo, Reem Kufi and Scheherazade New (Montage studio). Used unmodified and never sold on their own.'],
        ['Apache-2.0 — studio libraries', 'AndroidX (Compose, Activity, Lifecycle, Navigation, DataStore), Kotlin Coroutines, OkHttp and Coil. AndroidX/Capacitor Android libraries follow the notices of the generated package.'],
        ['Recitations (Islamic Network)', 'Not an open licence: rights belong to the reciters or rightsholders. Files are not bundled in the repository or APK and must not be re-hosted.'],
        ['Studio backgrounds and effects', 'Four background images shipped with the studio source (desert dawn, Islamic geometry, night mosque, misty mountains) used inside the app; background sound effects are generated in code with no audio files.']
      ],
      jami: {heading: 'Al-Jami Al-Wajiz attribution', notice: 'Author: Sheikh Dr. Ayman Fath Al-Amer. The source wording is preserved; HTML is safely filtered and files are split by surah for delivery.', source: 'Upstream source', license: 'CC BY-ND 4.0 license'},
      docsH: 'Full documents',
      docs: [['THIRD_PARTY_NOTICES.md', 'Third-party notices'], ['LICENSES', 'Licence texts'], ['TERMS_OF_USE.md', 'Terms of use'], ['PRIVACY_POLICY.md', 'Privacy policy'], ['QURAN_AUDIO.md', 'Recitation terms']],
      privacy: [
        ['No account, no tracking', 'There is no sign-in, no ads and no analytics. The app does not ask for your name, email, location, contacts, camera or microphone.'],
        ['What is stored on your device', 'Settings, bookmarks, notes, counters, downloaded content (pages and tafsir), Montage recitations and the videos you make — all in private app storage.'],
        ['External connections', 'The al-moshaf-data repository (raw.githubusercontent.com and a jsDelivr mirror) for texts, tafsir and translations; Google Fonts for the interface fonts; Al Quran Cloud as a fallback for Arabic page text and as the recitation index; the Islamic Network CDN for recitations when you ask or when Montage lacks an ayah. These services see your IP address like any internet connection.'],
        ['Montage and privacy', 'Videos are produced on your device and not uploaded. Images and logos you pick are read locally and are shared only by your action through Android’s share sheet.'],
        ['Deletion', 'Settings → Clear data removes app data, the Downloads screen deletes Montage recitations, and uninstalling removes everything within system limits.']
      ]
    },
    id: {
      title: 'Tentang aplikasi',
      tabs: {about: 'Tentang', sources: 'Sumber', terms: 'Ketentuan', licenses: 'Lisensi', privacy: 'Privasi'},
      aboutH: 'Al-Moshaf Quran digital',
      aboutP: ['Aplikasi Al-Qur’an offline dengan tafsir, terjemahan, dzikir, ruqyah, dan studio “Montage” untuk membuat video pendek Al-Qur’an.',
        'Kode aplikasi berlisensi MIT © 2026 Abdullah Qatan. Teks Al-Qur’an, tafsir, dan tilawah mengikuti ketentuan sumbernya, tercantum di tab “Sumber” dan “Lisensi”.'],
      linkLabels: {repo: 'Repositori aplikasi', data: 'Repositori data', issues: 'Dukungan & laporan'},
      sources: [
        ['Teks Al-Qur’an Arab', 'Dari Tanzil Project (CC BY 3.0). Teks ditampilkan tanpa perubahan dengan atribusi, dibaca dari repositori al-moshaf-data lalu disimpan lokal untuk penggunaan offline.'],
        ['Terjemahan', 'Pickthall (Inggris) dan Kemenag (Indonesia) dari Tanzil, ditampilkan sesuai ketentuan sumber (atribusi, tanpa perubahan). Hanya bahasa yang dipilih yang ditampilkan.'],
        ['Tafsir', 'Tafsir Al-Mukhtasar (Arab/Inggris) dari Tafsir Center for Quranic Studies (CC BY 4.0), dan Al-Jami Al-Wajiz oleh Syekh Dr. Ayman Fath Al-Amer (CC BY-ND 4.0) yang tetap dalam teks Arab aslinya saat bahasa lain dipilih.'],
        ['Dzikir, Asmaul Husna, dan Ruqyah', 'Materi buatan proyek sendiri, berlisensi MIT.'],
        ['Tilawah', 'Dari Islamic Network melalui indeks Al Quran Cloud, diunduh hanya saat Anda meminta ke penyimpanan privat aplikasi. Hak milik qari atau pemegang hak; bukan lisensi terbuka.'],
        ['Montage', 'Studio membaca ayat, terjemahan, dan tafsir dari jalur yang sama dengan pembaca mushaf: berkas tersimpan di perangkat lebih dulu, lalu repositori al-moshaf-data, lalu cermin jsDelivr-nya.']
      ],
      termsGeneralH: 'Ketentuan penggunaan umum',
      termsGeneral: [
        ['Lisensi dan pembelian', 'Membeli aplikasi di Google Play memberi Anda hak memasang dan memakainya sesuai ketentuan Google Play dan ketentuan ini; kepemilikan kode atau konten tidak berpindah. Kode proyek berlisensi MIT, yang tidak mengubah ketentuan konten eksternal atau lisensi font/pustaka.'],
        ['Konten dan sumber', 'Teks Al-Qur’an harus tetap identik dengan sumbernya, dan atribusi, tautan, serta pemberitahuan lisensi harus tetap terlihat. Izin distribusi komersial aplikasi tidak menjadikan semua teks eksternal berlisensi MIT.'],
        ['Penggunaan yang dapat diterima', 'Dilarang sengaja mengubah teks, menghapus atribusi, mengklaim konten eksternal sebagai karya pengembang, atau mengekstrak layanan pihak ketiga yang melanggar ketentuannya.'],
        ['Jaminan dan tanggung jawab', 'Aplikasi disediakan “apa adanya”. Meski sumber dijaga dengan hati-hati, konten bisa mengandung kesalahan atau layanan eksternal bisa tidak tersedia; rujuk mushaf cetak dan referensi tepercaya untuk urusan agama yang penting.'],
        ['Pembaruan dan dukungan', 'Sumber, lisensinya, atau layanan eksternal dapat berubah dan mungkin memerlukan pembaruan aplikasi. Untuk dukungan gunakan GitHub Issues; jangan kirim rahasia atau data pembayaran.']
      ],
      montageH: 'Ketentuan Montage',
      montage: [
        'Pemrosesan bersifat lokal: video dibuat di perangkat Anda dan tidak dikirim ke pengembang atau server mana pun; akses internet hanya untuk mengambil teks, terjemahan, dan tilawah bila diperlukan.',
        'Teks Al-Qur’an, terjemahan, dan tafsir pada video berasal dari repositori al-moshaf-data sendiri (Tanzil CC BY 3.0, Tafsir Center CC BY 4.0); teks ayat ditampilkan tanpa perubahan dan atribusi tetap ada.',
        'Tilawah diunduh dari CDN Islamic Network saat Anda meminta. Haknya milik qari atau pemegang hak dan bukan lisensi terbuka; penggunaan bersifat pribadi atau edukasi, dan publikasi umum atau monetisasi memerlukan peninjauan ketentuan resmi (alquran.cloud/terms-and-conditions) serta izin bila perlu.',
        'Nama qari harus tetap benar di video dan deskripsinya; rekaman tidak boleh dinisbatkan kepada qari lain.',
        'Gambar, video, dan logo yang Anda tambahkan sendiri menjadi tanggung jawab Anda, dan hak atasnya Anda yang mengurus.',
        'Berkas audio yang diunduh untuk offline tetap berada di penyimpanan privat aplikasi dan dapat Anda hapus kapan saja dari layar Unduhan; tidak boleh di-host ulang atau didistribusikan sebagai pustaka.',
        'Studio tidak boleh dipakai untuk mengubah ayat, menghina Al-Qur’an atau para qari, atau menghapus atribusi.',
        'Efek suara latar (hujan, angin, ombak, sungai) dan gema masjid dihasilkan lewat kode di dalam aplikasi, tanpa berkas audio eksternal.',
        'Font bawaan berlisensi SIL OFL 1.1 dan pustaka berlisensi Apache-2.0; rinciannya ada di tab “Lisensi” dan folder LICENSES.'
      ],
      licensesLead: 'Ketuk item untuk melihat rincian. Teks lisensi lengkap ada di folder LICENSES pada repositori.',
      licenses: [
        ['MIT — kode aplikasi dan Capacitor', 'Penggunaan komersial, modifikasi, dan distribusi diizinkan dengan pemberitahuan hak cipta dan teks lisensi. Kerangka Capacitor dan pluginnya juga berlisensi MIT.'],
        ['CC BY 3.0 — teks Al-Qur’an (Tanzil)', 'Pertahankan atribusi dan tautan, serta distribusikan teks tanpa perubahan.'],
        ['Terjemahan (Tanzil)', 'Pickthall (Inggris) dan Kemenag (Indonesia): ditampilkan sesuai ketentuan sumber dengan atribusi dan tanpa perubahan.'],
        ['CC BY 4.0 — tafsir Al-Mukhtasar (Tafsir Center)', 'Data Arab dan Inggris dari Tafsir Center for Quranic Studies dengan atribusi, tautan, dan keterangan perubahan (pemformatan ulang JSON). Setelah diunduh disimpan di penyimpanan privat aplikasi.'],
        ['SIL OFL 1.1 — font', 'Amiri, Noto Naskh Arabic, dan Harmattan (antarmuka aplikasi); Amiri, Cairo, Reem Kufi, dan Scheherazade New (studio Montage). Dipakai apa adanya dan tidak dijual terpisah.'],
        ['Apache-2.0 — pustaka studio', 'AndroidX (Compose, Activity, Lifecycle, Navigation, DataStore), Kotlin Coroutines, OkHttp, dan Coil. Pustaka AndroidX/Capacitor Android mengikuti pemberitahuan paket yang dihasilkan.'],
        ['Tilawah (Islamic Network)', 'Bukan lisensi terbuka: hak milik qari atau pemegang hak. Berkas tidak disertakan di repositori atau APK dan tidak boleh di-host ulang.'],
        ['Latar dan efek studio', 'Empat gambar latar yang disertakan dengan sumber studio (fajar gurun, geometri Islam, masjid malam, gunung berkabut) dipakai di dalam aplikasi; efek suara latar dihasilkan lewat kode tanpa berkas audio.']
      ],
      jami: {heading: 'Atribusi Al-Jami Al-Wajiz', notice: 'Penulis: Syekh Dr. Ayman Fath Al-Amer. Redaksi sumber dipertahankan; HTML disaring dengan aman dan berkas dibagi per surah untuk pengiriman.', source: 'Sumber asli', license: 'Lisensi CC BY-ND 4.0'},
      docsH: 'Dokumen lengkap',
      docs: [['THIRD_PARTY_NOTICES.md', 'Pemberitahuan pihak ketiga'], ['LICENSES', 'Teks lisensi'], ['TERMS_OF_USE.md', 'Ketentuan penggunaan'], ['PRIVACY_POLICY.md', 'Kebijakan privasi'], ['QURAN_AUDIO.md', 'Ketentuan tilawah']],
      privacy: [
        ['Tanpa akun, tanpa pelacakan', 'Tidak ada login, iklan, atau analitik. Aplikasi tidak meminta nama, email, lokasi, kontak, kamera, atau mikrofon.'],
        ['Yang tersimpan di perangkat', 'Pengaturan, penanda, catatan, penghitung, konten yang diunduh (halaman dan tafsir), tilawah Montage, dan video yang Anda buat — semuanya di penyimpanan privat aplikasi.'],
        ['Koneksi eksternal', 'Repositori al-moshaf-data (raw.githubusercontent.com dan cermin jsDelivr) untuk teks, tafsir, dan terjemahan; Google Fonts untuk font antarmuka; Al Quran Cloud sebagai cadangan teks halaman Arab dan indeks tilawah; CDN Islamic Network untuk tilawah saat Anda meminta atau saat Montage kekurangan ayat. Layanan ini melihat alamat IP Anda seperti koneksi internet biasa.'],
        ['Montage dan privasi', 'Video dibuat di perangkat Anda dan tidak diunggah. Gambar dan logo yang Anda pilih dibaca secara lokal dan hanya dibagikan atas tindakan Anda lewat menu berbagi Android.'],
        ['Penghapusan', 'Pengaturan → Hapus data menghapus data aplikasi, layar Unduhan menghapus tilawah Montage, dan mencopot aplikasi menghapus semuanya dalam batas sistem.']
      ]
    }
  };

  const esc = v => typeof escapeHtml === 'function' ? escapeHtml(v) : String(v).replace(/[&<>"']/g, c => ({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c]));
  const lang = () => (typeof currentLang === 'string' && A[currentLang]) ? currentLang : 'ar';
  const link = (href, label) => `<a href="${esc(href)}" target="_blank" rel="noopener noreferrer">${esc(label)}</a>`;
  const card = (title, text) => `<div class="license-item"><strong>${esc(title)}</strong><p>${esc(text)}</p></div>`;
  const acc = (title, text, extra, open) => `<details class="about-acc" ${open ? 'open' : ''}><summary>${esc(title)}</summary><p>${esc(text)}</p>${extra || ''}</details>`;

  function panel(id, T) {
    switch (id) {
      case 'about':
        return `<div class="about-intro"><h3>${esc(T.aboutH)}</h3>${T.aboutP.map(p => `<p>${esc(p)}</p>`).join('')}</div>
          <div class="about-links">${link(REPO, T.linkLabels.repo)}${link(DATA_REPO, T.linkLabels.data)}${link(REPO + '/issues', T.linkLabels.issues)}</div>`;
      case 'sources':
        return T.sources.map(x => card(x[0], x[1])).join('') +
          `<div class="license-item"><strong>${esc(T.jami.heading)}</strong><p>${esc(T.jami.notice)}</p><p class="license-source-links">${link('https://github.com/yamanamr/quran-tafsir-jami-wajiz', T.jami.source)}${link('https://creativecommons.org/licenses/by-nd/4.0/', T.jami.license)}</p></div>`;
      case 'terms':
        return `<h4 class="about-h">${esc(T.termsGeneralH)}</h4>${T.termsGeneral.map(x => card(x[0], x[1])).join('')}
          <h4 class="about-h" id="aboutMontageTerms">🎬 ${esc(T.montageH)}</h4><ol class="about-terms">${T.montage.map(x => `<li>${esc(x)}</li>`).join('')}</ol>
          <p class="about-doc-links">${link(doc('TERMS_OF_USE.md'), T.docs[2][1])} · ${link(doc('QURAN_AUDIO.md'), T.docs[4][1])} · ${link('https://alquran.cloud/terms-and-conditions', 'alquran.cloud/terms-and-conditions')}</p>`;
      case 'licenses':
        return `<p class="about-lead">${esc(T.licensesLead)}</p>${T.licenses.map(x => acc(x[0], x[1])).join('')}
          <div class="license-item"><strong>${esc(T.jami.heading)}</strong><p>${esc(T.jami.notice)}</p><p class="license-source-links">${link('https://github.com/yamanamr/quran-tafsir-jami-wajiz', T.jami.source)}${link('https://creativecommons.org/licenses/by-nd/4.0/', T.jami.license)}</p></div>
          <h4 class="about-h">${esc(T.docsH)}</h4><p class="about-doc-links">${[['THIRD_PARTY_NOTICES.md', T.docs[0][1]], ['LICENSES', T.docs[1][1]]].map(d => link(d[0] === 'LICENSES' ? `${REPO}/tree/main/LICENSES` : doc(d[0]), d[1])).join(' · ')}</p>`;
      case 'privacy':
        return T.privacy.map(x => card(x[0], x[1])).join('') + `<p class="about-doc-links">${link(doc('PRIVACY_POLICY.md'), T.docs[3][1])}</p>`;
      default: return '';
    }
  }

  function render(tab, scrollTo) {
    const T = A[lang()], title = document.getElementById('modalTitle'), content = document.getElementById('modalContent'); if (!title || !content) return;
    if (!TABS.includes(tab)) tab = 'about';
    title.textContent = T.title;
    content.innerHTML = `<div class="about-tabs" role="tablist">${TABS.map(id => `<button class="about-tab ${id === tab ? 'active' : ''}" role="tab" aria-selected="${id === tab}" onclick="showAbout('${id}')">${esc(T.tabs[id])}</button>`).join('')}</div><div class="about-panel" role="tabpanel">${panel(tab, T)}</div>`;
    const scroller = content.closest('.modal'); if (scroller) scroller.scrollTop = 0;
    if (scrollTo) { const node = document.getElementById(scrollTo); if (node) setTimeout(() => node.scrollIntoView({block: 'start', behavior: 'smooth'}), 30); }
  }

  /** showAbout()                → تبويب النبذة
   *  showAbout('terms'|...)     → التبويب المطلوب
   *  showAbout('montage')       → الشروط عند قسم مونتاج */
  window.showAbout = function (section) {
    const overlay = document.getElementById('modalOverlay'); if (!overlay) return;
    const tab = (typeof section === 'string' && TABS.includes(section)) ? section : (section === 'montage' ? 'terms' : 'about');
    render(tab, section === 'montage' ? 'aboutMontageTerms' : '');
    overlay.classList.add('active');
  };
})();
