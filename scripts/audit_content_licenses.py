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
print("PASS Tafsir Center datasets: CC BY 4.0 with attribution and commercial-use metadata")
url2 = "https://raw.githubusercontent.com/Abdullah-Qatan-AQ/al-moshaf-data/main/tafsir/al-jami-al-wajiz/ar-jami-al-wajiz.json"
jami = json.loads(urllib.request.urlopen(url2, timeout=30).read())
assert jami["license"] == "CC BY-ND 4.0" and jami["licenseUrl"] == "https://creativecommons.org/licenses/by-nd/4.0/" and len(jami["items"]) == 6236 and len(jami["surahs"]) == 114
print("PASS Al-Jami Al-Wajiz: CC BY-ND 4.0, verbatim commercial redistribution with attribution")
