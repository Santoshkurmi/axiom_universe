# Deferred verification

[Build instructions](build.md) · [Acceptance matrix](../operations/integrity-tests.md) · [Player studies](validation.md)

**Unexecuted.** Compiling tests establishes that the sources type-check. It gives no pass result for any assertion, native load, migration, display or device. Keep verification separate from the player's saves and from any production data.

## Departure · 0.3.0

The [Rust game modules](../crates/axiom-core/src/discovery/) include the two contrasting teaching cases for each game and checks across 1,000 generated inputs per game. The [shared lifecycle suite](../crates/axiom-core/tests/discovery.rs) covers rejected commands, cross-world isolation, retries, bounded archives, edition mismatch and restoration. The bridge suite includes JSON command and response examples. The [JVM sources](../android/app/src/test/java/dev/axiom/wake/universe/) and [device cases](../android/app/src/androidTest/java/dev/axiom/wake/universe/) cover selection, geometry, clocks, named alternatives, independent slots, corrupted files, in-place Wake access and all three native game flows. These checks have only been compiled or type-checked.

When runtime testing is authorized, begin with a disposable test profile. Install 0.2.0, save a partially played rescue and a separate expedition, then update in place to 0.3.0. Keep a clean-install comparison. Check the following manually.

1. Start in airplane mode. Both map markers and list rows should open the three worlds. Opening or leaving a world should make no network request. Verify that the correct Wake station is named without spending a move.
2. Compare port 4 with a wait of 1 against port 7 with a wait of 0 on the reversed orbit. Verify the visible tick strip, arrival labels and reduced-motion steps. Inspect clockwise and opposite crossings past port zero.
3. Try both canopy placements on the first two islands. Compare a finger drag and a named choice. Check the tree shadows, the safe stop, both later canopy lanes and double-shade markings.
4. Choose each ticket first. Check the deadlines and handoff beat on the first two schedules. Inspect a closure, reordered suffix and a four-train replay.
5. Rotate mid-selection, leave during an animation, return after process death, reopen a previous win and ensure returning does not replace the current plan. Verify list and motion preferences. Confirm a one-slot reset leaves all other games untouched.
6. Inspect portrait and landscape, 320 dp width, 200% text and TalkBack with sound off. Ask a new player to explain each first choice before giving help. Record whether they can find the map and choose another game.

## Wake automated coverage to run later

| Suite | Checks written |
|---|---|
| [Rules](../crates/axiom-core/tests/rescues.rs) and core module tests | Published solutions, optional passenger, both hidden laws, wall and boundary behavior, collision, swap, terminal moves, invalid edition and replay |
| [Goal explanations](../android/app/src/test/java/dev/axiom/wake/LearningTest.kt) and [guide logic](../android/app/src/test/java/dev/axiom/wake/FirstCrossingTest.kt) | Landmark descriptions, remaining moves, previews, wrong targets, detour recovery and mode isolation |
| [Guided crossing on device](../android/app/src/androidTest/java/dev/axiom/wake/FirstCrossingDeviceTest.kt) | Select, cancel, skip, re-enable, undo a detour, confirm the preview and reach the next puzzle |
| [Second line](../crates/axiom-core/tests/second_line.rs) | Hidden directions, entry into a vacated cell, projected track, delayed order, pass-through and return switch |
| [Atlas](../crates/axiom-core/src/atlas.rs) | Evidence only on successful runs, pier versus boundary, replay turn indexes |
| [Last Train](../crates/axiom-core/tests/train.rs) | Ticket choices, surge timing, fitted brace, surface route and terminal priorities |
| [Friendly series](../crates/axiom-core/src/mirror.rs) | Matching conditions, turn order, no partial score, half-points and first divergence |
| [Independent seats](../crates/axiom-core/tests/parallel.rs) | Either player first, interleaved restores, hidden observations and personal feedback |
| [Private room service](../server/tests/rooms.rs) | Invite claims, enrollment limits, conflicting writes, delayed reveal, expiry, withdrawal, deletion and score isolation |
| [Room transport](../android/app/src/test/java/dev/axiom/wake/RoomTransportTest.kt) | Process loss, idempotent recovery, guest expiration, receipt validation and solo isolation |
| [Room screens](../android/app/src/androidTest/java/dev/axiom/wake/PrivateRoomTest.kt) | Explicit code entry, confirmation, movement revision and unreleased results |
| [Practice](../crates/axiom-core/src/practice.rs) | Bounded, reproducible boards and independent traversal through legal turns, checking whether every shortest win uses the pier |
| [Cooperative generator](../crates/axiom-core/src/relay.rs) | Eligibility, replayable witness, pontoon relevance and rejected moves |
| [Handoff service](../server/tests/handoffs.rs) | Private ownership, ordinary attempts only, T-code admission, receipt binding and shared result |
| [Handoff client](../android/app/src/test/java/dev/axiom/wake/TugTest.kt) | Staged obstacle, information boundaries, retries and precise replay highlight |
| [Handoff controls](../android/app/src/androidTest/java/dev/axiom/wake/TugScreenTest.kt) | Cancel before sharing, preview exact moves, lock the pontoon on first commit |
| [Echo](../crates/axiom-core/tests/echo.rs) | Recorded orders, occupied pontoon cells, basic gate, full ending and no-pontoon miss |
| [Android bridge](../crates/axiom-android/src/lib.rs) | Invalid payloads and saves, replay and continuation |
| [Guest API](../server/tests/guest.rs) | Cross-guest access, deletion, expiry, changed requests, duplicates, concurrent writers, failed settlement rollback, guest capacity, unsupported history, week pinning and route isolation |
| [JVM tests](../android/app/src/test/java/dev/axiom/wake) | Save failure, branch records, presentation state, swipes, retry recovery, rejected origins, Atlas upgrade, route switching, ticket forks, score validation and online isolation |
| [Android device tests](../android/app/src/androidTest/java/dev/axiom/wake) | Native calls, process-style reload, alternate laws, tug, practice, narrow screen, reduced motion, explicit confirmation, review, expedition endings, matched game restores and turn cover |

