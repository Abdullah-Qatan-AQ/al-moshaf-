#!/usr/bin/env python3
"""Generate or validate third-party notices from the npm lockfile."""
from __future__ import annotations

import json
import sys
from collections import defaultdict
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
LOCK = ROOT / "package-lock.json"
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
    "0BSD": "Permits use, copying, modification, and distribution for any purpose, with an explicit warranty disclaimer.",
    "Apache-2.0": "Permits use, modification, and redistribution; includes a patent grant. Preserve the license and notices, mark modified files, and note that it does not grant trademark rights.",
    "BlueOak-1.0.0": "Permissive OSI-approved license with a patent grant. Include the license text or its link. Provided without warranty or liability.",
    "ISC": "Permits use, copying, modification, and distribution (including commercial use) while retaining the copyright and permission notice. No warranty.",
    "MIT": "Permissive license allowing commercial/non-commercial use, modification, redistribution, sublicensing, and sale. Include the copyright notice and license text. No warranty or liability.",
    "Unlicense": "Dedicates work to the public domain to the extent allowed by law, with broad fallback permission where dedication is unavailable. No warranty.",
}


def render() -> str:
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

    total = sum(map(len, groups.values()))
    lines = [
        "# Third-party notices — Al-Moshaf",
        "",
        "## Application code",
        "",
        "Original application source is licensed under the MIT License, copyright © 2026 Abdullah Qatan. See [`LICENSE`](LICENSE). The app-code license does not replace the separate license or terms applicable to external content, fonts, or other third-party material.",
        "",
        "## npm packages in `package-lock.json`",
        "",
        f"This inventory is generated from the committed npm lockfile and lists **{total} locked packages** (development/build dependencies may not be shipped in the installed app). The corresponding SPDX license identifiers and package versions are:",
        "",
    ]
    for license_id in sorted(groups):
        items = sorted(groups[license_id], key=str.casefold)
        url = LICENSE_URLS.get(license_id)
        title = f"[{license_id}]({url})" if url else license_id
        description = EXPLANATIONS.get(license_id, "See the package's own license and notice files.")
        lines.extend([f"### {title} — {len(items)} package(s)", "", description, "", ", ".join(items), ""])

    lines.extend([
        "## Fonts",
        "",
        "The web interface requests Amiri, Noto Naskh Arabic, and Harmattan from Google Fonts. The Montage studio bundles complete, unmodified copies of Amiri, Scheherazade New, Reem Kufi, and Cairo (`android-overlay/app/src/main/res/font/`). All are published under the SIL Open Font License 1.1. Font licensing is separate from the application's MIT license; the OFL texts and each font's copyright notice are kept in [`LICENSES/fonts/`](LICENSES/fonts/) and summarised in [`LICENSES/ASSETS.md`](LICENSES/ASSETS.md). Reserved Font Names (Scheherazade, SIL, Josefin Sans) must not be used for modified versions, and the fonts must not be sold on their own. See the [OFL terms](https://openfontlicense.org/).",
        "",
        "## Android build libraries",
        "",
        "The generated Capacitor Android project uses AndroidX and Capacitor Android libraries. AndroidX is distributed under Apache License 2.0; review notices in the exact generated dependency graph when producing a release. This generated Gradle dependency graph is not represented by the npm lockfile inventory above.",
        "",
        "## Montage studio (native overlay)",
        "",
        "The Montage studio is a Jetpack Compose Activity overlaid onto the generated Android project by `scripts/integrate_studio_android.py` (sources in [`android-overlay/`](android-overlay/)). It adds these Maven dependencies, all under the Apache License 2.0 ([`LICENSES/texts/Apache-2.0.txt`](LICENSES/texts/Apache-2.0.txt)): Jetpack Compose (BOM 2024.09.03: ui, foundation, material3, material-icons-extended), AndroidX Activity-Compose 1.9.2, Navigation-Compose 2.8.2, Lifecycle 2.8.6, DataStore Preferences 1.1.1, Kotlin Coroutines 1.9.0, OkHttp 4.12.0, and Coil 2.7.0; the Kotlin Gradle and Compose compiler plugins 2.0.21 are build tools. Retrofit and Moshi are not used. The versions and licenses are pinned by the integration script; confirm them against the resolved dependency graph of a release build. Bundled studio assets (fonts, four background images, generated audio) are listed in [`LICENSES/ASSETS.md`](LICENSES/ASSETS.md).",
        "",
        "## Recitation audio",
        "",
        "Montage recitations are downloaded only after the user asks (Downloads screen, optional item in the comprehensive download, or an ayah missing in the studio). The AlQuran.cloud index is used only to discover audio URLs; files come from the Islamic Network audio CDN (`api.alquran.cloud` and `cdn.islamic.network`) for eight reciter editions (Alafasy, Al-Muaiqly, Abdul Basit Murattal, Al-Husary, Al-Minshawi, Al-Shuraim, As-Sudais, Muhammad Jibreel). The app accepts only HTTPS audio URLs from the official CDN, stores the files in private app storage (deletable from the Downloads screen), and does not commit or re-host MP3 files. Recitations remain copyrighted by the reciter or other rights holder; the source terms are not a Creative Commons or public-domain grant and do not establish blanket commercial redistribution rights. The feature is presented for personal or educational use subject to the current official terms. See [`QURAN_AUDIO.md`](QURAN_AUDIO.md) and <https://alquran.cloud/terms-and-conditions> before release.",
        "",
        "## Quran, translation, and tafsir content",
        "",
        "- Unified data repository: [`Abdullah-Qatan-AQ/al-moshaf-data`](https://github.com/Abdullah-Qatan-AQ/al-moshaf-data) provides Arabic Quran pages, Tafsir Center datasets, Tanzil English and Indonesian translations, and the Al-Jami Al-Wajiz commentary.",
        "- Arabic Quran text: Tanzil Project, CC BY 3.0 with verbatim/no-change terms; preserve attribution and the source link.",
        "- Repository-hosted Arabic and English Mukhtasar tafsir: [`tafsir/ar-mukhtasar.json`](https://github.com/Abdullah-Qatan-AQ/al-moshaf-data/blob/main/tafsir/ar-mukhtasar.json) and [`tafsir/en-mukhtasar.json`](https://github.com/Abdullah-Qatan-AQ/al-moshaf-data/blob/main/tafsir/en-mukhtasar.json), extracted from the official [`tafsircenter/tafsir-mcp-data`](https://huggingface.co/datasets/tafsircenter/tafsir-mcp-data) fields `Mukhtasarar` and `Mukhtasaren`. The source declares CC BY 4.0 and explicitly permits sharing, adaptation, and commercial use with attribution to Tafsir Center for Quranic Studies (https://tafsir.net), a license link, and a change notice.",
        "- The application reads these datasets from the unified data repository. After the user downloads a tafsir, the app caches it in the app's private storage for offline use; no tafsir JSON is bundled in the application repository. It does not call any translation or tafsir API. The repository currently contains no Indonesian tafsir dataset.",
        "- AlQuran.cloud is used only as an emergency fallback for Arabic Quran page text when the repository file is unavailable. Its published terms allow paid apps with respectful attribution and require faithful Uthmani text; no translation or tafsir data is requested.",
        "",
        "Full license texts are in [`LICENSES/`](LICENSES/README.md). The in-app **About** screen (tabs: About, Sources, Terms, Licenses, Privacy) summarizes these licenses and attributions. This notice is a developer inventory, not legal advice and not a substitute for source license review or counsel.",
        "For commercial distribution, also review [`PRIVACY_POLICY.md`](PRIVACY_POLICY.md), [`TERMS_OF_USE.md`](TERMS_OF_USE.md), and [`COMMERCIAL_READINESS.md`](COMMERCIAL_READINESS.md). The app code license does not replace upstream attribution and source terms.",
        "",
        "## Al-Jami Al-Wajiz",
        "",
        "The Arabic commentary is authored by Sheikh Dr. Ayman Fath Al-Amer and sourced from [quran-tafsir-jami-wajiz](https://github.com/yamanamr/quran-tafsir-jami-wajiz). It is licensed [CC BY-ND 4.0](https://creativecommons.org/licenses/by-nd/4.0/); redistribution requires attribution, a license link, and a change notice, and may not distribute modified commentary wording. The canonical source and verbatim ayah strings are retained in the data repository; 114 delivery shards only partition records by surah. The app verifies the pinned manifest and each shard SHA-256 before parsing, strips active/unreviewed HTML and CSS, and turns only validated Quran references into in-app tafsir links. The in-app About screen links to the upstream source and license and discloses these technical display/delivery changes.",
        "",
    ])
    return "\n".join(lines)


def main() -> int:
    expected = render()
    if "--check" in sys.argv:
        if not OUTPUT.exists() or OUTPUT.read_text(encoding="utf-8") != expected:
            print("THIRD_PARTY_NOTICES.md is missing or out of date; run scripts/generate_third_party_notices.py")
            return 1
        print("Third-party license inventory matches package-lock.json.")
        return 0
    OUTPUT.write_text(expected, encoding="utf-8")
    print(f"Wrote {OUTPUT}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
