# M1 — Real-device verification plan (v0.5.4)

## G1.1 — Floating overlay

### Setup
1. Install v0.5.4 and record device model, Android version, app version, and YouTube version.
2. In Account & settings → Assistant setup, grant Display over other apps and Usage access, then enable the floating button.
3. Confirm the opt-in remains enabled after closing and reopening YouAbsorb.

### Scenarios
1. Open the official YouTube app and a regular portrait video. Confirm the launcher appears automatically without invoking the Android assistant.
2. Tap the launcher. Confirm the panel opens immediately and exposes the Chat, Transcript, and Analysis tabs without a crash.
3. Record panel position and whether it covers the player. With valid geometry, verify its top edge equals the measured bottom edge of the player and its bottom edge reaches the bottom of the safe display area. The implementation first uses YouTube's `player_view`; if absent, it can use a conservative rendered-video-surface bound. If Android/YouTube withholds both or the measured player reaches the screen bottom, verify the adaptive fallback; overlap is explicitly accepted only when exact below-player placement is impossible.
4. Repeat in landscape, fullscreen, and after rotating with the panel expanded. Confirm it remains usable and adapts to the new display size.
5. Leave YouTube for Home and another app; confirm the launcher/panel disappear. Lock the device and verify it does not remain over the lock screen. Reopen YouTube and confirm it returns.
6. Test moving the launcher, collapsing/closing the panel, and the notification Stop action.

Record each outcome with timestamp, app version, device state, and a screenshot or concise observation. Do not capture account details or unrelated screen content.

### G1.1 exit criteria
Every scenario above must pass on the declared target device, and screen dimensions/insets must be calculated from the active display rather than fixed phone coordinates. When geometry is provided, exact lower-edge alignment and fill-to-bottom are required for any positive remaining height, even if short. A fallback overlay over video is allowed only when verified geometry is unavailable or the player reaches the screen bottom. Missing launcher, tap that fails to expand, stale overlay outside YouTube, crash, or unusable panel is a failure. Repeat on representative compatible API levels and form factors before claiming broad device support. Do not proceed to G1.2 until the G1.1 evidence is recorded.

## G1.1 — Partial current-device observation (December 4, 2026)

- Device: Galaxy A14 SM-A145R, Android 15; current v0.5.4 build installed.
- YouTube was foreground with a portrait video and the expanded assistant visible. On the 720×1600 display, the overlay window bounds were top=697 px and bottom=1510 px, ending at the safe area above system navigation. Chat, Transcript, and Analysis tabs were visible; no crash was observed.
- This confirms one expanded portrait presentation and that the player/video remained above the panel in this snapshot. It does not establish automatic launcher appearance, tap-to-expand behavior, measured-bound equality, rotation/fullscreen adaptation, or hide/restore lifecycle.
- A collapse tap was attempted, but subsequent IDE UI hierarchy capture failed (`studio_bot_window_dump.xml` unavailable), so the result was not recorded as a pass.

G1.1 remains open until the remaining scenarios above are observed and recorded.

## G1.1 — Retest finding (December 4, 2026)

- On the Galaxy A14, the UI hierarchy showed YouTube's portrait watch page and `player_view` at `[0,59][720,464]`, but no assistant launcher or panel.
- ADB confirmed the debug `FloatingAssistantService` was running in the foreground and both overlay and Usage Access app-ops were allowed; `WindowManager` showed no YouAbsorb overlay window. This is a G1.1 failure for automatic launcher visibility under that observed state.
- The assistant role holder was Google. The device later returned to the lock screen before the opt-in could be rechecked or the service could be restarted from app settings.
- Exact player-to-panel alignment, tap-to-expand, and landscape/fullscreen behavior remain unverified. G1.1 stays open; do not use this snapshot to claim G1.2 acceptance.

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