After the owner is ready to run tests, use one suite at a time. The server suite requires a disposable PostgreSQL cluster and a role with create-database permissions. Set `DATABASE_URL` to the isolated test environment only. Device tests require a dedicated test device or emulator.

```sh
cargo test --locked -j1 -p axiom-core -p axiom-android -- --test-threads=1
cargo test --locked -j1 -p axiom-server -- --test-threads=1
cd android
./gradlew --no-daemon --max-workers=1 :app:testDebugUnitTest
./gradlew --no-daemon --max-workers=1 :app:connectedDebugAndroidTest
```

## Manual review still required

1. Start in airplane mode on a clean install. Complete Two lights with north, east, east, north. Close and reopen. Compare the restored lamps, route, and turn trace. Confirm no login or network request was necessary.
2. Use TalkBack, system motion reduction, enlarged text, rotation and landscape on a modest phone. Try each direction by name and by swipe. Verify no gesture commits without confirmation. Compare cells and spoken observations on the silent crossing. Review should expose no further evidence.
3. In the echo tug, place the pontoon at C2. Play east, north, east, south, east, east. Check the north order is spent at C3, the passenger joins at B4, and the tug reaches E4 on turn six. Rewind to zero, remove the pontoon, replay and check the missed gate.
4. Use a private development service and synthetic guests. Interrupt a move after the database commit but before receipt. Play separately offline. Reconnect, verify the exact receipt and ensure only one beat and at most one completion were recorded. Repeat for terminal moves and concurrent resumes.
5. Confirm an unreachable service leaves local play available. Delete the guest and verify removal of its stored attempts without changing local records. Inspect traffic and logs for credentials, private seeds or unobserved events. Rehearse restoration and review cap enforcement.
6. Inspect CPU, memory, cold start, frame delivery and accessibility on actual ARM64 hardware and a 16 KiB page-size system. Measure the service target of 95% of ordinary confirmations within one second under agreed good conditions. Record slow and failed attempts separately.
7. Open **Two clocks**. Attempt a blocked direction before and after a valid turn. Confirm only accepted orders enter the queue. Compare the projection on **The wrong witness** with its text map. Confirm that the first turn of **The return fare** after the switch is labeled even with motion reduced.
8. Complete **The other berth** and **Breakwater**. Reopen the Atlas examples, verify that each points to an observed pier stop, then return to an unrelated attempt. Disable suggestions and verify persistence. Check a pre-Atlas save with existing clears.
9. Play the expedition twice with different ticket-hall choices, then use the alternate line. Leave an unfinished pump room to play a regular rescue. Reopen the expedition, verify the forecast or brace is preserved and compare the three saved endings after relaunch.
10. On a test phone with two people, interrupt a friendly series, dismiss a replacement confirmation and try to view the score early through ordinary navigation. The cover should return on resume. Check equal conditions, scoring, first differences and the absence of individual progress changes.
11. Switch between a regular guest attempt and a featured attempt on the same station. Repeat across a simulated UTC week boundary on an isolated service. Confirm the earlier week stays pinned, stale starts are rejected and an acknowledged weekly win remains visible after restart.

12. Use two synthetic guests on different devices and one extra guest. Have two guests try the same code. Verify exactly one admission, no board before joining and no observer access. Interrupt a terminal move, resume the saved request and compare each player’s action count. Keep the other participant on crossing one while the first submits all three. Confirm no rival score appears. Finish, compare the routes, background one phone and withdraw on the other. Verify resumed access requires a fresh check and no personal progress changed.
13. Complete a regular guest rescue in four to seven moves, cancel the handoff preview and confirm no room was created. Then create a T code, accept with a second guest and compare the displayed orders. Interrupt the first response. Confirm that retry keeps the placement and spends a single turn. Inspect the replay for both participants. Check that the highlight is a pontoon hit even if a boundary stopped the tug earlier. Verify no solo progress changed.

14. Install the update over a previous debug build with the same signature. Resume a partially completed first rescue and verify existing progress is preserved. Tap the ring, select North and cancel. Check that the boat and ring have not moved. Try East and compare the preview with the observed stop at the wall. Return to the guided route, then finish it. Confirm that the guide does not offer moves on the next board or in a guest match. Check the layout with large text and reduced motion.
15. Invite a new player without explaining the controls. Before they confirm a move, ask them to identify each piece, its target, and what will happen next. Check whether they can explain why a rightward first move stops the ring. Record confusion before giving help.

Until these checks and the applicable integrity and player-study gates are complete, this remains a private development build. The full product roadmap contains further decisions about accounts, publication, competition and player safety.
