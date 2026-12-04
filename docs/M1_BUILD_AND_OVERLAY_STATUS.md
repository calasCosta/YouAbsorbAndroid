# M1 overlay status — v0.5.4

**User-approved behavior (December 4, 2026):** keep the launcher visible whenever official YouTube is foreground. The launcher/panel may cover the video. The expanded panel should prefer a safe exposed region when possible, then use an adaptive fallback when geometry is unavailable.

**Current source/build:** v0.5.4 restores `FloatingAssistantService`, overlay and usage-access setup, and the tap-to-expand panel. Placement uses YouTube `player_view` bounds, then a conservative rendered-surface estimate, to align the panel top with the measured player bottom and fill all remaining safe display height, even when short; responsive fallback can overlap video only if geometry is unavailable or the player reaches the screen bottom. `:app:assembleDebug` and `:app:lintDebug` passed. The APK installed successfully on the Galaxy A14; Package Manager reports versionCode 10, versionName `0.5.4-floating-assistant-debug`, and the overlay/usage-access declarations. Runtime permission grants, opt-in state, and visual behavior have not been verified; G1.1 remains open.

**Device target:** Galaxy A14 SM-A145R, Android 15, YouTube 21.47.483. v0.5.4 is installed at versionCode 10. Do not treat the historical v0.5.2 reports below as proof that the restored v0.5.4 panel expands or adapts correctly.

**Historical test on a Samsung SM-A135F:** With YouAbsorb selected as the default assistant, tapping the floating button returned the exact ID from a known YouTube watch URL via an app-provided assist web URI. A fresh tap after a playback change returned a different ID. Google was restored as the default assistant after testing.

**To build:** Open project in Android Studio, JDK 17, SDK 36, Build Tools 36.0.0; use Gradle 8.13. Or push to GitHub and inspect the APK artifact from `.github/workflows/android.yml`.



**To verify scope:** YouAbsorb remains absent from YouTube’s Sharesheet. The floating assistant is a separate opt-in overlay controlled through Android special access and appears based on YouTube foreground state.

**Overlay status:** Install and test the restored v0.5.4 service. Player overlap, including landscape fullscreen, is allowed by the user's explicit choice. Confirm that visibility tracks YouTube foreground and that tapping expands the panel.

**To verify the transcript reader:** Open an imported transcript by video ID from Account & settings. Search for a caption, select text, and choose Look up selection. Verify the vocabulary card, offline pronunciation when available, and one-tap saving.

**Current limitation:** Android assist supplies a snapshot and may omit caption nodes. The app reports unverified captions as unavailable and keeps matching imported transcripts accessible inside YouAbsorb. Continuous caption updates and reliable playback synchronization remain unavailable. Overlay behavior is source-implemented but awaits current device validation.

**Playback timing test:** On the Samsung SM-A135F, the official YouTube media session reported playback position for the NASA test video. None of the published metadata fields contained its confirmed video ID. A session position alone cannot safely synchronize captions when playback changes.

**M1 remaining work:** Complete G1.1 overlay device validation before G1.2. Automatic caption acquisition (or explicit manual-import-only scope), reliable playback timing, broader video-identification coverage, and positive caption-recognition cases also remain unresolved.

## December 4, 2026 device validation

The current source built successfully with Gradle 8.13 and JDK 17. `:core:domain:test` passed. The Galaxy A13 used its installed `0.5.2-conditional-overlay-debug` build. The Galaxy A14 and Pixel 9 emulator used the freshly assembled build of the same version.

- **Galaxy A13 (SM-A135F), Android 14, YouTube 21.47.483.** The overlay reported the exact ID `iG9CE55wbtY` during portrait playback with captions off, during playback with English captions visible, and when paused with an English caption visible. The Transcript tab reported “Displayed captions unavailable” in all three cases. The unavailable state was expected with captions off and failed both visible-caption cases. After opening `D9Ihs241zeg` through a second watch link and verifying the video had loaded, a fresh tap returned the new ID. In landscape fullscreen the launcher remained over the video. Tapping it did not open the expanded panel.
- **Galaxy A14 (SM-A145R), Android 15, YouTube 21.47.483.** The overlay reported `iG9CE55wbtY` on the portrait watch page. It reported captions unavailable while a Portuguese caption was visibly rendered on the paused player. After opening the second watch link and invoking the overlay again, it reported `D9Ihs241zeg`. An English-track comparison remains pending on this device.
- **Pixel 9 emulator, Android 16, YouTube 20.41.40.** The watch page loaded and the overlay reported `iG9CE55wbtY` after the sign-in prompt was dismissed. YouTube required sign-in for playback, so this result confirms watch-page identity only. Playback and caption recognition on this version remain unverified. Returning to Android Home removed the floating launcher.

**Acceptance remains open.** The two phones returned the expected IDs for both linked videos. Visible captions were unavailable in all three directly observed caption cases. Those observations establish the user-visible failure. The current diagnostics do not show whether Android omitted the caption text or the scanner rejected the evidence. Remaining coverage includes playing video on a second YouTube release, in-app video switches without a new link, miniplayer and Shorts, YouTube surfaces without an active video, and caption-enabled playback across the supported device set.
