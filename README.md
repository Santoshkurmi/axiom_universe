# AXIOM Universe

**Explore illustrated worlds, try a decision and replay the moment that changed the outcome.**

Working title · Implementation in progress · [Engineering plan and verification status](planning/implementation.md)

The Android 0.3.0 prototype starts on an illustrated map. Pick a landmark or use its named list entry. The three new games run offline and require no Wake progress.

| World | Play | First decision |
|---|---|---|
| Orbital Salvage | Catch the Dawn | Choose a launch port and wait time to intercept the orbiting capsule |
| Glassback Delta | Living Bridge | Place shade so the glassbacks raise their shells across the river |
| Night Freight | The Empty Platform | Decide which train takes the shared track first |
| Wake | My harbor | Continue the existing boat puzzles, personal expedition and optional guest modes |

[How to play and resume](planning/build.md#playing-the-prototype) · [Game backgrounds and art prompts](design/departure-art.md)

Wake includes twelve rescues, replay branches, a Discovery Atlas, generated practice, a studio tug challenge, three linked Last Train stops and a same-device friendly Mirror Series. Connected guests can resume individual stations, try the weekly rescue and use private codes for two-phone Mirror Series or a [recorded tug handoff](planning/build.md#cooperative-handoff). The server is a private development service. Tests are written and have not been run.

[Try the first four moves](planning/two-lights.html) · [Compile the project](planning/build.md) · [Server setup](server/README.md) · [Verification still required](planning/verification.md)

For the longer-term design, start with [the six opening rescues](design/first-season.md), [the 32-phase roadmap](planning/roadmap.md) or [how the service prevents fake progress](operations/integrity.md). The rest of this page explains how those pieces fit together.

## Next direction · A universe of games

[Explore the illustrated map](planning/universe/index.html) · [Read the expansion plan](planning/universe/plan.md) · [Browse the source catalog](planning/universe/catalog/)

The catalog contains 1,080 game concepts across twelve proposed worlds. The three Departure games have native prototypes. The remaining 1,077 entries are design ideas. The interactive atlas is a separate planning document and creates no gameplay progress.

## The moment worth building

A flooded station has two dark lamps. Your skiff has to reach the dock at the same moment a second craft holds a pressure pad. You swipe east. The skiff moves east and the other craft moves south. You learn to steer both. On the next crossing you deliberately send the second craft into a wall. It stays exactly where it needs to be as you dock. The station lights up.

A week later, a friend receives six moves you chose to share. Their harbor is different. Your route now drives an uncrewed tug. They decide where one floating barrier should go so that your boat can help rescue their passenger. They can send you the moment your move made their rescue possible.

That is the proposed signature of AXIOM. **One recorded decision can become a personal achievement, a lesson, a tool in a friend's world and a moment spectators can try for themselves.** The records have separate eligibility and consent rules. No public or previously shared board becomes a secret competitive test.

## Three reasons to play

| Player's reason | Experience | What lasts |
|---|---|---|
| “I want to figure this out.” | **Discovery and expeditions.** Inspect, intervene, advance, replay. A short rescue can grow into a campaign with consequences across visits. | A restored world, evidence of discoveries and personal replay branches |
| “I want somebody to use what I made.” | **Handoffs and creation.** Leave a tug, combine incomplete maps or build a variant for a friend. | A shared story, consented attribution and a useful contribution |
| “I want a result I can be proud of.” | **Mirror Series.** Two competitors independently tackle three sealed situations under identical conditions. After retirement they can see the move that separated them. | A verified match record and, only after validation, an optional dated competitive standing |

Play locally without an account or connection, or choose a connected guest rescue. Local saves and replays stay personal. Only service-confirmed turns can earn online progress. Neither mode needs a matchmaking queue.

## Decisions and boundaries

| Status | Scope |
|---|---|
| Requested direction | Local play plus a connected live game, broad audience, meaningful skill and prestige through action, long-term variety, anti-cheating and spam controls, no quiz format |
| Recommended starting point | Wake, a flooded transit district. Begin with adult volunteers, a one-handed Android experience and equivalent controls across future surfaces. One coherent game can expand into many disciplines |
| Decision to test | Whether the wall trick, recorded-route handoff or paired competition earns a voluntary second attempt. Keep the strongest premise even if Wake changes |
| Earned later | Public rank, global comparisons, public creation, live events and high-stakes honors each have separate evidence and operating requirements |
| Explicitly open | Final name and rights clearance, visual identity, target platforms beyond the starting hypothesis, launch territories, release calendar and funding |
| Engineering direction | Shared Rust rules, Kotlin and Jetpack Compose for Android, Rust with Actix Web and PostgreSQL for connected play |
| Outside this delivery | Paid commitments, deployment, recruiting and actual human trials |

### The score people can trust

For connected games the service owns assignment, turns, objectives and settlement. A person cannot legitimately declare a win by sending a result, modifying a save or replaying a completion receipt. A legal sequence still might have been supplied by another person or a solver. The plan separates rule verification from evidence of independent play. If assistance compromises the format, keep it an exhibition or explicitly open-assistance. A rating describes performance within a specific competitive population and edition. It is never an IQ score.

No ranking for hours played, paid boosts, invite count or completion of previously exposed boards. A personal expedition can be generous with retries and hints because its rewards never buy an official result.

## Read by decision

| Decision | Document |
|---|---|
| What happens under the player's thumb? | [Opening turn, two solved boards and the first expedition](design/foundation.md) |
| What does the first season actually contain? | [Twelve authored rescues and the echo handoff](design/first-season.md) |
| How do physics, mathematics, emotion and ecology become playable? | [16 domains, 10 additional directions and five scenario briefs](design/interactions.md) |
| How do we avoid a million versions of one trick? | [Generation, solution diversity, pacing and curation](design/generation.md) |
| What makes the interface memorable on the first and hundredth visits? | [Visual direction, screen-by-screen flow and boredom tests](design/visual-direction.md) |
| What will players see, hear, feel and control? | [Presentation, input parity, accessibility and localization](design/experience.md) |
| What gives a score meaning? | [Mirror Series rules, calibration, awards and evidence limits](design/competition.md) |
| Why connect to other people? | [Six social formats, a 14-day event and creator stewardship](design/community.md) |
| How does the live service handle devices, recovery and cost? | [Service obligations, capacity assumptions and operating limits](operations/live-service.md) |
| What stops fake progress, spam and manipulated scores? | [Trust boundaries, abuse controls, reviews and corrections](operations/integrity.md) |
| How would we know those safeguards work? | [38 proposed acceptance exercises and an incident rehearsal](operations/integrity-tests.md) |
| What is supported by existing work? | [Research, comparable games and the earlier 10,000-layout study](research/evidence.md) |
| How will the idea be tested with real people? | [Usability, replay, retention and competitive validation](planning/validation.md) |
| What comes first and what can wait? | [32 phases with dependencies, owners and stop conditions](planning/roadmap.md) |

## Order of investment

| Phases | Decision to earn |
|---|---|
| 00–02 | Agree on a moment worth trying. Review the moves on paper |
| 03–06 | Make a single connected rescue reliable, accessible and worth replaying |
| 07–11 | Operate a small live game with a reviewed, varied catalog and no minimum crowd |
| 12–15 | Carry consequences between visits and give a friend a meaningful role |
| 16–20 | Validate a competition in private before risking anyone's public reputation |
| 21–25 | Expand co-op, workshop, moderated creation and playable spectatorship |
| 26–31 | Explore additional worlds, combine proven disciplines and preserve what players earned |

These are investment gates rather than 32 mandatory releases. The competition track can proceed alongside personal play after phase 11. A successful shared adventure can survive without a global ranking. Core trust checks start before the first persistent unlock.

## Current recommendation

The first three games in the [expansion plan](planning/universe/plan.md#delivery-sequence) are ready for private device verification. Observe whether newcomers can describe each goal and make a useful first move before expanding another family. Keep the [original research gates](planning/validation.md) for live play.

No public launch is assumed to cost zero. The initial goal is a bounded pilot with an approved cost ceiling and no automatic expansion. The [implementation log](planning/implementation.md) covers current code and outstanding checks.
