# AXIOM Universe · A thousand ways to play

**Expansion proposal · 28 December 2026 · Original design brief**

**Implementation update.** Android 0.3.0 now includes the illustrated first map and native offline versions of OS-01, GD-01 and NF-01. The rest of this brief describes the baseline and proposal as originally planned. See [the current build](../build.md) for playable scope and [verification](../verification.md) for outstanding checks.

[Project](../../README.md) · [Illustration notes](art/README.md) · [Current implementation](../implementation.md)

![Three islands in the first sky, with an orbiting station, a garden of glassbacks and a night railway](art/departure.webp)

## The decision

Let the first screen answer **“What do I feel like doing?”** Offer three large, labeled actions in the sky. **Aim a rescue. Guide a herd. Run a railway.** Each leads to a different first interaction. Wake remains available as **My harbor**, with its saves and all its existing modes. It is optional on a clean installation. Pause further boat content.

Plan for **12 new worlds × 10 families × 9 game concepts = 1,080 candidates**. The working Android prototype currently implements Wake. None of these 1,080 is being represented as shipped, playtested or guaranteed unique. Count Wake separately. A mode, difficulty, generated level, daily schedule, cosmetic theme or mirrored board adds zero to the game-type count.

Each catalog line has a short title, a concrete action and goal, and a reason the next attempt could demand a different plan. Its family adds inputs to vary and a quality check. These are design pitches. A game must pass the mechanical review before entering the playable catalog.

**Scope of “infinite.”** Aim for an endless supply of *playable* challenges that can be generated offline in small sessions. A finite device, rule set and board size have limits. Offer renewed layouts, changing constraints, contrasting viable strategies and evolving runs. Never promise that repetition is mathematically impossible. When a family runs out of useful differences, offer another game or a named replay.

## What the player sees

**The opening minute.** Start above the first sky. A ring station circles a red moon, glass-backed animals rest below a canopy and a yellow train crosses an illuminated viaduct. A title and a verb identify each world. One tap previews what the player will physically do. The second enters a tiny, reversible situation. No sign-in, lore lesson, skill selection, compulsory boat tutorial or required unlock. If a game pack is missing, show its size and offer an installed choice first.

**An existing player.** Detect a local Wake logbook without modifying it. Show **Continue Two lights** or the actual saved title beside **Explore new worlds**. Preserve the old station index, guest recovery, replay edition and guide setting. Returning players can prefer last game, map or an accessible list. Deep links open the requested family if available. A guest invitation never opens a competitive attempt without confirmation.

**The tenth visit.** Show at most three suggestions. One resumes a decision, one revisits a mechanic the person asked to practice, and one changes the main action. Explain each suggestion. Let the player pin, mute, shuffle or clear recommendations. A visible map change belongs to an actual achievement. The player can tap the restored landmark and see the move that caused it. No penalty for absence.

**The hundredth visit.** Players build a personal constellation of moments they want to keep. A player can follow one world, jump across styles or create an offline route of short games. A finished decision may unlock an optional crossover, never a power advantage in a comparison. Preserve an ordinary browse list independent of the illustrations.

## The twelve worlds

