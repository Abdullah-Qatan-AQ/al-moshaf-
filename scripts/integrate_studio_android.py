#!/usr/bin/env python3
"""Overlay the native Montage studio on the Capacitor-generated Android project.

Run it from the repository root AFTER `npx cap add android` / `npx cap sync android` and BEFORE
`scripts/configure_capacitor_android.py` and the Gradle build:

    python3 scripts/integrate_studio_android.py            # integrate (idempotent)
    python3 scripts/integrate_studio_android.py --verify   # only check that an integrated project is complete

What it does (the web app stays the shell, the original Compose studio is added as a native Activity):
  1. copies android-overlay/app/src/main/{java,res} into android/app/src/main (studio sources, fonts, backgrounds, strings),
  2. writes MainActivity.java so the Capacitor plugin `Montage` is registered,
  3. registers the studio Activity in AndroidManifest.xml and the video folders in res/xml/file_paths.xml,
  4. adds Kotlin + Jetpack Compose to android/build.gradle and android/app/build.gradle,
  5. gives Gradle enough memory for the Compose/Kotlin compile.
"""
from __future__ import annotations

import json
import re
import shutil
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
OVERLAY = ROOT / "android-overlay" / "app" / "src" / "main"
ANDROID = ROOT / "android"
MAIN = ANDROID / "app" / "src" / "main"
MARK = "Montage studio (android-overlay)"
KOTLIN_VERSION = "2.0.21"
EXPECTED_APP_ID = "com.qatan.quranoffline"  # the studio code imports com.qatan.quranoffline.R

ACTIVITY_XML = """
        <!-- %s -->
        <activity
            android:name="com.qatan.quranoffline.studio.MontageComposeActivity"
            android:exported="false"
            android:theme="@style/Theme.MontageStudio"
            android:windowSoftInputMode="adjustResize" />
""" % MARK

MAIN_ACTIVITY = """package com.qatan.quranoffline;

import android.os.Bundle;
import com.getcapacitor.BridgeActivity;
import com.qatan.quranoffline.studio.MontagePlugin;

public class MainActivity extends BridgeActivity {
    @Override
    public void onCreate(Bundle savedInstanceState) {
        // Native Montage studio bridge (see android-overlay/README.md). Must run before super.onCreate.
        registerPlugin(MontagePlugin.class);
        super.onCreate(savedInstanceState);
    }
}
"""

APP_PLUGINS = "apply plugin: 'org.jetbrains.kotlin.android'\napply plugin: 'org.jetbrains.kotlin.plugin.compose'\n"
APP_ANDROID_BLOCK = """
    // --- %s ---
    buildFeatures { compose true }
    kotlinOptions { jvmTarget = '21' }
""" % MARK
APP_DEPENDENCIES = """
    // --- %s: same library versions the studio was developed and tested with ---
    implementation platform('androidx.compose:compose-bom:2024.09.03')
    implementation 'androidx.activity:activity-compose:1.9.2'
    implementation 'androidx.activity:activity-ktx:1.9.2'
    implementation 'androidx.compose.material3:material3'
    implementation 'androidx.compose.material:material-icons-extended'
    implementation 'androidx.compose.ui:ui'
    implementation 'androidx.compose.ui:ui-graphics'
    implementation 'androidx.compose.foundation:foundation'
    implementation 'androidx.core:core-ktx:1.15.0'
    implementation 'androidx.lifecycle:lifecycle-runtime-ktx:2.8.6'
    implementation 'androidx.lifecycle:lifecycle-runtime-compose:2.8.6'
    implementation 'androidx.lifecycle:lifecycle-viewmodel-compose:2.8.6'
    implementation 'androidx.navigation:navigation-compose:2.8.2'
    implementation 'androidx.datastore:datastore-preferences:1.1.1'
    implementation 'org.jetbrains.kotlinx:kotlinx-coroutines-android:1.9.0'
    implementation 'com.squareup.okhttp3:okhttp:4.12.0'
    implementation 'io.coil-kt:coil-compose:2.7.0'
""" % MARK

FILE_PATHS = (
    '    <files-path name="saved_videos" path="videos/" />\n',
    '    <cache-path name="exported_videos" path="exports/" />\n',
)


def fail(message: str) -> "None":
    raise SystemExit(f"integrate_studio_android: {message}")


def block_open(text: str, pattern: str) -> int:
    match = re.search(pattern, text)
    if not match:
        fail(f"expected Gradle block not found: {pattern}")
    return text.index("{", match.start()) + 1


def copy_tree(source: Path, target: Path) -> int:
    count = 0
    for item in sorted(source.rglob("*")):
        if item.is_file():
            destination = target / item.relative_to(source)
            destination.parent.mkdir(parents=True, exist_ok=True)
            shutil.copy2(item, destination)
            count += 1
    return count


def patch_root_gradle() -> None:
    path = ANDROID / "build.gradle"
    text = path.read_text(encoding="utf-8")
    if MARK in text:
        return
    anchor = re.search(r"classpath\s+['\"]com\.android\.tools\.build:gradle:[^'\"]+['\"]", text)
    if not anchor:
        fail("Android Gradle plugin classpath not found in android/build.gradle")
    addition = (
        f"\n        // --- {MARK} ---\n"
        f"        classpath 'org.jetbrains.kotlin:kotlin-gradle-plugin:{KOTLIN_VERSION}'\n"
        f"        classpath 'org.jetbrains.kotlin:compose-compiler-gradle-plugin:{KOTLIN_VERSION}'"
    )
    path.write_text(text[: anchor.end()] + addition + text[anchor.end():], encoding="utf-8")


