# Building AXIOM Universe

[Engineering log](implementation.md) · [Service API](../server/README.md) · [Deferred verification](verification.md)

## What is in the tree

| Directory | Responsibility |
|---|---|
| `crates/axiom-core/src/discovery` | Departure puzzle generation, typed choices, validation, outcomes, retry and replay |
| `crates/axiom-core` | Pure Rust simultaneous movement, edition-one content, bounded practice generator, studio recording and replay |
| `crates/axiom-android` | Native library plus Kotlin binding generator. Only local play uses this engine entry point |
| `android/app` | Kotlin, Compose Canvas, TalkBack descriptions, action confirmation, saved routes and optional guest play |
| `server` | Actix Web guest routes, ownership checks, SQLx migrations, move receipts and connected completions |

The client and server share source for rules. Server-only code and credentials stay out of the Android native library. A guest history can never be constructed from an Android save. The twelve teaching rescues use the same edition in both modes. Their stable save IDs are 1–6 and 9–14. Practice and the studio tug retain IDs 7 and 8. The personal expedition reserves IDs 15–19 for three stops and their alternative approaches. These local activities and the friendly series do not light guest stations or participate in the weekly rotation.

## Compile without running tests

Use Linux or macOS with Bash, Git, Rustup, JDK 21, Android command line tools, SDK platform 37.2, Build Tools 36.0.0 and NDK 27.2.12479018. Set `ANDROID_HOME` to your SDK. The native build also accepts `ANDROID_NDK_HOME` for a separately installed NDK. Install the Rust standard libraries once on a new development machine.

```sh
rustup target add aarch64-linux-android x86_64-linux-android
```

From the repository root, the following command builds the Rust workspace, checks Rust test sources, compiles the Android libraries and generates bindings, then compiles the Android app, JVM tests and device test sources. No PostgreSQL instance is required. Initial builds download dependencies. Cargo and Gradle use separate stages and one worker apiece.

```sh
nice -n 10 scripts/compile.sh
```

To work on only one layer, use the corresponding commands.

```sh
cargo build --locked --workspace -j1
cargo check --locked --workspace --all-targets -j1
scripts/android-native.sh
cd android
./gradlew --no-daemon --max-workers=1 :app:compileDebugKotlin
```

The native script generates `android/app/build/generated/wake/kotlin` and `jniLibs/{arm64-v8a,x86_64}` underneath the same directory. Gradle also invokes this script before compiling if necessary. The bindings generator runs on the host. Game rules are packaged as `libaxiom_android.so` for Android, with 16 KiB linker page alignment. Never edit generated Kotlin. Change the Rust interface and rebuild. Release packaging, 32-bit devices and store distribution are outside this development build.

The compile-only script uses one worker, one active JVM processor and a 384 MiB Java heap limit. The general Gradle settings allow a 640 MiB heap and run Kotlin in process. The JVM, native libraries, compilers and filesystem cache consume additional memory. No build stops other Gradle daemons. To package a debug APK, run `./gradlew --no-daemon --max-workers=1 :app:assembleDebug` from `android/` when there is room for Android dexing and packaging. The D8 step needed the 640 MiB heap on this development machine. The output is `android/app/build/outputs/apk/debug/app-debug.apk`. This build supports arm64-v8a and x86_64 devices from API 26. It is signed for development only. No test tasks are required to package the app.

## Playing the prototype

Open **AXIOM Universe**. Tap an illustrated planet marker or its matching world name. **List** hides the artwork and offers the same destinations. **Options** stores reduced motion, list mode and whether to start in your most recent world. The default is the world map. Tap **Worlds** to return without discarding progress. Your original **Wake · My harbor** remains accessible below the three new worlds. No online connection or account is needed for Departure.

### Orbital Salvage · Catch the Dawn

