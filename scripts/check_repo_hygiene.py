#!/usr/bin/env python3
"""Fail when tracked files contain private signing material or common credentials."""
from __future__ import annotations

import re
import subprocess
import sys
from pathlib import Path

NAME_RE = re.compile(
    r"(^|/)(\.env(?:\..*)?|.*(?:\.keystore|\.jks|\.p12|\.pfx|\.pem|\.key)|"
    r"key\.properties|google-services\.json|service-account.*\.json)$",
    re.IGNORECASE,
)
CONTENT_RE = re.compile(
    rb"-----BEGIN (?:RSA |OPENSSH |EC |DSA )?PRIVATE KEY-----|"
    rb"(?:ghp_|github_pat_|AIza[0-9A-Za-z_-]{20,})[A-Za-z0-9_-]{20,}"
)
BINARY_SUFFIXES = {".apk", ".aab", ".png", ".jpg", ".jpeg", ".gif", ".onnx", ".wasm"}


def tracked_files() -> list[str]:
    result = subprocess.run(
        ["git", "ls-files", "-z"], check=True, stdout=subprocess.PIPE
    )
    return [name.decode("utf-8") for name in result.stdout.split(b"\0") if name]


def main() -> int:
    offenders: list[str] = []
    for name in tracked_files():
        if NAME_RE.search(name):
            offenders.append(f"sensitive filename: {name}")
            continue
        if name == "scripts/check_repo_hygiene.py":
            continue
        path = Path(name)
        try:
            data = path.read_bytes()
        except OSError as exc:
            offenders.append(f"cannot read {name}: {exc}")
            continue
        if path.suffix.lower() in BINARY_SUFFIXES:
            continue
        if CONTENT_RE.search(data):
            offenders.append(f"credential marker in: {name}")
    if offenders:
        print("Repository hygiene check failed:", file=sys.stderr)
        print("\n".join(f"- {item}" for item in offenders), file=sys.stderr)
        return 1
    print(f"Repository hygiene check passed ({len(tracked_files())} tracked files).")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
