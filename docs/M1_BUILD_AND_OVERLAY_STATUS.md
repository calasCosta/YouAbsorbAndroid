# v0.5.2 — Build and Real-YouTube Overlay Status

**Current build:** The floating YouTube overlay and in-app transcript reader share the caption vocabulary card. The full searchable Transcript tab remains available.

**Passed locally:** Android debug assembly and unit-test tasks for the app and core domain.

**Historical test on a Samsung SM-A135F:** With YouAbsorb selected as the default assistant, tapping the floating button returned the exact ID from a known YouTube watch URL via an app-provided assist web URI. A fresh tap after a playback change returned a different ID. Google was restored as the default assistant after testing.

**To build:** Open project in Android Studio, JDK 17, SDK 36, Build Tools 36.0.0; use Gradle 8.13. Or push to GitHub and inspect the APK artifact from `.github/workflows/android.yml`.



**To verify scope:** YouAbsorb remains absent from YouTube’s Sharesheet. A user-invoked Android assist snapshot is examined without showing an assistant window.

**To verify the floating overlay:** Open YouTube, tap the draggable logo, and open the Transcript tab. The panel may cover parts of YouTube because the player’s bounds are not continuously verified.

**To verify the transcript reader:** Open an imported transcript by video ID from Account & settings. Search for a caption, select text, and choose Look up selection. Verify the vocabulary card, offline pronunciation when available, and one-tap saving.

**Current limitation:** Android assist supplies a snapshot and may omit caption nodes. The app reports unverified captions as unavailable and keeps matching imported transcripts accessible. Continuous caption updates and verified player-safe placement remain unavailable.

**Playback timing test:** On the Samsung SM-A135F, the official YouTube media session reported playback position for the NASA test video. None of the published metadata fields contained its confirmed video ID. A session position alone cannot safely synchronize captions when playback changes.

**M1 remaining work:** Automatic caption acquisition, reliable playback timing, and verified player-safe placement remain unresolved.
