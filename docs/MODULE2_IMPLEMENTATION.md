# Module 2 — Assistant integration and video detection

**Version:** 0.4.0  
**Status:** Implemented at source level; real-device feasibility and acceptance pending.

## Scope and acceptance

| Task | Implementation | Acceptance still needed |
|---|---|---|
| 2.1 Android assistant integration | Registered `VoiceInteractionService`, `VoiceInteractionSessionService`, metadata XML; RoleManager setup UI; headless session records invocations | Verify it appears in assistant picker and invokes from YouTube on supported devices |
| 2.2 Active video detection | Typed parser accepts only explicit YouTube watch/live/embed/short URLs in Android's AssistContent, rejects Shorts and ambiguous IDs | Prove YouTube exposes a direct URL/ID often enough in actual app context, or determine no-go |
| 2.3 Context management | ActiveVideoContext TTL, replace-on-invocation, invalidate on hide/destroy; diagnostics are separately stored | Test repeated activation/video switches and OS-initiated session termination |
| 2.4 Reliability validation | JVM unit tests, reproducible on-device matrix and status display | Run matrix on real devices, report coverage, confidence and accuracy |

## Contract

- Only focused activity context is inspected; no background application polling.
- Only direct URL evidence supports a `VIDEO_CONFIRMED` result. We **do not infer** a video from its title or from thumbnails.
- Unknown identity, ambiguous IDs, unsupported pages and absent assist information are explicit outcomes.
- No screenshot or transcript content is saved or transmitted. No API keys or network calls.
- The app stores only a small local record: status, exact video ID (if exposed), evidence category, timestamp and explanation; it can be cleared in Settings.
- The assistant session is headless to respect the strict zero-player-overlap rule. No screenshot, dimming panel, background blur, icon or window is drawn over YouTube.
- Data obtained by one invocation is never automatically trusted for a later video; if future AI work needs video context, it must demand a fresh confirmed result and validate age and current video.

## Known platform limitations

Android's third-party assistant API does not promise YouTube's native app will supply the active URL. On some devices/context types, AssistStructure may be missing or restricted. In these cases the detection result is *unknown*, not an invented ID. Recognition of a user-visible title or live media playback requires a separate technical investigation; this project does not sneak in AccessibilityService or audio capture.

On Android 8–9 the legacy `onHandleAssist(Bundle, AssistStructure, AssistContent)` is used. On Android 10+ `onHandleAssist(AssistState)` handles focused activities; unfocused secondary activities are ignored. Devices may vary in available assistant role settings and gestures. Changing the assistant role replaces Gemini as the default assistant until restored by the user.

### Module 2 go/no-go criteria

1. Android recognizes YouAbsorb as a valid assistant and invokes the session from YouTube.
2. The proof-of-concept identifies the *exact* active video without sharing a URL and correctly refuses to guess when identity is unknown.
3. Detection precision and coverage are measured against a real-video ground truth sample on supported devices.
4. No visible overlay intersects the video player.
5. Failures, privacy disclosures and the role-restoration path work reliably.

**If #2 fails in the native YouTube app, Module 2 cannot be marked complete**, even though the assistant plumbing and parser code compile and work with synthetic inputs.

### Further engineering opportunities (not part of Module 2)

- Inspect whether YouTube exposes alternative explicit IDs through supported assist structured data, without scraping unrelated on-screen text.
- Evaluate privacy- and policy-compliant screen recognition in a dedicated feasibility spike, with user consent.
- Implement actual player-safe UI placement in Module 4 only once the geometry is known.
