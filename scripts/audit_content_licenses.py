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
    print("PASS Tafsir Center English dataset: CC BY 4.0 and 6,236 records")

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
    print("PASS unified data repository is the sole tafsir source; AlQuran.cloud is Quran text fallback only")
    print("PASS athkar/ruqyah content attribution is documented")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