| Map | World | First action | What changes after the first win |
|---|---|---|---|
| Departure | [Orbital Salvage](catalog/01-orbital.txt) | Launch ahead of a drifting capsule | A new window glows in the station |
| Departure | [Glassback Delta](catalog/02-delta.txt) | Move shade to form a living bridge | A family crosses into the gardens |
| Departure | [Night Freight](catalog/03-freight.txt) | Decide which train should wait | The last carriage reaches the mountain town |
| Matter | [Prism Vault](catalog/04-prism.txt) | Rotate a beam around a corner | A glass door projects a new passage |
| Matter | [Clockwork Peaks](catalog/05-clockwork.txt) | Mesh two shafts with a third gear | A cable car climbs to the clock |
| Matter | [Paperfold Isles](catalog/06-paper.txt) | Fold a peak over a printed star | A crane unfolds on the ridge |
| Pulse | [Sky Circuit](catalog/07-sky.txt) | Bend a glider’s turning arc | A pennant traces the chosen flight |
| Pulse | [Chime Gardens](catalog/08-chime.txt) | Line up two sets of pulses | A flower opens on their shared beat |
| Pulse | [Ember Arena](catalog/09-arena.txt) | Enclose a hearth before a rival | A banner records a friendly match |
| Memory | [City of Beliefs](catalog/10-beliefs.txt) | Move a witness to a revealing window | The courier changes their route |
| Memory | [Archive of Echoes](catalog/11-archive.txt) | Replay a former self on a switch | A clock restarts in the library |
| Memory | [Century Crossing](catalog/12-century.txt) | Place a bridge with the future in view | The town grows around the chosen site |

The map names are for navigation. The game must still make sense when someone never reads them. The twelve selected games in the pilot shortlist below are all outside Wake’s linked-boat controls.

## Three launch prototypes

Build local first. The following three teaching cases are fully specified so the team can argue about what feels good before generating thousands of variations. They are also the three interactive decision examples in the illustrated atlas. Their results do not touch a player save.

### OS-01 · Catch the Dawn

**Promise.** “I caught something by aiming where it was going.” Show a brass ring with eight marked ports, a drifting capsule and two launch rails pointing to ports 4 and 7. A ghost of the capsule sits at each reachable future tick. The visible instruction is **Catch the capsule when your catcher arrives**.

- **Input.** Tap a rail and choose departure after 0, 1 or 2 beats. Tap Launch. The catcher takes exactly two beats to reach its fixed port. A preview is free. One launch resolves the attempt. A retry has no penalty.
- **Rule.** The capsule begins at port 1. Ports are numbered 0–7 clockwise. At integer time *t* the capsule occupies (1 + direction × t) modulo 8. Direction is +1 or −1. Resolve both objects at time *wait + 2*. Equality at arrival wins. Merely passing the chosen port earlier does not.
- **Worked pair.** Clockwise arrivals are 3, 4, 5. Choose rail 4 and wait one beat. Reverse the capsule and the arrivals are 7, 6, 5. Choose rail 7 immediately. Repeating the original answer now misses by two ports.
- **Feedback.** Show the actual port and a short clear explanation such as “Your catcher arrived at 4. The capsule was still at 3.” Offer two still frames for motion reduction, plus an arrival table for screen readers.
- **Expansion.** Add a turn beacon, a delayed boost, a meeting in shadow, then a second rendezvous. Test one change at a time. Quantize later gravity simulations into visible time steps. The teaching ring uses a discrete timetable in space.
- **Proof.** Enumerate the six choices on each sample. For generated boards, reject no-win cases, all-win cases and a pack where the same rail and delay always win. Record arrival ticks for each legal alternative.

### GD-01 · Living Bridge

**Promise.** “I moved a patch of shade and the animals built the path.” Three gaps, A–C, separate two banks. One glassback waits beneath each gap. A shaded animal rises into that gap, a sunlit one rests below. A tree shades one end. One cloth canopy covers two adjacent gaps.

- **Input.** Slide the canopy between AB and BC or tap the equivalent pair. A preview shows raised shells and remaining sunlight. Tap Cross to send the walker. The walker waits on the safe bank if any gap is open.
- **Rule.** Resolve the union of tree shade and cloth shade together. Each animal responds to its own gap with no randomness. A complete path requires A, B and C simultaneously. The first cut has two choices and no time pressure.
- **Worked pair.** Tree on C and cloth AB form a complete bridge. Move the tree to A and AB leaves C exposed. Cloth BC now works. Tapping an animal explains the sun or shade at its gap.
- **Expansion.** Add another row of possible refuges, then a choice between moving now or preserving shade for a return. When animals may select several refuges, show a tie-break arrow and reserve destinations in stable visible order. Provide the same observations in a textual list.
- **Proof.** On small boards enumerate canopy positions and run path search over the resulting shells. For a multi-step puzzle, verify a policy for the outward and return journeys. Reject a layout where the cloth never changes a creature’s behavior.

