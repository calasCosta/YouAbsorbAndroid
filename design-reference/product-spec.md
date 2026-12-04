# YouAbsorb Mobile
## Product & Technical Specification — Android

**Version:** 1.0 — design and feasibility baseline  
**Status:** Design prototype available; Android integration not yet validated  
**Platform:** Android (native)  
**Implementation:** Kotlin, Jetpack Compose  
**Audience:** Intermediate and advanced learners of English  
**Commercial model:** Free tier plus monthly/yearly Pro subscription

### 1. Executive Summary

YouAbsorb Mobile is a native Android companion that turns YouTube viewing into contextual English learning. A user watching a video in the official YouTube app invokes YouAbsorb through an Android assistant gesture. YouAbsorb aims to identify the active video automatically, obtain usable spoken-language content, and present a floating assistant without requiring a copied or shared link. Within the assistant, users can ask transcript-grounded questions, read captions, discover vocabulary and idiomatic expressions, and save words for later review. A separate mobile dashboard provides vocabulary management, spaced-repetition flashcards, video history, progress analytics, and account management.

The design direction has been illustrated in a clickable HTML prototype. That prototype is **visual and simulated only**: it does not establish Android assistant permissions, YouTube recognition, transcript access, cloud synchronization, AI responses, or subscription billing. The development program must therefore start with a technical proof of concept, not a full UI implementation.

**Critical feasibility gate:** A third-party Android app must reliably identify the exact active YouTube video and obtain sufficient spoken content through permitted mechanisms. Neither capability is guaranteed by public Android or YouTube APIs. If the gate fails, the no-sharing requirement or product scope must be reconsidered.

### 2. Product Goals and Boundaries

**Primary goal:** Deliver context-aware English assistance during normal YouTube viewing, with minimal interruptions and a persistent route from comprehension to vocabulary retention.

**User outcomes:** Understand natural speech and expressions; save useful vocabulary in seconds; review vocabulary systematically; and see measurable learning progress across sessions and devices.

**Experience constraints:** Do not require video URLs to be copied or shared; do not replace the official YouTube player; do not imply that every YouTube video can be analyzed; do not monitor other apps continuously; and do not claim privileged Gemini-equivalent access to YouTube internals.

**Initial scope:** Android; English-captioned or otherwise legitimately processable standard YouTube watch videos; user-invoked assistant; intermediate-to-advanced learning; online operation. YouTube Shorts, home/search/channel pages, unrelated streaming platforms, iOS system overlays, and fully offline AI analysis are outside the initial scope.

### 3. Primary User Journey

1. The user completes onboarding, signs in with Google, and—if using assistant-based invocation—sets YouAbsorb as the Android default assistant.
2. The user opens the official YouTube app and plays a supported English-language video.
3. The user invokes YouAbsorb with the configured system assistant gesture.
4. The app examines the context Android makes available and attempts to identify the video precisely.
5. Once validated, a transcript/content service obtains and prepares available spoken-language material.
6. In portrait watch-page mode, the assistant opens strictly **beneath the video player** and never covers any part of the player. If no safe non-player area can be verified, it remains hidden.
7. The user asks questions, examines expressions, and saves selected vocabulary with minimal taps.
8. Saved learning data synchronizes to the user's account; temporary transcript data is cached locally where feasible.
9. Later, the user reviews adaptive flashcards and activity statistics in the full-screen dashboard.

**Fallback behavior:** If the video cannot be identified, captions are inaccessible, permissions are missing, or processing fails, the app must show a specific, understandable state instead of generating ungrounded video answers. A manual-share workaround may be evaluated separately but is **not** part of the specified core experience.

### 4. Product Experience and Visual Design

The prototype uses a restrained mobile visual system: soft purple primary accents, light neutral surfaces, rounded cards and panels, compact typography, and clear mastery colors. The visual language is a **design reference**, not a final Android implementation.

**Assistant states:** Collapsed/compact control; expanded floating learning panel; loading/identifying; ready; unavailable/unsupported; and dismissed. The panel, launcher, scrims, menus and text inputs must **never obscure any pixel of the video player**. Use only verified non-player space; hide completely in fullscreen, landscape playback that fills the display, or whenever the player boundary is uncertain. Handle layout changes, text scaling and insets without violating this constraint.

**Primary navigation:** Full-screen Home, Vocabulary, Practice, and Progress tabs, with separate Video History, Account & Settings, Onboarding, Vocabulary Detail, and Pro experiences. The reference prototype includes simulated states, sample metrics, and demonstration dialogs.

