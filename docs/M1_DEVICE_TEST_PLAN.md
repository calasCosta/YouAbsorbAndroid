# M1 — Real-device Verification

## Test A — assistant-service binding

1. Install **v0.5.0** (do not reuse old v0.4.0 results).
2. Open **Account & Settings → Assistant setup** and select YouAbsorb as default assistant.
3. Open a standard video in the official YouTube app. Invoke the assistant gesture.
4. Return to **Account & Settings**, tap **Refresh result**.
5. Verify one of `VIDEO_CONFIRMED`, `VIDEO_UNKNOWN`, `NOT_YOUTUBE` or `CONTEXT_RESTRICTED`; `AWAITING_CONTEXT` should transition to `CONTEXT_RESTRICTED` if no callback arrives within ~3 seconds.
6. Record in your private test notes: Android version, manufacturer, YouTube version, role held, status, "structure/content/web URI/intent URI" booleans, node count, and correct video ID (if exposed).

Only test with your own video links as ground truth. Do not paste raw screen structures or other private content into bug reports.

## Test B — exact video identity

- Repeat the invocation on 10 distinct, standard playback videos; include similar titles and video changes.
- Confirm the returned ID using the known watch URL for each video.
- A visible video *title* or incidental watch URL in a comment is **not** an authoritative ID.
- `VIDEO_UNKNOWN` means detection is not achieved, not a successful recognition.

## Test C — authorized transcripts

1. From Settings open **M1 transcript research**.
2. Enter the video ID associated with a permitted VTT/SRT file.
3. Pick `testdata/authorized_caption_example.vtt` or your own authorized English captions with the file chooser.
4. Confirm segment count and timestamp preview. Reopen the app and repeat to verify local cache persistence.
5. Clear the cache and confirm the old content is removed.

This verifies parsing and local storage only. **It does not satisfy the requirement to obtain captions automatically from YouTube.**

## Test D — safe geometry

1. Use the existing **simulated player demo** in the app, not the real YouTube application.
2. Verify the chat panel appears below the simulated player in portrait.
3. Switch to fullscreen/landscape; verify all assistant controls disappear.
4. Run the JVM safe geometry smoke test and domain unit tests.

**Do not enable an external floating window until you can reliably obtain actual player bounds** and test every display transition. The correct current behavior over the real YouTube app is no visible overlay.

## Acceptance decision

Treat M1 as **blocked** unless all three production-critical capabilities are observed on a device: correct video ID without manual sharing, compliant transcript access, and zero-overlap assistant placement. Failure in one area means the full milestone is incomplete.
