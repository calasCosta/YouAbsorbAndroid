# M1 audit and device verification

M1 remains incomplete. The current v0.5.4 source restores an opt-in floating assistant service for YouTube. The launcher is intended to appear while YouTube is foreground; tapping opens an adaptive Chat/Transcript/Analysis panel. The panel prefers a safe region when usable geometry is available and falls back to a responsive size that may cover the player, as approved by the user. Physical-device behavior remains to be verified. The v0.5.2 overlap observations below are historical context.

| Requirement | Audit result |
| --- | --- |
| Assistant role and gesture | The manifest declares the protected voice-interaction service, session service and recognition stub. Service metadata declares assist support and the app requests the Android assistant role where available. Role eligibility, selection and gesture dispatch require device verification. |
| Exact active video | The focused assist callback can provide an activity component and app-supplied content. A default launch Intent can retain the first video's URL after navigating to another video. Recognition now requires the activity component to identify official YouTube and an explicitly app-provided watch URL. A result records invocation-time evidence. Compare it with the actual player on device. |
| Spoken content | Settings can import authorized VTT/SRT into local storage under a tester-entered ID. The association is manual, and the parser defaults the language to English without detecting it. YouTube Data API caption downloads require OAuth and permission to edit the video. Imported transcripts are opened inside YouAbsorb; no transcript panel is shown over YouTube. Automatic network acquisition remains pending an authorized source for the supported catalog. |
| Floating overlay | v0.5.4 restores `FloatingAssistantService`, overlay/usage-access setup, and a YouTube foreground monitor. The launcher is always intended to remain visible over YouTube; panel placement prefers exposed space but can cover the player when geometry is absent or unusable. User-approved overlap is not a zero-overlap guarantee. Device validation is pending. |

Platform references: [Android VoiceInteractionSession](https://developer.android.com/reference/android/service/voice/VoiceInteractionSession), [Android AssistContent](https://developer.android.com/reference/android/app/assist/AssistContent), [YouTube captions.download](https://developers.google.com/youtube/v3/docs/captions/download).

## Local verification

Historical v0.5.2 and v0.5.3 evidence is retained below as prior baseline only. Current v0.5.4 builds and passes `:app:lintDebug`; it installed on the Galaxy A14 SM-A145R (versionCode 10; overlay/usage declarations present). Runtime grants and visual behavior remain unverified because the device is locked. The Android Assist API provides invocation-time context rather than continuous player geometry, so the panel uses a fallback and user-approved overlap is possible ([Android Assist API guide](https://developer.android.com/training/articles/assistant)).

## Physical-device procedure — overlay G1.1

1. Install v0.5.4 and record model, Android, app version, and YouTube version. In Account & Settings → floating assistant controls, grant Display over other apps and Usage access, then enable the floating launcher. Confirm opt-in persists after restarting YouAbsorb.
2. Open the official YouTube app and a regular portrait video. Confirm the launcher appears automatically without invoking Android Assistant. Tap it; confirm the panel opens immediately and displays its tabs without a crash, even if assist geometry is unavailable.
3. Record launcher/panel placement and whether the video is covered. Covering the player is an accepted result. Confirm the panel uses a safe region when enough space is exposed; otherwise record the responsive fallback.
4. Repeat in landscape and fullscreen, rotate while the panel is open, and test a surface with no exposed player region. Confirm the panel resizes/repositions and remains usable.
5. Leave YouTube for Home and another app; confirm the launcher and panel disappear. Lock the device; confirm no overlay persists over the lock screen. Reopen YouTube and confirm it returns. Test drag, collapse, close, and the notification Stop action.
6. Record screenshots or precise observations without capturing account details or unrelated content. Mark G1.1 complete only after every required behavior passes on the declared target device.

## Existing M1 research

Continue identity, caption, and transcript-import procedures only after G1.1 passes. These are separate acceptance gates; overlay presence does not establish correct video identification or caption recognition.
