# Validation record

Module 1 work was packaged in an execution environment with **Java 21** and **Kotlin CLI 1.9**, but **no Android SDK, Gradle installation, or working dependency download network**.

## Automated checks included

- `python3 scripts/check_structure.py`: checks module registration, Kotlin package layout, screen count, absence of invasive permissions, and application wiring.
- `:core:domain:test`: JUnit tests for safe-area bounds and fallback behavior.
- `:core:data:test`: JUnit tests for repository updates and sample fixture isolation.
- `:core:network:test`: confirms explicit unconfigured backend state.
- GitHub Actions workflow: installs SDK/Gradle, runs tests and `:app:assembleDebug`, publishes the debug APK as CI artifact on success.

## Required external acceptance run

1. Open project in Android Studio and sync with network access.
2. Run `gradle :core:domain:test :core:data:test :core:network:test :app:assembleDebug`.
3. Install `app/build/outputs/apk/debug/app-debug.apk` on an Android 8+ emulator.
4. Smoke-test Home, Vocabulary filters/detail, Practice, Progress, History, Settings, onboarding, YouTube demo tabs, collapse/expand, and full-screen hide.
5. Confirm all assistant/player tests remain explicitly **simulation-only**.

Do not mark Module 1 device-build acceptance complete until these checks pass.
