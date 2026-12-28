# Deferred verification

[Build instructions](build.md) · [Acceptance matrix](../operations/integrity-tests.md) · [Player studies](validation.md)

**Unexecuted.** Compiling tests establishes that the sources type-check. It gives no pass result for any assertion, native load, migration, display or device. Keep verification separate from the player's saves and from any production data.

## Automated coverage to run later

| Suite | Checks written |
|---|---|
| [Rules](../crates/axiom-core/tests/rescues.rs) and core module tests | Published solutions, optional passenger, both hidden laws, wall and boundary behavior, collision, swap, terminal moves, invalid edition and replay |
| [Practice](../crates/axiom-core/src/practice.rs) | Bounded, reproducible boards and independent traversal through legal turns, proving the pier is required on tested samples |
| [Echo](../crates/axiom-core/tests/echo.rs) | Recorded orders, occupied pontoon cells, basic gate, full ending and no-pontoon miss |
| [Android bridge](../crates/axiom-android/src/lib.rs) | Invalid payloads and saves, replay and continuation |
| [Guest API](../server/tests/guest.rs) | Cross-guest access, deletion, expiry, changed requests, duplicates, concurrent writers, failed settlement rollback, guest capacity and unsupported history |
| [JVM tests](../android/app/src/test/java/dev/axiom/wake) | Save failure, branch records, presentation state, swipes, retry recovery, rejected origins and online isolation |
| [Android device tests](../android/app/src/androidTest/java/dev/axiom/wake) | Native calls, process-style reload, alternate laws, tug, practice, narrow screen, reduced motion, explicit confirmation and review |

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

Until these checks and the applicable integrity and player-study gates are complete, this remains a private development build. The full product roadmap contains further decisions about accounts, publication, competition and player safety.
