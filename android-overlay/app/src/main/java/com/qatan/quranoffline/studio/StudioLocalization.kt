package com.qatan.quranoffline.studio

/** Localizes the remaining inline labels used by the original Compose studio. */
fun studioText(source: String): String {
    if (AppBridge.lang == "ar") return source
    val translated = INLINE_TEXT[source] ?: dynamicText(source)
    return when (AppBridge.lang) {
        "en" -> translated?.first ?: source
        "id" -> translated?.second ?: source
        else -> source
    }
}

private val INLINE_TEXT: Map<String, Pair<String, String>> = mapOf(
    "تم نسخ الوصف والهاشتاقات بنجاح" to ("Caption and hashtags copied successfully" to "Deskripsi dan tagar berhasil disalin"),
    "تم نسخ نص الآيات والتفسير" to ("Verse text and tafsir copied" to "Teks ayat dan tafsir disalin"),
    "تم نسخ ملخص التراخيص والإسناد" to ("License and attribution summary copied" to "Ringkasan lisensi dan atribusi disalin"),
    "تعذر تحميل الوسيط المختار" to ("Could not load the selected media" to "Media yang dipilih tidak dapat dimuat"),
    "تعذر قراءة الملفات المختارة" to ("Could not read the selected files" to "File yang dipilih tidak dapat dibaca"),
    "تمت استعادة إعدادات الاستوديو الافتراضية" to ("Studio defaults restored" to "Pengaturan default studio dipulihkan"),
    "انتظر تحميل نص الآيات أولاً" to ("Wait for the verse text to load first" to "Tunggu hingga teks ayat dimuat terlebih dahulu"),
    "انتظر حتى يتم تحميل نص الآيات أولاً" to ("Wait until the verse text has loaded first" to "Tunggu hingga teks ayat selesai dimuat terlebih dahulu"),
    "يرجى التأكد من تحميل الآيات أولاً" to ("Please make sure the verses have loaded first" to "Pastikan ayat telah dimuat terlebih dahulu"),
    "تم حفظ شعارك الشخصي" to ("Your personal logo was saved" to "Logo pribadi Anda telah disimpan"),
    "تعذر قراءة ملف الشعار" to ("Could not read the logo file" to "File logo tidak dapat dibaca"),
    "تم حذف الفيديو" to ("Video deleted" to "Video dihapus"),
    "إغلاق" to ("Close" to "Tutup"),
    "١. الخطوط العربية المدمجة (SIL OFL 1.1)" to ("1. Bundled Arabic fonts (SIL OFL 1.1)" to "1. Font Arab bawaan (SIL OFL 1.1)"),
    "٢. مكتبات أندرويد والبرمجة (Apache 2.0)" to ("2. Android and programming libraries (Apache 2.0)" to "2. Pustaka Android dan pemrograman (Apache 2.0)"),
    "٣. المؤثرات الصوتية الخلفية (توليد برمجي)" to ("3. Background audio effects (programmatically generated)" to "3. Efek audio latar (dihasilkan secara terprogram)"),
    "٤. نصوص القرآن والتفسير والتلاوات (مهم للنشر)" to ("4. Quran text, tafsir, and recitations (important for publishing)" to "4. Teks Al-Qur'an, tafsir, dan tilawah (penting untuk publikasi)"),
    "٥. الخصوصية والأذونات" to ("5. Privacy and permissions" to "5. Privasi dan izin"),
    "٦. شروط مونتاج" to ("6. Montage terms" to "6. Ketentuan Montage"),
    "الآية السابقة" to ("Previous verse" to "Ayat sebelumnya"),
    "الآية التالية" to ("Next verse" to "Ayat berikutnya"),
    "محددة" to ("Selected" to "Dipilih"),
    "إلغاء" to ("Cancel" to "Batal"),
    "إلغاء التصدير" to ("Cancel export" to "Batalkan ekspor"),
    "للمعرض" to ("To gallery" to "Ke galeri"),
    "مشاركة" to ("Share" to "Bagikan"),
    "نسخ وصف النشر والهاشتاقات" to ("Copy post caption and hashtags" to "Salin deskripsi postingan dan tagar"),
    "حسناً" to ("OK" to "Oke"),
    "شعار المستخدم" to ("User logo" to "Logo pengguna"),
    "الشعار الحالي" to ("Current logo" to "Logo saat ini"),
    "عبارة تعريفية تظهر في الخاتمة (اختياري)" to ("Tagline shown in the outro (optional)" to "Kalimat identitas yang ditampilkan di bagian penutup (opsional)"),
    "إظهار شارة اسم القناة" to ("Show channel name badge" to "Tampilkan lencana nama kanal"),
    "إطار ذهبي مضيء حول الشعار" to ("Glowing gold frame around the logo" to "Bingkai emas bercahaya di sekitar logo"),
    "شكل قص الشعار" to ("Logo crop shape" to "Bentuk pemotongan logo"),
    "حركة الشعار (الأنيميشن)" to ("Logo animation" to "Animasi logo"),
    "موقع الشعار على الفيديو" to ("Logo position on video" to "Posisi logo pada video"),
    "إزاحة دقيقة لموقع الشعار (أفقي / عمودي)" to ("Fine adjustment of logo position (horizontal / vertical)" to "Penyesuaian halus posisi logo (horizontal / vertikal)"),
    "إعادة ضبط الموقع" to ("Reset position" to "Atur ulang posisi"),
    "الانتقال إلى قسم التراخيص والحقوق (Google Play)" to ("Go to the Licences and Rights section (Google Play)" to "Buka bagian Lisensi dan Hak (Google Play)"),
    "صمّم مقطعك الأول" to ("Create your first clip" to "Buat klip pertama Anda"),
    "ابحث بالسورة أو القارئ..." to ("Search by surah or reciter…" to "Cari berdasarkan surah atau qari…"),
    "نسخ الوصف والهاشتاقات" to ("Copy caption and hashtags" to "Salin deskripsi dan tagar"),
    "حذف الفيديو" to ("Delete video" to "Hapus video"),
    "تشغيل" to ("Play" to "Putar"),
    "المقاس وجودة التصدير ومعدل الإطارات" to ("Dimensions, export quality, and frame rate" to "Dimensi, kualitas ekspor, dan laju bingkai"),
    "دقة الفيديو النهائية" to ("Final video resolution" to "Resolusi video akhir"),
    "سلاسة الإطارات (FPS)" to ("Frame rate (FPS)" to "Laju bingkai (FPS)"),
    "خلفية مخصصة" to ("Custom background" to "Latar khusus"),
    "مسح الكل" to ("Clear all" to "Hapus semua"),
    "اختيار فيديو + صور معاً من المعرض (حتى ١٠)" to ("Select a video and images together from the gallery (up to 10)" to "Pilih video dan gambar sekaligus dari galeri (hingga 10)"),
    "فيديو فقط" to ("Video only" to "Video saja"),
    "صور فقط" to ("Images only" to "Gambar saja"),
    "حذف الوسيط" to ("Remove media" to "Hapus media"),
    "تقديم" to ("Move earlier" to "Majukan"),
    "تأخير" to ("Move later" to "Mundurkan"),
    "أسلوب الانتقال بين الخلفيات" to ("Background transition style" to "Gaya transisi latar"),
    "توقيت تبديل الخلفيات" to ("Background change timing" to "Waktu pergantian latar"),
    "فلتر الألوان السينمائي (LUT)" to ("Cinematic color filter (LUT)" to "Filter warna sinematik (LUT)"),
    "حركة خلفيات الصور (Ken Burns)" to ("Photo background motion (Ken Burns)" to "Gerakan latar foto (Ken Burns)"),
    "لون التظليل السينمائي" to ("Cinematic tint color" to "Warna rona sinematik"),
    "جزيئات وإضاءة الخلفية" to ("Background particles and lighting" to "Partikel dan pencahayaan latar"),
    "إطار الزينة الخارجي" to ("Outer decorative frame" to "Bingkai dekoratif luar"),
    "الخطوط والألوان والتحكم الكامل بالنص" to ("Fonts, colors, and full text control" to "Font, warna, dan kontrol teks penuh"),
    "نوع الخط القرآني" to ("Quranic font style" to "Jenis font Al-Qur'an"),
    "سمة الألوان" to ("Color theme" to "Tema warna"),
    "ترقيم الآيات" to ("Verse numbering" to "Penomoran ayat"),
    "تمييز الكلمات المتلوة أثناء التلاوة (Karaoke)" to ("Highlight recited words during recitation (Karaoke)" to "Sorot kata yang dilantunkan selama tilawah (Karaoke)"),
    "التفسير أو الترجمة أسفل الآية (بما فيها مزدوج عربي + إنجليزي)" to ("Tafsir or translation below the verse (including Arabic + English dual display)" to "Tafsir atau terjemahan di bawah ayat (termasuk tampilan ganda Arab + Inggris)"),
    "الحركة والمؤشر الصوتي والمقدمة والخاتمة" to ("Motion, audio visualizer, intro, and outro" to "Gerakan, visualizer audio, pembuka, dan penutup"),
    "أسلوب ظهور الآيات" to ("Verse appearance style" to "Gaya kemunculan ayat"),
    "شكل المؤشر الصوتي" to ("Audio visualizer style" to "Gaya visualizer audio"),
    "وسم علوي اختياري (مثال: تلاوة خاشعة • صلاة الفجر)" to ("Optional top label (e.g. Quran recitation • Fajr prayer)" to "Label atas opsional (misalnya tilawah khusyuk • salat Subuh)"),
    "نص الدعوة في الخاتمة" to ("Call-to-action text in the outro" to "Teks ajakan di bagian penutup"),
    "إنقاص" to ("Decrease" to "Kurangi"),
    "زيادة" to ("Increase" to "Tambah"),
    "قوالب تصميم جاهزة بضغطة واحدة" to ("Ready-made design templates in one tap" to "Template desain siap pakai dengan sekali ketuk"),
    "السورة والآيات المطلوبة" to ("Surah and requested verses" to "Surah dan ayat yang diinginkan"),
    "مكية" to ("Meccan" to "Makkiyah"),
    "مدنية" to ("Medinan" to "Madaniyah"),
    "تغيير السورة" to ("Change surah" to "Ganti surah"),
    "انتقال سريع لمعاينة أي آية:" to ("Quickly jump to preview any verse:" to "Langsung pratinjau ayat mana pun:"),
    "القارئ ووصل الآيات والمؤثرات الصوتية" to ("Reciter, verse audio joining, and audio effects" to "Qari, penyambungan audio antarayat, dan efek audio"),
    "مختار" to ("Selected" to "Dipilih"),
    "وصل الصوت بين الآيات (لمنع التقطيع)" to ("Join audio between verses (to prevent choppiness)" to "Sambungkan audio antarayat (untuk mencegah suara tersendat)"),
    "صدى الصوت الاحترافي (تأثير المسجد والحرم)" to ("Professional audio reverb (mosque and Haram effect)" to "Reverb audio profesional (efek masjid dan Haram)"),
    "خلفية صوتية طبيعية هادئة (توليد رقمي خالٍ من الحقوق)" to ("Calm natural ambient audio (digitally generated, royalty-free)" to "Audio latar alami yang tenang (dibuat secara digital, bebas royalti)"),
    "منطقة الأمان (Shorts)" to ("Safe area (Shorts)" to "Area aman (Shorts)"),
    "غلاف PNG" to ("PNG cover" to "Sampul PNG"),
    "نسخ الآيات" to ("Copy verses" to "Salin ayat"),
    "افتراضي" to ("Default" to "Default"),
    "التراخيص والحقوق" to ("Licences and rights" to "Lisensi dan hak"),
    "تلاشي متداخل ناعم" to ("Smooth crossfade" to "Crossfade halus"),
    "تقريب سينمائي وتلاشي" to ("Cinematic zoom and fade" to "Zoom sinematik dan fade"),
    "انزلاق لليسار" to ("Slide left" to "Geser ke kiri"),
    "انزلاق لليمين" to ("Slide right" to "Geser ke kanan"),
    "مسح عمودي" to ("Vertical wipe" to "Wipe vertikal"),
    "تنويع تلقائي بين الانتقالات" to ("Automatically vary transitions" to "Variasikan transisi secara otomatis"),
    "تبديل مع كل آية" to ("Change with each verse" to "Ganti setiap ayat"),
    "كل ٤ ثوانٍ" to ("Every 4 seconds" to "Setiap 4 detik"),
    "كل ٦ ثوانٍ" to ("Every 6 seconds" to "Setiap 6 detik"),
    "أعلى اليمين" to ("Top right" to "Kanan atas"),
    "أعلى الوسط" to ("Top center" to "Tengah atas"),
    "أعلى اليسار" to ("Top left" to "Kiri atas"),
    "الوسط" to ("Center" to "Tengah"),
    "أسفل اليمين" to ("Bottom right" to "Kanan bawah"),
    "أسفل الوسط" to ("Bottom center" to "Tengah bawah"),
    "أسفل اليسار" to ("Bottom left" to "Kiri bawah"),
    "انتقال انسيابي لوسط الخاتمة" to ("Smooth transition to the center of the outro" to "Bergerak mulus ke tengah bagian penutup"),
    "نبض وإضاءة هادئة" to ("Gentle pulse and glow" to "Denyut dan cahaya lembut"),
    "طفو ناعم مستمر" to ("Continuous smooth floating" to "Mengambang lembut terus-menerus"),
    "ثابت بدون حركة" to ("Static, no movement" to "Diam, tanpa gerakan"),
    "حواف دائرية" to ("Rounded corners" to "Sudut membulat"),
    "دائري كامل" to ("Perfect circle" to "Lingkaran penuh"),
    "الشكل الأصلي" to ("Original shape" to "Bentuk asli"),
    "بدون ترجمة" to ("No translation" to "Tanpa terjemahan"),
    "التفسير المختصر (عربي)" to ("Brief tafsir (Arabic)" to "Tafsir ringkas (bahasa Arab)"),
    "English — Pickthall" to ("English — Pickthall" to "Bahasa Inggris — Pickthall"),
    "التفسير المختصر + Pickthall" to ("Brief tafsir + Pickthall" to "Tafsir ringkas + Pickthall"),
    "Bahasa Indonesia — Kemenag" to ("Indonesian — Kemenag" to "Bahasa Indonesia — Kemenag"),
    "تمييز الكلمات المتلوة بالذهبي" to ("Highlight recited words in gold" to "Sorot kata yang sedang dilantunkan dengan warna emas"),
    "إضاءة الكلمة الحالية" to ("Illuminate the current word" to "Terangi kata yang sedang dibaca"),
    "نص موحد بدون تمييز" to ("Uniform text, no highlighting" to "Teks seragam tanpa sorotan"),
    "صوت نقي مباشر" to ("Clean, direct sound" to "Suara jernih tanpa efek"),
    "صدى مسجد هادئ" to ("Gentle mosque reverb" to "Gema masjid yang lembut"),
    "صدى الحرم الواسع" to ("Spacious sanctuary reverb" to "Gema luas seperti di Masjidil Haram"),
    "ألوان طبيعية" to ("Natural colors" to "Warna alami"),
    "دفء ذهبي سينمائي" to ("Cinematic golden warmth" to "Kehangatan keemasan sinematik"),
    "تباين درامي عميق" to ("Deep dramatic contrast" to "Kontras dramatis yang kuat"),
    "لمسة زمردية هادئة" to ("Subtle, soothing emerald tint" to "Sentuhan zamrud yang lembut"),
    "كلاسيكي أبيض وأسود" to ("Classic black and white" to "Hitam putih klasik"),
    "تقريب بطيء (Ken Burns)" to ("Slow zoom (Ken Burns)" to "Zoom perlahan (Ken Burns)"),
    "تحريك أفقي ناعم" to ("Smooth horizontal pan" to "Geser horizontal dengan lembut"),
    "خلفية ثابتة" to ("Static background" to "Latar diam"),
    "تلاشي وإضاءة ذهبية" to ("Fade with a golden glow" to "Memudar dengan cahaya keemasan"),
    "صعود هادئ" to ("Gentle rise" to "Muncul naik dengan lembut"),
    "تكبير ناعم" to ("Smooth scale-up" to "Membesar dengan halus"),
    "ثابت كلاسيكي" to ("Classic, static" to "Klasik, diam"),
    "شورتس / ريلز (9:16)" to ("Shorts / Reels (9:16)" to "Shorts / Reels (9:16)"),
    "مربع إنستغرام (1:1)" to ("Instagram square (1:1)" to "Kotak Instagram (1:1)"),
    "يوتيوب عريض (16:9)" to ("YouTube widescreen (16:9)" to "Lanskap YouTube (16:9)"),
    "HD 720p (سريع)" to ("HD 720p (Fast)" to "HD 720p (Cepat)"),
    "Full HD 1080p (فائق)" to ("Full HD 1080p (Ultra)" to "Full HD 1080p (Sangat tinggi)"),
    "الأميري (نسخ)" to ("Amiri (Naskh)" to "Amiri (Naskh)"),
    "شهرزاد (مصحفي)" to ("Scheherazade (Mushaf style)" to "Scheherazade (gaya mushaf)"),
    "ريم كوفي" to ("Reem Kufi" to "Reem Kufi"),
    "القاهرة (عصري)" to ("Cairo (Modern)" to "Cairo (Modern)"),
    "عاجي وذهبي" to ("Ivory and gold" to "Gading dan emas"),
    "ذهبي ملكي" to ("Royal gold" to "Emas kerajaan"),
    "لؤلؤي وزمردي" to ("Pearl and emerald" to "Mutiara dan zamrud"),
    "فضي ليلي" to ("Moonlit silver" to "Perak malam"),
    "وردي دافئ" to ("Warm rose" to "Merah muda hangat"),
    "أبيض ناصع" to ("Crisp white" to "Putih cerah"),
    "أسود عميق" to ("Deep black" to "Hitam pekat"),
    "زمردي داكن" to ("Dark emerald" to "Zamrud gelap"),
    "كحلي ليلي" to ("Midnight navy" to "Biru navy tengah malam"),
    "بني دافئ" to ("Warm brown" to "Cokelat hangat"),
    "ذرات نورانية" to ("Luminous particles" to "Partikel bercahaya"),
    "دوائر بوكيه" to ("Bokeh circles" to "Lingkaran bokeh"),
    "نجوم متلألئة" to ("Twinkling stars" to "Bintang berkelap-kelip"),
    "بدون جزيئات" to ("No particles" to "Tanpa partikel"),
    "أعمدة متناغمة" to ("Harmonious bars" to "Batang yang selaras"),
    "هالة ذهبية" to ("Golden halo" to "Lingkaran cahaya keemasan"),
    "شريط تقدم فقط" to ("Progress bar only" to "Hanya bilah progres"),
    "إخفاء" to ("Hide" to "Sembunyikan"),
    "زخرفة زوايا مذهبة" to ("Gilded corner ornaments" to "Hiasan sudut berlapis emas"),
    "إطار مزدوج فاخر" to ("Luxury double frame" to "Bingkai ganda mewah"),
    "إطار رفيع" to ("Thin frame" to "Bingkai tipis"),
    "بدون إطار" to ("No frame" to "Tanpa bingkai"),
    "بدون مؤثرات" to ("No effects" to "Tanpa efek"),
    "مطر هادئ" to ("Gentle rain" to "Hujan yang tenang"),
    "نسيم الليل" to ("Night breeze" to "Semilir angin malam"),
    "أمواج هادئة" to ("Gentle waves" to "Ombak yang tenang"),
    "خرير نهر هادئ" to ("Gentle river flow" to "Gemercik sungai yang tenang"),
    "تلاوة متصلة (بدون تقطيع)" to ("Continuous recitation (no gaps)" to "Bacaan berkesinambungan (tanpa jeda)"),
    "تنفس طبيعي قصير" to ("Short, natural breathing pause" to "Jeda napas alami yang singkat"),
    "وقفة تدبر واضحة" to ("Clear pause for reflection" to "Jeda yang jelas untuk merenung"),
    "زخرفية ﴿١﴾" to ("Ornate ﴿1﴾" to "Ornamental ﴿1﴾"),
    "بسيطة (١)" to ("Simple (1)" to "Sederhana (1)"),
    "بدون رقم" to ("No number" to "Tanpa nomor"),
    "آية الكرسي" to ("Ayat al-Kursi" to "Ayat Kursi"),
    "البقرة • ٢٥٥" to ("Al-Baqarah • 255" to "Al-Baqarah • 255"),
    "خواتيم البقرة" to ("Closing verses of Al-Baqarah" to "Ayat-ayat penutup Al-Baqarah"),
    "البقرة • ٢٨٥ - ٢٨٦" to ("Al-Baqarah • 285–286" to "Al-Baqarah • 285–286"),
    "سورة الضحى" to ("Surah Ad-Duha" to "Surah Ad-Duha"),
    "الضحى • ١ - ١١" to ("Ad-Duha • 1–11" to "Ad-Duha • 1–11"),
    "سورة الشرح" to ("Surah Ash-Sharh" to "Surah Ash-Sharh"),
    "الشرح • ١ - ٨" to ("Ash-Sharh • 1–8" to "Ash-Sharh • 1–8"),
    "أواخر الحشر" to ("Closing verses of Al-Hashr" to "Ayat-ayat terakhir Al-Hashr"),
    "الحشر • ٢٢ - ٢٤" to ("Al-Hashr • 22–24" to "Al-Hashr • 22–24"),
    "النفس المطمئنة" to ("The Reassured Soul" to "Jiwa yang tenteram"),
    "الفجر • ٢٧ - ٣٠" to ("Al-Fajr • 27–30" to "Al-Fajr • 27–30"),
    "تبارك الذي بيده الملك" to ("Opening of Surah Al-Mulk" to "Awal Surah Al-Mulk"),
    "الملك • ١ - ٥" to ("Al-Mulk • 1–5" to "Al-Mulk • 1–5"),
    "آية النور" to ("The Light Verse" to "Ayat Cahaya"),
    "النور • ٣٥" to ("An-Nur • 35" to "An-Nur • 35"),
    "سورة القدر" to ("Surah Al-Qadr" to "Surah Al-Qadr"),
    "القدر • ١ - ٥" to ("Al-Qadr • 1–5" to "Al-Qadr • 1–5"),
    "سورة الإخلاص" to ("Surah Al-Ikhlas" to "Surah Al-Ikhlas"),
    "الإخلاص • ١ - ٤" to ("Al-Ikhlas • 1–4" to "Al-Ikhlas • 1–4"),
    "سورة العصر" to ("Surah Al-Asr" to "Surah Al-Asr"),
    "العصر • ١ - ٣" to ("Al-Asr • 1–3" to "Al-Asr • 1–3"),
    "سورة الفاتحة" to ("Surah Al-Fatiha" to "Surah Al-Fatiha"),
    "الفاتحة • ١ - ٧" to ("Al-Fatiha • 1–7" to "Al-Fatiha • 1–7"),
    "ليلة مسجد هادئة" to ("A peaceful mosque night" to "Malam masjid yang tenang"),
    "فجر الصحراء" to ("Desert dawn" to "Fajar di gurun"),
    "ضباب الجبال" to ("Mountain mist" to "Kabut pegunungan"),
    "زخرفة إسلامية داكنة" to ("Dark Islamic geometric pattern" to "Motif geometris Islami gelap"),
    "تدرج زمردي عميق" to ("Deep emerald gradient" to "Gradasi zamrud pekat"),
    "ليل وبريق ذهبي" to ("Night with a golden shimmer" to "Malam dengan kilau keemasan"),
    "أسود ملكي" to ("Royal black" to "Hitam kerajaan"),
    "ملكي ليلي ذهبي" to ("Royal golden night" to "Malam keemasan kerajaan"),
    "خط الأميري • زوايا ذهبية" to ("Amiri font • golden corners" to "Font Amiri • sudut keemasan"),
    "سكينة المطر" to ("Rain serenity" to "Ketenangan hujan"),
    "شهرزاد المصحفي • مطر هادئ" to ("Scheherazade Mushaf font • gentle rain" to "Font mushaf Scheherazade • hujan yang tenang"),
    "فجر كوفي دافئ" to ("Warm Kufic dawn" to "Fajar Kufik yang hangat"),
    "ريم كوفي • نسيم الليل" to ("Reem Kufi • night breeze" to "Reem Kufi • semilir angin malam"),
    "أسلوب عصري هادئ" to ("Calm modern style" to "Gaya modern yang tenang"),
    "خط القاهرة • أبيض ناصع" to ("Cairo font • crisp white" to "Font Cairo • putih cerah"),
    "نسخ ملخص الإسناد والتراخيص" to ("Copy attribution and licences summary" to "Salin ringkasan atribusi dan lisensi"),
    "اختر السورة الكريمة (١١٤ سورة)" to ("Choose a surah (114 surahs)" to "Pilih surah (114 surah)"),
    "نسبة الأبعاد (للمنصات المختلفة)" to ("Aspect ratio (for different platforms)" to "Rasio aspek (untuk berbagai platform)"),
    "٢٤ إطار (سينمائي)" to ("24 fps (cinematic)" to "24 fps (sinematik)"),
    "٣٠ إطار (متوازن)" to ("30 fps (balanced)" to "30 fps (seimbang)"),
    "٦٠ إطار (فائق)" to ("60 fps (smooth)" to "60 fps (sangat mulus)"),
    "خلفية فيديو" to ("Video background" to "Latar video"),
    "صورة / فيديو" to ("Image / video" to "Gambar / video"),
    "خلفية متعددة: فيديو + صور أو كلاهما" to ("Multiple backgrounds: video + photos, or both" to "Beberapa latar: video + foto, atau keduanya"),
    "تلاوة خاشعة" to ("Melodious recitation" to "Tilawah yang khusyuk"),
    "صوت ندي" to ("Clear, resonant voice" to "Suara jernih dan merdu"),
    "مرتل" to ("Measured recitation" to "Bacaan tartil"),
    "مرتل متقن" to ("Precise measured recitation" to "Bacaan tartil yang fasih"),
    "مرتل خاشع" to ("Reflective measured recitation" to "Bacaan tartil yang khusyuk"),
    "حرم مكي" to ("Makkah recitation" to "Tilawah dari Makkah"),
    "تلاوة متميزة" to ("Distinctive recitation" to "Tilawah istimewa"),
    "الكل" to ("All" to "Semua"),
    "الخطوط" to ("Fonts" to "Font"),
    "المكتبات البرمجية" to ("Software libraries" to "Pustaka perangkat lunak"),
    "القرآن والصوت والصور" to ("Quran, audio, and images" to "Al-Qur'an, audio, dan gambar"),
    "الشروط" to ("Terms" to "Ketentuan"),
    "الخصوصية" to ("Privacy" to "Privasi"),
    "شروط الاستخدام" to ("Terms of use" to "Ketentuan penggunaan"),
    "اقرأها قبل النشر" to ("Read before publishing" to "Baca sebelum memublikasikan"),
    "مسموح للاستخدام التجاري والتصدير" to ("Commercial use and distribution permitted" to "Penggunaan komersial dan distribusi diizinkan"),
    "مسموح للاستخدام التجاري" to ("Commercial use permitted" to "Penggunaan komersial diizinkan"),
    "لا ملفات صوتية خارجية" to ("No external audio files" to "Tanpa berkas audio eksternal"),
    "للاستخدام داخل التطبيق" to ("For use within the app" to "Untuk digunakan di dalam aplikasi"),
    "يتطلب الإسناد الواضح" to ("Clear attribution required" to "Memerlukan atribusi yang jelas"),
    "محتوى قرآني خارجي" to ("External Quranic content" to "Konten Al-Qur'an eksternal"),
    "راجع سياسة التربح والإسناد" to ("See monetization and attribution policy" to "Lihat kebijakan monetisasi dan atribusi"),
    "معلومات" to ("Information" to "Informasi"),
    "راجع سياسة الخصوصية" to ("See privacy policy" to "Lihat kebijakan privasi"),
    "١. شروط استخدام مونتاج" to ("1. Montage terms of use" to "1. Ketentuan penggunaan Montage"),
    "٢. الخطوط العربية المدمجة (Amiri, Scheherazade New, Reem Kufi, Cairo)" to ("2. Bundled Arabic fonts (Amiri, Scheherazade New, Reem Kufi, Cairo)" to "2. Font Arab bawaan (Amiri, Scheherazade New, Reem Kufi, Cairo)"),
    "٣. مكتبات أندرويد و Jetpack Compose" to ("3. Android and Jetpack Compose libraries" to "3. Pustaka Android dan Jetpack Compose"),
    "٤. مكتبات الشبكة والصور (OkHttp, Coil)" to ("4. Networking and image libraries (OkHttp, Coil)" to "4. Pustaka jaringan dan gambar (OkHttp, Coil)"),
    "٥. المؤثرات الصوتية وصدى المسجد الرقمي (DSP Reverb & Ambient)" to ("5. Audio effects and digital mosque reverb (DSP Reverb & Ambient)" to "5. Efek audio dan gema masjid digital (DSP Reverb & Ambient)"),
    "٦. الخلفيات المدمجة ومعالجة الفيديو والصور" to ("6. Bundled backgrounds and video/image processing" to "6. Latar bawaan dan pemrosesan video/gambar"),
    "٧. نصوص القرآن والترجمات والتفسير (al-moshaf-data)" to ("7. Quran text, translations, and tafsir (al-moshaf-data)" to "7. Teks Al-Qur'an, terjemahan, dan tafsir (al-moshaf-data)"),
    "٨. التلاوات الصوتية للقرّاء (AlQuran.cloud / Islamic Network CDN)" to ("8. Reciters' audio (AlQuran.cloud / Islamic Network CDN)" to "8. Audio para qari (AlQuran.cloud / Islamic Network CDN)"),
    "٩. الخصوصية والأذونات" to ("9. Privacy and permissions" to "9. Privasi dan izin"),
    "وعرض الشرائح" to ("and slideshow" to "dan tayangan slide"),
    "تحكم كامل في شعار قناتك وشكله وحركته وموقعه الدقيق على الفيديو وفي الخاتمة." to ("Full control over your channel logo, its shape, animation, and precise placement on the video and outro." to "Kontrol penuh atas logo kanal, bentuk, animasi, dan posisi tepatnya pada video maupun penutup."),
    "العودة لمشهد التلاوة" to ("Return to recitation preview" to "Kembali ke pratinjau tilawah"),
    "تجربة حركة انتقال الشعار لوسط الخاتمة" to ("Preview the logo's transition to the center of the outro" to "Pratinjau gerakan logo menuju tengah bagian penutup"),
    "تم اختيار شعارك" to ("Your logo is selected" to "Logo Anda telah dipilih"),
    "لم يتم اختيار شعار بعد" to ("No logo selected yet" to "Belum ada logo yang dipilih"),
    "يفضّل صورة PNG بخلفية شفافة أو شعار مربع" to ("A transparent PNG or square logo works best" to "PNG transparan atau logo persegi paling sesuai"),
    "مثال: تلاوات خاشعة تلامس القلوب" to ("Example: heartfelt Quran recitations" to "Contoh: tilawah Al-Qur'an yang menyentuh hati"),
    "اشترك في القناة" to ("Subscribe to the channel" to "Ikuti kanal ini"),
    "إظهار شارة السورة والقارئ" to ("Show surah and reciter badge" to "Tampilkan lencana surah dan qari"),
    "إظهار البسملة في بداية السورة" to ("Show the basmala at the beginning of the surah" to "Tampilkan basmalah di awal surah"),
    "إضافة مقدمة احترافية (١.٦ ثانية)" to ("Add a professional intro (1.6 seconds)" to "Tambahkan intro profesional (1,6 detik)"),
    "إضافة خاتمة «صدق الله العظيم» وانتقال الشعار (٢.٤ ثانية)" to ("Add a 'Allah Almighty has spoken the truth' outro and logo transition (2.4 seconds)" to "Tambahkan penutup 'Mahabenar Allah' dan transisi logo (2,4 detik)"),
    "تحضير التلاوة والصوت" to ("Preparing recitation and audio" to "Menyiapkan tilawah dan audio"),
    "جاري مونتاج الفيديو" to ("Editing video" to "Mengedit video"),
    "دمج الصوت والصورة النهائي..." to ("Final audio/video muxing…" to "Menggabungkan audio/video akhir…"),
    "تم إنتاج الفيديو بنجاح!" to ("Video created successfully!" to "Video berhasil dibuat!"),
    "تعذر إكمال الإنتاج" to ("Could not complete production" to "Produksi tidak dapat diselesaikan"),
    "تعديل الشعار" to ("Edit logo" to "Edit logo"),
    "أضف شعارك" to ("Add your logo" to "Tambahkan logo Anda")
)


