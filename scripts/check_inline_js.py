#!/usr/bin/env python3
"""Validate JavaScript asset syntax and references used by HTML event handlers."""
from __future__ import annotations

import re
import subprocess
import tempfile
from collections import Counter
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
HTML = (ROOT / "index.html").read_text(encoding="utf-8")
blocks = []
for match in re.finditer(r"<script\b([^>]*)>([\s\S]*?)</script\s*>", HTML, flags=re.IGNORECASE):
    attributes, source = match.group(1), match.group(2)
    src = re.search(r"\bsrc\s*=\s*[\"']([^\"']+)[\"']", attributes, flags=re.IGNORECASE)
    if src:
        asset = (ROOT / src.group(1)).resolve()
        if not asset.is_file():
            raise SystemExit(f"JavaScript asset not found: {src.group(1)}")
        blocks.append((src.group(1), asset.read_text(encoding="utf-8")))
    elif not source.strip():
        continue
    else:
        blocks.append(("inline", source))

with tempfile.TemporaryDirectory(prefix="al-moshaf-js-check-") as temp_dir:
    for index, (label, source) in enumerate(blocks, start=1):
        path = Path(temp_dir) / f"inline-{index}.js"
        path.write_text(source, encoding="utf-8")
        result = subprocess.run(["node", "--check", str(path)], capture_output=True, text=True)
        if result.returncode:
            print(result.stdout, end="")
            print(result.stderr, end="")
            raise SystemExit(f"JavaScript parse check failed in {label}.")

# Inline attributes and template-generated HTML call app-global functions directly.
# Check those function names against declarations/assignments in the app source.
all_js = HTML + "\n" + "\n".join(source for _, source in blocks)
app_functions = set(re.findall(r"\bfunction\s+([A-Za-z_$][\w$]*)\s*\(", all_js))
app_functions.update(re.findall(
    r"\b(?:const|let|var)\s+([A-Za-z_$][\w$]*)\s*=\s*(?:async\s*)?(?:function\b|(?:\([^)]*\)|[A-Za-z_$][\w$]*)\s*=>)",
    all_js,
))
app_functions.update(re.findall(r"\bwindow\.([A-Za-z_$][\w$]*)\s*=", all_js))
required_shared_helpers = {"showToast"}
missing_shared_helpers = sorted(required_shared_helpers - app_functions)
if missing_shared_helpers:
    raise SystemExit("Required shared helper(s) missing: " + ", ".join(missing_shared_helpers))
js_keywords = {"if", "for", "while", "switch", "catch", "function", "new", "return", "typeof"}
browser_globals = {
    "alert", "confirm", "prompt", "setTimeout", "clearTimeout", "setInterval", "clearInterval",
    "requestAnimationFrame", "cancelAnimationFrame", "parseInt", "parseFloat", "isNaN", "Number",
    "String", "Boolean", "Array", "Object", "JSON", "Date", "Math", "RegExp", "Error", "Promise",
    "URL", "URLSearchParams", "encodeURIComponent", "decodeURIComponent", "btoa", "atob", "unescape",
}
missing = {}
for match in re.finditer(r"\bon[a-z]+\s*=\s*([\"'])(.*?)\1", HTML, flags=re.IGNORECASE | re.DOTALL):
    handler = match.group(2)
    for call in re.finditer(r"(?<![\w$.])([A-Za-z_$][\w$]*)\s*\(", handler):
        name = call.group(1)
        if name not in app_functions and name not in js_keywords and name not in browser_globals:
            missing.setdefault(name, []).append(handler[:160].replace("\n", " "))
if missing:
    lines = ["Undefined function(s) called from HTML event handlers:"]
    lines.extend(f"- {name}: {', '.join(samples[:3])}" for name, samples in sorted(missing.items()))
    raise SystemExit("\n".join(lines))

ids = re.findall(r"\bid\s*=\s*([\"'])(.*?)\1", HTML, flags=re.IGNORECASE | re.DOTALL)
duplicate_ids = sorted((identifier, count) for identifier, count in Counter(value for _, value in ids).items() if count > 1)
if duplicate_ids:
    details = ", ".join(f"{identifier!r} ({count} occurrences)" for identifier, count in duplicate_ids)
    raise SystemExit(f"Duplicate static HTML id values found: {details}")

print(f"JavaScript syntax valid in {len(blocks)} asset/inline script block(s).")
print(f"HTML event-handler references resolved; {len(ids)} static ids are unique.")