A numbered ring shows the rail destinations, the blue capsule and its path. Tap a gold port or a rail button and choose how many beats to wait. The catcher must arrive at the same port on the same beat. For the first puzzle, Port 4 with a wait of one beat reaches the capsule on beat 3. The second reverses direction. Later puzzles change track size, add rail speeds, direction changes and boosts. The arrival text and numbered path are an alternative to reading the dial.

### Glassback Delta · Living Bridge

The child waits on the left. A tree permanently shades some gaps. Choose canopy positions by button or drag each colored cover along its own rope. In the first puzzle, place the canopy over A + B to complement the tree at C. Every shaded turtle rises. Tap a turtle for its current state. Some later shells require two sources of shade. **Cross the river** commits the plan. A gap makes the walker wait at the last safe point.

### Night Freight · The Empty Platform

Tap a train ticket to send that train first. Check readiness, travel time and deadline. Track occupancy cannot overlap. A train may enter as another clears. The express must go first on the opening timetable, even though the local is already ready. The second timetable reverses those deadlines. Later schedules add more trains and track closures. Choose the order from the beginning, tap a selected ticket to change a suffix or use **Clear plan**. The final train is added automatically.

### Saving, hints and review

Planning is free. Confirm one plan to resolve a puzzle. A miss can be retried with the same layout. A win unlocks **Next puzzle**. **Replays** opens the previous six completed puzzles in that game once you move on. Use **Previous** and **Next** to step through outcomes without changing progress. A hint is an optional legal example for the current puzzle.

Each new game stores a separate versioned native save under the no-backup directory using its own string reference, edition, random seed, puzzle number, selected plan and bounded history. New plans persist at choice boundaries. Moving a pointer during a drag is temporary. The outcomes are independent of wall time and animation speed. Generated runs are finite, replayable variations and may repeat. The UI can reset one unreadable game after confirmation. No guest, room, online result or Wake unlock is generated by these games.

### Wake · My harbor

