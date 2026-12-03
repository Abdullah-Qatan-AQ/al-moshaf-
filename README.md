# المصحف — تطبيق قرآن إلكتروني لنظام Android

تطبيق مصحف يعمل بواجهة HTML/JavaScript داخل Android عبر Capacitor. المعرّف هو `com.qatan.quranoffline`، ويوفّر التفسير المختصر بالعربية والإنجليزية والجامع الوجيز بالعربية من مستودع البيانات عند الاتصال، ويمكن تنزيل مصادر التفسير من داخل التطبيق للعمل دون اتصال، مع توثيق بيانات المصدر والرخص.

## مستودع البيانات

يستخدم التطبيق مستودع البيانات العام [`Abdullah-Qatan-AQ/al-moshaf-data`](https://github.com/Abdullah-Qatan-AQ/al-moshaf-data) كمصدر موحد لصفحات القرآن والبحث والتفسير المختصر وتفسير الجامع الوجيز. تُحمّل شرائح الجامع الوجيز حسب السورة، وتتحقق الواجهة من SHA-256 لبيان الشرائح ولكل ملف قبل استخدامه، ثم تخزن السور المنزّلة محليًا للعمل دون اتصال. تُنقّى وسوم HTML وخصائص CSS وفق قائمة سماح ضيقة، وتُحوّل إحالات الآيات الصحيحة إلى روابط داخل التطبيق. إذا تعذر مستودع القرآن أو نقص ملفه، يستخدم التطبيق AlQuran.cloud كـ API طوارئ للنص العربي فقط.

## متطلبات البناء

- Node.js 22 وnpm
- Python 3
- Java 21
- Android SDK 35 وBuild Tools 35.0.0
- اتصال بالإنترنت لأول تثبيت للاعتماديات وCapacitor

## بناء نسخة محلية

المجلدان `www/` و`android/` ناتجان مؤقتان وغير متعقّبين في Git. أنشئهما من المصدر قبل البناء:

```sh
npm ci
cp index.html styles.css LICENSE THIRD_PARTY_NOTICES.md CONTENT_LICENSE_AUDIT.md www/
mkdir -p www/features
cp features/*.html features/*.css features/*.js www/features/
mkdir -p www/features/pages
cp features/pages/*.html www/features/pages/
npx cap add android
npx cap sync android
python3 scripts/configure_capacitor_android.py
cp android-template/build.gradle android/build.gradle
cp app/build.gradle android/app/build.gradle
cp android-template/app/src/main/java/com/qatan/quranoffline/MainActivity.java android/app/src/main/java/com/qatan/quranoffline/MainActivity.java
cp android-template/app/src/main/java/com/qatan/quranoffline/QuranLabPlugin.kt android/app/src/main/java/com/qatan/quranoffline/QuranLabPlugin.kt
npx cap copy android
(cd android && ./gradlew assembleDebug -PquranlabKey="$QURANLAB_KEY")
```

لإنشاء نسخة محلية بقيم اختبارية دون تعديل المصدر؛ يحقن CI قيم النشر تلقائيًا:

```sh
export APP_VERSION_NAME=dev APP_VERSION_CODE=1
python3 scripts/configure_capacitor_android.py
  (cd android && ./gradlew assembleDebug assembleRelease bundleRelease \
  -PversionName="$APP_VERSION_NAME" -PversionCode="$APP_VERSION_CODE" \
  -PquranlabKey="$QURANLAB_KEY")
```

## GitHub Actions والإصدار

- `android_build.yml` يعمل عند كل Pull Request إلى `main` أو يدويًا. يفحص الاختبارات والرخص والمحتوى وJavaScript، ثم ينشئ APK debug وAPK release غير موقّع وAAB كـ artifacts مؤقتة.
- `automatic_release.yml` يعمل عند كل Push إلى `main` أو يدويًا. يحسب رقم الإصدار التالي من وسوم Git ومسودات GitHub الموجودة، ويحسب `versionCode` بشكل متزايد، ثم يبني APK/AAB موقّعين وينشئ **GitHub Release مسودة فقط**.
- المسودة تحتوي على checksums وبيانات البناء ووصف أولي. راجع APK والوصف ثم اضغط **Publish release** يدويًا.
- `deploy.yml` مخصص لتشغيل بناء موقّع يدويًا، مع خيار مستقل لرفع AAB إلى Google Play Internal Track. الخيار الافتراضي لا يرفع إلى Google Play.

لا تُعدّل ملفات `android/` أو `www/` مباشرة؛ أي تعديل دائم يجب أن يكون في المصدر أو في أحد السكربتات المتعقبة.

صفحات التطبيق مفصولة إلى ملفات HTML مستقلة داخل `features/pages/`، ويُحمّلها التطبيق محليًا قبل التهيئة. غلاف التطبيق موجود في `features/layout.html`، والمنطق العام في `features/app.js`، والتنسيق العام في `styles.css`، وقسم التحفيظ وملفاته المساندة في `features/tahfiz.html` و`features/tahfiz.css` و`features/tahfiz.js`. تُنسخ ملفات الواجهة جميعها إلى `www/` عند البناء.

### التعرف القرآني عبر Quran Lab

يستخدم Android SDK الرسمي `ai.quranlab:tajweedformer:4.0.5` عبر جسر Capacitor باسم `QuranLabPlugin`. النموذج مشفّر ويُنزّل ويدقّق بواسطة SDK عند أول استخدام (`client.model()`)، ثم يعمل على الجهاز؛ لا توجد أوزان أو ملفات Whisper داخل المستودع أو حزمة التطبيق. يحتاج أول تشغيل إلى اتصال، ويبلغ التنزيل التقريبي 55.5 MB، بينما يتطلب الاستخدام Android API 26 أو أحدث وبيئة ABI مناسبة.

يتجاهل قسم التحفيظ كل مقطع لا يصنّفه QuranLab كلامًا، ولا يعرض نص التفريغ أو معرّفات الرموز اللاتينية. أثناء القراءة يطابق معرّفات الرموز المستقرة مع وحدات مرجع الآيات الرسمي لتحديث مؤشر موضع القراءة وكشف الكلمات تدريجيًا؛ لا يعتمد على عدّ كلمات `chunk.decoded.text` ولا يستخدم المطابقة للحكم على صحة التلاوة. بعد انتهاء المحاولة وحده يمكن للمتعلم تفعيل تنبيهات تجريبية اختيارية؛ تُشغّل محليًا على كامل الرؤوس ومعايرة النموذج ومرجع الآية، ولا تظهر أي علامة ما لم تطابق بصمة المعايرة متجهات QuranLab المنشورة. التنبيهات الحالية موسومة بأنها غير معتمدة، ولا توقف القراءة عند الخطأ ولا تستبدل المعلّم. تبقى مراجعة الآيات والتكرار والتقييمات اليدوية محلية. يطلب `model.listen()` إذن الميكروفون وفق Android، وتبقى شاشة موافقة QuranLab كما هي؛ يرسل SDK تحليلات مجهولة مفعّلة دائمًا وقد يعرض للمتعلم ورقة اختيار مشاركة التسجيلات.

### التخزين دون اتصال

في تطبيق Android، تُحفظ صفحات القرآن والتفسير والأذكار والرقية والبيانات المنزّلة كملفات JSON عبر `@capacitor/filesystem` داخل `Directory.Data` الخاصة بالتطبيق، وتُحفظ الإعدادات والعلامات والملاحظات عبر `@capacitor/preferences`. لا يستخدم Android IndexedDB أو localStorage لحفظ المحتوى؛ هذه مسارات بديلة لنسخة الويب فقط.

## إعداد أسرار التوقيع

لا توجد مفاتيح أو كلمات مرور أو ملفات إعداد خاصة في المستودع. يحتاج الإصدار الموقّع إلى أسرار GitHub Actions التالية:

- `ANDROID_KEYSTORE_BASE64` — محتوى keystore الصحيح بعد ترميزه Base64.
- `ANDROID_KEYSTORE_PASSWORD` — كلمة مرور keystore.
- `ANDROID_KEY_PASSWORD` — اختياري؛ يُستخدم فقط إذا اختلفت كلمة مرور المفتاح عن كلمة مرور keystore.
- `ANDROID_KEY_ALIAS` — اختياري إذا أمكن اكتشاف alias تلقائيًا؛ مطلوب عند وجود أكثر من مفتاح.
- `PLAY_STORE_JSON_KEY` — مطلوب فقط عند اختيار الرفع اليدوي إلى Google Play.

أضفها من **GitHub → Settings → Secrets and variables → Actions**. لا ترسل القيم في Issues أو Pull Requests أو المحادثات، ولا ترفع ملف keystore نفسه.

مثال آمن من جهازك المحلي، دون وضع القيمة في سجل الأوامر:

```sh
base64 -w0 /path/to/quran-release.keystore | gh secret set ANDROID_KEYSTORE_BASE64 --repo Abdullah-Qatan-AQ/al-moshaf-
read -rsp 'Keystore password: ' secret; printf '\n'; printf '%s' "$secret" | gh secret set ANDROID_KEYSTORE_PASSWORD --repo Abdullah-Qatan-AQ/al-moshaf-; unset secret
```

قبل اعتماد إصدار تحديث، يجب أن يكون keystore هو نفسه المستخدم في الإصدارات السابقة؛ يتحقق workflow من بصمة شهادة التوقيع ومن سلامة APK عبر `apksigner`.

## فحوص الجودة

```sh
python3 scripts/generate_third_party_notices.py --check
node --test tests/*.test.cjs
python3 scripts/check_inline_js.py
python3 scripts/check_bundled_tafsir.py  # يتحقق من ملف التفسير المنشور في مستودع الداتا
python3 scripts/audit_content_licenses.py
python3 scripts/check_repo_hygiene.py
```

## الجاهزية التجارية والخصوصية

أضيفت [`PRIVACY_POLICY.md`](PRIVACY_POLICY.md) و[`TERMS_OF_USE.md`](TERMS_OF_USE.md) و[`COMMERCIAL_READINESS.md`](COMMERCIAL_READINESS.md). سياسة الخصوصية تصف التخزين المحلي وQuran Lab والاتصالات الخارجية. قبل بيع التطبيق يجب نشر السياسة على رابط عام ثابت، وإكمال Google Play Data safety، وتثبيت مصدر ورخصة كل محتوى خارجي، مع إبقاء إسناد Tafsir Center وTanzil، ومصدر كل نص أذكار أو رقية ليس من إنشاء المشروع مباشرة. الشراء المسبق من Google Play يختلف عن الاشتراكات أو فتح الميزات الرقمية؛ الأخيرة تحتاج Google Play Billing.

## البيانات والرخص

بيانات التفسير العربي والإنجليزي المختصر مستخرجة آليًا من حقلي `QuranTafseer.Mukhtasarar` و`QuranTafseer.Mukhtasaren` في قاعدة Tafsir Center. تفسير الجامع الوجيز (المؤلف الشيخ الدكتور أيمن فاتح آل عامر) محفوظ في المصدر القانوني والشرائح بنصوصه الأصلية مع بيانات السور وإحالاته. يحمّل التطبيق السورة المطلوبة فقط. راجع [`CONTENT_LICENSE_AUDIT.md`](CONTENT_LICENSE_AUDIT.md) و[`THIRD_PARTY_NOTICES.md`](THIRD_PARTY_NOTICES.md) قبل أي توزيع تجاري.

الكود الأصلي وبيانات الأذكار وأسماء الله والرقية التي كتبها المستودع مرخّصة MIT © 2026 Abdullah Qatan. نص القرآن العربي الموزع في مستودع البيانات من Tanzil بترخيص CC BY 3.0 مع منع تغيير النص، والتفسير العربي والإنجليزي من Tafsir Center بترخيص CC BY 4.0، والجامع الوجيز العربي بترخيص CC BY-ND 4.0؛ يقرأ التطبيق جميعها من ملفات المستودع الموحد ولا يستخدم API للتفسير أو الترجمة.

## تنظيف المستودع

المستودع لا يتعقب artifacts أو ملفات Android المولّدة أو أسرار التوقيع. راجع [`SECURITY.md`](SECURITY.md) عند الاشتباه في تسريب، ودوّر أي مفتاح كان مكشوفًا قبل استخدامه مجددًا.

> **حدود اللغات:** مستودع البيانات الحالي يحتوي تفسيرًا عربيًا وإنجليزيًا فقط بترخيص CC BY 4.0. لا يعرض التطبيق تفسيرًا إندونيسيًا غير موجود في البيانات؛ عند اختيار Bahasa Indonesia تبقى الواجهة إندونيسية ويظهر مصدر التفسير غير متاح بدل عرض نص بلغة خاطئة.
