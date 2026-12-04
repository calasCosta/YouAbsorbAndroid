#!/usr/bin/env python3
"""Guard the tested AGP 8.11 / SDK 36 dependency baseline.

This check is intentionally conservative: if an upgrade is planned, update
this baseline together with the Android SDK/AGP migration and build tests.
"""
from pathlib import Path
import tomllib

root = Path(__file__).resolve().parents[1]
versions = tomllib.loads((root / "gradle/libs.versions.toml").read_text())["versions"]
expected = {
    "agp": "8.11.1", "kotlin": "2.2.21", "composeBom": "2025.08.00",
    "activity": "1.11.0", "lifecycle": "2.9.4",
}
for key, correct in expected.items():
    actual = versions.get(key)
    assert actual == correct, f"{key}: expected {correct}, found {actual}; review compileSdk compatibility"
for relative in ("app/build.gradle.kts", "core/designsystem/build.gradle.kts"):
    text = (root / relative).read_text()
    assert "compileSdk = 36" in text, f"{relative}: compileSdk 36 required by current baseline"
print("PASS: Gradle catalog and compile SDK match pinned Android SDK 36 baseline")
