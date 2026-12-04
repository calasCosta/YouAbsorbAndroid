# YouAbsorb v0.5.1 — Assistant registration and setup repair

## User-reported behavior
- No assistant authorization/system selection appeared automatically.
- No assistant overlay appeared while YouTube played.

## Confirmed causes in v0.5.0
1. `res/xml/youabsorb_voice_interaction.xml` omitted the mandatory `android:recognitionService` metadata attribute. AOSP role requirements explicitly require it. On Android 11 and earlier it must identify a valid `RecognitionService`.
2. The role request previously existed only within **Account & Settings → Assistant setup**; installation itself does not present a default-assistant role request.
3. `YouAbsorbVoiceSession` deliberately called `setUiEnabled(false)` and `finish()` after diagnostics. That code cannot show a visible assistant over YouTube.

## Changes
- Added a `YouAbsorbRecognitionService` placeholder for role qualification on older Android. It returns `ERROR_CLIENT` when invoked and **does not implement voice recognition or use a microphone**.
- Referenced the recognition service in voice interaction metadata and registered it in the manifest under the OS-protected `BIND_SPEECH_RECOGNITION_SERVICE` binding permission.
- Added a one-time user-facing setup dialog that opens Android's official assistant role chooser after a user tap, and falls back to the device's voice input settings where a role request is unavailable.
- Made the invisible external overlay and its safety rationale prominent in the settings UI.
- Bumped version to 0.5.1.

## What is not fixed
- No exact video identification from native YouTube has been verified.
- No automatic transcript acquisition is implemented.
- Real YouTube player bounds cannot be independently verified using the existing integration; therefore an external YouTube overlay still is **not shown**. This respects the strict zero-overlap requirement.
- Some Android manufacturers restrict assistant-role selection for third-party apps. Eligibility must be tested on the target device.

## On-device tests
1. Install **v0.5.1** and open the app. A one-time introduction should explain the role and offer **Select assistant**.
2. Tap **Select assistant**. On a compatible device, Android's assistant chooser should appear. If it does not, verify **Settings → Apps → Default apps → Digital assistant app** manually (menu naming varies).
3. Select YouAbsorb. Reopen the app and check **Account & Settings → Android assistant access**; it should indicate the role is held.
4. Open an ordinary YouTube video; invoke your assistant gesture. Return to YouAbsorb settings and refresh diagnostic result. A new result shows whether the assistant callbacks ran and whether Android exposed any usable context.
5. **Expect no actual overlay above YouTube in this diagnostic release.** That behavior still requires a provably safe placement strategy.
6. Report Android version, device model, whether YouAbsorb appeared in chooser, role held state, and the latest diagnostic status. Do not send raw screen content or account data.

## Verification
- Source and XML structural checks can be run in this environment.
- Full Android build and device tests cannot be performed here without the Android SDK and a real device; status must remain unverified until tested.
