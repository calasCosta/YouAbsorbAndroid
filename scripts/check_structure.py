#!/usr/bin/env python3
"""Offline structural check; NOT a substitute for Gradle compilation."""
from pathlib import Path
import re

root = Path(__file__).resolve().parents[1]
modules = ["app", "core/domain", "core/data", "core/designsystem", "core/network"]
for mod in modules:
    assert (root / mod / "build.gradle.kts").is_file(), f"Missing Gradle module: {mod}"
settings = (root / "settings.gradle.kts").read_text()
for mod in [":app", ":core:domain", ":core:data", ":core:designsystem", ":core:network"]:
    assert f'"{mod}"' in settings, f"Unregistered module: {mod}"
kotlin_files = list(root.glob("**/*.kt"))
kotlin_files = [p for p in kotlin_files if "build" not in p.parts]
assert len(kotlin_files) >= 20, "Missing source files"
for file in kotlin_files:
    text = file.read_text()
    assert re.search(r"^package\s+com\.youabsorb\.mobile", text, re.M), f"Invalid package: {file}"
appsrc = root / "app/src/main/java/com/youabsorb/mobile"
assert len(list((appsrc / "ui/screens").glob("*Screen.kt"))) >= 8
manifest = (root / "app/src/main/AndroidManifest.xml").read_text()
assert 'android:name=".YouAbsorbApplication"' in manifest
assert 'android.permission.SYSTEM_ALERT_WINDOW' not in manifest
assert 'android.permission.BIND_ACCESSIBILITY_SERVICE' not in manifest
assert 'android.permission.INTERNET' not in manifest
print(f"STRUCTURE PASS: {len(modules)} modules; {len(kotlin_files)} Kotlin files; demo-only permissions")