### NF-01 · The Empty Platform

**Promise.** “Both trains arrived because I left the line empty.” Two trains share one stretch of track. The local is ready at time 0 and takes three beats. The express arrives at time 1 and takes one. Only one may use the track at a time. A train may enter at the exact beat another exits.

- **Input.** Tap Dispatch local or Hold for express. Move a departure ticket in advanced mode. Preview the resulting blocks and commit the schedule. A crossing is successful when both trains clear by their inclusive deadlines.
- **Worked pair.** Local due at 5, express at 2. Local first occupies [0,3), express [3,4), missing its deadline. Hold for express [1,2), then local [2,5). Now change deadlines to local 3 and express 4. Only local first works.
- **Feedback.** Outline the late arrival and the precise blocked interval. “The express needed the track at 1. Your local held it until 3.” Offer a plain text timetable and a reversible second attempt.
- **Expansion.** Add an optional siding, a train too long to fit, then a delayed connection. Keep delays public and identical in matched play. Never reward reaction speed here.
- **Proof.** Compare earliest feasible completion under each order. For larger instances enumerate small schedules or search with a strict state cap. Keep a feasible schedule and test the greedy dispatch rule. Reject a whole pack if dispatching immediately always wins.

### Second release shortlist

| Pilot | First playable situation | Admission test |
|---|---|---|
| PV-01 Borrowed Sun | One corner, two mirror sockets, one lantern. Rotate the nearer mirror to see a path bounce | The beam route is identifiable with no color cue |
| CP-01 Mountain Clock | Place an idler gear so two separated shafts rotate together | Players can name which hand changed direction |
| PI-01 Postcard Peak | Choose one crease to flip a summit onto a star without covering a printed home | The fold works with a static before-and-after pair |
| SC-01 Needle Run | Bend a path across two hoops with a visible turning radius | Touch and step input agree on clearance |
| CG-01 Bell Orchard | Slide a two-beat pulse against a three-beat pulse on a six-tick strip | The blossom can be opened on mute |
| EA-01 Ember Lines | Add one segment to enclose either one large hearth or two small ones | No single first claim wins regardless of the reply |
| CB-01 The Green Window | Pick a window that lets the messenger see an opened bridge | Players distinguish the city’s state from the witness’s belief |
| AE-01 Borrowed Minute | Record three moves, rewind, pass a door held by a replayed self | The echo’s previous and next actions can be explained |
| CC-01 Hundred Year Bridge | Site a crossing under two published river forecasts | At least two sites have a meaningful present versus future trade-off |

## The replay system

A new seed is cheap. A good new decision is expensive. Create an endless run from a stream of small, validated situations. Let someone stop after any resolved situation and resume without losing the thread.

### Authoring contract for all 1,080 entries

Each row in the [source catalog](catalog/) is `title | action and objective | next variation`. Every group header is `#family | inputs to vary | validation obligation`. A stable ID uses a world code and a two-digit local number. For example, OS-01 is the first orbital entry. Existing numbers are reserved forever. Do not reorder released lines. For production migrate to explicit immutable IDs and retain aliases for retired entries.

For every candidate build a **base example, a surprising failure and a reversal** using the action and goal in the row. Its third field is the first variation to specify. Start with the levers in the family header. The header’s check is a shared minimum. Add per-game invariants before enabling a generator. The family rows describe the design space for future generators.