**Accessibility:** Support readable contrast and text scaling, touch targets, screen-reader labels, visible loading states, and full operation without color alone. The red/orange/green mastery system must also include textual labels.

### 5. Functional Requirements — Floating Assistant

**5.1 Activation and context.** Investigate `RoleManager`/`ROLE_ASSISTANT`, `VoiceInteractionService`, `VoiceInteractionSession`, `AssistStructure`, and `AssistContent`. Android may supply some foreground-app structure and content upon invocation, but the exact YouTube URL/video ID is not guaranteed. Using YouAbsorb as the default assistant may require replacing Gemini or another chosen assistant. No ongoing background monitoring should be required for the initial version.

**5.2 Automatic video identification.** Confirm the foreground app is YouTube and a supported watch-page/video context is active; seek an exact video ID or URL; validate it against available metadata; track the active analysis session; and detect or require re-invocation after a video change when appropriate. Matching a displayed title alone is insufficient when identification is ambiguous. Any screenshot interpretation must have appropriate permissions and safeguards. Use of `AccessibilityService` is not assumed or required; suitability and Play policy implications need separate review.

**5.3 Transcript acquisition.** Prefer authorized caption/transcript sources. Normalize text, retain timing markers when available, index searchable segments, and cache per-video content locally with retention limits. The official YouTube caption download API is not unrestricted for arbitrary public videos. Recording or transcribing playback audio is only an optional avenue if content capture is actually permitted and consented to; Android does not guarantee that YouTube's audio is capturable.

**5.4 Chat.** Provide questions and answers tied to the identified video, transcript-based summaries, simplified explanations, definitions in context, idiom interpretation, and contextual examples. Distinguish information supported by the transcript from general knowledge. Include clear states for empty conversation, generating answer, unavailable transcript, and API/usage-limit errors. Responses must avoid fabricating details not established by the accessible content.

**5.5 Transcript.** Read, search, and select accessible video captions; inspect selected expressions; save words directly. Timestamp-based seeking is desirable only if timestamp data and an appropriate supported playback-control mechanism exist.

**5.6 AI analysis.** Identify useful vocabulary, phrasal verbs, idioms, collocations, conversational patterns, and natural expressions. Show contextual meanings, examples, pronunciation where available, and source references. Apply saved mastery levels to reduce redundant recommendations. Selecting an item should open a compact detail/save interaction.

**5.7 Mastery indicators.** New = red; Learning = orange; Mastered = green. Display textual status alongside color. The colors represent the user's stored learning status, not an unsupported prediction of proficiency.

**5.8 Player-safe placement (mandatory).** The YouTube video player is a protected region: no YouAbsorb UI (expanded panel, bubble, scrim, toast or keyboard) may overlap it. In portrait use available space below the player, where non-player metadata/comments may be covered. Determine the protected boundary on actual devices; do not rely on fixed coordinates. On fullscreen playback, or if the safe region becomes unknown/insufficient, automatically hide the assistant until unobstructed space returns. Test all states for zero player occlusion.

### 6. Functional Requirements — Learning Application

**6.1 Home/dashboard.** Show vocabulary totals, words due, recent learning activity, a 28-day activity heat map, learning streak or activity measure, and a prominent route to review. All counts displayed in the prototype are illustrative sample data.

**6.2 Vocabulary library.** Save words and multiword expressions; store definitions, examples, pronunciation information, source video and timestamps if available, personal notes, mastery status, creation date, and review scheduling state. Provide search, status filters, detail view, edit, deduplication rules, and deletion.

**6.3 Flashcards.** Prioritize unfamiliar/due items and words not reviewed recently. Offer session sizes of 5, 10, 15, or 20 cards subject to entitlement; the intended free plan limits practice to 5 cards per day. Cards reveal answers on interaction, then collect Easy/Hard recall feedback. Show current card, session progress, and completion results: reviews, recall/accuracy, and mastered-word changes. Store history and recalculate the next due dates with a deterministic, testable spaced-repetition policy; precisely define mastery thresholds during implementation.

**6.4 Progress.** Show total words, new/learning/mastered distribution, due reviews, weekly practice, a 28-day heat map, and dated session history with performance. Avoid ambiguous metrics: the system must distinguish cards reviewed, correct recall, streaks, and mastered words.

**6.5 Video history.** Automatically record successfully analyzed videos with title, thumbnail, channel, identifier, analysis date, and associated vocabulary/activity. Provide one-tap reopen to the original YouTube content where a supported link exists. Cloud storage of video metadata and viewing-derived history must be disclosed separately from local transcript caching.

