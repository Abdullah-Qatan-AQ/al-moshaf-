#!/usr/bin/env python3
"""Generate or validate the third-party notices from npm and Android declarations."""
from __future__ import annotations

import json
import re
import sys
from collections import defaultdict
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
LOCK = ROOT / "package-lock.json"
APP_GRADLE = ROOT / "app/build.gradle"
ROOT_GRADLE = ROOT / "build.gradle"
OUTPUT = ROOT / "THIRD_PARTY_NOTICES.md"
LICENSE_URLS = {
    "0BSD": "https://spdx.org/licenses/0BSD.html",
    "Apache-2.0": "https://spdx.org/licenses/Apache-2.0.html",
    "BlueOak-1.0.0": "https://opensource.org/license/blueoak-1-0-0",
    "ISC": "https://spdx.org/licenses/ISC.html",
    "MIT": "https://spdx.org/licenses/MIT.html",
    "Unlicense": "https://spdx.org/licenses/Unlicense.html",
}
EXPLANATIONS = {
    "0BSD": "تسمح بالاستخدام والنسخ والتعديل والتوزيع، مع استبعاد الضمان.",
    "Apache-2.0": "تسمح بالاستخدام والتعديل وإعادة التوزيع، وتتضمن منحة براءة اختراع؛ يجب حفظ نص الرخصة والإشعارات وبيان التعديلات ذات الصلة. لا تمنح حقوق العلامات التجارية.",
    "BlueOak-1.0.0": "رخصة متساهلة تتضمن أحكامًا للبراءات؛ راجع نصها وإشعارات الحزمة. تُقدّم دون ضمان.",
    "ISC": "تسمح بالاستخدام والنسخ والتعديل والتوزيع مع حفظ إشعار الحقوق والإذن؛ دون ضمان.",
    "MIT": "تسمح بالاستخدام والتعديل وإعادة التوزيع مع حفظ إشعار الحقوق ونص الرخصة؛ دون ضمان.",
    "Unlicense": "تعبّر عن إتاحة العمل للملك العام بالقدر الذي يسمح به القانون، مع أحكام بديلة؛ دون ضمان.",
}


def npm_groups() -> dict[str, list[str]]:
    lock = json.loads(LOCK.read_text(encoding="utf-8"))
    groups: dict[str, list[str]] = defaultdict(list)
    for package_path, package in lock.get("packages", {}).items():
        if "node_modules/" not in package_path:
            continue
        license_id = package.get("license", "UNKNOWN")
        if isinstance(license_id, list):
            license_id = " OR ".join(license_id)
        name = package_path.rsplit("node_modules/", 1)[-1]
        groups[str(license_id)].append(f"`{name}@{package.get('version', 'unknown')}`")
    return groups


def android_dependencies() -> list[tuple[str, str]]:
    source = APP_GRADLE.read_text(encoding="utf-8")
    dependencies: list[tuple[str, str]] = []
    pattern = re.compile(r"^\s*implementation\s+(?:platform\()?['\"]([^'\"]+)['\"]", re.MULTILINE)
    for coordinate in pattern.findall(source):
        parts = coordinate.split(":")
        if len(parts) == 3:
            group, artifact, version = parts
            if artifact == "compose-bom":
                display_version = version
            elif group.startswith("androidx.compose"):
                display_version = f"Compose BOM {next((p.split(':')[-1] for p in pattern.findall(source) if p.startswith('androidx.compose:compose-bom:')), 'غير محدد')}"
            else:
                display_version = version
        else:
            group, artifact = parts[:2]
            display_version = "Compose BOM" if group.startswith("androidx.compose") else "غير محدد في التصريح"
        dependencies.append((f"{group}:{artifact}", display_version))
    return dependencies


def build_plugin_versions() -> tuple[str, str]:
    source = ROOT_GRADLE.read_text(encoding="utf-8")
    agp = re.search(r"id ['\"]com\.android\.application['\"] version ['\"]([^'\"]+)", source)
    kotlin = re.search(r"id ['\"]org\.jetbrains\.kotlin\.android['\"] version ['\"]([^'\"]+)", source)
    return (agp.group(1) if agp else "غير محدد", kotlin.group(1) if kotlin else "غير محدد")


