# M1 Engineering Implementation Report — v0.5.0

## Summary

This package is a **M1 feasibility and implementation build**, not a claim that all M1 acceptance criteria are met. It preserves the previously user-verified M0 project (v0.3.1) and builds upon the v0.4.0 assistant diagnostic proof of concept.

## What changed

- **Assistant session service exported to Android system** while guarded by the signature-level `BIND_VOICE_INTERACTION` permission. The v0.4.0 manifest had set it to `exported=false`, which could prevent system binding. This is a potential correction, **not proof that active YouTube identification now works**.
- **User-invoked diagnostics improved:** distinguishes availability of AssistStructure, AssistContent, authoritative Web/Intent URI, scanned visible node count, and incidental YouTube URLs in visible text. The UI shows summary statistics only; no raw screen text, screenshots, or URL contents are retained.
- **Timeout added:** after 3 seconds without an assist callback, the local status changes from `AWAITING_CONTEXT` to `CONTEXT_RESTRICTED`.
- **Video ID recognition remains fail-closed:** only an explicit app-supplied assist URL (with verified YouTube foreground package) can confirm an active video. A URL in comments, descriptions, or other view-node text can be another video and is not authoritative.
- **Transcript processing implemented:** pure-Kotlin WebVTT/SRT parser, language guard, timestamps, normalization, error types, local-only import/test UI and seven-day local cache. A replaceable `TranscriptProvider` interface and video-ID validation make it ready for an *authorized* backend provider.
- **Player-safe positioning rules:** a pure-Kotlin bounds solver requires independently verified player geometry, handles insets and required panel height, hides in fullscreen and whenever safe bounds cannot be established. The existing contained player *simulation* still shows the assistant entirely below its video surface.
- **No unsafe external overlay introduced:** The real YouTube assistant session remains headless until trusted player bounds can be obtained and tested. `WindowManager` cannot generally force the YouTube app to resize.

## Acceptance by module

| Work | Implemented in source | Validated on a real YouTube device | Remaining blocker |
|---|---|---|---|
| 2.1 assistant integration | Yes, service declaration corrected | **Not yet after fix** | Confirm service invocation in v0.5.0 |
| 2.2 active video ID detection | Strict URL recognition + diagnostics | **No; reported not working in v0.4.0** | YouTube may not expose an exact video URI in AssistContent |
| 2.3 context expiry | Yes, TTL and invalidation | Not yet | Device lifecycle tests |
| 2.4 reliability tests | JVM + diagnostic test matrix | Not yet | Run with confirmed ground truth |
| 3.1 automated caption acquisition | Provider contract only | No | Obtain permitted source for arbitrary video captions |
| 3.2 parsing | Yes, WebVTT/SRT | JVM smoke tests | Device import validation |
| 3.3 cache and failure states | Yes, internal file cache | Not yet | Verify app lifecycle and retention on device |
| 4.1 player bounds | Fail-closed geometry engine | No real YouTube bounds | No guaranteed reliable player rectangle from Android assist APIs |
| 4.2/4.3 assistant placement | In-app Compose demonstration | In-app only | Cannot safely show a real YouTube overlay without verified bounds |
| 4.4 geometry tests | JVM tests | Device scenarios pending | Test real playback layout changes |

**M1 is NOT complete.** No code can guarantee an undocumented video identity/permission surface. Automated end-to-end M1 acceptance still requires exact video ID acquisition, authorized caption access, and external player-safe rendering under real-device conditions.

## Independent local tests performed

- `bash scripts/run_m1_smoke.sh` — **PASS** (recognition logic, failure policy, WebVTT/SRT parsing, safe-area geometry)
- `python3 scripts/check_structure.py` — **PASS**
- `python3 scripts/check_module2.py` — **PASS**
- `python3 scripts/check_dependency_alignment.py` — **PASS**
- Full Android APK build — **NOT PERFORMED** (no Android SDK / Gradle in the authoring environment).
- Device assistant invocation / active YouTube detection — **NOT PERFORMED** in the authoring environment.

The user previously verified the older M0 build v0.3.1 on a physical Android device. That validation is not equivalent to validating v0.5.0.

## Important privacy model

- No accessibility permission, continuous background monitoring, microphone permission, or screen recording has been added.
- The session is user-invoked and headless; it saves only an on-device diagnostic summary and a video ID if directly exposed by Android.
- The importer requires a user-selected file, with size limits, and does **not** upload content to a server.
- Raw transcripts in the local test cache expire after seven days; the user can clear the cache in Settings.

## Important engineering conclusion

Exact active video recognition inside the native YouTube app and automatic transcript access remain independent, high-risk dependencies. If the required information is not exposed by Android/YouTube under approved access, the original "no manual sharing" user experience is **not deliverable as specified** through this integration; a product-level alternative would be required.