def patch_app_gradle() -> None:
    path = ANDROID / "app" / "build.gradle"
    text = path.read_text(encoding="utf-8")
    if MARK in text:
        return
    first = re.search(r"apply plugin:\s*['\"]com\.android\.application['\"]\s*\n", text)
    if not first:
        fail("`apply plugin: 'com.android.application'` not found in android/app/build.gradle")
    text = text[: first.end()] + APP_PLUGINS + text[first.end():]
    at = block_open(text, r"(?m)^android\s*\{")
    text = text[:at] + APP_ANDROID_BLOCK + text[at:]
    at = block_open(text, r"(?m)^dependencies\s*\{")
    text = text[:at] + APP_DEPENDENCIES + text[at:]
    path.write_text(text, encoding="utf-8")


def patch_manifest() -> None:
    path = MAIN / "AndroidManifest.xml"
    text = path.read_text(encoding="utf-8")
    if "MontageComposeActivity" in text:
        return
    if "</application>" not in text:
        fail("</application> not found in AndroidManifest.xml")
    path.write_text(text.replace("</application>", ACTIVITY_XML + "    </application>", 1), encoding="utf-8")


def patch_file_paths() -> None:
    path = MAIN / "res" / "xml" / "file_paths.xml"
    text = path.read_text(encoding="utf-8")
    additions = "".join(line for line in FILE_PATHS if line.split('name="')[1].split('"')[0] not in text)
    if additions:
        path.write_text(text.replace("</paths>", additions + "</paths>", 1), encoding="utf-8")


def patch_gradle_properties() -> None:
    path = ANDROID / "gradle.properties"
    text = path.read_text(encoding="utf-8")
    wanted = "org.gradle.jvmargs=-Xmx3g -Dfile.encoding=UTF-8"
    if re.search(r"(?m)^org\.gradle\.jvmargs=", text):
        text = re.sub(r"(?m)^org\.gradle\.jvmargs=.*$", wanted, text)
    else:
        text += "\n" + wanted + "\n"
    if not re.search(r"(?m)^kotlin\.code\.style=", text):
        text += "kotlin.code.style=official\n"
    path.write_text(text, encoding="utf-8")


def verify() -> None:
    problems: list[str] = []

    def need(condition: bool, message: str) -> None:
        if not condition:
            problems.append(message)

    need((MAIN / "java/com/qatan/quranoffline/studio/MontagePlugin.kt").is_file(), "MontagePlugin.kt was not copied")
    need((MAIN / "java/com/qatan/quranoffline/studio/MontageComposeActivity.kt").is_file(), "MontageComposeActivity.kt was not copied")
    need(len(list((MAIN / "res/font").glob("*.ttf"))) >= 4, "studio fonts are missing")
    need("registerPlugin(MontagePlugin.class)" in (MAIN / "java/com/qatan/quranoffline/MainActivity.java").read_text(encoding="utf-8"), "MainActivity does not register the Montage plugin")
    need("MontageComposeActivity" in (MAIN / "AndroidManifest.xml").read_text(encoding="utf-8"), "studio Activity is not in AndroidManifest.xml")
    paths = (MAIN / "res/xml/file_paths.xml").read_text(encoding="utf-8")
    need('name="saved_videos"' in paths and 'name="exported_videos"' in paths, "file_paths.xml lacks the studio video folders")
    root = (ANDROID / "build.gradle").read_text(encoding="utf-8")
    need("kotlin-gradle-plugin" in root and "compose-compiler-gradle-plugin" in root, "android/build.gradle lacks the Kotlin/Compose plugins")
    app = (ANDROID / "app" / "build.gradle").read_text(encoding="utf-8")
    need("org.jetbrains.kotlin.plugin.compose" in app and "compose-bom" in app and "compose true" in app, "android/app/build.gradle lacks Compose")
    need(app.count("apply plugin: 'com.android.application'") == 1, "unexpected plugin block in android/app/build.gradle")
    if problems:
        fail("integration is incomplete:\n - " + "\n - ".join(problems))
    print("Studio integration verified.")


def main() -> int:
    if "--verify" in sys.argv:
        verify()
        return 0
    if not OVERLAY.is_dir():
        fail(f"overlay folder not found: {OVERLAY}")
    if not (ANDROID / "app" / "build.gradle").is_file():
        fail("android/ is missing - run `npx cap add android` first")
    config = json.loads((ROOT / "capacitor.config.json").read_text(encoding="utf-8"))
    if config.get("appId") != EXPECTED_APP_ID:
        fail(f"capacitor.config.json appId must stay {EXPECTED_APP_ID} (the studio code imports its R class)")

    copied = copy_tree(OVERLAY / "java", MAIN / "java") + copy_tree(OVERLAY / "res", MAIN / "res")
    (MAIN / "java/com/qatan/quranoffline").mkdir(parents=True, exist_ok=True)
    (MAIN / "java/com/qatan/quranoffline/MainActivity.java").write_text(MAIN_ACTIVITY, encoding="utf-8")
    patch_manifest()
    patch_file_paths()
    patch_root_gradle()
    patch_app_gradle()
    patch_gradle_properties()
    verify()
    print(f"Copied {copied} overlay files into android/app/src/main.")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