private val LICENSE_TEXT: Map<String, Pair<String, String>> = mapOf(
    "montage_terms.details" to (
        "1) Processing is local: videos are produced on your device and are not sent to the developer or any server. Internet access is used only to retrieve Quran text, translations, and recitations when needed.\n" +
            "2) Quran text, translations, and tafsir shown in the video come from the same al-moshaf-data repository (Tanzil, Tafsir Center). Verse text is displayed unchanged and attribution must remain.\n" +
            "3) Recitations are downloaded from the Islamic Network CDN at your request. Their rights belong to the reciters or rights holders and they are not openly licensed. Use is personal or educational; public distribution or monetization requires reviewing the official terms (alquran.cloud/terms-and-conditions) and obtaining permission where required.\n" +
            "4) The reciter must be correctly identified in the video and its description; a recording may not be attributed to another reciter.\n" +
            "5) You are responsible for the rights to any images, videos, or logos you add.\n" +
            "6) Audio downloaded for offline use remains in the app's private storage and can be deleted from Downloads at any time; it may not be re-hosted or redistributed as a library.\n" +
            "7) Do not use the studio to alter Quran verses, disrespect the Quran or reciters, or remove attribution.\n" +
            "8) Ambient effects (rain, wind, waves, river) and mosque reverb are generated in-app by software and use no external audio files.\n" +
            "9) Bundled fonts are licensed under SIL OFL 1.1 and libraries under Apache-2.0; details are in this screen, About app → Licences, and LICENSES." to
        "1) Pemrosesan dilakukan secara lokal: video dibuat di perangkat Anda dan tidak dikirim ke pengembang atau server mana pun. Internet hanya digunakan untuk mengambil teks Al-Qur'an, terjemahan, dan tilawah bila diperlukan.\n" +
            "2) Teks Al-Qur'an, terjemahan, dan tafsir dalam video berasal dari repositori al-moshaf-data yang sama (Tanzil, Tafsir Center). Teks ayat ditampilkan tanpa perubahan dan atribusi harus dipertahankan.\n" +
            "3) Tilawah diunduh dari Islamic Network CDN atas permintaan Anda. Haknya dimiliki qari atau pemegang hak dan tidak berlisensi terbuka. Penggunaan bersifat pribadi atau pendidikan; publikasi umum atau monetisasi mengharuskan Anda meninjau ketentuan resmi (alquran.cloud/terms-and-conditions) dan memperoleh izin bila diperlukan.\n" +
            "4) Nama qari harus dicantumkan dengan benar pada video dan deskripsinya; rekaman tidak boleh dinisbatkan kepada qari lain.\n" +
            "5) Anda bertanggung jawab atas hak gambar, video, atau logo yang Anda tambahkan.\n" +
            "6) Audio yang diunduh untuk penggunaan luring tetap berada di penyimpanan privat aplikasi dan dapat dihapus kapan saja dari menu Unduhan; audio tidak boleh dihosting ulang atau dibagikan sebagai koleksi.\n" +
            "7) Jangan gunakan studio untuk mengubah ayat, menghina Al-Qur'an atau qari, maupun menghapus atribusi.\n" +
            "8) Efek suasana (hujan, angin, ombak, sungai) dan gema masjid dibuat secara digital di dalam aplikasi tanpa berkas audio eksternal.\n" +
            "9) Font bawaan berlisensi SIL OFL 1.1 dan pustaka berlisensi Apache-2.0; rinciannya ada di layar ini, Tentang aplikasi → Lisensi, dan folder LICENSES."
    ),
    "montage_terms.requirements" to (
        "These same terms are shown in the app under About app → Terms and in TERMS_OF_USE.md." to
        "Ketentuan yang sama tersedia di aplikasi pada Tentang aplikasi → Ketentuan dan di TERMS_OF_USE.md."
    ),
    "fonts.details" to (
        "The complete, unmodified font files as published by their authors are bundled locally and used in previews and exported videos." to
        "Berkas font lengkap dan tanpa perubahan sesuai publikasi pembuatnya disertakan secara lokal serta digunakan pada pratinjau dan video hasil ekspor."
    ),
    "fonts.requirements" to (
        "Requirement: do not sell the font files separately or modify and distribute them under reserved names (Scheherazade, SIL, and Josefin Sans). Licence texts and copyright notices are in LICENSES/fonts." to
        "Syarat: jangan menjual berkas font secara terpisah, atau mengubah dan mendistribusikannya dengan nama yang dilindungi (Scheherazade, SIL, dan Josefin Sans). Teks lisensi dan pemberitahuan hak cipta tersedia di LICENSES/fonts."
    ),
    "android_jetpack.details" to (
        "Includes Jetpack Compose, Material 3, Activity, Navigation Compose, DataStore, Lifecycle, and Kotlin Coroutines." to
        "Mencakup Jetpack Compose, Material 3, Activity, Navigation Compose, DataStore, Lifecycle, dan Kotlin Coroutines."
    ),
    "android_jetpack.requirements" to (
        "Requirement: retain the copyright notice and Apache 2.0 licence text when distributing (LICENSES/texts/Apache-2.0.txt)." to
        "Syarat: sertakan pemberitahuan hak cipta dan teks lisensi Apache 2.0 saat mendistribusikan (LICENSES/texts/Apache-2.0.txt)."
    ),
    "network_images.details" to (
        "Used only to retrieve text and recitations from the specified sources (the al-moshaf-data repository, AlQuran.cloud, and Islamic Network CDN) and to display images." to
        "Digunakan hanya untuk mengambil teks dan tilawah dari sumber yang ditentukan (repositori al-moshaf-data, AlQuran.cloud, dan Islamic Network CDN) serta untuk menampilkan gambar."
    ),
    "network_images.requirements" to (
        "Requirement: provide attribution to the Apache License 2.0 (included in LICENSES)." to
        "Syarat: cantumkan atribusi untuk Apache License 2.0 (tersedia di LICENSES)."
    ),
    "dsp_audio.details" to (
        "Ambient effects (rain, breeze, waves, river) and mosque/Haram reverb processing are generated in code in the app; no external audio files are used." to
        "Efek suasana (hujan, angin, ombak, sungai) serta pemrosesan gema masjid/Haram dibuat secara digital di dalam kode aplikasi; tidak ada berkas audio eksternal yang digunakan."
    ),
    "dsp_audio.requirements" to (
        "These effects contain no third-party recordings." to
        "Efek ini tidak menggunakan rekaman pihak ketiga."
    ),
    "visual_assets.details" to (
        "Four backgrounds are bundled with the app (Desert Dawn, Islamic Geometry, Night Mosque, and Mountain Mist). Images and videos you choose are processed locally using system tools and are never uploaded." to
        "Empat latar disertakan dalam aplikasi (Fajar Gurun, Geometri Islami, Masjid Malam, dan Kabut Pegunungan). Gambar dan video pilihan Anda diproses secara lokal menggunakan alat sistem dan tidak pernah diunggah."
    ),
    "visual_assets.requirements" to (
        "You are responsible for images and videos selected from your device. Image asset details are in LICENSES/ASSETS.md." to
        "Anda bertanggung jawab atas gambar dan video yang dipilih dari perangkat Anda. Rincian aset gambar tersedia di LICENSES/ASSETS.md."
    ),
    "alquran_api.details" to (
        "The studio reads from the same source path as the Al-Moshaf reader: files saved on your device first, then the al-moshaf-data repository, then its jsDelivr mirror. Arabic text and the Pickthall and Kemenag translations are from Tanzil; the brief tafsir is from Tafsir Center for Quranic Studies (CC BY 4.0)." to
        "Studio membaca dari jalur sumber yang sama dengan pembaca Al-Moshaf: berkas tersimpan di perangkat Anda terlebih dahulu, lalu repositori al-moshaf-data, kemudian cermin jsDelivr-nya. Teks Arab serta terjemahan Pickthall dan Kemenag berasal dari Tanzil; tafsir ringkas berasal dari Tafsir Center for Quranic Studies (CC BY 4.0)."
    ),
    "alquran_api.requirements" to (
        "Requirement: keep the text unmodified and retain source attribution, links, and licence terms." to
        "Syarat: pertahankan teks tanpa perubahan serta cantumkan atribusi sumber, tautan, dan ketentuan lisensinya."
    ),
    "islamic_network_reciters.details" to (
        "The AlQuran.cloud index is used to discover recordings; files are downloaded exclusively from cdn.islamic.network after verifying HTTPS and the host name, then stored in the app's private storage for offline use (and can be deleted from Downloads). Available reciters: Alafasy, Al-Muaiqly, Abdul Basit, Al-Husary, Al-Minshawi, Al-Shuraim, As-Sudais, and Jibreel." to
        "Indeks AlQuran.cloud digunakan untuk menemukan rekaman; berkas hanya diunduh dari cdn.islamic.network setelah HTTPS dan nama host diverifikasi, lalu disimpan di penyimpanan privat aplikasi untuk penggunaan luring (dan dapat dihapus dari menu Unduhan). Qari yang tersedia: Alafasy, Al-Muaiqly, Abdul Basit, Al-Husary, Al-Minshawi, Al-Shuraim, As-Sudais, dan Jibreel."
    ),
    "islamic_network_reciters.requirements" to (
        "Requirement: identify the reciter correctly, do not claim ownership of or re-host recitations, and review the official terms before any public distribution or monetization." to
        "Syarat: cantumkan identitas qari dengan benar, jangan mengklaim kepemilikan atau menghosting ulang tilawah, dan tinjau ketentuan resmi sebelum publikasi umum atau monetisasi."
    ),
    "privacy_permissions.details" to (
        "• The studio requests no storage or media-reading permissions; photos, videos, and logos are selected using Android Photo Picker.\n• Videos and covers are saved through standard MediaStore.\n• No dynamic code is downloaded or executed.\n• Videos are produced on-device and never uploaded to a server." to
        "• Studio tidak meminta izin membaca penyimpanan atau media; foto, video, dan logo dipilih melalui Android Photo Picker.\n• Video dan sampul disimpan melalui MediaStore standar.\n• Tidak ada kode dinamis yang diunduh atau dijalankan.\n• Video dibuat di perangkat dan tidak pernah diunggah ke server."
    ),
    "privacy_permissions.requirements" to (
        "Full details: About app → Privacy and PRIVACY_POLICY.md." to
        "Rincian lengkap: Tentang aplikasi → Privasi dan PRIVACY_POLICY.md."
    )
)

