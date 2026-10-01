#!/usr/bin/env python3
"""Set the Android app version and, when present, wire signing from environment only."""
from __future__ import annotations

import os
import re
import sys
from pathlib import Path

VERSION_NAME = os.getenv("APP_VERSION_NAME", "1.0.5")
VERSION_CODE = int(os.getenv("APP_VERSION_CODE", "112"))
GRADLE_FILE = Path(sys.argv[1] if len(sys.argv) > 1 else "android/app/build.gradle")


def block_bounds(text: str, pattern: str) -> tuple[int, int]:
    match = re.search(pattern, text)
    if not match:
        raise ValueError(f"Required Gradle block not found: {pattern}")
    opening = text.find("{", match.start())
    depth = 0
    for index in range(opening, len(text)):
        if text[index] == "{":
            depth += 1
        elif text[index] == "}":
            depth -= 1
            if depth == 0:
                return opening, index
    raise ValueError(f"Unclosed Gradle block: {pattern}")


def replace_block(text: str, pattern: str, transform) -> str:
    opening, closing = block_bounds(text, pattern)
    return text[: opening + 1] + transform(text[opening + 1 : closing]) + text[closing:]


def configure_default_config(block: str) -> str:
    if not re.search(r"(?m)^\s*versionCode\s+\d+", block):
        raise ValueError("versionCode was not found in defaultConfig")
    if not re.search(r"(?m)^\s*versionName\s+['\"].*?['\"]", block):
        raise ValueError("versionName was not found in defaultConfig")
    block = re.sub(r"(?m)^(\s*versionCode\s+)\d+", rf"\g<1>{VERSION_CODE}", block, count=1)
    block = re.sub(r"(?m)^(\s*versionName\s+)['\"].*?['\"]", rf'\g<1>"{VERSION_NAME}"', block, count=1)
    return block


def main() -> None:
    if not GRADLE_FILE.is_file():
        raise SystemExit(f"Missing generated Android Gradle file: {GRADLE_FILE}")
    text = GRADLE_FILE.read_text(encoding="utf-8")
    text = replace_block(text, r"\bandroid\s*\{", lambda body: replace_block(body, r"\bdefaultConfig\s*\{", configure_default_config))

    signing_values = {
        "KEYSTORE": os.getenv("KEYSTORE", ""),
        "STORE_PASSWORD": os.getenv("STORE_PASSWORD", ""),
        "KEY_PASSWORD": os.getenv("KEY_PASSWORD", ""),
        "KEY_ALIAS": os.getenv("KEY_ALIAS", ""),
    }
    configured = [bool(value) for value in signing_values.values()]
    if any(configured) and not all(configured):
        raise SystemExit("Android signing environment is incomplete; all four signing values are required.")
    signing_enabled = all(configured)
    if signing_enabled and not Path(signing_values["KEYSTORE"]).is_file():
        raise SystemExit("The signing keystore path is missing or is not a file.")

    if signing_enabled and "envRelease" not in text:
        signing_block = """
    signingConfigs {
        envRelease {
            storeFile file(System.getenv('KEYSTORE'))
            storePassword System.getenv('STORE_PASSWORD')
            keyAlias System.getenv('KEY_ALIAS')
            keyPassword System.getenv('KEY_PASSWORD')
        }
    }
"""
        release_signing = "\n            signingConfig signingConfigs.envRelease\n"

        def configure_android(body: str) -> str:
            body = signing_block + body

            def configure_build_types(build_body: str) -> str:
                return replace_block(build_body, r"\brelease\s*\{", lambda release_body: release_body + release_signing)

            return replace_block(body, r"\bbuildTypes\s*\{", configure_build_types)

        text = replace_block(text, r"\bandroid\s*\{", configure_android)

    GRADLE_FILE.write_text(text, encoding="utf-8")
    print(f"Configured Android version {VERSION_NAME} (versionCode {VERSION_CODE}); signing {'enabled' if signing_enabled else 'not configured'}.")


if __name__ == "__main__":
    main()