| Layer | May vary | Must stay stable within an attempt |
|---|---|---|
| Geometry | Reachable shapes, landmark placement, route topology, viewing direction | Coordinate conventions and hit testing |
| Dynamics | Timing periods, drift, queue order, tool behavior | Exact rule edition and order of events |
| Information | Clues, missing observations, forecast branches, probe costs | What each seat was entitled to see at each step |
| Resources | Move allowance, tools, weight, light, service capacity | Advertised costs and quantity already spent |
| Objective | One safe finish, optional passenger, competing promises, alternative ending | The acceptance condition, tie policy and pass criteria |
| Continuity | Earlier actions, inherited landmarks, recorded helpers | The captured input record and consent rules |

**Worked scale example.** For a future orbital family, use 12 starting sectors, 2 directions, 5 arrival periods, 8 rail layouts, 6 beacon schedules and 4 fuel budgets. This gives 23,040 raw combinations before rejecting symmetry, impossible scenarios and cases that teach the same trick. A fixed 12-sector timer alone does not produce 23,040 different games. An endless experience should draw from several proven families and periodically add an authored new rule. Do not turn theoretical combinations into a marketing claim.

### Build a challenge

1. Pick an intended decision and a contrast with the last few choices. Examples include wait versus move, preserve versus spend, and reveal versus commit. Avoid prescribing a single solution.
2. Start with a reachable outcome. Construct plausible predecessors or produce a bounded candidate from a versioned seed. Record all ordered choices from the generator, including the independent streams for gameplay and decoration.
3. Execute at least one complete witness through the same Rust rules as the client. Check required costs, the observation contract, simultaneous actions, limits and terminal priorities. The actual transition code outranks a generator’s prediction.
4. Mutate one fact using the catalog’s replay field. Run the previous plan and at least one alternative. Keep the pair when the player can perceive why the preferred action changes. Label straightforward transfers as practice.
5. For each accepted situation record its topology after removing symmetries, the key choice, a compact trace of resources before and after it, the failure cause and the winning plan family. Identical identifiers or equivalent choices receive a cooldown.
6. Draw from approved candidates under a strict budget. Initial target for offline, small, deterministic puzzles is 32 proposals or 150 ms of background work, whichever comes first. If the device cannot finish, serve a cached approved puzzle. Tune on a modest phone. Slow generation never blocks the first tap. Complex searches belong in the content workshop.
7. Persist the edition, starting facts and applied decisions. Generate the next scenario only after the previous one is stable. Keep the animation independent from rules. If an old edition cannot be replayed, preserve its viewable history and refuse incompatible continuation.

### Proof should fit the game

| Experience | Pre-release evidence | What to do if evidence is missing |
|---|---|---|
| Small deterministic puzzle | A legal witness plus exhaustive search for any claimed minimum | Call it a known route, remove “optimal” |
| Hidden law or mystery | A policy based on available evidence that succeeds across compatible worlds, or a clearly stated risk | Add a free observation, permit alternate explanations or discard |
| Continuous motion or timing | Simulate an input envelope with timing and position errors on multiple frame rates | Widen tolerances or switch to a planned action mode |
| Competitive game | Seat swaps, simple baselines, dominant policy search, draw and first-move review | Keep friendly and clearly label weaknesses |
| Ecological or economic simulation | Long-run checks for empty states, runaway stock, locked services and visible recovery | Cap the horizon or offer a different scenario |
| Story, charter or design brief | Reachability, visible causes, multiple legitimate endings and authored review | Avoid a single “correct” value judgment |
| Cooperative encounter | Two real choices, bounded waits, a working solo alternative and withdrawal path | Offer the studio version while the paired form is reviewed |

### Variety and pacing