fun studioLicenseText(id: String, part: String, source: String): String {
    if (AppBridge.lang == "ar") return source
    val translated = LICENSE_TEXT["$id.$part"] ?: return studioText(source)
    return when (AppBridge.lang) {
        "en" -> translated.first
        "id" -> translated.second
        else -> source
    }
}

private fun dynamicText(source: String): Pair<String, String>? {
    fun translate(pattern: String, en: (MatchResult) -> String, id: (MatchResult) -> String): Pair<String, String>? {
        val match = Regex(pattern).matchEntire(source) ?: return null
        return en(match) to id(match)
    }

    return translate("تم تطبيق قالب «(.+)»", { "Applied template “${studioText(it.groupValues[1])}”" }, { "Template “${studioText(it.groupValues[1])}” diterapkan" })
        ?: translate("الحد الأقصى لعرض الشرائح هو (.+) وسائط", { "The slideshow limit is ${it.groupValues[1]} media items" }, { "Batas tayangan slide adalah ${it.groupValues[1]} item media" })
        ?: translate("الحد الأقصى لعرض الشرائح هو (.+) صور", { "The slideshow limit is ${it.groupValues[1]} images" }, { "Batas tayangan slide adalah ${it.groupValues[1]} gambar" })
        ?: translate("سورة (.+) \\((.+)\\)", { "Surah ${it.groupValues[1]} (${it.groupValues[2]})" }, { "Surah ${it.groupValues[1]} (${it.groupValues[2]})" })
        ?: translate("سورة (.+)", { "Surah ${it.groupValues[1]}" }, { "Surah ${it.groupValues[1]}" })
        ?: translate("^(مكية|مدنية) • (.+) آية$", { "${if (it.groupValues[1] == "مكية") "Meccan" else "Medinan"} • ${it.groupValues[2]} verses" }, { "${if (it.groupValues[1] == "مكية") "Makkiyah" else "Madaniyah"} • ${it.groupValues[2]} ayat" })
        ?: translate("آية (.+)", { "Verse ${it.groupValues[1]}" }, { "Ayat ${it.groupValues[1]}" })
        ?: translate("إضافة (.+)", { "Add ${it.groupValues[1]}" }, { "Tambahkan ${it.groupValues[1]}" })
        ?: translate("(.+)ث", { "${it.groupValues[1]}s" }, { "${it.groupValues[1]} dtk" })
        ?: translate("حجم الشعار \\((.+)%\\)", { "Logo size (${it.groupValues[1]}%)" }, { "Ukuran logo (${it.groupValues[1]}%)" })
        ?: translate("شفافية الشعار \\((.+)%\\)", { "Logo opacity (${it.groupValues[1]}%)" }, { "Opasitas logo (${it.groupValues[1]}%)" })
        ?: translate("(\\d+)%  •  الإطار (.+) من (.+)", { "${it.groupValues[1]}% • Frame ${it.groupValues[2]} of ${it.groupValues[3]}" }, { "${it.groupValues[1]}% • Bingkai ${it.groupValues[2]} dari ${it.groupValues[3]}" })
        ?: translate("(.+) آية • ~(.+) ث", { "${it.groupValues[1]} verses • ~${it.groupValues[2]} sec" }, { "${it.groupValues[1]} ayat • ~${it.groupValues[2]} dtk" })
        ?: translate("إنتاج الفيديو \\((.+) • (.+) • (.+)\\)", { "Create video (${it.groupValues[1]} • ${it.groupValues[2]} • ${it.groupValues[3]})" }, { "Buat video (${it.groupValues[1]} • ${it.groupValues[2]} • ${it.groupValues[3]})" })
        ?: translate("سرعة عرض فيديو الخلفية \\((.+)x\\)", { "Background video playback speed (${it.groupValues[1]}x)" }, { "Kecepatan pemutaran video latar (${it.groupValues[1]}x)" })
        ?: translate("مدة الانتقال \\((.+) مللي ثانية\\)", { "Transition duration (${it.groupValues[1]} ms)" }, { "Durasi transisi (${it.groupValues[1]} md)" })
        ?: translate("خلفيات متعددة: فيديو \\+ صور أو كلاهما \\((.+)\\)", { "Multiple backgrounds: video + photos, or both (${it.groupValues[1]})" }, { "Beberapa latar: video + foto, atau keduanya (${it.groupValues[1]})" })
        ?: translate("تعتيم الخلفية \\((.+)%\\)", { "Background dimming (${it.groupValues[1]}%)" }, { "Peredupan latar (${it.groupValues[1]}%)" })
        ?: translate("حجم خط الآيات \\((.+)%\\)", { "Verse text size (${it.groupValues[1]}%)" }, { "Ukuran teks ayat (${it.groupValues[1]}%)" })
        ?: translate("تباعد الأسطر \\((.+)x\\)", { "Line spacing (${it.groupValues[1]}x)" }, { "Jarak antarbaris (${it.groupValues[1]}x)" })
        ?: translate("الموضع العمودي للنص \\((.+)%\\)", { "Text vertical position (${it.groupValues[1]}%)" }, { "Posisi vertikal teks (${it.groupValues[1]}%)" })
        ?: translate("توهج النص الذهبي \\((.+)%\\)", { "Golden text glow (${it.groupValues[1]}%)" }, { "Pendar teks keemasan (${it.groupValues[1]}%)" })
        ?: translate("خلفية صندوق مظلل خلف الآيات \\((.+)%\\)", { "Shaded box background behind verses (${it.groupValues[1]}%)" }, { "Latar kotak berbayang di belakang ayat (${it.groupValues[1]}%)" })
        ?: translate("مستوى الصوت الخلفي \\((.+)%\\)", { "Background audio level (${it.groupValues[1]}%)" }, { "Tingkat audio latar (${it.groupValues[1]}%)" })
}
