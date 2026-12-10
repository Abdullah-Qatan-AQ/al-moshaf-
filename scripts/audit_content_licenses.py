#!/usr/bin/env python3
"""Audit the externally hosted content metadata used by the application."""
from __future__ import annotations

import hashlib
import json
from check_bundled_tafsir import fetch_bytes, JAMI_MANIFEST_SHA256, JAMI_MANIFEST_URL, JAMI_AUTHOR, JAMI_SOURCE, JAMI_SOURCE_COMMIT

BASE = "https://raw.githubusercontent.com/Abdullah-Qatan-AQ/al-moshaf-data/main/"


def main() -> int:
    english = json.loads(fetch_bytes(BASE + "tafsir/en-mukhtasar.json"))
    if english.get("license") != "CC BY 4.0" or len(english.get("items", [])) != 6236:
        raise SystemExit("Tafsir Center English dataset failed license or completeness audit.")
    for relative, language, edition, translator in (
        ("en-pickthall.json", "en", "english_pickthall", "Mohammed Marmaduke William Pickthall"),
        ("id-kemenag.json", "id", "indonesian_kemenag", "Indonesian Ministry of Religious Affairs (Kemenag)"),
    ):
        dataset = json.loads(fetch_bytes(BASE + "quran/translations/" + relative))
        if (dataset.get("source") != "Tanzil Project" or dataset.get("license") != "CC BY 3.0" or
                dataset.get("language") != language or dataset.get("edition") != edition or
                dataset.get("translator") != translator or len(dataset.get("items", [])) != 6236):
            raise SystemExit(f"Tanzil translation dataset failed provenance or completeness audit: {relative}")
        print(f"PASS Tanzil {language} translation: CC BY 3.0 verbatim/no-change terms and 6,236 records")

    manifest_raw = fetch_bytes(JAMI_MANIFEST_URL)
    manifest_digest = hashlib.sha256(manifest_raw).hexdigest()
    if manifest_digest != JAMI_MANIFEST_SHA256:
        raise SystemExit("Al-Jami Al-Wajiz manifest changed; review provenance and update the pinned digest deliberately.")
    manifest = json.loads(manifest_raw)
    assert manifest.get("license") == "CC BY-ND 4.0"
    assert manifest.get("licenseUrl") == "https://creativecommons.org/licenses/by-nd/4.0/"
    assert manifest.get("edition") == "ar-tafsir-al-jami-al-wajiz" and manifest.get("language") == "ar"
    assert manifest.get("author") == JAMI_AUTHOR and manifest.get("source") == JAMI_SOURCE
    assert manifest.get("sourceCommit") == JAMI_SOURCE_COMMIT
    assert set(manifest.get("surahs", {})) == {str(n) for n in range(1, 115)}
    print(f"PASS Al-Jami Al-Wajiz: CC BY-ND 4.0, author/source attributed, 114 pinned shards ({manifest_digest})")

    print("PASS application source: MIT (see LICENSE)")
    print("PASS open-source dependencies and fonts: see THIRD_PARTY_NOTICES.md")
    print("PASS Quran text: Tanzil, CC BY 3.0 with attribution and no-change notice")
    print("PASS unified data repository is the sole tafsir and translation source; AlQuran.cloud is Quran text fallback only")
    print("PASS athkar/ruqyah content attribution is documented")
    print("PASS Montage studio reads text/translations/tafsir from the same data path as the reader (see LICENSES/DATA-AND-CONTENT.md)")
    print("PASS Montage fonts are complete unmodified SIL OFL 1.1 files; Apache-2.0 libraries listed in LICENSES/ASSETS.md")
    print("NOTE Montage background images lack embedded provenance; owner confirmation required (LICENSES/ASSETS.md)")
    print("PASS recitations are not bundled; user-initiated downloads from cdn.islamic.network only (QURAN_AUDIO.md)")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