**6.6 Account and settings.** Google Sign-In through Firebase Authentication; account details; assistant configuration guidance; permissions explanations; cloud-sync status; plan and limits; subscription management; privacy controls; and user-initiated account/data deletion. Existing browser-extension accounts and learning records should be reusable subject to data-model compatibility.

### 7. Plans, Entitlements, and Billing

The existing commercial direction is **Free + Pro**. Initial free-tier assumptions include 5 flashcards per day and 5 AI chats per month, plus limited analysis and other usage-based controls. The final limits must be specified in a server-side entitlement matrix, not scattered across the Android client. Pro should increase or remove supported feature limits, with documented fair-use restrictions where necessary.

Offer monthly and yearly Pro options. For digital subscriptions purchased inside a Google Play-distributed Android app, use Google Play Billing unless a relevant policy exception or approved program applies. Existing Lemon Squeezy subscriptions require server-side entitlement reconciliation and a clear account-linking policy to avoid duplicate charges or inconsistent access. All AI quotas and Pro privileges must be enforced by the backend.

### 8. Technical Architecture

| Layer | Proposed implementation | Responsibility |
|---|---|---|
| Android UI | Kotlin + Jetpack Compose | Floating assistant and full-screen screens |
| App structure | MVVM, repositories, domain/data separation | Testable state and business logic |
| Assistant context | Android assistant APIs | User invocation and permitted foreground context |
| Overlay | Supported Android window APIs / WindowManager | Compact and expanded UI where permitted |
| Async and networking | Coroutines, Flow, Retrofit or Ktor | State, API requests and cancellation |
| Local data | Room; DataStore; transcript cache | Offline-ready UI state and local storage |
| Identity | Firebase Authentication | Google Sign-In and account identity |
| Cloud persistence | Firestore | Vocabulary, sessions, progress and video metadata |
| AI service | Existing YouAbsorb backend + OpenAI | Secure chat, extraction and analysis |
| Paid access | Backend entitlements + Google Play Billing | Purchase validation, limits, Pro access |

The backend should be reused and extended instead of duplicating AI logic on device. It must verify identity and data ownership; mediate OpenAI access; manage transcript preparation; enforce usage limits; coordinate caching and rate limiting; reconcile subscriptions; and support deletion requests. OpenAI secrets and privileged billing checks must never be shipped in the APK.

**Logical flow:** User invokes assistant → Android context captured → video identity resolved → permissible transcript obtained → content prepared/cached → AI backend processes requested learning action → overlay displays result → words/reviews sync to Firestore.

Keep **video recognition**, **content acquisition**, and **AI analysis** behind separate interfaces: a failure or replacement in one should not require rewriting the dashboard and review engine.

### 9. Data, Privacy, and Security

**Cloud data:** Account/profile information, saved vocabulary, review and mastery state, flashcard sessions, learning statistics, video metadata/history, and any chat data the service explicitly elects to retain. All cloud collections require user-scoped access controls and deletion pathways.

**Local data:** Video transcripts should remain in Android app-local storage by default, consistent with the existing extension's local-transcript approach. Cached data needs size limits, expiry, and user-initiated clearing. Any temporary backend transmission or retention of transcript content for AI processing must be described accurately; “local transcripts” does not mean transcript text is never transmitted to an AI service.

**Sensitive context:** Request permissions progressively, explain default-assistant setup, minimize captured foreground content, avoid unrelated-app monitoring, and obtain explicit consent before screen/audio capture where legally and technically required. Apply encryption in transit, Firebase security rules, backend authorization checks, secure payment verification, and data minimization.

**User controls:** Privacy notice, permissions guidance, cache controls, plan management, sign-out, and permanent account/cloud-data deletion workflow. Do not promise deletion until backend jobs and any documented retention exceptions are correctly implemented.

### 10. Prototype Coverage and Interpretation

The available **interactive HTML prototype** is a design artifact with sample content and simulated navigation. It demonstrates: onboarding and assistant setup guidance; the YouTube-like viewing surface with floating assistant; Chat, Transcript and AI Analysis; Home; Vocabulary and word detail; Flashcards including reveal/review and completion; Progress; Video History; Account & Settings; and a Pro upgrade state.

It **does not** implement Android's assistant role, identify actual videos, read YouTube captions, run real OpenAI requests, authenticate users, persist records in Firebase, initiate billing, or enforce production quotas. UI approval and technical feasibility are independent milestones.

### 11. Delivery Phases and Decision Gates

**Phase 0 — Architecture and policy review:** Establish target Android versions/devices, supported YouTube video cases, permissions model, official API/usage constraints, privacy design, and objective success measures for the proof of concept.

