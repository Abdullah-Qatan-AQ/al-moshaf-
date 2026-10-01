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
export APP_VERSION_NAME=1.0.6 APP_VERSION_CODE=110006
python3 scripts/configure_capacitor_android.py
cd android && ./gradlew assembleDebug assembleRelease bundleRelease \
  -PversionName=1.0.6 -PversionCode=110006
```

يعمل `automatic_release.yml` تلقائياً عند كل `push` إلى `main`: يزيد رقم patch من آخر tag `v1.*`، ويحسب `versionCode`، ويضع النسخة نفسها داخل التطبيق وحزمة Android، ثم يبني APK/AAB موقّعين. ينشئ GitHub Release **مسودة فقط** مع وصف أولي وملفات checksums وبيانات البناء؛ راجع الملفات واكتب وصفك ثم انشرها بنفسك بزر **Publish release**. يعمل `android_build.yml` للفحوص وبناء نسخة CI باستخدام ترقيم تلقائي مماثل عند Push وPull Request. لا يجري رفعاً تلقائياً إلى Google Play.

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

لا تُحفظ مفاتيح التوقيع أو كلمات المرور في شجرة الملفات الحالية. يستخدم البناء أسرار GitHub Actions `ANDROID_KEYSTORE_BASE64` و`ANDROID_KEYSTORE_PASSWORD`، ويقبل `ANDROID_KEY_PASSWORD` اختيارياً (افتراضه كلمة مرور المخزن). يحاول workflow استخراج alias لمدخل المفتاح الخاص من keystore؛ ويمكن تحديده صراحةً بسر `ANDROID_KEY_ALIAS` إذا كان الملف يحوي أكثر من مفتاح أو تعذر اكتشافه. يجب أن يكون keystore هو نفسه المستخدم في الإصدارات السابقة حتى تُقبل التحديثات. لا ترسل المفتاح أو كلمات المرور في Issues أو Pull Requests أو المحادثات.

لإضافة/تحديث الأسرار بنفسك، افتح **GitHub → المستودع → Settings → Secrets and variables → Actions → New repository secret**. أدخل اسم السر وقيمته مباشرة في GitHub. لإنشاء `ANDROID_KEYSTORE_BASE64` من ملف keystore الصحيح محلياً على Linux:

```sh
base64 -w0 /path/to/quran-release.keystore | gh secret set ANDROID_KEYSTORE_BASE64 --repo Abdullah-Qatan-AQ/al-moshaf-
```

لـCLI، يمكن إدخال كلمة المرور دون إظهارها أو وضعها في سجل الأوامر:
```sh
read -rsp 'Keystore password: ' secret; printf '\n'; printf '%s' "$secret" | gh secret set ANDROID_KEYSTORE_PASSWORD --repo Abdullah-Qatan-AQ/al-moshaf-; unset secret
```
إذا لم يكن `ANDROID_KEY_PASSWORD` هو نفسه كلمة مرور keystore، أضف السر بقيمته الصحيحة. إذا احتوى الملف على مفاتيح متعددة أو تعذر اكتشاف alias، أضف `ANDROID_KEY_ALIAS` بقيمة alias الصحيح. لا ترفع ملف keystore نفسه إلى المستودع ولا ترسل المفتاح أو كلمات المرور لي؛ بعد إعداد الأسرار، أعد تشغيل الـworkflow من **Actions**.

## وصف الإصدار

ينشئ workflow التلقائي مسودة مع وصف أولي وروابط APK/AAB. راجع الوصف واختبر APK ثم اضغط **Publish release**. لا يرفع AAB إلى Google Play تلقائياً؛ رفع المتجر يظل خطوة يدوية محمية.
