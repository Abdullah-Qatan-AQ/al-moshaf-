#!/usr/bin/env python3
"""Validate the CC BY 4.0 tafsir artifact in the unified data repository."""
from __future__ import annotations
import hashlib, json, urllib.request
URL = "https://raw.githubusercontent.com/Abdullah-Qatan-AQ/al-moshaf-data/main/tafsir/en-mukhtasar.json"
SOURCE_SHA256 = "10e61f615ab5e6a3440e8ecc8ba1dc2273d12cd9048752760fe53a44d191cc27"
ATTRIBUTION = "Tafsir Center for Quranic Studies (https://tafsir.net)"
def main() -> int:
    raw = urllib.request.urlopen(URL, timeout=30).read()
    payload = json.loads(raw)
    assert payload.get("license") == "CC BY 4.0"
    assert payload.get("licenseUrl") == "https://creativecommons.org/licenses/by/4.0/"
    assert payload.get("source") == ATTRIBUTION
    assert payload.get("upstreamSha256") == SOURCE_SHA256
    assert isinstance(payload.get("items"), list) and len(payload["items"]) == 6236
    assert len(raw) < 3_000_000
    print(f"Repository tafsir valid: {len(payload['items'])} entries, {len(raw)} bytes, SHA-256 {hashlib.sha256(raw).hexdigest()}.")
    return 0
if __name__ == "__main__": raise SystemExit(main())
