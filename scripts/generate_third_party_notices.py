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
        "The interface requests Amiri, Noto Naskh Arabic, and Harmattan from Google Fonts. These font families are published under the SIL Open Font License 1.1. Font licensing is separate from the application's MIT license; see the [OFL terms](https://openfontlicense.org/).",
        "",
        "## Android build libraries",
        "",
        "The generated Capacitor Android project uses AndroidX and Capacitor Android libraries. AndroidX is distributed under Apache License 2.0; review notices in the exact generated dependency graph when producing a release. This generated Gradle dependency graph is not represented by the npm lockfile inventory above.",
        "",
        "## Quran, translation, tafsir, and audio content",
        "",
        "- Unified data repository: [`Abdullah-Qatan-AQ/al-moshaf-data`](https://github.com/Abdullah-Qatan-AQ/al-moshaf-data) provides the Arabic Quran pages and Arabic/English Tafsir Center datasets. No third-party translations are bundled.",
        "- Arabic Quran text: Tanzil Project, CC BY 3.0 with verbatim/no-change terms; preserve attribution and the source link.",
        "- Bundled Arabic and English Mukhtasar tafsir: [`data/tafsir/ar-mukhtasar.json`](data/tafsir/ar-mukhtasar.json) and [`data/tafsir/en-mukhtasar.json`](data/tafsir/en-mukhtasar.json), extracted from the official [`tafsircenter/tafsir-mcp-data`](https://huggingface.co/datasets/tafsircenter/tafsir-mcp-data) fields `Mukhtasarar` and `Mukhtasaren`. The source declares CC BY 4.0 and explicitly permits sharing, adaptation, and commercial use with attribution to Tafsir Center for Quranic Studies (https://tafsir.net), a license link, and a change notice.",
        "- The application reads these datasets from the unified data repository first, with local bundled copies as offline fallback. It does not call any translation or tafsir API, and no source license requires update monitoring.",
        "- Audio is streamed from the Internet Archive item [`misharyrashidalafasy_201908`](https://archive.org/details/misharyrashidalafasy_201908), which lists 114 complete MP3 surahs and Public Domain Mark 1.0. The app uses the files as surah-level audio and displays the source attribution.",
        "- AlQuran.cloud is used only as an emergency fallback for Arabic Quran page text when the repository file is unavailable. Its published terms allow paid apps with respectful attribution and require faithful Uthmani text; no translation or tafsir data is requested.",
        "",
        "The in-app **About** screen summarizes these licenses and attributions. This notice is a developer inventory, not legal advice and not a substitute for source license review or counsel.",
        "For commercial distribution, also review [`PRIVACY_POLICY.md`](PRIVACY_POLICY.md), [`TERMS_OF_USE.md`](TERMS_OF_USE.md), and [`COMMERCIAL_READINESS.md`](COMMERCIAL_READINESS.md). The app code license does not replace upstream attribution and source terms.",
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
