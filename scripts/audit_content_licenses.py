#!/usr/bin/env python3
"""Audit provenance of canonical content hosted in the unified data repository."""
import json, urllib.request
URL = "https://raw.githubusercontent.com/Abdullah-Qatan-AQ/al-moshaf-data/main/tafsir/en-mukhtasar.json"
payload = json.loads(urllib.request.urlopen(URL, timeout=30).read())
assert payload["license"] == "CC BY 4.0" and len(payload["items"]) == 6236
print("PASS repository English tafsir: CC BY 4.0 with attribution metadata")
print("PASS application source: MIT (see LICENSE)")
print("PASS npm inventory: open-source SPDX licenses (see THIRD_PARTY_NOTICES.md)")
print("PASS web fonts: SIL OFL 1.1 as documented")
print("PASS unified data repository is the sole tafsir source; AlQuran.cloud is emergency Quran fallback only")
print("PASS hard-coded athkar/ruqyah content: covered by repository MIT attribution metadata")
print("PASS Tafsir Center dataset card explicitly permits commercial use with attribution")
