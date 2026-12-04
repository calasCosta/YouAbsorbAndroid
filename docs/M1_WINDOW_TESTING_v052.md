# YouAbsorb v0.5.2 — Android assistant-window feasibility test

## What changed

- Assistant UI no longer remains unconditionally disabled. When a user invokes YouAbsorb as the default digital assistant from native YouTube, the session attempts to find one obvious, wide video `SurfaceView`/`TextureView` high on the screen in `AssistStructure`.
- Before enabling its window, it protects the entire screen width from the top through the candidate surface's bottom **plus a 96 dp safety buffer**. The UI will only be created if the existing `PlayerSafePlacement` algorithm finds room below that protected region.
- The voice-session window is configured to be bottom-aligned, no larger than 160 dp high and without window dimming. The native shell contains the YouAbsorb name, recognition status and a Close button. It does NOT present mocked AI as a live integration.
- Rotation/configuration changes, outside taps, Close, and a 15-second timeout terminate the session.
- If the player is not exposed in assist data, if geometry is ambiguous, or if there is insufficient room, no assistant window is created. The reason is visible under Settings -> Assistant setup -> Refresh result.

## Why this is not a fully solved YouTube overlay

Android does **not** guarantee that third-party assistants receive `AssistStructure` details for YouTube's native video player, nor a way to subscribe to every in-app playback/fullscreen/layout change. A video surface rectangle is also not a guaranteed bound for the complete YouTube player. Even with a conservative guard and short-lived window, **continuous zero overlap cannot be proven without further device-level evidence**. The assistant fails closed when evidence is absent. An external application cannot resize YouTube's player through standard Android APIs.

The default-assistant role provides its own system window. It is a different capability from `SYSTEM_ALERT_WINDOW`/"Display over other apps" and does not require that additional special permission in this implementation.

## Required build check

This environment lacks the Android SDK, so Android compilation and device checks are **NOT** verified here. In Android Studio, use a JDK 17 environment, installed Android SDK 36 and the existing Gradle 8.13/AGP 8.11.1 toolchain. From the project root, run:

```bash
gradle --no-daemon :core:domain:test :core:data:test :core:network:test :app:assembleDebug
```

If that succeeds, install the build in `app/build/outputs/apk/debug/` onto your phone. The repository also contains `.github/workflows/android.yml`, which builds an Android debug APK as a GitHub Actions artifact on pushes.

## Required device checks

1. Open Settings -> Assistant setup, request the default assistant role. Verify Android offers YouAbsorb and that the app reports role held.
2. Open the official YouTube app and play a normal English video in portrait mode. Invoke the Android assistant gesture.
3. Observe whether a compact YouAbsorb panel appears **entirely below** the video. If it does not, inspect Settings -> Assistant setup -> Refresh result -> Last overlay result.
4. Repeat using different videos, screen densities, landscape, fullscreen and YouTube Shorts. The assistant must hide whenever there is insufficient verified player-safe space.
5. While a panel is visible, tap outside it and rotate the phone. Verify the window dismisses. Wait for the 15-second expiry.
6. Record the device/Android version, whether the role chooser appeared, whether any panel was actually rendered, and whether any overlap happened. Do not mark M1 complete on code-level evidence alone.

## Known blockers

- No on-device build/emulator/test was possible in the authoring environment.
- Android does not expose a reliable native YouTube video ID through the default assistant APIs on all devices; automatic recognition remains experimental.
- YouTube captions cannot be downloaded freely for arbitrary public videos using the official caption API. Transcript support remains based on authorized providers and manually imported files.
- No continuous external player resize/fullscreen observer has been validated; this implementation closes on known transitions and timeouts rather than promising universal detection.

**Milestone status:** M1 is INCOMPLETE. This build is a testable step towards live assistant window rendering, not a fully validated production integration.
