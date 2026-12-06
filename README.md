# المصحف — تطبيق قرآن إلكتروني لنظام Android

تطبيق مصحف يعمل بواجهة HTML/JavaScript داخل Android عبر Capacitor. المعرّف هو `com.qatan.quranoffline`، ويوفّر التفسير المختصر بالعربية والإنجليزية والجامع الوجيز بالعربية من مستودع البيانات عند الاتصال. ويضم قسم «مونتاج» كاملًا مبنيًا بـ Jetpack Compose لإنتاج MP4: معاينة التلاوة، الشرائح والصور والفيديو، الانتقالات والحركة والمؤثرات، الترجمة، الهوية والعلامة المائية، المقدمة والخاتمة، الغلاف، المكتبة، الحفظ والمشاركة، وتبويب التراخيص.

## مستودع البيانات

يستخدم التطبيق مستودع البيانات العام [`Abdullah-Qatan-AQ/al-moshaf-data`](https://github.com/Abdullah-Qatan-AQ/al-moshaf-data) كمصدر موحد لصفحات القرآن والترجمات والبحث والتفسير المختصر وتفسير الجامع الوجيز. يقرأ الاستوديو صفحات القرآن وملفات Pickthall وKemenag من المستودع نفسه، ولا يستخدم AlQuran.cloud للنصوص أو الترجمات أو التفاسير. تُحمّل شرائح الجامع الوجيز حسب السورة، وتتحقق الواجهة من SHA-256 لبيان الشرائح ولكل ملف قبل استخدامه، ثم تخزن السور المنزّلة محليًا للعمل دون اتصال. تُنقّى وسوم HTML وخصائص CSS وفق قائمة سماح ضيقة، وتُحوّل إحالات الآيات الصحيحة إلى روابط داخل التطبيق.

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
cp index.html LICENSE THIRD_PARTY_NOTICES.md CONTENT_LICENSE_AUDIT.md QURAN_AUDIO.md www/
cp -R assets www/assets
npx cap add android
npx cap sync android
python3 scripts/configure_capacitor_android.py
npx cap copy android
(cd android && ./gradlew assembleDebug)
```

لإنشاء نسخة محلية بقيم اختبارية دون تعديل المصدر؛ يحقن CI قيم النشر تلقائيًا:

```sh
export APP_VERSION_NAME=dev APP_VERSION_CODE=1
python3 scripts/configure_capacitor_android.py
(cd android && ./gradlew assembleDebug assembleRelease bundleRelease \
  -PversionName="$APP_VERSION_NAME" -PversionCode="$APP_VERSION_CODE")
```

## GitHub Actions والإصدار

- `android_build.yml` يعمل عند كل Push إلى `main`، وكل Pull Request إلى `main`، أو يدويًا. يفحص الرخص والمحتوى وJavaScript، ثم ينشئ APK debug وAPK release غير موقّع وAAB كـ artifacts مؤقتة.
- `automatic_release.yml` يعمل عند كل Push إلى `main` أو يدويًا. يحسب رقم الإصدار التالي من وسوم Git ومسودات GitHub الموجودة، ويحسب `versionCode` بشكل متزايد، ثم يبني APK/AAB موقّعين وينشئ **GitHub Release مسودة فقط**.
- المسودة تحتوي على checksums وبيانات البناء ووصف أولي. راجع APK والوصف ثم اضغط **Publish release** يدويًا.
- `deploy.yml` مخصص لتشغيل بناء موقّع يدويًا، مع خيار مستقل لرفع AAB إلى Google Play Internal Track. الخيار الافتراضي لا يرفع إلى Google Play.

لا تُعدّل ملفات `android/` أو `www/` مباشرة؛ أي تعديل دائم يجب أن يكون في المصدر أو في أحد السكربتات المتعقبة.

### التخزين دون اتصال

في تطبيق Android، تُحفظ صفحات القرآن والتفسير والأذكار والرقية والبيانات المنزّلة كملفات JSON عبر `@capacitor/filesystem` داخل `Directory.Data` الخاصة بالتطبيق، وتُحفظ الإعدادات والعلامات والملاحظات عبر `@capacitor/preferences`. لا يستخدم Android IndexedDB أو localStorage لحفظ المحتوى؛ هذه مسارات بديلة لنسخة الويب فقط.

### قسم مونتاج والتلاوات الصوتية

يتيح قسم «مونتاج» اختيار السورة ونطاق الآيات والقارئ، ومعاينة التلاوة، وإظهار العربية مع ترجمة Pickthall الإنجليزية أو Kemenag الإندونيسية من نفس مستودع التطبيق، وتغيير الخلفيات المحلية أو المخصصة، وإضافة شرائح متعددة وانتقالات وتوقيتات وحركة وألوان وجزيئات وإطار وموجة صوتية، وضبط الشعار والهوية والمقدمة والخاتمة ونداء الإجراء، واختيار 9:16 أو 1:1 أو 16:9 و720p أو1080p وFPS، ثم إنتاج MP4 وتصدير غلاف PNG وحفظ الناتج ومشاركته من المكتبة.

يمكن تنزيل تلاوة سورة أو آيات محددة من واجهة مونتاج أو قسم التنزيلات من `cdn.islamic.network` عبر فهرس AlQuran.cloud؛ ويُستخدم الفهرس لاكتشاف الصوت فقط. تُخزّن الملفات في مساحة التطبيق الخاصة وتدخل في مسار التنزيلات والتنزيل الشامل، ولا تُرفع إلى مستودع البيانات أو تُضمّن تلقائيًا في APK. التسجيلات تبقى حقوقها للقراء أو أصحاب الحقوق، وليست Creative Commons أو ملكًا عامًا؛ راجع [`QURAN_AUDIO.md`](QURAN_AUDIO.md) قبل أي إعادة توزيع أو استخدام تجاري.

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
python3 scripts/check_inline_js.py
python3 scripts/check_bundled_tafsir.py  # يتحقق من ملف التفسير المنشور في مستودع الداتا
python3 scripts/audit_content_licenses.py
python3 scripts/check_repo_hygiene.py
```

## الجاهزية التجارية والخصوصية

أضيفت [`PRIVACY_POLICY.md`](PRIVACY_POLICY.md) و[`TERMS_OF_USE.md`](TERMS_OF_USE.md) و[`COMMERCIAL_READINESS.md`](COMMERCIAL_READINESS.md). سياسة الخصوصية تصف التخزين المحلي والاتصالات الخارجية وعدم وجود حساب أو تحليلات في النسخة الحالية. قبل بيع التطبيق يجب نشر السياسة على رابط عام ثابت، وإكمال Google Play Data safety، وتثبيت مصدر ورخصة كل محتوى خارجي، مع إبقاء إسناد Tafsir Center وTanzil، ومصدر كل نص أذكار أو رقية ليس من إنشاء المشروع مباشرة. الشراء المسبق من Google Play يختلف عن الاشتراكات أو فتح الميزات الرقمية؛ الأخيرة تحتاج Google Play Billing.

## البيانات والرخص

بيانات التفسير العربي والإنجليزي المختصر مستخرجة آليًا من حقلي `QuranTafseer.Mukhtasarar` و`QuranTafseer.Mukhtasaren` في قاعدة Tafsir Center. تفسير الجامع الوجيز (المؤلف الشيخ الدكتور أيمن فاتح آل عامر) محفوظ في المصدر القانوني والشرائح بنصوصه الأصلية مع بيانات السور وإحالاته. يحمّل التطبيق السورة المطلوبة فقط. راجع [`CONTENT_LICENSE_AUDIT.md`](CONTENT_LICENSE_AUDIT.md) و[`THIRD_PARTY_NOTICES.md`](THIRD_PARTY_NOTICES.md) قبل أي توزيع تجاري.

الكود الأصلي وبيانات الأذكار وأسماء الله والرقية التي كتبها المستودع مرخّصة MIT © 2026 Abdullah Qatan. نص القرآن العربي الموزع في مستودع البيانات من Tanzil بترخيص CC BY 3.0 مع منع تغيير النص، والتفسير العربي والإنجليزي من Tafsir Center بترخيص CC BY 4.0، والجامع الوجيز العربي بترخيص CC BY-ND 4.0؛ يقرأ التطبيق جميعها من ملفات المستودع الموحد ولا يستخدم API للتفسير أو الترجمة.

## تنظيف المستودع

المستودع لا يتعقب artifacts أو ملفات Android المولّدة أو أسرار التوقيع. راجع [`SECURITY.md`](SECURITY.md) عند الاشتباه في تسريب، ودوّر أي مفتاح كان مكشوفًا قبل استخدامه مجددًا.

> **حدود اللغات:** خيارات الترجمة في الاستوديو مقتصرة على Pickthall الإنجليزية وKemenag الإندونيسية المتاحة في مستودع البيانات، إضافة إلى العرض الثنائي؛ لا تظهر خيارات فرنسية غير مدعومة.
