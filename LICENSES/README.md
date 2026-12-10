# التراخيص — Al-Moshaf / المصحف الإلكتروني

هذا المجلد يجمع نصوص الرخص وإشعارات حقوق النشر لكل ما يوزّعه التطبيق أو يعرضه، بما فيها استوديو «مونتاج». الجرد المفصّل للاعتماديات في [`THIRD_PARTY_NOTICES.md`](../THIRD_PARTY_NOTICES.md)، وملخصه معروض داخل التطبيق في **عن التطبيق ← التراخيص**.

> توثيق تقني وليس استشارة قانونية. راجع [`COMMERCIAL_READINESS.md`](../COMMERCIAL_READINESS.md) قبل أي توزيع تجاري.

## فهرس الرخص

| المكوّن | الرخصة | النص الكامل | أين يُستخدم |
|---|---|---|---|
| كود التطبيق (الويب + جسر Android + استوديو مونتاج) وبيانات الأذكار والأسماء والرقية | MIT © 2026 Abdullah Qatan | [`../LICENSE`](../LICENSE) · [`texts/MIT.txt`](texts/MIT.txt) | التطبيق كله |
| Capacitor وإضافاته (`@capacitor/*`) | MIT | [`texts/MIT.txt`](texts/MIT.txt) | غلاف Android |
| مكتبات AndroidX وJetpack Compose وKotlin Coroutines وOkHttp وCoil | Apache-2.0 | [`texts/Apache-2.0.txt`](texts/Apache-2.0.txt) | استوديو مونتاج |
| خطوط Amiri وCairo وReem Kufi وScheherazade New | SIL OFL 1.1 | [`texts/OFL-1.1.txt`](texts/OFL-1.1.txt) + إشعار كل خط في [`fonts/`](fonts/) | استوديو مونتاج (المعاينة والفيديو) |
| خطوط Amiri وNoto Naskh Arabic وHarmattan (Google Fonts) | SIL OFL 1.1 | [`texts/OFL-1.1.txt`](texts/OFL-1.1.txt) | واجهة التطبيق |
| نص القرآن العربي (Tanzil) | CC BY 3.0 | [`texts/CC-BY-3.0.txt`](texts/CC-BY-3.0.txt) | القارئ + مونتاج |
| ترجمتا Pickthall وKemenag (Tanzil، عبر al-moshaf-data) | CC BY 3.0 (بحسب بيانات المستودع) | [`texts/CC-BY-3.0.txt`](texts/CC-BY-3.0.txt) | القارئ + مونتاج |
| التفسير المختصر (Tafsir Center for Quranic Studies) | CC BY 4.0 | [`texts/CC-BY-4.0.txt`](texts/CC-BY-4.0.txt) | القارئ + مونتاج |
| الجامع الوجيز (الشيخ الدكتور أيمن فاتح آل عامر) | CC BY-ND 4.0 | [`texts/CC-BY-ND-4.0.txt`](texts/CC-BY-ND-4.0.txt) | قارئ التفسير فقط (لا يدخل مونتاج) |
| التلاوات (Islamic Network CDN) | **ليست رخصة مفتوحة** — حقوق القرّاء/أصحاب الحقوق | [`../QURAN_AUDIO.md`](../QURAN_AUDIO.md) | مونتاج (تُنزَّل عند الطلب فقط) |
| الصور الخلفية الأربع لمونتاج | غير موثّقة المصدر — انظر التفاصيل | [`ASSETS.md`](ASSETS.md#الصور-الخلفية) | مونتاج |
| المؤثرات الصوتية وصدى المسجد | مولَّدة برمجيًا (لا ملفات) | [`ASSETS.md`](ASSETS.md#الصوت-المولَّد-برمجيًا) | مونتاج |

## ملفات هذا المجلد

- [`ASSETS.md`](ASSETS.md) — الخطوط والصور والمكتبات والصوت المولَّد: المصدر والإصدار والبصمة وملاحظات الرخصة.
- [`DATA-AND-CONTENT.md`](DATA-AND-CONTENT.md) — إسناد النصوص والترجمات والتفسير والتلاوات وبيانات التغييرات المطلوبة.
- [`fonts/`](fonts/) — نص OFL الأصلي مع إشعار حقوق النشر لكل خط كما نشره أصحابه.
- [`texts/`](texts/) — النصوص النموذجية للرخص (SPDX license-list-data).

## قواعد يجب الحفاظ عليها عند التوزيع

1. إبقاء نص رخصة MIT وإشعار حقوق النشر مع الكود، وإشعار Apache-2.0 مع مكتبات الاستوديو.
2. عدم بيع الخطوط منفردة، وعدم تعديلها وتوزيعها بأسمائها المحجوزة (Scheherazade وSIL وJosefin Sans)؛ الملفات المضمّنة غير معدّلة.
3. عرض نص القرآن دون تغيير، مع إسناد Tanzil وTafsir Center وروابط الرخص وبيان التغييرات (إعادة تنسيق JSON) — وهي معروضة في **عن التطبيق**.
4. عدم تضمين ملفات الصوت (MP3) في المستودع أو الحزمة أو أي مرآة؛ وإبقاء اسم القارئ صحيحًا في أي فيديو.
