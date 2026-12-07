#!/usr/bin/env python3
"""Configure the generated Capacitor Android app and attach the native Montage studio."""
from __future__ import annotations

import os
import re
import shutil
import sys
import xml.etree.ElementTree as ET
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
VERSION_NAME = os.getenv("APP_VERSION_NAME", "dev")
VERSION_CODE = int(os.getenv("APP_VERSION_CODE", "1"))
ANDROID = Path(sys.argv[1] if len(sys.argv) > 1 else "android")
APP_DIR = ANDROID / "app"
GRADLE_FILE = APP_DIR / "build.gradle"
ROOT_GRADLE = ANDROID / "build.gradle"
MANIFEST = APP_DIR / "src/main/AndroidManifest.xml"
MAIN_ACTIVITY = APP_DIR / "src/main/java/com/qatan/quranoffline/MainActivity.java"
STUDIO_SOURCE = ROOT / "app/src/main/java/com/qatan/quranoffline/studio"
PLUGIN_SOURCE = ROOT / "scripts/capacitor/MontageBridgePlugin.kt"
RESOURCES_SOURCE = ROOT / "app/src/main/res"

COMPOSE_DEPENDENCIES = [
    "implementation platform('androidx.compose:compose-bom:2024.09.03')",
    "implementation 'androidx.activity:activity-compose:1.9.2'",
    "implementation 'androidx.activity:activity-ktx:1.9.2'",
    "implementation 'androidx.compose.material3:material3'",
    "implementation 'androidx.compose.material:material-icons-extended'",
    "implementation 'androidx.compose.ui:ui'",
    "implementation 'androidx.compose.ui:ui-graphics'",
    "implementation 'androidx.compose.ui:ui-tooling-preview'",
    "implementation 'androidx.compose.foundation:foundation'",
    "implementation 'androidx.core:core-ktx:1.13.1'",
    "implementation 'androidx.lifecycle:lifecycle-runtime-ktx:2.8.6'",
    "implementation 'androidx.lifecycle:lifecycle-runtime-compose:2.8.6'",
    "implementation 'androidx.lifecycle:lifecycle-viewmodel-compose:2.8.6'",
    "implementation 'androidx.navigation:navigation-compose:2.8.2'",
    "implementation 'androidx.datastore:datastore-preferences:1.1.1'",
    "implementation 'org.jetbrains.kotlinx:kotlinx-coroutines-android:1.9.0'",
    "implementation 'org.jetbrains.kotlinx:kotlinx-coroutines-core:1.9.0'",
    "implementation 'com.squareup.okhttp3:okhttp:4.12.0'",
    "implementation 'io.coil-kt:coil-compose:2.7.0'",
]


def block_bounds(text: str, pattern: str) -> tuple[int, int]:
    match = re.search(pattern, text)
    if not match:
        raise ValueError(f"Required Gradle/XML block not found: {pattern}")
    opening = text.find("{", match.start())
    depth = 0
    quote: str | None = None
    escaped = False
    for index in range(opening, len(text)):
        char = text[index]
        if quote:
            if escaped:
                escaped = False
            elif char == "\\":
                escaped = True
            elif char == quote:
                quote = None
            continue
        if char in "'\"":
            quote = char
        elif char == "{":
            depth += 1
        elif char == "}":
            depth -= 1
            if depth == 0:
                return opening, index
    raise ValueError(f"Unclosed Gradle block: {pattern}")


def replace_block(text: str, pattern: str, transform) -> str:
    opening, closing = block_bounds(text, pattern)
    return text[: opening + 1] + transform(text[opening + 1 : closing]) + text[closing:]


def ensure_lines_in_block(text: str, pattern: str, lines: list[str]) -> str:
    def update(body: str) -> str:
        missing = [line for line in lines if line.strip() not in body]
        return body + ("\n" if body and not body.endswith("\n") else "") + "\n".join(missing) + ("\n" if missing else "")
    return replace_block(text, pattern, update)


