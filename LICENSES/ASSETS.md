# أصول استوديو مونتاج: الخطوط والصور والمكتبات والصوت

آخر مراجعة: 2026-12. الملفات تقع في `android-overlay/app/src/main/res/` ويطبّقها `scripts/integrate_studio_android.py` على مشروع Android المولَّد.

## الخطوط

كلها **SIL Open Font License 1.1**، نسخ كاملة **غير معدّلة** كما نشرها أصحابها في مستودع [google/fonts](https://github.com/google/fonts) (مجلد `ofl/`). النص الأصلي للرخصة وإشعار الحقوق لكل خط في [`fonts/`](fonts/).

| الملف في التطبيق | الخط | الإصدار | حقوق النشر | الاسم المحجوز | نص الرخصة |
|---|---|---|---|---|---|
| `font/amiri.ttf` | Amiri Regular | 1.002 | 2010-2022 The Amiri Project Authors | — | [`fonts/Amiri-OFL.txt`](fonts/Amiri-OFL.txt) |
| `font/scheherazade_new.ttf` | Scheherazade New Regular | 4.500 | 1994-2026 SIL Global | «Scheherazade» و«SIL» | [`fonts/ScheherazadeNew-OFL.txt`](fonts/ScheherazadeNew-OFL.txt) |
| `font/reem_kufi.ttf` | Reem Kufi (متغيّر wght) | 2.000 | 2015-2022 The Reem Kufi Project Authors | «Josefin Sans» | [`fonts/ReemKufi-OFL.txt`](fonts/ReemKufi-OFL.txt) |
| `font/cairo.ttf` | Cairo (متغيّر wght, slnt) | 3.130 | 2009 The Cairo Project Authors | — | [`fonts/Cairo-OFL.txt`](fonts/Cairo-OFL.txt) |

**ملاحظة تصحيحية:** النسخ التي جاءت مع مصدر الاستوديو الأصلي كانت ملفات مصغّرة تحتوي الحروف اللاتينية فقط (دون أي حرف عربي)، فكان النص العربي يُرسم بخط النظام الاحتياطي لا بالخط المختار. استُبدلت بالخطوط الكاملة أعلاه، وهي تتيح الآن ظهور الخط المختار فعلًا في المعاينة والفيديو. لا تُعدَّل هذه الملفات (قصّ/تقليص) لأن Scheherazade New وReem Kufi لهما أسماء محجوزة؛ إن لزم تقليص الحجم فيجب إعادة تسمية الخط المعدَّل.

بصمات SHA-256 (أول 16 خانة): `amiri.ttf` ab391c4147d054c4 · `cairo.ttf` 667c987182391c91 · `reem_kufi.ttf` 33ead1986cd48c13 · `scheherazade_new.ttf` 794bac8dc9e83d1d.

## الصور الخلفية

أربع صور JPEG (768×1376) في `drawable/`:

| الملف | الوصف | SHA-256 (أول 16 خانة) |
|---|---|---|
| `img_bg_desert_dawn.jpg` | فجر الصحراء | 2b7b905a843c0d7a |
| `img_bg_islamic_geo.jpg` | زخرفة إسلامية | f05153c203b3dea8 |
| `img_bg_mosque_night.jpg` | مسجد ليلي | 969a312eaeaf20a3 |
| `img_bg_mountains_mist.jpg` | جبال الضباب | 832af7b871d324b1 |

**الحالة: المصدر والرخصة غير قابلين للتحقق من الملفات نفسها.** لا تحمل الصور أي بيانات وصفية (EXIF/XMP) عن المؤلف أو الرخصة. جاءت ضمن مصدر مشروع استوديو «Quran Shorts Studio» الذي صُدّر من Google AI Studio، وكانت شاشة التراخيص الأصلية للاستوديو تصفها بأنها ملك لمشروع التطبيق. **على مالك المشروع تأكيد أصلها وحقوقها (من أنشأها وبأي أداة وبأي شروط) قبل التوزيع التجاري**، أو استبدالها بصور ذات رخصة موثّقة (CC0 أو ملكية مالك المشروع) بالأسماء نفسها دون تعديل الكود. حُذفت صورة `ic_quran_studio_fg.jpg` لأنها غير مستخدمة.

## المكتبات (Maven)

تُضاف بواسطة `scripts/integrate_studio_android.py` (راجع الإصدارات في السكربت، فهو المرجع):

| المكتبة | الإصدار | الرخصة |
|---|---|---|
| Jetpack Compose BOM (ui, foundation, material3, material-icons-extended) | 2024.09.03 | Apache-2.0 |
| AndroidX Activity-Compose | 1.9.2 | Apache-2.0 |
| AndroidX Navigation-Compose | 2.8.2 | Apache-2.0 |
| AndroidX Lifecycle (runtime / viewmodel-compose) | 2.8.6 | Apache-2.0 |
| AndroidX DataStore Preferences | 1.1.1 | Apache-2.0 |
| Kotlin Coroutines (core / android) | 1.9.0 | Apache-2.0 |
| OkHttp | 4.12.0 | Apache-2.0 |
| Coil Compose | 2.7.0 | Apache-2.0 |
| Kotlin Gradle plugin وCompose compiler plugin (أدوات بناء) | 2.0.21 | Apache-2.0 |

Retrofit وMoshi **غير مستخدمين**. نص الرخصة: [`texts/Apache-2.0.txt`](texts/Apache-2.0.txt). تحقّق من الإصدارات النهائية بعد حلّ الاعتماديات في بناء الإصدار الفعلي.

## الصوت المولَّد برمجيًا

المؤثرات الخلفية (مطر، رياح، أمواج، نهر) وصدى المسجد والحرم تُولَّد داخل `video/AmbientSoundGenerator.kt` بالمعالجة الرقمية للإشارة، دون أي ملف صوتي خارجي، فلا رخصة طرف ثالث عليها.

## ما لا يوزّعه المشروع

- ملفات التلاوات (MP3): تُنزَّل عند طلب المستخدم من Islamic Network CDN وتُحفظ في مساحة التطبيق الخاصة؛ انظر [`../QURAN_AUDIO.md`](../QURAN_AUDIO.md).
- نصوص القرآن والترجمات والتفسير: تُقرأ من مستودع `al-moshaf-data` ولا تُضمَّن في الحزمة؛ انظر [`DATA-AND-CONTENT.md`](DATA-AND-CONTENT.md).
- الصور والفيديوهات والشعارات التي يضيفها المستخدم: مسؤوليته، وتبقى على جهازه.
