#!/usr/bin/env python3
"""Validate the bundled CC BY 4.0 English tafsir artifact and its attribution."""
from __future__ import annotations

import hashlib
import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
DATA = ROOT / "data" / "tafsir" / "en-mukhtasar.json"
SOURCE_SHA256 = "10e61f615ab5e6a3440e8ecc8ba1dc2273d12cd9048752760fe53a44d191cc27"
ATTRIBUTION = "Tafsir Center for Quranic Studies (https://tafsir.net)"
LICENSE_URL = "https://creativecommons.org/licenses/by/4.0/"


def main() -> int:
    raw = DATA.read_bytes()
    payload = json.loads(raw)
    assert payload.get("license") == "CC BY 4.0"
    assert payload.get("licenseUrl") == LICENSE_URL
    assert payload.get("source") == ATTRIBUTION
    assert payload.get("upstreamSha256") == SOURCE_SHA256
    assert payload.get("sourceField") == "QuranTafseer.Mukhtasaren"
    assert "JSON" in payload.get("modificationNotice", "")
    items = payload.get("items")
    assert isinstance(items, list) and len(items) == 6236
    keys = {(item.get("surah"), item.get("ayah")) for item in items}
    assert len(keys) == 6236
    assert {surah for surah, _ in keys} == set(range(1, 115))
    assert all(isinstance(item.get("text"), str) and item["text"].strip() for item in items)
    assert len(raw) < 3_000_000, "The app must not package the full upstream 234 MB database."
    print(f"Bundled English tafsir valid: {len(items)} entries, {len(raw)} bytes, SHA-256 {hashlib.sha256(raw).hexdigest()}.")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
