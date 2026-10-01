# المصحف — الإصدار الحالي الافتراضي 1.0.5

تطبيق مصحف إلكتروني مبني بواجهة HTML داخل Android/Capacitor. قيمة **1.0.5 / 112** هي القيمة الافتراضية الحالية؛ رُفع `versionCode` فوق آخر إصدار منشور حتى يُقبل كتحديث دون حذف النسخة السابقة. يمكن تمرير `versionName` و`versionCode` إلى Gradle وGitHub Actions في كل تحديث.

## ما يتضمنه الإصدار

تحسين عرض التطبيق على الهواتف والأجهزة الأوسع، مع إتاحة التكبير وتمرير شريط الأقسام أفقياً والتفاف الثيمات على عدة أسطر. يتضمن التطبيق تفسير **المختصر بالإنجليزية** كاملاً للاستخدام دون اتصال، مع ترقيم الآيات والإسناد. أزرار الرجوع في قارئ الأذكار والرقية تعيد إلى قوائم الفئات بدلاً من فتح الفئة المحفوظة تلقائياً. أُضيفت شاشة «عن التطبيق» لشرح الرخص والمصادر.

## التطوير والبناء

```sh
npm ci
mkdir -p www/data/tafsir
cp index.html LICENSE THIRD_PARTY_NOTICES.md CONTENT_LICENSE_AUDIT.md www/
cp data/tafsir/en-mukhtasar.json www/data/tafsir/en-mukhtasar.json
npx cap add android
python3 scripts/configure_capacitor_android.py
npx cap sync android
cd android && ./gradlew assembleDebug
```

لتجهيز إصدار مختلف دون تعديل المصدر:

```sh
export APP_VERSION_NAME=1.0.6 APP_VERSION_CODE=106
python3 scripts/configure_capacitor_android.py
cd android && ./gradlew assembleDebug assembleRelease bundleRelease \
  -PversionName=1.0.6 -PversionCode=106
```

يعمل `automatic_release.yml` تلقائياً عند كل `push` إلى `main`: يحسب النسخة التالية، ويبني APK/AAB موقّعين، ويرفعهما إلى GitHub Release **مسودة** فقط. يظل النشر النهائي بيدك عبر زر **Publish release**. كما يعمل `android_build.yml` للفحص وبناء artifacts عند Push وPull Request.