- On **Two lights**, get the white triangle (your boat) into the square while the orange ring sits inside the orange circle. Each arrow moves both pieces. On this board the boat follows the arrow and the ring rotates that arrow 90° clockwise. A wall can stop the ring while the boat keeps moving.
- Tap **North** and then **Confirm north**. Your boat moves up and the ring goes right. Try **East** next. Confirm each selection to spend a move. Canceling or checking a piece spends nothing. The [four-move walkthrough](two-lights.html) illustrates this level separately from your save.
- The first local crossing offers a guide until you complete it. Rust previews both moves without writing the result. Take another path and the guide offers to undo just the detour. **Skip guide** dismisses it. Reopen it from **How to play → Guide me on this board** on an unfinished local Two lights crossing. Guidance stays out of other puzzles, guest play, multiplayer and replay.
- Tap a piece, wall or target to learn what it does. **How to play → Show station map** provides a text description and all five rows. **Routes** opens the twelve stations. Choose **Logbook** for the Discovery Atlas or saved records and **Options** for reduced motion, suggestions and guest access. The screen follows system text scale and keeps the board north-up.
- **Review** steps through previous moves. **Try from here** is personal play only. It keeps the displaced nonempty route in one branch slot. The fastest clear per station and a passenger route have separate slots. A local restart reuses the same layout and silent-crossing law.
- **Drift practice** generates another short clockwise puzzle. Replacing the practice board overwrites the current practice attempt. The last practice win remains reviewable. The generator uses one tactic family and is not a competitive puzzle generator.
- **The echo tug** uses six visible recorded orders. Choose a pontoon location before the first turn. A blocked tug order is still consumed. The passenger ending is optional. The recording comes from the studio, with no social distribution.
- The **Discovery Atlas** keeps the first example of an observed event on up to two different boards. Tap an example to revisit the relevant turn. Your current crossing is preserved. Earlier saves can populate the Atlas from retained routes. Suggestions explain why a particular unlit station might be interesting. Disable them under **Options**.
- Open **Start expedition** to try [Last Train](../design/foundation.md#last-train--three-stop-local-cut). Visit the signal house and the ticket hall. Choose whether to pick up the surveyor. The forecast identifies when the surge replaces the sentinel's response with east. Without the surveyor, a fitted brace absorbs the surge. Either path also permits the longer surface crossing. Revisit the ticket hall to make a different choice. The Logbook stores the most recent ticket-hall and finale routes for each ending.
- **Friendly series** is pass-and-play on this phone. Player 1 takes three boards and Player 2 takes the same three. Pass the covered phone between players. Save and exit at any time. Reopening covers the active board. The final scorecard includes both routes and the first differing order. The cover relies on cooperation. Results are unranked and stay in a separate local file.
- **Routes → Options → Connect as guest** starts or resumes a separate guest history. The [development connection guide](../server/README.md#android-guest-connection) describes the debug loopback and an optional HTTPS origin. Connecting is never required for local play. A missing or interrupted connection leaves the last confirmed online turn unchanged on screen until recovery.
- In guest mode, **Stations** shows the current featured week and recent weekly attempts. Regular routes have their own resume slots. The server selects the Monday in UTC, the level and any hidden law. Only public observations reach the phone. An existing attempt keeps its rules after rollover. **Options → Refresh harbor** refreshes the list, including a newly featured week. Previously issued weeks can still be resumed under the same guest session.

## Two-phone friendly play

Both devices must reach the same private development service. Each needs its own connected guest. From **Routes → Stations → Private rooms**, one participant selects **Create invitation**. They can manually give the displayed code to a partner. The second guest enters it and explicitly joins. No contact lookup, external messages or global pairing occurs. Treat the code as private. The first other guest to claim it receives the seat.

Play three crossings independently. The current board and the previous crossing’s outcome are visible only to their player until both finish. Return to the harbor and resume later, or use Refresh. While waiting for a partner, the foreground screen checks every eight seconds for two minutes. After backgrounding, reopen rooms to confirm access. A lost command has its own recovery control. The guest file stores pending requests separately from solo actions.

Results are unranked and do not light individual stations. Both players can step through the two routes after completion. Either may remove the room for both, including its replays. Removal cannot erase something a participant has already seen. See the [room lifecycle and API](../server/README.md#private-friendly-rooms) for limits, expiration and disclosure.

## Cooperative handoff

1. Complete a regular **guest** rescue in four to seven moves. **Two lights** can use north, east, east, north. Offline and weekly clears cannot create a T code.
2. Open **Offer this route as a tug**. Review the exact orders under **Preview handoff**. Cancel to keep the route private or confirm to create a code for one receiver. No message is sent. A server eligibility check can reject a route that cannot create a playable new board.
3. On the other phone, enter the complete T-prefixed code in **Private rooms** and choose **Accept tug handoff**. The recording moves the tug on a new map. Only directions are shared from the original attempt.
4. Choose a pontoon on an empty cell. It locks together with the first accepted skiff order. A blocked tug still consumes its next direction. Bring both craft to their destinations on the final beat. A collision ends the crossing.
5. Both parties can review the finished route, even on a miss. The replay highlights the first pontoon contact when available. Either person can remove the room. The receiving board has ID 20 and exists only in that private room. No progress is awarded for the handoff.

## Storage and scope

Personal rescues use a small JSON logbook in the app's private no-backup directory, written with Android AtomicFile. The logbook stores starting seeds and short move lists so replay can reconstruct frames. Friendly matches use a separate save. The reduced-motion preference survives relaunch. The connected guest file stores an origin-bound credential, last receipt and any unconfirmed command. Deleting a guest asks the server to delete its records. Uninstalling clears device saves and guest access. There is no account recovery, cloud sync, rating, public sharing or purchase system.

Do not reinterpret an existing edition on rule or generator changes. Keep old rules available or explicitly refuse to resume. Keep UI text, accessibility hints and analytics free of unobserved state. An online legal move sequence is evidence only of accepted turns. It cannot establish independent human play.
