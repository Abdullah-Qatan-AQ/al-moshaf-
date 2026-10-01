#!/usr/bin/env python3
"""Extract Tafsir Center's English Mukhtasar text under CC BY 4.0.

The upstream SQLite file is intentionally not committed. Obtain it from
https://huggingface.co/datasets/tafsircenter/tafsir-mcp-data and run:
  python3 scripts/export_english_tafsir.py /path/to/quran.db
"""
from __future__ import annotations

import hashlib
import json
import sqlite3
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
EXPECTED_SHA256 = "10e61f615ab5e6a3440e8ecc8ba1dc2273d12cd9048752760fe53a44d191cc27"
OUTPUT = ROOT / "data" / "tafsir" / "en-mukhtasar.json"
ATTRIBUTION = "Tafsir Center for Quranic Studies (https://tafsir.net)"
LICENSE_URL = "https://creativecommons.org/licenses/by/4.0/"


def main() -> int:
    if len(sys.argv) != 2:
        raise SystemExit("Usage: python3 scripts/export_english_tafsir.py /path/to/quran.db")
    source = Path(sys.argv[1]).resolve()
    digest = hashlib.sha256()
    with source.open("rb") as stream:
        while chunk := stream.read(1024 * 1024):
            digest.update(chunk)
    if digest.hexdigest() != EXPECTED_SHA256:
        raise SystemExit("The source database SHA-256 does not match the pinned Tafsir Center release.")

    conn = sqlite3.connect(f"file:{source}?mode=ro", uri=True)
    try:
        integrity = conn.execute("PRAGMA integrity_check").fetchone()[0]
        if integrity != "ok":
            raise SystemExit(f"Source database integrity check failed: {integrity}")
        rows = conn.execute(
            "SELECT surahNo, ayahNo, Mukhtasaren FROM QuranTafseer ORDER BY surahNo, ayahNo"
        ).fetchall()
    finally:
        conn.close()

    if len(rows) != 6236 or any(not isinstance(text, str) or not text.strip() for _, _, text in rows):
        raise SystemExit("Expected 6,236 non-empty English tafsir entries from the pinned source.")
    items = [{"surah": int(surah), "ayah": int(ayah), "text": text} for surah, ayah, text in rows]
    if len({(item["surah"], item["ayah"]) for item in items}) != len(items):
        raise SystemExit("Duplicate surah/ayah key in source data.")

    payload = {
        "schemaVersion": 1,
        "source": ATTRIBUTION,
        "sourceUrl": "https://github.com/tafsircenter/tafsir-mcp",
        "upstreamDataset": "https://huggingface.co/datasets/tafsircenter/tafsir-mcp-data",
        "upstreamFile": "quran.db",
        "upstreamSha256": EXPECTED_SHA256,
        "sourceField": "QuranTafseer.Mukhtasaren",
        "license": "CC BY 4.0",
        "licenseUrl": LICENSE_URL,
        "modificationNotice": "Selected the English Mukhtasar field, retained its wording, and serialized the 6,236 entries as JSON keyed by surah and ayah.",
        "items": items,
    }
    OUTPUT.parent.mkdir(parents=True, exist_ok=True)
    OUTPUT.write_text(json.dumps(payload, ensure_ascii=False, separators=(",", ":")) + "\n", encoding="utf-8")
    print(f"Wrote {len(items)} licensed entries ({OUTPUT.stat().st_size} bytes) to {OUTPUT}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
