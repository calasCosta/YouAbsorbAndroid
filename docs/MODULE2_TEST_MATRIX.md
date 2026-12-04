# Module 2 — Device Acceptance Test Matrix

Copy a row for each device / YouTube build. **Do not mark automatic recognition complete based on unit tests.**

| Case | Expected result | Device / Android | YouTube build | Observed status | Observed ID | Pass / Fail |
|---|---|---|---|---|---|---|
| Role selection | YouAbsorb selectable as default assistant | | | | | |
| Gesture in a normal YouTube video | Session invoked; report truthful detection state | | | | | |
| Another standard video | Correct ID if directly exposed; otherwise UNKNOWN | | | | | |
| Identical/similar video titles | Must not guess wrong video | | | | | |
| YouTube Shorts | No standard-video analysis | | | | | |
| YouTube home/search/channel | No video context confirmed | | | | | |
| Unrelated foreground app | NOT_YOUTUBE or CONTEXT_RESTRICTED | | | | | |
| Disabled assist context | CONTEXT_RESTRICTED/UNKNOWN, no crash | | | | | |
| Change video then reinvoke | No stale ID reused | | | | | |
| Rotate / fullscreen during invocation | No UI overlaps the player | | | | | |
| Revoke default assistant role | App recognizes role revoked | | | | | |

## Metrics

- **Precision:** confirmed exact matches / all confirmed results (must not silently guess).
- **Coverage:** confirmed exact matches / all eligible test videos.
- **Unsupported:** unsupported status / known unsupported pages.
- **Failure analysis:** identify whether cause is lack of foreground package, no URI, multiple URIs, or app/OS behavior.

For this stage, the absence of a rendered assistant panel is intentional; the module is a headless diagnostics proof of concept.