ملف `data/tafsir/en-mukhtasar.json` مستخرج آلياً من الحقل `QuranTafseer.Mukhtasaren` في قاعدة البيانات الرسمية. لتكرار الاستخراج، نزّل `quran.db` من [Tafsir Center على Hugging Face](https://huggingface.co/datasets/tafsircenter/tafsir-mcp-data) ثم نفّذ:

```sh
python3 scripts/export_english_tafsir.py /path/to/quran.db
```

يرفض السكربت أي قاعدة لا تطابق بصمة SHA-256 المثبتة فيه، ويتحقق من سلامة SQLite ووجود 6,236 مدخلاً غير فارغ. لا تُضمّن قاعدة البيانات الأصلية البالغة نحو 234 MB؛ يضم التطبيق فقط JSON التفسير الإنجليزي.

`python3 scripts/generate_third_party_notices.py --check` يتحقق من جرد رخص npm، و`python3 scripts/check_inline_js.py` يفحص تركيب JavaScript المضمن. يشغّل CI الفحوص قبل البناء، وينشئ artifacts مؤقتة. سير `deploy.yml` اليدوي مخصص للتشغيل عند الحاجة، والرفع إلى Google Play الداخلي معطل افتراضياً ولا يحدث إلا باختيار صريح.

## الرخص وإسناد المحتوى

كود التطبيق الأصلي مرخّص بـ **MIT © 2026 Abdullah Qatan**. تسمح MIT بالاستخدام التجاري وغير التجاري والنسخ والتعديل والتوزيع والترخيص من الباطن والبيع، مع إبقاء إشعار حقوق النشر ونص الرخصة. البرنامج مقدم بلا ضمان. النص الكامل في [`LICENSE`](LICENSE).

يوثق [`THIRD_PARTY_NOTICES.md`](THIRD_PARTY_NOTICES.md) كل الحزم الـ93 وإصداراتها في `package-lock.json`: 69 MIT و11 ISC و10 Blue Oak وواحدة لكل من Apache-2.0 وUnlicense و0BSD. كما يشرح رخصة SIL Open Font License 1.1 للخطوط ورخصة Apache-2.0 لمكتبات AndroidX. تفاصيل البيانات الإنجليزية محفوظة في ملف JSON وإشعاراته.

بيانات التفسير الإنجليزي مستخرجة من قاعدة Tafsir Center for Quranic Studies التي تعلن **CC BY 4.0**؛ الإسناد المطلوب هو “Tafsir Center for Quranic Studies (https://tafsir.net)” مع رابط الرخصة وبيان أن الحقل أعيد ترتيبه إلى JSON. مصدر الطبعة يذكر King Fahd Complex for the Printing of the Holy Quran. ينص ملف `DATA_SOURCES.md` لدى المصدر أيضاً على أن إعادة التوزيع التجاري لنصوص التفسير تتطلب إذن أصحاب الحقوق؛ وبسبب هذا القيد الإضافي، **لا تعتبر النسخة مصفّاة تجارياً حتى تأكيد الحق كتابياً**.

محتوى الأذكار والرقية غير المنسوب إلى مصدر محدد في هذا المستودع أصلي ومرخّص MIT © Abdullah Qatan مع الكود. أما بيانات القرآن والترجمات والصوت التي يطلبها التطبيق من AlQuran.cloud فتخضع لشروط ومصادر مستقلة؛ لا يعني الإسناد أنها أصبحت MIT أو CC BY. راجع [`CONTENT_LICENSE_AUDIT.md`](CONTENT_LICENSE_AUDIT.md) و[شروط AlQuran.cloud](https://alquran.cloud/terms-and-conditions) و[`THIRD_PARTY_NOTICES.md`](THIRD_PARTY_NOTICES.md).

## التوقيع وأمن النشر

لا تُحفظ مفاتيح التوقيع أو كلمات المرور في الشجرة الحالية؛ يستخدم البناء متغيرات GitHub Actions Secrets: `ANDROID_KEYSTORE_BASE64` و`ANDROID_KEYSTORE_PASSWORD` و`ANDROID_KEY_PASSWORD` و`ANDROID_KEY_ALIAS` و`PLAY_STORE_JSON_KEY`. لا تضع أي قيمة سرية في Issues أو Pull Requests أو ملفات المستودع. يجب أن يكون keystore المرفوع هو نفسه المستخدم في الإصدارات السابقة حتى تُقبل التحديثات.

لإضافة الأسرار من جهازك دون إرسالها في المحادثة، استخرج نسخة keystore الصحيحة محلياً ثم نفّذ:

```sh
base64 -w0 /path/to/quran-release.keystore | gh secret set ANDROID_KEYSTORE_BASE64 --repo Abdullah-Qatan-AQ/al-moshaf-
printf '%s' 'ضع كلمة مرور keystore هنا' | gh secret set ANDROID_KEYSTORE_PASSWORD --repo Abdullah-Qatan-AQ/al-moshaf-
printf '%s' 'ضع كلمة مرور المفتاح هنا' | gh secret set ANDROID_KEY_PASSWORD --repo Abdullah-Qatan-AQ/al-moshaf-
printf '%s' 'اسم alias، مثل quran_alias' | gh secret set ANDROID_KEY_ALIAS --repo Abdullah-Qatan-AQ/al-moshaf-
```

يمكن تنفيذ ذلك من **GitHub → Settings → Secrets and variables → Actions → New repository secret** بدلاً من CLI. لا ترسل كلمات المرور أو ملف keystore لي؛ يكفي أن تضيفها بنفسك ثم تعيد تشغيل workflow.

## وصف الإصدار

ينشئ workflow التلقائي مسودة مع وصف أولي وروابط APK/AAB. راجع الوصف واختبر APK ثم اضغط **Publish release**. لا يرفع AAB إلى Google Play تلقائياً؛ رفع المتجر يظل خطوة يدوية محمية.