- Start with an authored success in one setting, then one reversal and one transfer. Offer a deeper branch when the person chooses it. People who want repetition can pin the same challenge or drill one technique.
- Suggested initial history window is 20 resolved challenges per profile with the last 8 decision patterns and last 3 mechanics kept locally. Avoid the same decisive maneuver three times in a row outside explicit practice. Prefer an unseen family when no candidate changes the opening. Do not infer intelligence, mood or personal traits.
- Offer short (under three minutes), standard (three to ten) and expedition (multiple stops) sessions as planning targets. Pilot actual completion time including slow inputs. Keep session length labels separate from difficulty.
- Repeated attempts may add hints, a visible preview, a worked example or a rewind in personal play. Match conditions stay fixed. An assist is a disclosed mode difference.
- When generators run dry, serve a labeled favorite, a reviewed alternate or a different world. No obligation to fill a daily slot. A weekly selection can come from a reviewed reserve.

## What earns a separate game type

Compare the nearest three existing candidates, including other worlds. Record the main action, information the player has, way the state changes, success condition and reason an old habit fails. A new name or backdrop cannot qualify. Require a changed decision procedure plus a second substantive difference in at least one of the other fields. If a tester can play the new game by copying a previous input plan for the same reason, merge it into the parent as a variation.

| Similar pair | Difference to test | Merge if… |
|---|---|---|
| OS-01 Catch the Dawn and SC-01 Needle Run | Discrete intercept time versus steering a continuous turn within clearance | The glider can be solved by tapping an arrival time |
| NF-01 The Empty Platform and EA-10 Twin Gates | Published timetable versus hidden opponent commitment with future priority | There is always an obvious safe yield regardless of rival action |
| CG-21 Memory Palace and AE-56 Mnemonic Trail | Recall a sequence through chosen locations versus design a public trail for a traveler | The same stored order solves both unchanged |
| CG-48 Statue Garden and AE-29 Still Life | Joint silhouette from audience seats versus freezing objects into walkable terrain | Both reduce to stopping objects at preset times |
| NF-65 Brake Artist and SC-29 Runway Puzzle | Stopping distance versus alternating wheel contacts | Runway damage never changes the best landing |
| PV-28 Crystal Reader and PV-34 Wide Angle | Depth and focus versus field of view and distortion | Both are one slider with a single matching outline |
| CB-01 The Green Window and AE-45 Echo Witness | Change another person's belief versus distinguish possible histories | The same visibility test is the entire problem |

The first pass included exact title and action checks plus a vocabulary similarity review across worlds. This catches some collisions and misses others. Mechanical distinctness still needs hands-on review. Track proposed, mechanically accepted, playable and released counts separately. A catalog of 1,080 leaves room for 79 removals before the count falls to 1,000. If the long-term target is still more than a thousand **accepted** types, commission replacements from missing actions instead of counting the merged entries twice.

## Visual and interaction direction

**A traveling observatory.** The four [paintings](art/README.md) establish a dark sky, a warm route and small, tangible worlds. Keep the map itself navigable. Place short names outside action silhouettes. A selected world responds by demonstrating one local rule. In reduced motion, show the same before and after states side by side. A title card is never the only way to learn.

| Screen | Focal object and action | What to leave out |
|---|---|---|
| Map | Three illuminated islands and a highlighted route to the last save. Tap a landmark or its named twin below | A wall of feature icons, forced camera motion, public scores |
| Arrival | One large object, one goal, one highlighted action with a free preview | Fictional nouns with no explanation, a purchase panel or an account gate |
| Play | One dominant surface and a reachable action area. Highlight the controllable object and its destination with a matching shape | Decorative effects over clues, terms explained only in a hidden menu |
| Near miss | Freeze on the changed object. Offer Try again, show a reason, then offer the previous decision | Automatic replay, ambiguous loss text or hidden charges |
| Restoration | One lasting change to the map. Allow immediate replay, another challenge or leaving | Mandatory reward animations, daily streak pressure |
| Personal Atlas | Select a saved observation to open its exact turn. Keep short examples of the same idea in different contexts | Global IQ claims, involuntary sharing or ranks across incompatible games |

