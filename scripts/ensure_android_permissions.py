#!/usr/bin/env python3
"""Ensure runtime permissions required by the app exist in the generated Android manifest."""
from pathlib import Path

MANIFEST = Path("android/app/src/main/AndroidManifest.xml")
AUDIO_PERMISSION = '    <uses-permission android:name="android.permission.RECORD_AUDIO" />'


def main() -> None:
    if not MANIFEST.is_file():
        raise SystemExit(f"Missing generated Android manifest: {MANIFEST}")
    text = MANIFEST.read_text(encoding="utf-8")
    if AUDIO_PERMISSION in text:
        print("Android microphone permission already present.")
        return
    anchor = "    <!-- Permissions -->"
    if anchor not in text:
        raise SystemExit("Android manifest permissions anchor was not found.")
    text = text.replace(anchor, f"{anchor}\n\n{AUDIO_PERMISSION}", 1)
    MANIFEST.write_text(text, encoding="utf-8")
    print("Added Android microphone permission.")


if __name__ == "__main__":
    main()
