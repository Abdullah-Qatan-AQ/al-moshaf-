#!/usr/bin/env python3
"""Validate pinned remote tafsir data and the per-surah Jami Wajiz manifest."""
from __future__ import annotations

import hashlib
import json
import time
import urllib.error
import urllib.request

BASE = "https://raw.githubusercontent.com/Abdullah-Qatan-AQ/al-moshaf-data/main/"
ENGLISH_URL = BASE + "tafsir/en-mukhtasar.json"
ENGLISH_SOURCE_SHA256 = "10e61f615ab5e6a3440e8ecc8ba1dc2273d12cd9048752760fe53a44d191cc27"
JAMI_MANIFEST_URL = BASE + "tafsir/al-jami-al-wajiz/surah-manifest.json"
JAMI_MANIFEST_SHA256 = "98c8b2720ea546d012f632e53f84f8bad979cb23f197a7d5463466685d9388cd"
ATTRIBUTION = "Tafsir Center for Quranic Studies (https://tafsir.net)"
JAMI_AUTHOR = "الشيخ الدكتور أيمن فاتح آل عامر"
JAMI_SOURCE = "https://github.com/yamanamr/quran-tafsir-jami-wajiz"
JAMI_SOURCE_COMMIT = "9ebcb53f813f538aa0d5ed483d67ac7cc7f67660"


def fetch_bytes(url: str) -> bytes:
    last_error: Exception | None = None
    for attempt in range(4):
        try:
            request = urllib.request.Request(url, headers={"User-Agent": "al-moshaf-content-audit/1.0"})
            with urllib.request.urlopen(request, timeout=35) as response:
                return response.read()
        except (urllib.error.URLError, TimeoutError, OSError) as exc:
            last_error = exc
            if attempt < 3:
                time.sleep(1.5 * (attempt + 1))
    raise RuntimeError(f"Could not fetch {url} after 4 attempts: {last_error}")


def main() -> int:
    raw = fetch_bytes(ENGLISH_URL)
    english = json.loads(raw)
    assert english.get("license") == "CC BY 4.0"
    assert english.get("licenseUrl") == "https://creativecommons.org/licenses/by/4.0/"
    assert english.get("source") == ATTRIBUTION
    assert english.get("upstreamSha256") == ENGLISH_SOURCE_SHA256
    assert isinstance(english.get("items"), list) and len(english["items"]) == 6236
    assert len(raw) < 3_000_000
    print(f"Tafsir Center dataset valid: {len(english['items'])} entries.")

    manifest_raw = fetch_bytes(JAMI_MANIFEST_URL)
    manifest_sha = hashlib.sha256(manifest_raw).hexdigest()
    if manifest_sha != JAMI_MANIFEST_SHA256:
        raise SystemExit(f"Al-Jami Al-Wajiz manifest SHA-256 mismatch: {manifest_sha}")
    manifest = json.loads(manifest_raw)
    assert manifest.get("schemaVersion") == 1
    assert manifest.get("edition") == "ar-tafsir-al-jami-al-wajiz"
    assert manifest.get("language") == "ar"
    assert manifest.get("author") == JAMI_AUTHOR
    assert manifest.get("source") == JAMI_SOURCE
    assert manifest.get("sourceCommit") == JAMI_SOURCE_COMMIT
    assert manifest.get("license") == "CC BY-ND 4.0"
    assert manifest.get("licenseUrl") == "https://creativecommons.org/licenses/by-nd/4.0/"
    surahs = manifest.get("surahs")
    assert isinstance(surahs, dict) and set(surahs) == {str(number) for number in range(1, 115)}
    for number, entry in surahs.items():
        assert entry.get("file") == f"surahs/surah-{int(number):03d}.json"
        assert entry.get("itemCount", 0) > 0 and entry.get("sizeBytes", 0) > 0
        assert len(entry.get("sha256", "")) == 64 and all(ch in "0123456789abcdef" for ch in entry["sha256"])
    print(f"Al-Jami Al-Wajiz manifest valid: 114 surahs; pinned SHA-256 {manifest_sha}.")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