def render() -> str:
    groups = npm_groups()
    total = sum(map(len, groups.values()))
    android = android_dependencies()
    agp_version, kotlin_version = build_plugin_versions()
    lines = [
        "# إشعارات ومصادر الطرف الثالث — المصحف الإلكتروني",
        "",
        "## نطاق الإشعار وحقوق الكود",
        "",
        "هذا جرد تقني للمكوّنات والمصادر المحددة أدناه، وليس استشارة قانونية أو ضمانًا بأن كل استعمال في كل سوق مستوفٍ للشروط.",
        "",
        "يحتوي جذر المستودع على [`LICENSE`](LICENSE) برخصة MIT. لكن أرشيف المصدر الذي أُخذ منه كود استوديو «مونتاج» لم يتضمن ملف `LICENSE` أو `COPYING` أو `NOTICE` مستقلًا للكود؛ ووجود الأرشيف وحده لا يثبت المؤلف أو نطاق الحقوق أو الإذن التجاري. لا يعني دمج المصدر أن صاحبه أو حقوقًا تجارية قد ثبتت. لا يُدرج المصدر تحت رخصة المستودع العامة إلا بعد موافقة صاحب المستودع وتأكيد نطاق الإذن والحقوق؛ ولا ينسب هذا الإشعار الكود المنقول إلى مؤلف بعينه.",
        "",
        "## حزم npm المقفلة",
        "",
        f"الجرد التالي مولّد من `package-lock.json` ويضم **{total} حزمة مقفلة**، بما فيها حزم التطوير والبناء التي قد لا تُشحن في التطبيق المثبّت. المعرّفات والإصدارات مدونة كما في ملف القفل:",
        "",
    ]
    for license_id in sorted(groups):
        items = sorted(groups[license_id], key=str.casefold)
        url = LICENSE_URLS.get(license_id)
        title = f"[{license_id}]({url})" if url else license_id
        description = EXPLANATIONS.get(license_id, "يرجى الرجوع إلى ملفات الرخص والإشعارات الخاصة بالحزمة؛ لم يُحسم معرّفها في هذا الجرد.")
        lines.extend([f"### {title} — {len(items)} حزمة", "", description, "", ", ".join(items), ""])

    lines.extend([
        "## مكتبات Android وCompose المستخدمة مباشرة",
        "",
        "فُحصت تصريحات `implementation` المباشرة في [`app/build.gradle`](app/build.gradle). جميع المكتبات المباشرة المدرجة هنا مصرّح بأنها مرخصة بـ Apache-2.0؛ لا يعني ذلك أن كل تبعية انتقالية أو أداة بناء في الرسم الكامل لها الرخصة نفسها. نص الرخصة الكامل محفوظ في [`LICENSES/Apache-2.0.txt`](LICENSES/Apache-2.0.txt).",
        "",
    ])
    for coordinate, version in android:
        lines.append(f"- `{coordinate}` — {version}.")
    lines.extend([
        "",
        f"إصدارات إضافات البناء المعلنة في `build.gradle`: Android Gradle Plugin {agp_version} وKotlin {kotlin_version}. هذه إضافات بناء وليست من قائمة مكتبات `implementation` أعلاه.",
        "",
        "## الخطوط المضمنة في تطبيق Android",
        "",
        "الخطوط التالية مضمنة في موارد المشروع، وقد أُرفقت لها بيانات الإصدار وحقوق النشر المنشورة في مصادرها. أُضيف النص الرسمي الكامل لـ SIL Open Font License 1.1 في [`LICENSES/OFL-1.1.txt`](LICENSES/OFL-1.1.txt). يجب الاحتفاظ بإشعارات الحقوق وأسماء الخطوط المحجوزة حيث وردت؛ رخصة الخطوط منفصلة عن رخصة كود التطبيق.",
        "",
        "| الخط | الإصدار الموثق | إشعار الحقوق المنشور | المصدر |",
        "|---|---:|---|---|",
        "| Amiri | 1.002 | Copyright 2010-2022 The Amiri Project Authors | [المصدر](https://github.com/aliftype/amiri) |",
        "| Cairo | 3.130 | Copyright 2009 The Cairo Project Authors | [المصدر](https://github.com/Gue3bara/Cairo) |",
        "| Reem Kufi | 2.000 | Copyright 2015-2022 The Reem Kufi Project Authors؛ Reserved Font Name: Josefin Sans | [المصدر](https://github.com/aliftype/reem-kufi) |",
        "| Scheherazade New | 4.500 | Copyright 1994-2026 SIL Global؛ Reserved Font Names: Scheherazade وSIL | [المصدر](https://github.com/silnrsi/font-scheherazade) |",
        "",
        "واجهة الويب تطلب Amiri وNoto Naskh Arabic وHarmattan من Google Fonts عبر HTTPS؛ يشمل ذلك طلبًا خارجيًا عند تحميل الخطوط. بيانات رخصة الخطوط المعبأة أعلاه لا تحسم وحدها تفاصيل إصدار الخطوط البعيدة التي تقدمها الخدمة.",
        "",
        "## المحتوى القرآني والترجمات في مونتاج",
        "",
        "يقرأ الاستوديو صفحات القرآن من `quran/pages/ar/page-{page:03d}.json`، ويقرأ ترجمة Pickthall الإنجليزية من `quran/translations/en-pickthall.json` وترجمة Kemenag الإندونيسية من `quran/translations/id-kemenag.json`، وكلها من مستودع [`al-moshaf-data`](https://github.com/Abdullah-Qatan-AQ/al-moshaf-data). تُعرض الترجمات باعتبارها ترجمات، وليست تفسيرًا؛ لا يجوز وصف ترجمة Pickthall بأنها tafsir. تُحفظ الإسنادات وشروط المصدر المرتبطة بكل ملف. لم يُتحقق في هذا الجرد من مستند مستقل يثبت منشأ/حقوق كل نسخة بيانات على حدة؛ راجع ملفات المصدر قبل إعادة التوزيع.",
        "",
        "بحسب شروط AlQuran.cloud الرسمية التي روجعت في 2026-12-07 (آخر تحديث منشور 13 نوفمبر 2026)، يجب عند إعادة نشر النص القرآني إبقاء التشكيل والتهجئة والإسناد حرفيًا. حقوق الترجمات والتلاوات للمترجمين والقراء ويجب إسناد المترجم. تسمح الشروط ببث/تضمين/تنزيل التلاوات للاستخدام الشخصي والتعليمي، وقد يطلب أصحاب الحقوق إزالة المحتوى في منتج تجاري؛ كما توصي بتقييد المعدل والتخزين المؤقت، وتقدّم الخدمة بلا ضمان. لا تُنشئ هذه الشروط إقرارًا بأن التلاوات Creative Commons أو ملك عام أو ذات حقوق إعادة توزيع تجاري عامة. راجع [`QURAN_AUDIO.md`](QURAN_AUDIO.md) والشروط الرسمية: <https://alquran.cloud/terms-and-conditions>.",
        "",
        "## تلاوات الصوت",
        "",
        "يطلب التطبيق فهرس السورة من `https://api.alquran.cloud/v1/surah/{surah}/{edition}` ثم يجلب الملف عبر HTTPS من `cdn.islamic.network` بعد التحقق من المضيف. على Android تحفظ التنزيلات في `filesDir/recitations/{edition}/surah-{surah}/` إلى أن يحذفها المستخدم أو يمسح بيانات التطبيق/يزيله؛ وفي الويب يستخدم Cache Storage القابل للإزالة. شاشة التنزيلات تتيح استعراض الحفظ والحذف، والصوت في التنزيل الشامل اختياري وغير مفعّل افتراضيًا. لا تعني الآلية امتلاك التسجيلات أو الإذن بإعادة استضافتها أو توزيعها تجاريًا. المعرّفات السبعة المتاحة: `ar.alafasy`, `ar.husary`, `ar.mahermuaiqly`, `ar.abdulsamad`, `ar.saoodshuraym`, `ar.abdurrahmaansudais`, `ar.muhammadjibreel`؛ راجع `QURAN_AUDIO.md` للشروط والتفاصيل.",
        "",
        "## الصور والأيقونات",
        "",
        "توجد صور JPG قديمة في شجرة المصدر ولا تتوافر لها بيانات منشأ أو ترخيص موثقة؛ لا يدّعي هذا الإشعار ملكيتها أو حق استخدامها. مولّد Capacitor الحالي ينسخ موارد الخطوط وملف strings.xml المحدد فقط من مجلد الموارد الأصلي، ولا ينسخ مجلدات الصور. كما استُبدلت خلفية المعاينة في الاستوديو بتدرج. يجب فحص APK النهائي لتأكيد محتوياته؛ وجود الصور في شجرة المصدر لا يمنح حق إعادة استخدامها.",
        "",
        "## مصادر أخرى",
        "",
        "توجد بيانات التفسير والمواد الأخرى في المستودع العام وفق إشعاراتها وشروطها الخاصة؛ لا تمدد هذه الوثيقة أي رخصة إليها. يجب إبقاء نسب المؤلف وروابط المصدر ونصوص الرخص وبيانات التعديل المطلوبة في المواد التي يعاد توزيعها.",
        "",
        "هذا الإشعار جرد مطوّر محدود النطاق، لا يحل محل مراجعة ملفات الرخص الأصلية أو موافقات أصحاب الحقوق أو المشورة القانونية. راجع [`CONTENT_LICENSE_AUDIT.md`](CONTENT_LICENSE_AUDIT.md) و[`PRIVACY_POLICY.md`](PRIVACY_POLICY.md) و[`TERMS_OF_USE.md`](TERMS_OF_USE.md) و[`COMMERCIAL_READINESS.md`](COMMERCIAL_READINESS.md) قبل أي إصدار.",
        "",
    ])
    return "\n".join(lines)


def main() -> int:
    expected = render()
    if "--check" in sys.argv:
        if not OUTPUT.exists() or OUTPUT.read_text(encoding="utf-8") != expected:
            print("THIRD_PARTY_NOTICES.md is missing or out of date; run scripts/generate_third_party_notices.py")
            return 1
        print("Third-party notice inventory matches package-lock.json and direct Android declarations.")
        return 0
    OUTPUT.write_text(expected, encoding="utf-8")
    print(f"Wrote {OUTPUT}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
