# M1 — Real-device verification plan (v0.5.4)

## G1.1 — Floating overlay

### Setup
1. Install v0.5.4 and record device model, Android version, app version, and YouTube version.
2. In Account & settings → Assistant setup, grant Display over other apps and Usage access, then enable the floating button.
3. Confirm the opt-in remains enabled after closing and reopening YouAbsorb.

### Scenarios
1. Open the official YouTube app and a regular portrait video. Confirm the launcher appears automatically without invoking the Android assistant.
2. Tap the launcher. Confirm the panel opens immediately and exposes the Chat, Transcript, and Analysis tabs without a crash.
3. Record panel position and whether it covers the player. Overlap is explicitly accepted. When usable player geometry leaves room, the panel should prefer the free area; when geometry is missing or unusable, verify the adaptive fallback.
4. Repeat in landscape, fullscreen, and after rotating with the panel expanded. Confirm it remains usable and adapts to the new display size.
5. Leave YouTube for Home and another app; confirm the launcher/panel disappear. Lock the device and verify it does not remain over the lock screen. Reopen YouTube and confirm it returns.
6. Test moving the launcher, collapsing/closing the panel, and the notification Stop action.

Record each outcome with timestamp, app version, device state, and a screenshot or concise observation. Do not capture account details or unrelated screen content.

### G1.1 exit criteria
Every scenario above must pass on the declared target device. A visible overlay over the player is a pass under the user-approved behavior. Missing launcher, tap that fails to expand, stale overlay outside YouTube, crash, or unusable panel is a failure. Do not proceed to G1.2 until the G1.1 evidence is recorded.

## G1.2 — Video identity (resume only after G1.1 passes)

For each attempt, record fresh-invocation status, result, returned ID, expected ID, evidence source, and outcome. Confirm only when the exact ID matches the video actually playing.

1. Play a regular video opened through YouTube in-app navigation.
2. Navigate from video A to B inside YouTube without opening a new external watch link; A's stale ID is a failure.
3. Separately test a video opened by a known watch link.
4. Test similar titles, Shorts, Home, Search, channel pages, and no active video. Never infer a standard video from title or incidental URLs.
5. Test miniplayer, fullscreen, paused playback, rotation, an unrelated app, and restricted/omitted assist context.

Repeat on each declared supported device and YouTube version. Track precision and eligible-video coverage separately in [MODULE2_TEST_MATRIX.md](MODULE2_TEST_MATRIX.md).

## Captions and transcript

Caption recognition and playback synchronization remain separate open acceptance items. Do not mark them complete based on overlay visibility. Import authorized VTT/SRT files and verify ID association, cache behavior, malformed input, and no cross-video mixing using the existing transcript research procedure.
