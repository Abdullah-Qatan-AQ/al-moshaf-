#!/usr/bin/env python3
"""Ensure runtime permissions required by the app exist in the generated Android manifest."""
from pathlib import Path

MANIFEST = Path("android/app/src/main/AndroidManifest.xml")
AUDIO_PERMISSIONS = (
    '    <uses-permission android:name="android.permission.RECORD_AUDIO" />',
    '    <uses-permission android:name="android.permission.MODIFY_AUDIO_SETTINGS" />',
)


def main() -> None:
    if not MANIFEST.is_file():
        raise SystemExit(f"Missing generated Android manifest: {MANIFEST}")
    text = MANIFEST.read_text(encoding="utf-8")
    anchor = "    <!-- Permissions -->"
    if anchor not in text:
        raise SystemExit("Android manifest permissions anchor was not found.")
    missing = [permission for permission in AUDIO_PERMISSIONS if permission not in text]
    if not missing:
        print("Android audio permissions already present.")
        return
    text = text.replace(anchor, f"{anchor}\n\n" + "\n".join(missing), 1)
    MANIFEST.write_text(text, encoding="utf-8")
    print(f"Added Android audio permissions: {len(missing)}")


if __name__ == "__main__":
    main()
