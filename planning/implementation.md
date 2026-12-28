# AXIOM Universe implementation log

[Project](../README.md) · [Build](build.md) · [Deferred verification](verification.md) · [Product roadmap](roadmap.md) · [Integrity checks](../operations/integrity-tests.md)

**Latest status · Phase 32 · 28 December 2026.** The Android 0.3.0 debug update includes an illustrated home, Wake and the three offline Departure games. The Rust workspace and both native libraries compiled. All 165 Rust and Kotlin test functions remain unexecuted. See [the continuation phases](#continuation--28-december-2026) and [the verification checklist](verification.md).

The Android prototype has two independent histories. Local play is designed to work from a fresh install in airplane mode. Online play is opt-in and always uses the server's last accepted move. Neither save can turn into the other. The product roadmap still governs play studies and release decisions.

## Engineering phases

| Phase | Deliverable | Verification to write |
|---|---|---|
| 0 | Record the architecture and replace the connected-only assumption | Review references to offline progress |
| 1 | Deterministic Rust rules, six opening boards and versioned replay | Worked routes, blocked moves, failure priority, hidden observations and replay boundaries |
| 2 | Rust native library for Android | Public interface, invalid saves and round trips |
| 3 | Actix Web service, SQLx and PostgreSQL | Guest isolation, stale requests, duplicate replies, terminal turns and competing writers |
| 4 | Gradle project, Kotlin bindings and durable local play | State restoration, resets, replay and native parity |
| 5 | Compose harbor, board, input, animation and accessible review | UI behavior, narrow displays, reduced motion and completion |
| 6 | Opt-in online play from Android | Lost replies, resume and separation from local state |
| 7 | Replay branches, additional practice and personal records | Deterministic generation, solvability and saved routes |
| 7b | Offline studio recording with pre-launch pontoon placement | Echo order consumption, occupied cells, passenger ending and placement lock |
| 7c | Confirmation feedback and recovery boundaries | Reduced motion, rollback, expiry, pilot cap |
| 8 | Build and review handoff | Compile production and test sources where available. Document outstanding checks |

Use one commit per phase. Build serially with debug information reduced. No Rust or Kotlin test execution during this implementation pass. Compiling test sources does not verify their assertions. No device sessions, live database changes, publication or paid services. Record any unverified behavior. Human trials, social publication and competitive rankings remain separate product decisions.

## Boundaries

A versioned Rust rules crate takes an initial board and ordered moves. The Android native library and server depend on this same crate. The service alone issues online attempts, retains hidden choices, checks ownership and commits accepted moves. The phone gets a public snapshot and observed events. No online endpoint accepts a local save, a completed score or an unlock.

Compose renders snapshots and animates confirmed events. Keep storage, lifecycle, TalkBack and network transport in Android. Keep the Rust boundary at one call per action, independent of rendering frames. Online play must never require local simulation to guess unobserved events.

## Status

- Phase 0 recorded. All software and behavior untested.
- Phase 1 compiled the Rust engine with one worker. Test sources type-checked. No tests run.
- Phase 2 compiled the native library for arm64-v8a and x86_64 and generated Kotlin bindings. Host tests type-checked, no tests run.
- Phase 3 compiled the Actix Web binary and type-checked SQLx integration tests. No database was opened, no migrations applied and no tests run. See [the service contract](../server/README.md).
- Phase 4 compiled Android debug, JVM test and instrumented test Kotlin sources using SDK 37.2 and one worker. No tests run. Personal saves use a small atomic file in app-private storage.
- Phase 5 compiled the Compose play surface, controls, chart, review and UI test sources. No emulator, visual inspection or runtime tests.
- Phase 6 compiled the opt-in Android guest client and test sources. Debug defaults to loopback. No network session, test execution or deployment.
- Phase 7 added local generated practice, saved branches, personal-best and passenger replays. Rust built and test sources type-checked. Android compilation was deferred to phase 8 due to memory pressure. No tests run.
- Phase 7b added the offline studio tug from the [first season](../design/first-season.md). No user recordings or social publishing. Rust and Android compilation deferred to phase 8 while another build uses the available RAM. No tests run.
- Phase 7c added a station departure, reduced-motion preference and database failure, admission and expiry cases. Deferred compilation to the serial review pass. No tests run.
- Phase 8 completed the serial compile review on 28 December 2026. The Rust workspace built and all targets type-checked. Formatting and Clippy with warnings denied passed. Both Android native libraries compiled with 16 KiB load alignment. The Android debug app, JVM test sources and Android device test sources compiled, including phases 7–7c. The final Kotlin compile used one worker and a 384 MiB Java heap. No Rust or Kotlin tests were run.

## Original phase 8 handoff

At phase 8 the project had 19 Rust test functions, 16 Kotlin JVM tests and 5 Android instrumentation tests. All 40 were unexecuted. The [compile-only script](../scripts/compile.sh) keeps test execution separate. No app was installed or launched. APK packaging, actual rendering, performance, native loading, PostgreSQL migrations and live reconnect behavior remain unverified. See [the deferred checklist](verification.md) before any pilot.

The implementation uses an app-private atomic file for bounded local histories and separate guest credentials instead of adding a local database dependency. PostgreSQL owns online progress. The service is loopback-only by default. This covers the private engineering prototype. Human review, public deployment, verified competition, user recordings, account recovery and community features remain future roadmap work.

## Continuation · 28 December 2026

These are engineering phases for private builds. They do not certify the human validation gates in the product roadmap.

| Phase | Work | Test focus |
|---|---|---|
| 9 | Six more authored rescues with server support and preserved save IDs | Both steering laws, queue timing, simultaneous movement, optional markers, migration |
| 10 | Android catalog, rule cues and accessible replay | Stage ordering, delayed moves and state visibility |
| 11 | Personal discovery Atlas and replayable observations | Award only from evidence, retain examples and reopen the deciding turn |
| 12 | Guest route recovery and weekly featured rescue | Server-owned rotation, retry safety and independent progress |
| 13 | The first three stops of Last Train | Consequences, alternate paths, save and return |
| 13c | Same-device friendly Mirror Series | Equal conditions, no early reveal and consistent scoring |
| 13d | Pass-and-play Android screens and review | Privacy curtain, isolated local saves, scorecard and divergent moves |
| 14 | Private development review and compile handoff | Serial compilation including tests, no test execution |

- Phase 9 built twelve authored rescue IDs, including the delayed queue and projected track, and added an additive migration for connected progress. Rust workspace compilation, test source checks and Clippy passed. No SQL or tests executed.
- Phase 10 integrated the second line on Android. Both native libraries, the debug app, JVM test code and device test code compiled serially. No tests run.
- Phase 11 added a local Discovery Atlas, prior-save upgrade, replay anchors and optional route suggestions. Rust built, test sources type-checked and Clippy passed. Android changes were compiled with phase 12b. No tests run.
- Phase 12a implemented the server-owned calendar and per-station guest recovery index. Rust compilation and Clippy passed, including test code. SQL remains unexecuted.
- Phase 12b connected the Android harbor index, resumable guest slots, weekly archive and refresh controls. The phases 11–12b Android app and test sources compiled together with a 384 MiB heap cap. No tests run.
- Phase 13a compiled the Last Train rules, both surge timings, the long surface route and branch test sources. Both Android libraries rebuilt. No tests run.
- Phase 13b connected expedition choices, saved endings and route replay on Android. Kotlin app and test sources compiled. No emulator or tests run.
- Phase 13c compiled the same-device friendly match engine and native bridge. Scorecards use half-points and only appear after both sets of three rescues. Clippy passed, no tests executed.
- Phase 13d added the Android pass-and-play cover, separate local save, scorecard and replay comparison. Android compilation completed in phase 14 after memory pressure eased. No tests run.
- Phase 14 hid ambiguous attempted directions in Maintenance bay across serialized observations, captions and animation. The Rust workspace built, Cargo checked all targets, Clippy passed with warnings denied, and ARM64 and x86-64 Android libraries rebuilt with 16 KiB load alignment. Gradle compiled main, JVM test and instrumentation test Kotlin sources with one worker, a 384 MiB heap cap and low scheduling priority. No tests run.

## Verification boundary

At phase 14 the tree contained 41 Rust test functions, 33 Kotlin JVM test functions and 9 Android instrumentation tests. There is no pass or fail result for any test. No database was opened, no migrations ran, no APK was packaged and no app was installed or launched. The two additional migrations belong on a disposable development database first. Check old guest histories, the weekly calendar, native loading and the new layouts there and on dedicated test devices before any pilot.

The three-stop Last Train expedition and same-device friendly series are local features. The server handles twelve teaching rescues and weekly features. Automatic pairing, publishing, persistent account recovery, public rank and the remaining campaign stops are outside this private prototype.

## Continuation · Private friendly rooms

The next engineering pass brings the friendly series to two guest devices. A player can share a short-lived code themselves. Nobody is contacted by the app. The two seats progress independently through three common public boards. There is no stake, ranking, automatic pairing, public profile or discovery award.

| Phase | Work | Test focus |
|---|---|---|
| 15 | Independent Rust seats and delayed reveal | Opposite play orders, equal challenges and redacted state |
| 16 | Actix Web room lifecycle and PostgreSQL move receipts | Admission, isolation, expiration, simultaneous turns and retry |
| 17 | Android room transport and saved pending requests | Reconnect, stale commands, origin and guest isolation |
| 18 | Android private lobby, play and review | Explicit join, invitation expiry, waiting, withdrawal and comparison |
| 19 | Review and compile handoff | Serial, low-priority build without test execution or service startup |

- Phase 15 added independent seat progression to the shared engine and kept pass-and-play ordering separate. Rust compilation, all-target checks, Clippy and both Android native builds passed. No tests run.
- Phase 16 added private guest rooms, code admission, expiry, withdrawal, one active room per participant and independent transactional receipts. Server and test sources compiled and Clippy passed. Migration 0004 and the database tests were not run.
- Phase 17 added typed Android room responses, independent write recovery and transport tests for lost replies, rejected state and guest isolation. The Kotlin app, JVM test and instrumentation test sources compiled with a single worker. No tests run.
- Phase 18 added private room navigation, invitation entry, independent play, recovery, withdrawal and released scorecards. Android app, JVM test sources and device test sources compiled without warnings. No tests run.
- Phase 19 added personal outcome recaps after a round, cleared sensitive views on backgrounding and guarded against replies arriving after the screen was hidden. Rust, Clippy, native libraries and debug Kotlin sources compiled. All 50 Rust, 45 JVM and 12 instrumentation test functions remain unexecuted. No service, emulator or migration was started.

## Continuation · Recorded route handoff

A private cooperative handoff should let a confirmed guest rescue steer a tug on a partner’s board. It must show the exact shared orders before offering a code. A generated receiving board needs a bounded solvability check, an important pontoon choice and no effect on individual awards.

| Phase | Work | Test focus |
|---|---|---|
| 20 | Rust receiving board derived from a successful teaching rescue | Authoritative history, bounded route construction, required pontoon and deterministic replay |
| 21 | Private code handoff through the guest service | Ownership, consent scope, first-turn placement, retries, withdrawal and no individual grants |
| 22 | Android preview, acceptance, receiving board and joint review | Distinct code type, durable commands and accurate replay |
| 23 | Compile review and documentation | No runtime tests, no database or external message |

- Phase 20 implemented a bounded cooperative receiving board and first-move pontoon validation. The generator checks a witness and discards it. Rust, Clippy and native builds passed. No tests run.
- Phase 21 reused the room admission limits for T-prefixed handoff codes and authorized offers from server-owned regular rescues. Migration 0005 and the integration tests remain unexecuted. Rust compilation and Clippy passed.
- Phase 22 added Android sender preview, distinct cooperative acceptance, first-turn placement and shared replay. Debug app and JVM and device test sources compiled. No tests run.
- Phase 23 corrected the shared replay highlight to locate the actual pontoon contact even after an earlier boundary stop. The highlighted order follows the reviewed frame. Rust, Clippy, native libraries and Android production and test sources compiled. There are 55 Rust tests, 51 Kotlin JVM tests and 14 Android device tests. No tests ran.

## Debug artifact and pending checks

The compile-only pass used one worker and a 384 MiB Java heap. D8 needed more heap for packaging, so the separate one-worker debug assembly used 640 MiB. The debug APK at `android/app/build/outputs/apk/debug/app-debug.apk` has a verified APK v2 signature, a launcher activity and both expected architectures. ZIP alignment and all six packaged native libraries' load alignments were checked at 16 KiB. The packager reported a JNA stripping warning. Both included JNA binaries were already stripped. Generated artifacts are ignored by Git.

This is a development artifact, with guest requests targeting the local development endpoint by default. There is no deployed server. Migrations 0004 and 0005 and all older migrations still need isolated PostgreSQL verification. No app, database, live invitation, contact, test suite or emulator ran during this pass. Online room, handoff and replay behavior still needs the [deferred checks](verification.md).

## Continuation · Learning to play

First-screen feedback on 28 December 2026 showed that the symbols, coordinates and steering rule were unclear. The first local rescue should teach the goal and how to act without requiring a separate rules document. Existing local saves must keep their positions.

| Phase | Change | Checks to write |
|---|---|---|
| 24 | Plain-language objectives, matching visual key, tap explanations and contextual help | Targets, overlap, move count, blocked moves and undisclosed steering |
| 25 | Skippable guided first crossing with board cues, selection previews and recovery | Actual move sequence, cancellation, off-route recovery, resume, help and mode isolation |
| 26 | Package a compatible Android update | Compile all Kotlin sources, inspect APK contents and compare signing identity without launching or running tests |

- Phase 24 replaced coordinate shorthand with matched boat, square, ring and circle icons, plain-language tap descriptions and a rule-aware How to play view. Coordinates remain in the map. Main and test Kotlin sources compiled with one worker. No tests executed.
- Phase 25 added contextual guidance to the first unfinished local rescue, named targets, Rust-generated previews and a way back from a detour. The rule engine previews temporary copies without committing actions. Online responses, hidden laws and match screens receive no guide previews. The app, native libraries and test sources compiled. No Kotlin or Rust tests ran.
- Phase 26 packaged the 0.2.0 debug update with version code 2. Its package and signing certificate match the 0.1.0 debug APK. Signature verification and 16 KiB ZIP alignment passed. Both native architectures are present. The update retains the original logbook format. The standalone [four-move guide](two-lights.html) was checked separately at phone size.

Phase 26 had 57 Rust, 59 JVM and 15 Android device test functions. The sources were compiled or type-checked with a single worker. No Rust or Kotlin tests ran, and the APK has not been installed or launched by the developer. An actual in-place upgrade, native rendering and the learning flow still require device verification.

## Continuation · Departure

The expansion uses the [three launch designs](universe/plan.md#three-launch-prototypes). Keep all original Wake content available, give each new world its own offline progression and keep its choices out of guest grants, rooms and rankings. No Rust, Kotlin or Android tests will be executed in this pass.

| Phase | Deliverable | Checks to write |
|---|---|---|
| 27 | Preserve Wake's public identity and establish an independent save boundary | Existing station, journey and guest state unaffected by opening the map |
| 28 | Illustrated universe selector, list alternative, direct return to Wake | Navigation, visual controls, motion preference, narrow screens and restored focus |
| 29–31 | Native game logic and interaction for Orbital Salvage, Glassback Delta and Night Freight | Worked pairs, legal choices, consequences, retry, replay, resumption and independent progress |
| 32 | Compile and package the installable update | Build debug and test sources, compare signing identity and inspect packaged resources. Human validation remains outstanding |

### Phase 27 · Compatibility baseline

The previous debug build is version 0.2.0, code 2, at commit 2690c24. Its saved APK remains in the ignored build/deliveries folder. Keep package dev.axiom.wake, MainActivity, Android API 26 minimum, arm64-v8a and x86_64. Do not renumber Wake's stations, rewrite its JSON, open the network on launch or import a Wake route into another game. The prior release remains the rollback reference. No downgrade or device installation is performed.

The map may read only the title of the active local crossing from logbook.json. The rest of the Wake screen retains its own model. The guest file, pending room operations, friendly.json and display preferences stay with their current owners. A corrupt logbook cannot prevent another world opening. New worlds receive independent, versioned files. No APK contains placeholder destinations for the 1,077 other design candidates.

- Phase 28 added the illustrated Departure map, list alternative, Wake save-title adapter, screen and storage test sources and [scenery](../design/departure-art.md). The selector entered the launch path in phase 31b. Kotlin compilation was batched while another build used the PC. No tests run.
- Phase 29a added the shared Discovery save/command contract, all three deterministic rules, bounded puzzle generators, retries and six archived solutions per game. Rust workspace compilation, all-target checks, Clippy with warnings denied, native builds and Kotlin binding generation passed. No tests run.
- Phase 29b added typed Android action and scene validation, atomic slot access, guarded transitions and save isolation test sources. Kotlin compilation followed with the screens. No tests run.
- Phase 29c added the orbital dial, animated catch, direction changes, optional hints, replay controls and first/second puzzle cross-language test cases. The selector, game model and shared puzzle shell compiled. The final orbital UI and device test compilation is batched with the next scenes. No tests run.
- Phase 30 added the canopy drag and tap controls, animated glassbacks, shade inspection, staged crossings and safe stops at the first gap. Test sources cover placement, overlapping shade and walker positions. Kotlin compile deferred to the serial build. No tests run.
- Phase 31a added Night Freight tickets, a clocked bridge animation and an accessible timetable showing readiness, occupancy and deadlines. Test cases cover editing and exact track handoffs. Kotlin compilation is batched with navigation. No tests run.
- Phase 31b connected the new home, list and last-world options, shared motion setting and Wake return path. The version is 0.3.0 (3) under the original application ID. Corrected a missing resource import and redundant null check. The map, all three games, debug JVM and instrumentation test sources compiled successfully. No tests executed.
- Phase 31c added first-puzzle prompts and a reachable confirmation button on tall screens. A first packaging pass caught an incorrect stage reference in the new freight prompt. Corrected it and rebuilt successfully. The initial 0.3.0 APK kept the 0.2.0 package name and certificate. No tests run.
- Phase 31d varied the visible setup between neighboring stages, required a material effect for generated track closures and added regression cases for adjacent puzzles. Rust workspace and native builds, all-target checks and Clippy passed. Test assertions were not run.
- Phase 32 packaged `build/deliveries/AXIOM-Universe-0.3.0-debug.apk`. Confirmed the same signing identity, application ID and launcher as 0.2.0, a higher version code, both expected architectures, the four packaged images, all three native entry points, ZIP alignment and native 16 KiB load alignment. Rustfmt and Clippy passed. The final Android assembly used one low-priority worker, with separate 384 MiB compile checks and a 640 MiB heap for packaging.

### Verification still required

The 70 Rust, 73 JVM and 22 Android instrumentation test functions are written and compiled or type-checked. None ran. No device or emulator was used to install, display or play this build. The generated challenges use bounded deterministic variation. They may repeat later. Perceived difficulty, replay quality, frame delivery, in-place upgrade behavior and input parity need the [private device checks](verification.md#departure--030) and human review. This record covers implementation and packaging only. The user study and production rollouts in the original roadmap remain open.
