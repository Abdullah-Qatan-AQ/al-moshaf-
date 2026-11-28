#!/usr/bin/env python3
"""Copy the tracked Android speech bridge into the generated Capacitor project."""
from pathlib import Path
import shutil

ROOT = Path(__file__).resolve().parents[1]
SOURCE = ROOT / "android-template" / "app" / "src" / "main"
TARGET = ROOT / "android" / "app" / "src" / "main"
JAVA_PACKAGE = TARGET / "java" / "com" / "qatan" / "quranoffline"
MANIFEST = TARGET / "AndroidManifest.xml"


def main() -> None:
    if not TARGET.is_dir():
        raise SystemExit(f"Missing generated Android project: {TARGET}")
    JAVA_PACKAGE.mkdir(parents=True, exist_ok=True)
    for name in ("MainActivity.java", "NativeSpeechPlugin.java"):
        shutil.copy2(SOURCE / "java" / "com" / "qatan" / "quranoffline" / name, JAVA_PACKAGE / name)

    text = MANIFEST.read_text(encoding="utf-8")
    query = """    <queries>\n        <intent>\n            <action android:name=\"android.speech.RecognitionService\" />\n        </intent>\n    </queries>\n"""
    if "android.speech.RecognitionService" not in text:
        text = text.replace("    <application", query + "    <application", 1)
        MANIFEST.write_text(text, encoding="utf-8")
    print("Installed native on-device speech bridge and RecognitionService query.")


if __name__ == "__main__":
    main()
