# YouAbsorb Mobile — M1 experimental build v0.5.0

This is the full Android Studio source project based on v0.4.0, with an assistant-session manifest correction, improved diagnostics, authorized VTT/SRT parser and import lab, and player-safe geometry engine.

## Open and build

- Open `YouAbsorbAndroid` in Android Studio and sync Gradle.
- Keep the existing compatible baseline: AGP 8.11.1 / compile SDK 36 / Kotlin 2.2.21.
- With Gradle installed, run `gradle :core:domain:test :core:data:test :core:network:test :app:assembleDebug`.
- Or run **Build → Make Project**, then install onto a real Android device.
- For Kotlin-only tests, execute `bash scripts/run_m1_smoke.sh` with Kotlin CLI installed.

Note: the source archive does not include the official Gradle wrapper JAR. Android Studio or an installed Gradle distribution is required.

## Status and limitations

**This build does not solve all of M1:** exact active video detection, automatic authorized public-video caption access, and safe placement over the actual native YouTube player are still unverified or blocked by platform exposure. The assistant intentionally stays invisible over YouTube so it cannot cover the video.

The VTT/SRT import is only a local test tool, *not* a substitute for the no-manual-sharing product requirement.

Read `docs/M1_IMPLEMENTATION_REPORT.md` and `docs/M1_DEVICE_TEST_PLAN.md` before assessing milestone acceptance.