**Phase 1 — Critical feasibility prototype (go/no-go):** Build a minimal Kotlin Android default-assistant implementation, invoke it over the official YouTube app, inspect context, identify exact video IDs on representative devices and videos, obtain permitted spoken content, and return one grounded backend response. Measure success/failure across a defined test matrix. Do not begin full product engineering until both video identification and content acquisition pass agreed acceptance thresholds.

**Phase 2 — Core mobile assistant:** Production-grade collapsed/expanded panel, lifecycle and permission states, Chat/Transcript/Analysis, vocabulary selection and save flow, graceful errors, and video-session management.

**Phase 3 — Learning platform:** Firebase integration, vocabulary records, deduplication, video history, adaptive review logic, practice history, progress metrics, and full-screen dashboard.

**Phase 4 — Identity, billing, privacy:** Account interoperability, Google Sign-In, server quotas, Google Play Billing, Lemon Squeezy entitlement reconciliation, privacy controls, and deletion.

**Phase 5 — Quality and launch:** Functional and accessibility testing; device/Android/YouTube compatibility; privacy and security tests; backend cost/latency testing; closed beta; Play policy review; staged release and monitoring.

### 12. Acceptance Criteria and Measurement

| Area | Required evidence before release |
|---|---|
| Identification | Correct active video ID on a documented supported-device/video test set; ambiguity surfaced rather than guessed |
| Content access | Usable spoken content for documented supported videos, with explicit unavailable states |
| Contextual AI | Answers traceable to accessible video content; no unsupported video-specific claims |
| Overlay | Reliable invocation, expansion/minimization, playback coexistence and lifecycle recovery |
| Learning | Save, edit, deduplicate, review and synchronize vocabulary reliably |
| Metrics | Accurate mastery, due counts, activity calendar and session history |
| Identity and billing | Correct cross-device account access, server-enforced quotas and verified Pro entitlements |
| Privacy and distribution | Valid permission flows, data deletion, security controls and Google Play compliance review |

Measure recognition accuracy, transcript availability, time-to-first-useful-response, error rates, battery impact, crash-free usage, cost per analyzed video/session, review engagement, and retention. Numerical thresholds should be set after baseline measurements; no arbitrary reliability or conversion claims are made at this design stage.

### 13. Risks and Mitigations

| Risk | Severity | Mitigation |
|---|---|---|
| YouTube does not expose an unambiguous video ID | Critical | Test public assistant context early; gate investment on measured reliability |
| Captions/audio cannot be acquired compliantly | Critical | Validate lawful transcript sources; treat unavailable content honestly |
| Assistant behavior differs across Android devices | High | Supported-device matrix, lifecycle tests, explicit setup guidance |
| Sensitive permission or capture approach fails Play review | High | Use least-privileged APIs; obtain policy review before depending on permissions |
| Updates change YouTube/Android integration behavior | High | Isolate adapters and run regression testing across releases |
| AI latency, inference cost or inaccurate claims | Medium–High | Cache allowed results, rate-limit, ground answers, monitor spend and quality |
| Overlay overlaps the player or bounds are uncertain | High | Zero-occlusion safe-area policy, hide in fullscreen, geometry and pixel-overlap tests |
| Cross-platform account/billing inconsistency | Medium–High | Unified backend identity and entitlements, migration and purchase test plans |

### 14. MVP Scope and Deferred Work

**MVP:** Android assistant onboarding; exact video identification for validated supported cases; lawful spoken-content access; floating assistant with Chat/Transcript/Analysis; one-tap vocabulary saving; basic vocabulary library; 5-card reviews with Easy/Hard; essential Home/Progress/History screens; Firebase Google Sign-In and sync; secure backend quotas; and clear unsupported/error states. Billing can enter the first public release once the learning loop and entitlement logic are stable.

**Later enhancements:** More sophisticated vocabulary personalization, expanded pronunciation exercises, custom study plans, advanced analytics, additional languages, additional video sources, and broader device coverage. None of these should distract from proving the central YouTube integration.

### 15. Final Project Definition

YouAbsorb Mobile is an Android-first, Kotlin-based English-learning companion that aims to make YouTube video comprehension, vocabulary capture, spaced repetition, and progress monitoring part of one coherent experience. Its distinguishing interaction is an assistant-style floating UI over the official YouTube app, invoked by the user and informed by the active video's content **when that content can be reliably and permissibly obtained**.

The product design is established at prototype level. Its critical engineering assumptions remain unverified. The correct next milestone is a narrowly scoped feasibility proof—not a promise of complete Gemini parity or universal YouTube access. If the proof succeeds, the remaining functions can be delivered using standard Android architecture and the existing YouAbsorb service infrastructure.
