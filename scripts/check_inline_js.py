#!/usr/bin/env python3
"""Run Node's parser over inline JavaScript blocks in index.html."""
from __future__ import annotations

import re
import subprocess
import tempfile
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
HTML = (ROOT / "index.html").read_text(encoding="utf-8")
blocks = []
for match in re.finditer(r"<script\b([^>]*)>([\s\S]*?)</script\s*>", HTML, flags=re.IGNORECASE):
    attributes, source = match.group(1), match.group(2)
    if re.search(r"\bsrc\s*=", attributes, flags=re.IGNORECASE) or not source.strip():
        continue
    blocks.append(source)
if not blocks:
    raise SystemExit("No inline JavaScript blocks found.")

with tempfile.TemporaryDirectory(prefix="al-moshaf-js-check-") as temp_dir:
    for index, source in enumerate(blocks, start=1):
        path = Path(temp_dir) / f"inline-{index}.js"
        path.write_text(source, encoding="utf-8")
        result = subprocess.run(["node", "--check", str(path)], capture_output=True, text=True)
        if result.returncode:
            print(result.stdout, end="")
            print(result.stderr, end="")
            raise SystemExit(f"JavaScript parse check failed in inline script block {index}.")
print(f"JavaScript syntax valid in {len(blocks)} inline script block(s).")