def configure_default_config(block: str) -> str:
    if not re.search(r"(?m)^\s*versionCode\s+\d+", block):
        raise ValueError("versionCode was not found in defaultConfig")
    if not re.search(r"(?m)^\s*versionName\s+['\"].*?['\"]", block):
        raise ValueError("versionName was not found in defaultConfig")
    block = re.sub(r"(?m)^(\s*versionCode\s+)\d+", rf"\g<1>{VERSION_CODE}", block, count=1)
    return re.sub(r"(?m)^(\s*versionName\s+)['\"].*?['\"]", rf'\g<1>"{VERSION_NAME}"', block, count=1)


def configure_gradle() -> None:
    root_text = ROOT_GRADLE.read_text(encoding="utf-8")
    root_text = replace_block(root_text, r"\bbuildscript\s*\{", lambda body: ensure_lines_in_block(
        body, r"\bdependencies\s*\{", [
            "classpath 'org.jetbrains.kotlin:kotlin-gradle-plugin:2.0.21'",
            "classpath 'org.jetbrains.kotlin:compose-compiler-gradle-plugin:2.0.21'",
        ]
    ))
    ROOT_GRADLE.write_text(root_text, encoding="utf-8")

    text = GRADLE_FILE.read_text(encoding="utf-8")
    if "org.jetbrains.kotlin.android" not in text:
        text = re.sub(
            r"(?m)^(apply plugin:\s*['\"]com\.android\.application['\"]\s*)$",
            r"\1\napply plugin: 'org.jetbrains.kotlin.android'\napply plugin: 'org.jetbrains.kotlin.plugin.compose'",
            text,
            count=1,
        )
    if "org.jetbrains.kotlin.android" not in text:
        raise ValueError("Could not apply Kotlin Android Gradle plugin")

    def configure_android(body: str) -> str:
        if re.search(r"\bbuildFeatures\s*\{", body):
            body = ensure_lines_in_block(body, r"\bbuildFeatures\s*\{", ["compose true"])
        else:
            body += "\n    buildFeatures { compose true }\n"
        def configure_compile_options(options: str) -> str:
            for option in ("sourceCompatibility", "targetCompatibility"):
                pattern = rf"(?m)^(\s*{option}\s+).+$"
                if re.search(pattern, options):
                    options = re.sub(pattern, rf"\g<1>JavaVersion.VERSION_21", options, count=1)
                else:
                    options += f"\n        {option} JavaVersion.VERSION_21"
            return options

        if re.search(r"\bcompileOptions\s*\{", body):
            body = replace_block(body, r"\bcompileOptions\s*\{", configure_compile_options)
        else:
            body += """
    compileOptions {
        sourceCompatibility JavaVersion.VERSION_21
        targetCompatibility JavaVersion.VERSION_21
    }
"""
        def configure_kotlin_options(options: str) -> str:
            target = r"jvmTarget\s*=\s*['\"]\d+['\"]"
            if re.search(target, options):
                return re.sub(target, "jvmTarget = '21'", options, count=1)
            return options + "\n        jvmTarget = '21'\n"

        if re.search(r"\bkotlinOptions\s*\{", body):
            body = replace_block(body, r"\bkotlinOptions\s*\{", configure_kotlin_options)
        else:
            body += "\n    kotlinOptions { jvmTarget = '21' }\n"
        return body

    text = replace_block(text, r"\bandroid\s*\{", configure_android)
    text = ensure_lines_in_block(text, r"\bdependencies\s*\{", COMPOSE_DEPENDENCIES)
    text = replace_block(text, r"\bandroid\s*\{", lambda body: replace_block(
        body, r"\bdefaultConfig\s*\{", configure_default_config
    ))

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
        def configure_signing(body: str) -> str:
            body = signing_block + body
            return replace_block(body, r"\bbuildTypes\s*\{", lambda build_body: replace_block(
                build_body, r"\brelease\s*\{", lambda release_body: release_body + release_signing
            ))
        text = replace_block(text, r"\bandroid\s*\{", configure_signing)
    GRADLE_FILE.write_text(text, encoding="utf-8")


