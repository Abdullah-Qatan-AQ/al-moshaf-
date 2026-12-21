# android-overlay — استوديو «مونتاج» الأصلي

هذا المجلد هو **المصدر الأصلي لاستوديو مونتاج** (Kotlin + Jetpack Compose). لا يُبنى مباشرة؛ لأن `android/` يُولَّد في كل بناء (`npx cap add android`)، يطبّق السكربت [`scripts/integrate_studio_android.py`](../scripts/integrate_studio_android.py) هذه الطبقة على المشروع المولَّد.

```text
android-overlay/app/src/main/
├── java/com/qatan/quranoffline/studio/
│   ├── MontageComposeActivity.kt   نشاط الاستوديو (Compose)
│   ├── MontagePlugin.kt            إضافة Capacitor باسم "Montage" (الجسر مع الويب)
│   ├── AppBridge.kt                اللغة/الثيم/القسم/الآيات القادمة من التطبيق
│   ├── data/                       AppDataSource (مسار القراءة نفسه)، AudioStore، QuranRepository، QuranCatalog
│   ├── model/ ui/ video/ audio/ …  الشاشات والتصدير (MediaCodec) والمعالجة الصوتية
└── res/  font/ (Amiri, Scheherazade New, Reem Kufi, Cairo — OFL كاملة غير معدّلة)، drawable/ (الخلفيات)، values/
```

## ما يفعله السكربت

1. ينسخ `java/` و`res/` إلى `android/app/src/main/`.
2. يكتب `MainActivity.java` بحيث يسجّل `MontagePlugin` قبل `super.onCreate`.
3. يضيف `MontageComposeActivity` إلى `AndroidManifest.xml` ومسارات FileProvider (`saved_videos` و`exported_videos`).
4. يعدّل `android/build.gradle` و`android/app/build.gradle`: إضافات Kotlin وCompose compiler (2.0.21)، `buildFeatures { compose true }`، `jvmTarget 21`، والاعتماديات (Compose BOM 2024.09.03، Activity 1.9.2، Navigation 2.8.2، Lifecycle 2.8.6، DataStore 1.1.1، Coroutines 1.9.0، OkHttp 4.12.0، Coil 2.7.0)، ويرفع ذاكرة Gradle إلى 3 GB.
5. `--verify` يتحقق من وجود كل ما سبق دون تعديل. التنفيذ المتكرر آمن.

## عقد إضافة Capacitor `Montage`

| الدالة | المعاملات | النتيجة |
|---|---|---|
| `isAvailable()` | — | `{available: true}` |
| `open(opts)` | `lang` (`ar`/`en`/`id`)، `theme`، `section` (`studio`/`branding`/`library`/`licenses`)، `surah`، `fromAyah`، `toAyah` | يفتح الاستوديو |
| `getReciters()` | — | `{reciters:[{id,name,nameEn,edition,…}]}` |
| `audioStatus({reciter?})` | معرّف القارئ (اختياري) | `{ayahsHave, ayahsTotal, bytes, surahsComplete, surahs:{n:{have,total}}}` أو قائمة لكل القرّاء |
| `downloadAudio({reciter, surahs})` | `surahs`: `'all'` أو مصفوفة أرقام | `{reciter, downloaded, skipped, failed, bytes, cancelled}` + الحدث `audioProgress` `{reciter, surah, surahsDone, surahsTotal, ayahsDone, ayahsTotal}` |
| `playRecitation({reciter, ayahs, repeatCount})` | `ayahs`: مصفوفة `{surah, ayah}` (حتى 286 آية)، و`repeatCount`: من 1 إلى 10، أو 0 للتكرار المستمر | ينزّل الآيات المطلوبة الناقصة إلى `AudioStore` ثم يشغّلها بالتتابع؛ الحدث `readerPlaybackState` يبلّغ التجهيز والتشغيل والدورة والتوقف والإكمال أو خطأ مفصل |
| `pauseRecitation()` / `resumeRecitation()` / `stopRecitation()` | — | إيقاف مؤقت أو استئناف أو إيقاف تشغيل قارئ المصحف |
| `cancelAudioDownload()` | — | يوقف التنزيل الجاري |
| `deleteAudio({reciter, surah?})` | | `{freedBytes}` |

تنزيل واحد فقط في الوقت نفسه؛ طلب ثانٍ يُرفض بالخطأ `busy`.

## مصدر البيانات

`data/AppDataSource.kt` يقرأ من المسار نفسه الذي يستخدمه قارئ المصحف: ملفات `filesDir/mushaf-data/` أولًا (نفس ترميز الأسماء في `app.js`)، ثم `raw.githubusercontent.com/Abdullah-Qatan-AQ/al-moshaf-data`، ثم jsDelivr. تلاوات القارئ ومونتاج في المخزن المشترك `filesDir/montage_audio/<edition>/<SSS>/<AAA>.mp3`.

## ملاحظات

- ألوان واجهة الاستوديو تتبع ثيم التطبيق (`ui/theme/Color.kt`)، أما معاينة الفيديو والتصدير فألوان ثابتة (`Video*`) لتطابق الناتج.
- نصوص واجهة الاستوديو عربية حاليًا؛ تعريبها/ترجمتها عمل مستقبلي (`values/studio_strings.xml` ونصوص Kotlin المباشرة).
- لا تضف ملفات خطوط معدّلة/مصغّرة دون مراجعة [`LICENSES/ASSETS.md`](../LICENSES/ASSETS.md).
