# Wake implementation log

[Project](../README.md) · [Product roadmap](roadmap.md) · [Integrity checks](../operations/integrity-tests.md)

The first deliverable is a playable Android rescue with two independent histories. Local play works from a fresh install in airplane mode. Online play is opt-in and always uses the server's last accepted move. Neither save can turn into the other. The product roadmap still governs play studies and release decisions.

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
- Phase 6 compiled the opt-in Android guest client and test sources. Debug defaults to loopback. No network session, test execution or deployment. A redundant Kotlin safe call remains for cleanup.
- Phase 7 added local generated practice, saved branches, personal-best and passenger replays. Rust built and test sources type-checked. The Android changes and removal of the phase 6 warning await the next serial compile while the PC is under memory pressure. No tests run.
- Phase 7b added the offline studio tug from the [first season](../design/first-season.md). No user recordings or social publishing. Rust and Android compilation deferred to phase 8 while another build uses the available RAM. No tests run.
- Phase 7c added a station departure, reduced-motion preference and database failure, admission and expiry cases. Deferred compilation to the serial review pass. No tests run.