def copy_studio_sources() -> None:
    if not STUDIO_SOURCE.is_dir() or not PLUGIN_SOURCE.is_file():
        raise SystemExit("Montage Compose sources or local Capacitor plugin are missing.")
    java_root = APP_DIR / "src/main/java/com/qatan/quranoffline"
    studio_dest = java_root / "studio"
    if studio_dest.exists():
        shutil.rmtree(studio_dest)
    shutil.copytree(STUDIO_SOURCE, studio_dest)
    shutil.copy2(PLUGIN_SOURCE, java_root / PLUGIN_SOURCE.name)

    fonts_source = RESOURCES_SOURCE / "font"
    fonts_dest = APP_DIR / "src/main/res/font"
    fonts_dest.mkdir(parents=True, exist_ok=True)
    for font in ("amiri.ttf", "cairo.ttf", "reem_kufi.ttf", "scheherazade_new.ttf"):
        shutil.copy2(fonts_source / font, fonts_dest / font)

    strings_source = RESOURCES_SOURCE / "values/strings.xml"
    strings_dest = APP_DIR / "src/main/res/values/strings.xml"
    strings_dest.parent.mkdir(parents=True, exist_ok=True)
    target_root = ET.parse(strings_dest).getroot()
    source_root = ET.parse(strings_source).getroot()
    existing = {entry.get("name"): entry for entry in target_root.findall("string")}
    for entry in source_root.findall("string"):
        name = entry.get("name")
        if name and name not in existing:
            target_root.append(entry)
    ET.indent(target_root, space="    ")
    ET.ElementTree(target_root).write(strings_dest, encoding="utf-8", xml_declaration=True)


def configure_manifest() -> None:
    namespace_uri = "http://schemas.android.com/apk/res/android"
    ET.register_namespace("android", namespace_uri)
    tree = ET.parse(MANIFEST)
    root = tree.getroot()
    android_ns = "{" + namespace_uri + "}"
    app = root.find("application")
    if app is None:
        raise ValueError("Android application tag missing")
    if not any(node.get(android_ns + "name") == "com.qatan.quranoffline.studio.MontageComposeActivity" for node in app.findall("activity")):
        activity = ET.Element("activity", {
            android_ns + "name": "com.qatan.quranoffline.studio.MontageComposeActivity",
            android_ns + "label": "مونتاج",
            android_ns + "exported": "false",
            android_ns + "theme": "@style/AppTheme",
        })
        app.append(activity)
    if not any(node.get(android_ns + "name") == "android.permission.INTERNET" for node in root.findall("uses-permission")):
        root.insert(0, ET.Element("uses-permission", {android_ns + "name": "android.permission.INTERNET"}))
    ET.indent(root, space="    ")
    tree.write(MANIFEST, encoding="utf-8", xml_declaration=True)
    # Catch unbound prefixes immediately instead of letting the Android build fail later.
    ET.parse(MANIFEST)


def configure_main_activity() -> None:
    source = MAIN_ACTIVITY.read_text(encoding="utf-8")
    if "MontageBridgePlugin" in source:
        return
    if "extends BridgeActivity" not in source:
        raise ValueError("Expected generated Capacitor BridgeActivity was not found")
    MAIN_ACTIVITY.write_text("""package com.qatan.quranoffline;

import android.os.Bundle;
import com.getcapacitor.BridgeActivity;

public class MainActivity extends BridgeActivity {
    @Override
    public void onCreate(Bundle savedInstanceState) {
        registerPlugin(MontageBridgePlugin.class);
        super.onCreate(savedInstanceState);
    }
}
""", encoding="utf-8")


def main() -> None:
    required = [GRADLE_FILE, ROOT_GRADLE, MANIFEST, MAIN_ACTIVITY]
    missing = [str(path) for path in required if not path.is_file()]
    if missing:
        raise SystemExit("Missing generated Android files: " + ", ".join(missing))
    configure_gradle()
    copy_studio_sources()
    configure_manifest()
    configure_main_activity()
    print(f"Configured Android {VERSION_NAME} ({VERSION_CODE}); Compose Montage and persistent audio bridge integrated; signing {'enabled' if all(os.getenv(k) for k in ('KEYSTORE', 'STORE_PASSWORD', 'KEY_PASSWORD', 'KEY_ALIAS')) else 'not configured'}.")


if __name__ == "__main__":
    main()