**Screen budget.** On an illustrative 360 × 800 dp reference device reserve insets first, then aim for a 52 dp header, 64 dp goal, a roughly 328 dp scene, 88 dp teaching or feedback, 144 dp controls and room for navigation. Adjust spacing to keep every action reachable. Use 48 dp or larger touch regions, flexible text, readable surfaces at 200% scaling and tap alternatives to drag, tilt or sound. Keep focus on the action after a preview. Do not let a spoken hint reveal a secret the image hides.

**Motion and sound.** Try 180–300 ms for a simple resolved move and one skippable restoration under 1.5 seconds. A preview uses a broken outline, a confirmed path a solid mark, a stop an end cap. Freeze scenery during decisions. Reserve highlights for active goals. Distinguish contact, success and loss by shape and words as well as optional haptics and sound. Never require a microphone. Drop glows, parallax and particles before removing evidence. Use each painting to guide the creation of independently movable production assets.

**World transitions.** A player can recognize what transferred without transferring competitive strength. For example, a successful orbital interception restores a daylight lens in the Delta. That lens makes a second canopy route visible. A rescued garden community sends an extra passenger group to Freight. The timetable is playable without that group. These links are optional personal branches, never mandatory prerequisites for the three starters.

## Engineering plan for the existing project

Keep the user’s choice of a shared Rust engine, Kotlin and Jetpack Compose on Android, UniFFI for local calls, and Actix Web with PostgreSQL for connected activities. No rewrite is proposed for Wake. Avoid a giant universal physics engine. Share the lifecycle, replay and integrity rules, then let the first three games prove which mechanics can be reusable.

| Boundary | Future change | Acceptance requirement |
|---|---|---|
| Registry | Stable world, family, game, edition, content version, required capabilities, pack size and localization keys | A duplicate ID or incompatible pack cannot replace a working save |
| Rust rules | Typed actions per family with a common lifecycle for beginning, observing, applying, scoring and replaying | Legal histories produce the same confirmed result on device and service. No frame-time dependence in turn games |
| Public view | A tagged union of scene types such as orbital dial, habitat, timetable, grid or timeline with named objects and available actions | Android does not need hidden state to render, describe or animate a public turn |
| Local storage | Independent save slot per game and edition, replay seed, accepted actions, bounded checkpoints and migration provenance | Keep the original Wake logbook readable. A failed upgrade leaves the previous file intact |
| Native bridge | Export a versioned entry point alongside current Wake bindings. Call at action boundaries and return renderable state | A hidden-law exercise has no future predictions. The guide is limited to explicitly approved examples |
| Android | A Compose map shell, offline list, reusable inspection and confirmation controls plus custom Canvas scenes | New art can be removed without changing controls or rules. Selection and confirmation survive rotation |
| Connected service | Versioned assignment, per-seat authorization, deduplicated commands, pinned rules and transactional receipts | Duplicate or stale moves leave one authoritative state. A local completion can never create a verified result |
| Content delivery | Ship the first sample of each launch world with the app. Additional packs are optional, bounded data files with manifests and version checks | Airplane-mode launch works. A canceled download keeps installed worlds playable. No downloaded executable rules |
| Tooling | Catalog audit, generator reports, curated seeds, golden replays and per-family performance notes | Every proposed promotion has a named owner, recorded evidence and a disable path |

### Specific migration seams

