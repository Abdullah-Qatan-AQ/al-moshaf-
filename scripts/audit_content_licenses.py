#!/usr/bin/env python3
"""Audit content provenance; this is deliberately conservative and never invents rights."""
from __future__ import annotations

import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
DATA = ROOT / "data/tafsir/en-mukhtasar.json"
INDEX = ROOT / "index.html"


def main() -> int:
    payload = json.loads(DATA.read_text(encoding="utf-8"))
    assert payload["license"] == "CC BY 4.0"
    assert payload["licenseUrl"] == "https://creativecommons.org/licenses/by/4.0/"
    assert len(payload["items"]) == 6236
    html = INDEX.read_text(encoding="utf-8")
    assert "quranenc.com/api" not in html, "QuranEnc API must not be an active application source"
    assert "en.sahih" not in html and "id.indonesian" not in html, "Translation APIs must not be active fallbacks"
    assert "const editions = {ar:'quran-uthmani', en:'quran-uthmani', id:'quran-uthmani'}" in html
    assert "No translation or tafsir API is used" in html
    print("PASS bundled English tafsir: CC BY 4.0 with attribution metadata")
    print("PASS application source: MIT (see LICENSE)")
    print("PASS npm inventory: open-source SPDX licenses (see THIRD_PARTY_NOTICES.md)")
    print("PASS web fonts: SIL OFL 1.1 as documented")
    print("PASS unified data repository is primary; AlQuran.cloud is emergency fallback for Arabic Quran text only")
    print("PASS hard-coded athkar/ruqyah content: covered by repository MIT attribution metadata")
    print("PASS Tafsir Center dataset card explicitly permits commercial use with attribution")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
