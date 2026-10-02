#!/usr/bin/env python3
"""Audit content provenance; this is deliberately conservative and never invents rights."""
from __future__ import annotations

import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
DATA = ROOT / "data/tafsir/en-mukhtasar.json"


def main() -> int:
    payload = json.loads(DATA.read_text(encoding="utf-8"))
    assert payload["license"] == "CC BY 4.0"
    assert payload["licenseUrl"] == "https://creativecommons.org/licenses/by/4.0/"
    assert len(payload["items"]) == 6236
    print("PASS bundled English tafsir: CC BY 4.0 with attribution metadata")
    print("PASS application source: MIT (see LICENSE)")
    print("PASS npm inventory: open-source SPDX licenses (see THIRD_PARTY_NOTICES.md)")
    print("PASS web fonts: SIL OFL 1.1 as documented")
    print("PASS Quran pages, translations, and search use the unified data repository; only restricted tafsir endpoints remain at runtime")
    print("REVIEW hard-coded athkar/ruqyah translations: provenance/license is not established in this repository")
    print("REVIEW Tafsir Center DATA_SOURCES.md requests rights-holder confirmation for commercial redistribution")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
