# YouAbsorb Mobile

**M0 is the verified baseline. M1 remains incomplete.** See the [M1 audit and device procedure](docs/M1_AUDIT_AND_DEVICE_TEST.md).

This build includes a gesture-triggered floating assistant preview. The window can cover part of the YouTube player or its controls. See the [M1 device procedure](docs/M1_AUDIT_AND_DEVICE_TEST.md).

## Historical release notes

# YouAbsorb Mobile v0.5.1 — Assistant role registration repair

**First read:** [`docs/M1_V051_REGISTRATION_FIX.md`](docs/M1_V051_REGISTRATION_FIX.md).

Changes: add mandatory voice-recognition service metadata, register a minimal no-audio recognition stub for older Android, and show a first-run Android assistant setup dialog. This may resolve the missing assistant-role chooser on devices that accept third-party assistants. It does **not** turn on the external YouTube overlay: real player bounds still cannot be verified, so it stays disabled to preserve the strict no-video-overlap requirement. Exact YouTube video identification and captions remain unverified. Run real-device tests before describing M1 as complete.

---

# YouAbsorb Mobile v0.5.0 — M1 Feasibility Build

**New:** Read [`README_M1.md`](README_M1.md), [`docs/M1_IMPLEMENTATION_REPORT.md`](docs/M1_IMPLEMENTATION_REPORT.md), and [`docs/M1_DEVICE_TEST_PLAN.md`](docs/M1_DEVICE_TEST_PLAN.md). This release improves the Android assistant integration and transcript research tools, but does **not** claim real YouTube video detection or automatic captions work.

---

# YouAbsorb Mobile — Module 2 Assistant Feasibility (v0.4.0)

Native **Kotlin / Jetpack Compose Android Studio source project**, upgraded from the v0.2 high-fidelity prototype. This package completes the **source-level implementation of Module 1: Android Project Setup**.


## Module 2 addition — Android Assistant & YouTube Detection (v0.4.0)

- System assistant service registration with `BIND_VOICE_INTERACTION`, session service, and `supportsAssist=true` metadata.
- A real Android `ROLE_ASSISTANT` chooser in **Account & settings → Android assistant access**.
- A user-invoked diagnostic voice session that receives foreground `AssistStructure` / `AssistContent` where Android provides them.
- Strict, typed video-ID recognition from directly exposed YouTube URIs, with explicit unknown, unsupported, ambiguous, non-YouTube, and restricted results.
- In-memory active context with expiry and invalidation on session hide/destroy; persisted **on-device diagnostics only** (status, video ID, evidence category, timestamp, reason).
- Unit tests for URI parsing, failure states, conflicting IDs, and stale context.

### Why the assistant window is intentionally invisible

**The user's approved zero-player-overlap constraint applies now.** Module 4 must establish verified video-player geometry before any assistant UI can appear above YouTube. This implementation uses `setUiEnabled(false)` in the session, so invoking the assistant collects permitted context but **never draws over the video**. Return to the app's Settings screen to view the outcome. It is not yet the visual assistant overlay.

### On-device validation

1. Install the debug application and open **Account & settings → Android assistant access**.
2. Tap **Set default assistant** and select YouAbsorb; note that this replaces your current assistant until changed back.
3. Launch the official YouTube app, load a regular (not Shorts) video, and invoke the system assistant gesture.
4. Return to YouAbsorb Settings and select **Refresh result**.
5. Record status, source, device, Android version, YouTube version, and expected video ID in `docs/MODULE2_TEST_MATRIX.md`.
6. Repeat with a second video, Shorts, YouTube home, and an unrelated app. Ensure no overlay appears over the video.
7. Change default assistant back from Android settings when finished.

**Expected:** `VIDEO_UNKNOWN` or `CONTEXT_RESTRICTED` is a valid research result if YouTube does not expose a direct watch URL or activity identity. No background polling, broad accessibility access, OCR, transcript fetching, screen capture, or title guessing has been implemented. Exact automatic detection remains unverified on a real YouTube app. Module 2 is **implementation-ready for device research, not accepted as fully completed**.

See `docs/MODULE2_IMPLEMENTATION.md` for architecture, known limitations, and release gate.

---
## What is included

- All eight original high-fidelity Compose screens with their demo interactions.
- Gradle modules: `:app`, `:core:domain`, `:core:data`, `:core:designsystem`, `:core:network`.
- A repository contract + swappable in-memory sample data source.
- Explicit ViewModel factory and application composition root (manual DI).
- Shared brand theme, components, previews, loading and error states.
- Typed route stack/back handling and player-safe geometry policy.
- JVM unit tests and GitHub Actions build/test workflow.
- Centralized dependency versions in `gradle/libs.versions.toml`.

## Android Studio AAR metadata compatibility fix (v0.3.1)

The earlier v0.3 package used `composeBom=2026.09.00`, `activity=1.13.0`, and
`lifecycle=2.11.0`. On AGP 8.11.1 / compileSdk 36 this caused 26 AAR metadata
errors: Compose 1.12.1 and Lifecycle 2.11.0 require AGP 9.1+ / SDK 37+.

This revision **keeps AGP 8.11.1, Gradle 8.13, and compileSdk 36** and pins:

- Compose BOM `2025.08.00` (Compose 1.9.x family)
- Activity Compose `1.11.0`
- Lifecycle ViewModel Compose `2.9.4`

All versions are centrally managed in `gradle/libs.versions.toml`. **Do not use
Android Studio's suggested 'upgrade all dependencies' action** without also
planning a tested AGP / SDK upgrade. See
[`docs/DEPENDENCY_COMPATIBILITY_FIX.md`](docs/DEPENDENCY_COMPATIBILITY_FIX.md).

## Build with Android Studio

1. Open the **YouAbsorbAndroid** directory as a Gradle project.
2. Install **JDK 17**, Android SDK **36**, and Android SDK Build Tools **36.0.0**.
3. Install **Gradle 8.13**, or generate the official Gradle Wrapper once on a machine with Gradle installed.
4. Allow Gradle to sync and download dependencies (requires network access).
5. Select the `app` run configuration and launch on an Android 8.0+ device/emulator.

```bash
gradle :core:domain:test :core:data:test :core:network:test :app:assembleDebug
```

`./gradlew` delegates to the official wrapper when its JAR exists, otherwise to system Gradle. **The official wrapper JAR could not be downloaded in the authoring environment**, so it is not bundled; CI uses setup-gradle to install Gradle directly.

## Scope and reality check

This is **Module 1**, not the fully integrated app. Screens use explicit sample video data. Google Sign-In, real YouTube identification, device-level overlay, transcripts, AI, billing, and Firebase are **not connected**. The player-safe demo is a contained Compose layout, not a real overlay over YouTube.

**Validation performed:** version-catalog and SDK consistency checks, offline project-structure checks, and local Kotlin compilation/smoke checks for JVM-only modules. **Not performed:** Gradle / Android SDK compilation, emulator/device launch, screenshot UI tests. The authoring environment cannot fetch dependencies or run Android Studio, so **APK build status remains unverified**.

See [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md), [`docs/MODULE1_ACCEPTANCE.md`](docs/MODULE1_ACCEPTANCE.md), and [`docs/VALIDATION.md`](docs/VALIDATION.md).