1. The existing [core](../../crates/axiom-core/src/lib.rs) has a 5×5 board, directional moves and numeric Wake IDs. Keep those in a Wake adapter. The [relay](../../crates/axiom-core/src/relay.rs) and [match logic](../../crates/axiom-core/src/mirror.rs) stay scoped to their compatible modes. Never assign other worlds to unused Wake numbers.
2. Introduce a game reference such as `orbit.catch-dawn@1` with a separate content revision. A replay envelope needs the reference, opening snapshot or reconstructible seed, command order, rule version, outcome and disclosure policy. Retain current golden Wake fixtures conceptually unchanged. Record each generator change that would alter historical content.
3. The current [Android board](../../android/app/src/main/java/dev/axiom/wake/Game.kt) validates Wake positions and move caps. Give new scene formats separate validators. Move high-level navigation above [Wake](../../android/app/src/main/java/dev/axiom/wake/MainActivity.kt). The existing [guide](../../android/app/src/main/java/dev/axiom/wake/FirstCrossing.kt) remains available in Wake. One new tutorial per distinct action replaces a universal wall of instructions.
4. The [guest service](../../server/src/lib.rs), [weekly calendar](../../server/src/harbor.rs) and [database migrations](../../server/migrations/) assume Wake levels and short directional orders. Add a separate versioned contract and additive schema for new worlds. Never expand a check constraint alone and send unrelated payloads through the Wake renderer. Preserve the existing guest and personal data boundary.
5. The first expansion is offline. Pilot online only after equivalent replay, recovery and access checks. Operators need an opt-out, quotas and a way to pause a broken edition without invalidating earlier rescues. Competitive, shared and creator content each require their own evidence.

### Future test plan

Write rule unit cases for the worked pairs, terminal ordering, canceled input, no-move states and replays. Add generator properties for bounded work, deterministic regeneration, witnesses, counterexamples, hidden-state disclosure and disallowed trivial solutions. Check cross-platform fixtures through the native bridge. On Android cover 320 dp width, font scaling, TalkBack, motion reduction, silent play, orientation changes and interrupted save recovery. Check an upgrade with a completed Wake board, an unfinished expedition and a pending guest move.

For connected pilots, exercise fresh and pre-migration PostgreSQL databases, two writers on one revision, a lost terminal reply, a changed weekly edition, a revoked invite and a service pause. Require replay agreement before allowing any consequential score. The [existing verification checklist](../verification.md) still applies. No previous runtime check is assumed complete.

## Delivery sequence

This expansion takes priority over additional Wake levels. The older [product roadmap](../roadmap.md) remains the source for research, trust, operations and public-release decisions. The numbers below are proposed future engineering phases following [phase 26](../implementation.md). Dates, spending and implementation remain open.

| Phase | Lead and dependency | Deliverable | Finish or stop rule |
|---|---|---|---|
| 27 · Freeze the baseline | Engineering, before modifying Android | Inventory save versions, game identifiers, pilot tests and minimum device. Capture the old home entry and rollback build | A new map can be disabled without touching a Wake file. Stop on any progress-loss risk |
| 28 · The observatory | Design and Android after 27 | Three navigable landmarks, a list, visible Wake return, sample previews and offline behavior | First-time players can find another world and a saved run. Remove decorative gestures if navigation fails |
| 29 · First independent game | Rules and Android after 28 | OS-01 end to end with native rules, labeled preview, miss, retry, replay and resume | One new non-grid scene works without a Wake identifier. Reject frame-dependent wins |
| 30 · Living system | World design and rules after 29 | GD-01 with three animals, a canopy, visible preferences and a protected walker | Players predict movement from shade. Revise if the successful click looks accidental |
| 31 · Scheduling system | World design and rules after 29 | NF-01 with two tickets, accessible timetable, deadline reversal and replay | Players explain why a deliberate wait can win. Cut timetable clutter before adding trains |
| 32 · Compare all three | Research after 30 and 31 | Counterbalanced first-use study, low-end-device pass and a choice to retry, switch or leave | Keep only the games that are understood and chosen voluntarily. Rework unclear ones before multiplying content |
| 33 · Endless Discovery | Content and engineering after 32 | Per-family generator, curated fallback, novelty history, assisted path and reproducible seeds | Meet the sampling and diversity checks below. Keep authored-only play if generation fails |
| 34 · One signature per world | Design after 33 | Add remaining shortlisted games in groups of three. Unbuilt destinations stay out of the playable selector | Stop expanding a region that players describe as a reskin. Ship fewer worlds if necessary |
| 35 · Three different games per world | Production after 34 | Up to 36 accepted types, with three different primary actions in each world | Measure implementation cost, return rate, patch size, accessibility and abandonment by type |
| 36 · Family sampling | Production after 35 | Up to 120 accepted types, one candidate per family. Add targeted alternatives where a first choice fails | Continue only if the catalog remains discoverable and support capacity is demonstrated |
| 37 · Long-tail expansion | Editorial and operations after 36 | Grow in reviewed waves toward 360, 720 and eventually 1,000+ accepted types | Replace merged or repetitive ideas. Preserve old saves. Never pad the count with modes |
| 38 · Optional connected tracks | Service after 32 and integrity approval for each game | Reviewed shared weekly prompts, opt-in handoffs and private comparisons for compatible games | Each mode needs independent recovery, consent, fairness and spending checks. Ranking remains a separate decision |

