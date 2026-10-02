# المصحف — تطبيق قرآن إلكتروني لنظام Android

تطبيق مصحف يعمل بواجهة HTML/JavaScript داخل Android عبر Capacitor. المعرّف هو `com.qatan.quranoffline`، ويضم تفسير **المختصر بالإنجليزية** للعمل دون اتصال، مع توثيق مصادر البيانات والرخص.

## مستودع البيانات

يستخدم التطبيق مستودع البيانات العام [`Abdullah-Qatan-AQ/al-moshaf-data`](https://github.com/Abdullah-Qatan-AQ/al-moshaf-data) كمصدر موحّد لصفحات القرآن العربية والإنجليزية والإندونيسية، والترجمات، والبحث، والتفسير الإنجليزي. لا يستدعي التطبيق AlQuran.cloud للقرآن أو الترجمات أو البحث؛ ويقتصر الاستدعاء الشبكي المتبقي على التفاسير العربية والإندونيسية التي لم تثبت حقوق إعادة توزيعها. ملفات الأذكار وأسماء الله والرقية موجودة في مستودع البيانات لإعادة الاستخدام، لكنها لا تُجلب شبكيًا من التطبيق.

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
mkdir -p www/data/tafsir
cp index.html LICENSE THIRD_PARTY_NOTICES.md CONTENT_LICENSE_AUDIT.md www/
cp data/tafsir/en-mukhtasar.json www/data/tafsir/en-mukhtasar.json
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

في تطبيق Android، تُحفظ صفحات القرآن والتفسير والأذكار والرقية والبيانات المنزّلة عبر `@capacitor/filesystem` داخل `Directory.Data` الخاصة بالتطبيق، وليس في ذاكرة المتصفح أو Cache API. يستخدم إصدار الويب IndexedDB كبديل للمتصفح فقط. أما الإعدادات والعلامات والملاحظات فتُحفظ عبر Capacitor Preferences على Android.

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
python3 scripts/check_bundled_tafsir.py
python3 scripts/audit_content_licenses.py
python3 scripts/check_repo_hygiene.py
```

## البيانات والرخص

بيانات التفسير الإنجليزي مستخرجة آليًا من الحقل `QuranTafseer.Mukhtasaren` في قاعدة Tafsir Center for Quranic Studies. يضم التطبيق JSON فقط ولا يضم قاعدة البيانات الأصلية الكبيرة. ترجمات القرآن الإنجليزية والإندونيسية في مستودع البيانات مصدرها QuranEnc وتبقى خاضعة لشروطه الخاصة بإعادة النشر الحرفي والإسناد والإصدار. راجع [`CONTENT_LICENSE_AUDIT.md`](CONTENT_LICENSE_AUDIT.md) و[`THIRD_PARTY_NOTICES.md`](THIRD_PARTY_NOTICES.md) قبل أي توزيع تجاري.

الكود الأصلي وبيانات الأذكار وأسماء الله والرقية التي كتبها المستودع مرخّصة MIT © 2026 Abdullah Qatan. نص القرآن العربي الموزع في مستودع البيانات من Tanzil بترخيص CC BY 3.0 مع منع تغيير النص، والتفسير الإنجليزي CC BY 4.0. التفاسير العربية والإندونيسية التي يجلبها التطبيق عند الطلب من AlQuran.cloud تخضع لشروط ومصادر مستقلة، ولا تُنسخ إلى مستودع البيانات قبل إثبات حقوق إعادة توزيعها.

## تنظيف المستودع

المستودع لا يتعقب artifacts أو ملفات Android المولّدة أو أسرار التوقيع. راجع [`SECURITY.md`](SECURITY.md) عند الاشتباه في تسريب، ودوّر أي مفتاح كان مكشوفًا قبل استخدامه مجددًا.
