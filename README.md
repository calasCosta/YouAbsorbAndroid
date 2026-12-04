# YouAbsorb Mobile

YouAbsorb Mobile is a native Kotlin and Jetpack Compose app for learning English from YouTube videos. Android assistant diagnostics, local transcript research, and an opt-in floating assistant overlay for YouTube are available. The launcher can appear over the player, and the expanded panel may cover video content when no safe region is available.

## Development milestones

**December 4, 2026 · 1 of 6 milestones complete. Current priority is M1.**

### M0 — Android Foundation · Complete

- [x] Set up the modular Android app, shared Compose design system, navigation, and eight foundation screens.
- [x] Build the debug APK and smoke-test navigation on a Pixel 9 emulator. [Foundation acceptance record](docs/MODULE1_ACCEPTANCE.md)

### M1 — YouTube Integration & Overlay · In progress

- [x] Implement Android assistant setup and headless invocation diagnostics.
- [ ] Provide a draggable YouTube launcher and external Chat, Transcript, and Analysis panel. Source restored in v0.5.4; physical-device validation of automatic appearance, tap-to-expand, adaptation, and lifecycle is pending.
- [x] Demonstrate exact video identification on a Samsung SM-A135F, including a fresh identification after changing videos. [Build and device notes](docs/M1_BUILD_AND_OVERLAY_STATUS.md)
- [x] Import authorized VTT/SRT files, cache them locally, and load them when the video ID matches.
- [ ] Caption recognition is implemented for a single assist snapshot, but no positive device case has been verified; visible-caption cases in the current test record returned unavailable.
- [ ] Validate video identification and caption recognition across supported devices, YouTube versions, and playback states.
- [ ] Establish automatic caption acquisition and reliable playback synchronization.
- [ ] **Overlay behavior:** user-approved rule is to keep the launcher visible whenever YouTube is foreground. With measured player bounds, the expanded panel starts at the player's lower edge and fills the remaining safe display area. If Android/YouTube does not expose reliable geometry or the player reaches the screen bottom, an adaptive fallback may cover video. Validate permission flow, placement, tap-to-expand, rotation, and lifecycle on representative compatible devices.

### M2 — AI Assistant & Caption Vocabulary · Partially implemented

- [x] Make recognized caption words tappable in the transcript panel and preserve the full searchable transcript reader.
- [x] Show the source sentence and a sample definition when available, offer offline pronunciation on supported devices, and save vocabulary in memory.
- [ ] Connect contextual definitions and generated examples.
- [ ] Connect video-grounded AI chat and automatic language analysis. Both tabs currently use sample data.

### M3 — Learning System · Working prototype

- [x] Implement vocabulary search, filters, notes, mastery updates, and basic Easy/Hard flashcard reviews in memory.
- [x] Build the video history and progress screens, including the 28-day heatmap, with sample data.
- [ ] Persist vocabulary, mastery, and review sessions and implement spaced-repetition scheduling.
- [ ] Record actual video history and calculate progress and heatmap activity from learning records.

### M4 — Backend & Monetization · Integration pending

- [x] Define the backend interface and build prototype Account and Pro screens.
- [ ] Connect Firebase Authentication, Firestore sync, and the existing YouAbsorb AI backend.
- [ ] Enforce Free/Pro limits on the server and verify entitlements from Google Play Billing and existing Lemon Squeezy subscriptions.

### M5 — Testing & Google Play Release · Early verification underway

- [x] Record successful debug builds, lint, JVM tests, emulator smoke tests, and targeted physical-device experiments. [Audit and verification record](docs/M1_AUDIT_AND_DEVICE_TEST.md)
- [ ] Complete release-wide automated tests, Android and YouTube compatibility checks, and overlay safety validation.
- [ ] Complete security, privacy, and performance reviews.
- [ ] Run a closed beta and release on Google Play.

## Historical release notes

# YouAbsorb Mobile v0.5.1 — Assistant role registration repair

**First read:** [`docs/M1_V051_REGISTRATION_FIX.md`](docs/M1_V051_REGISTRATION_FIX.md).

Changes: add mandatory voice-recognition service metadata, register a minimal no-audio recognition stub for older Android, and show a first-run Android assistant setup dialog. This may resolve the missing assistant-role chooser on devices that accept third-party assistants. The v0.5.4 build restores the opt-in external YouTube overlay; it prefers safe placement but may cover the player, as approved by the user. Overlay behavior, exact video identification, and caption recognition still require current real-device verification. Run the device matrix before describing M1 as complete.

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

### Assistant session and floating overlay

The Android assistant invocation session uses `setUiEnabled(false)` and does not itself render a session window. Separately, the opt-in `FloatingAssistantService` draws a launcher over YouTube and expands to the assistant panel when tapped. The launcher/panel may cover the player, as approved by the user; the panel prefers an exposed area when available. G1.1 device validation is still pending.

### On-device validation

1. Install the debug application and open **Account & settings → Android assistant access**.
2. Tap **Set default assistant** and select YouAbsorb; note that this replaces your current assistant until changed back.
3. Launch the official YouTube app, load a regular (not Shorts) video, and invoke the system assistant gesture.
4. Return to YouAbsorb Settings and select **Refresh result**.
5. Record status, source, device, Android version, YouTube version, and expected video ID in `docs/MODULE2_TEST_MATRIX.md`.
6. Repeat with a second video, Shorts, YouTube home, and an unrelated app. Separately validate that the floating overlay tracks YouTube foreground and may cover video content.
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

## Project references

- [Architecture](docs/ARCHITECTURE.md)
- [Foundation acceptance checklist](docs/MODULE1_ACCEPTANCE.md)
- [Original validation plan](docs/VALIDATION.md)
- [M1 audit and device test procedure](docs/M1_AUDIT_AND_DEVICE_TEST.md)
- [Plano de ação antes de avançar](docs/PLANO_DE_ACAO_ANTES_DE_AVANCAR.md)