**First implementation backlog.** Start with 27–29. Define the new game reference, write a Wake adapter contract, make the map and list switchable, implement the eight-port example in Rust, add the three waiting choices, expose its public trace through UniFFI, draw eight labeled ports in Compose, restore an interrupted choice, then compare an ordinary launch with the reversal. Commit each phase separately. The project’s current compile-only workflow stays in force until the owner requests runtime testing.

### Proposed evidence gates

Use these proposed thresholds for private decisions. Performance has not been measured.

- **Understanding.** Recruit 12 new adult volunteers for an initial private study when authorized. Rotate the order of the three games. Ask at least 9 of 12 to point out the goal and first control without coaching, and at least 8 of 12 to explain one changed outcome after the reversal. Record failures before giving help. Include dedicated access sessions, with comparable observations and a complete path to finish.
- **Interest.** After a win, offer Another, Different world and Done with equal prominence. Track who chooses another decision without rewards. Start by investigating a game where fewer than 6 of 12 elect another attempt. Recheck with a fresh group after a revision. A small study is diagnostic only.
- **Replay quality.** For each proposed generator, initially sample 1,000 seeds offline when testing is authorized. Report attempted, invalid, duplicate, verified, accepted and timed-out counts separately. Zero known invalid published challenges. Aim for at least three recognizable decisions in an introductory pack and no single canonical opening in more than half its challenges. Tiny teaching cases are exempt from pack-level diversity and must stay labeled.
- **Performance.** On a named modest reference device, target immediate selection feedback within 100 ms, local continuation under two seconds from a warm start and fluid motion within the chosen frame budget. Measure memory on the busiest scene. Reject a release that loses a saved action, clips an essential control or exposes undisclosed information.
- **Economics.** Track person-days spent per accepted type, candidate rejection, support cases, extra install size and release QA. For illustration, 1,080 types at even two person-days each would consume 2,160 person-days before shared infrastructure, art, editorial review and maintenance. Measure the first three and the next nine before forecasting a team size or date.

### Content review card

For each promotion, record the ID, owner, primary action, obstacle, first input, public information, win and loss, sample successful trace, instructive miss, one changed condition, three nearest neighbors, why the prior strategy fails, generator levers, stopping budget, fallback, access equivalence, repeatability evidence, offline availability, online eligibility and rollback owner. Publicly visible totals come from this review record. A future curator can retire a weak game without deleting its past.

## Deliverables and limits

- [Illustrated decision atlas](index.html) is self-contained and works locally. Choose a region, inspect a world, try the three teaching examples, search the catalog or pin promising entries. Saved picks belong to the viewing browser when storage is available.
- [Catalog source](catalog/) and [world descriptions](worlds.mjs) are the editable design backlog. The authoritative filenames and build instructions are in [the publishing notes](README.md).
- [Original interaction atlas](../../design/interactions.md), [generation checks](../../design/generation.md) and [access principles](../../design/experience.md) provide further design context.

The 1,080 proposals are a long-term capacity goal. The first release recommendation is a map, optional Wake return and three independently understandable games. This document authorizes no live deployment, purchases, data collection, recruiting or edits to the shipped app.
