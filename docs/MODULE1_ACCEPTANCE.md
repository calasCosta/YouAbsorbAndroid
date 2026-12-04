# Module 1 — Acceptance checklist

## 1.1 Stabilize existing Android project

- [x] Existing screens and demo interactions migrated from v0.2 source.
- [x] Gradle structure and dependency declarations reorganized with known compatible version family.
- [x] New application entry point and ViewModel factory wired in source.
- [x] Player-safe geometry test cases included.
- [x] Debug APK assembled in Android Studio with the configured Android SDK. Android lint and all 22 JVM unit tests passed.
- [x] Debug APK installed and launched on the Pixel 9 Android emulator.

## 1.2 Establish architecture

- [x] Domain models and repository port isolated from Android UI.
- [x] Sample repository adapter separated from UI.
- [x] Explicit dependency injection and ViewModel factory.
- [x] Network boundary fails closed until configured.
- [x] Clear navigation/back-stack behavior.
- [ ] Live backend repositories, network client, immutable state flow (later phases, not Module 1).

## 1.3 Implement shared design system

- [x] Shared Compose color palette/theme.
- [x] Reusable cards, buttons, status badges, chips, empty/loading/error components.
- [x] Compose component previews.
- [x] Existing screen styling preserved.
- [ ] Device-level UI screenshot regression testing (needs SDK and emulator).

**Status:** M0 foundation verified by debug build and emulator navigation smoke test.

On November 25, 2026, the Pixel 9 emulator displayed all eight foundation screens: Home, Vocabulary, Practice, Progress, Player Demo, History, Account & Settings, and the Learning Walkthrough. Android Back returned to Home from the Player Demo and History. The emulator showed a transient System UI timeout during startup and recovered. Screenshot regression comparison was outside this smoke test.
