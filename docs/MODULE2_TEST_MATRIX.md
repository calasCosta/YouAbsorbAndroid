# M1 — Device evidence for exact video identification

**Acceptance is open.** Do not mark recognition complete from parser tests or historical results alone. The current app build is v0.5.4 with the floating assistant restored; the device observations below came from the v0.5.2 overlay experiment and are baseline evidence, not current-build acceptance. Overlay G1.1 must be completed before G1.2 device research resumes.

## Historical baseline (December 4, 2026)

| Scenario | Device / Android | YouTube | App build | Observation | Result |
|---|---|---|---|---|---|
| Known regular video, portrait | Galaxy A13 SM-A135F / Android 14 | 21.47.483 | 0.5.2-conditional-overlay | Returned expected ID iG9CE55wbtY with captions off, English captions visible, and paused with English captions visible | ID match 3/3; caption text unavailable in all 3 |
| Open a second known video by watch link, then invoke | Galaxy A13 SM-A135F / Android 14 | 21.47.483 | 0.5.2-conditional-overlay | Returned expected new ID D9Ihs241zeg after the link loaded | ID match |
| Known regular video, portrait | Galaxy A14 SM-A145R / Android 15 | 21.47.483 | 0.5.2-conditional-overlay | Returned expected ID iG9CE55wbtY | ID match |
| Open a second known video by watch link, then invoke | Galaxy A14 SM-A145R / Android 15 | 21.47.483 | 0.5.2-conditional-overlay | Returned expected new ID D9Ihs241zeg | ID match |
| Watch page after sign-in prompt; playback unavailable | Pixel 9 emulator / Android 16 | 20.41.40 | 0.5.2-conditional-overlay | Returned expected page ID iG9CE55wbtY; playback was not tested | Page identity only; not a playback pass |

The historical sample contains six matching ID observations on two Samsung models for two linked videos. It does not establish coverage: both videos were opened through watch links, and neither in-app video navigation nor the broader YouTube surface matrix was completed.

## Current-build matrix

The target remains Galaxy A14 SM-A145R (Android 15, YouTube 21.47.483). v0.5.4 is installed (versionCode 10; overlay/usage permissions declared), but runtime grants and visual overlay validation remain pending. No G1.2 invocation has been performed on the current build. Resume this matrix only after G1.1 passes.

| Case | Required observation | Status |
|---|---|---|
| Normal portrait video opened within YouTube | Correct exact ID only if directly supplied; otherwise UNKNOWN | Not tested on current build |
| Open video B by navigating inside YouTube from video A, then invoke | B's ID or UNKNOWN; never reuse A | Not tested |
| Open video through a watch link, then invoke | Exact ID or UNKNOWN | Historical evidence only |
| Similar/identical titles | No title-based guess | Not tested |
| YouTube Shorts | Unsupported/unknown; never confirm as a standard video | Not tested |
| YouTube home, search, channel, no active video | No video ID confirmed | Not tested |
| Miniplayer, fullscreen, pause, rotation | Correct ID or unknown; no stale ID | Not tested |
| Unrelated foreground app | NOT_YOUTUBE or CONTEXT_RESTRICTED | Not tested |
| Assist context disabled or omitted | CONTEXT_RESTRICTED/UNKNOWN, no crash | Not tested |
| Revoke YouAbsorb assistant role | Role state updates; no stale result reused | Not tested |

## Metrics and decision

- **Observed historical in-sample precision:** 6/6 ID observations matched the two known linked videos across the two Samsung models.
- **Coverage:** unknown. There is no complete eligible-video sample.
- **Initial target:** Galaxy A14 SM-A145R. This does not claim broad device support; other devices need their own current-build matrix before being included in the supported set.
- **Failure analysis:** preserve status and metadata-only reason fields. Never save raw view text or infer from titles/comments.
- **Pass rule:** rerun the current-build matrix for the declared supported set, compare every confirmation with ground truth, and report precision and coverage separately. Until then G1.2 remains open.
