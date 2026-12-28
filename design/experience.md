# The player experience

[Visual direction](visual-direction.md) · [Interaction atlas](interactions.md) · [Competitive rules](competition.md) · [Result integrity](../operations/integrity.md)

**Design question.** Can someone using one hand on a crowded bus, with sound muted and a poor connection, discover the same trick as someone on a large display with a controller? In Wake, both should be able to recall the exact turn when a wall stopped the sentinel and the skiff kept moving.

This is an interaction and presentation plan. Android is the first pressure test. Preserve the same observations, budgets and outcomes on every supported surface. Hardware requirements, supported devices, input defaults and launch languages remain subject to trials.

## One turn should tell a story

The art direction is a navigable relief map of a drowned railway station. White roof numbers peek out above dark blue water. A broken station clock casts a long fixed shadow. The dock lamps are wired to the pressure pad. Each rescue restores a small human detail, perhaps a lit carriage or a platform loudspeaker calling the next stop. This makes the consequence worth seeing again. Leave the space between action and consequence visually quiet.

| Moment | What happens on the map | What the player can read, hear or feel |
|---|---|---|
| Inspect | A cutaway reveals a cable from the square pad to the dock. A hull symbol and a recessed square mark the two goals. | “Dock the skiff while the sentinel holds the pad.” Focus the pad to locate its dock and current occupant. |
| Select | A hollow arrow shows the proposed skiff direction. A second arrow appears only if that forecast is public. A visible label distinguishes selection from commitment. | “South to E5. Costs one move.” Selection can be cancelled. No information charge. |
| Advance | On confirmation of the turn, a white triangular skiff and a copper split-ring sentinel resolve together. Each leaves a solid direction mark. One wakes the water. The other strikes the pier, leaving a barred arrow. | A short wash and a dull stop correspond to named objects. Optional short vibration on confirmation. “Skiff reached E5. Sentinel stayed on C4. Wall at B4.” |
| Success | Two dock lamps fill with their respective shapes. The floodgate opens and a small group crosses. | “Rescue complete. Four moves.” The player can skip the celebration or inspect the turn. Provide the same result through text, narration and a static view. |
| Failure | Stop on the exact collision, swap or exhausted budget. Trace the last two starts and destinations. Keep the missed condition in view. | “Skiff docked. Sentinel off the pad when moves ran out.” No loss siren, mocking portrait or intelligence label. |
| Replay | Tapping the pier jumps to the moment it mattered. An optional before-and-after view preserves both positions. | “Turn four. The wall stopped the sentinel. The skiff kept moving.” In Discovery, offer a fork from the previous turn. Competitive branching waits for series closure and retirement of any shared slate and is always unranked. |

That example uses the [four-turn teaching board](interactions.md#a-four-turn-specimen) in the atlas. It describes a **permitted, observed** law. Never preview a hidden destination by changing the pointer shape, lighting, sound, alternative description, focus order or haptic pattern. If all a player has seen is one eastward skiff input producing a southward sentinel move, record precisely that observation. Calling it a clockwise law would give an extra inference away.

## The path from launch to a second rescue

1. **Arrival.** Show connection state, a single rescue invitation, language, access settings and recovery. No video gate or sign-up wall for the introductory connected guest rescue. Respect system accessibility preferences at first display. Let the player try the control layout before entering any competitive queue.
2. **Observation.** On first entry, show a safe example on a separate strip of water. The skiff moves east and the sentinel south. Show both starts and destinations together. Permit replay at any pace, a plain-language equivalent and a skip. Put the objective on the map before introducing scores or the Atlas.
3. **First decision.** Allow touch on an adjacent cell, a directional gesture or a named direction control. Selecting a direction never consumes a second action. A deliberate confirmation spends one turn. In Discovery, test a one-step swipe preference for players who know the controls. In Mirror Series default to review before commitment. A player may inspect publicly visible history while deciding.
4. **First surprise.** Reaching the dock alone lights only the hull. If the budget remains, continue play and show why. A prompt to replay the sentinel's path is available with no penalty. Teaching hints that give away strategy belong in Discovery alone.
5. **Closure.** Present one standout consequence from the replay. Offer an alternate route, the next rescue or a clean exit with confirmed progress. Avoid an automatic next round. A returning player sees their unresolved session ahead of promotional material.
6. **Social escalation.** Offer a link to a retired public rescue or a friend rematch after the player recognizes why a path worked. Before competitive entry, show the three-board format, absence of a speed bonus, committed-turn policy, closing window, reconnect allowance, privacy and help. Require a deliberate choice. The home view should always allow an unrated session.

**Prevent a form of accidental advantage.** A player inspecting an old turn must see “Reviewing turn 2 of 4” and an explicit “Return to live turn” action. The live direction controls are unavailable in history. On return, restore the latest confirmed board and previous focus. Rewinding history cannot undo a competitive decision.

## Same action through several inputs

| Surface | Inspect and choose | Confirm, recover and review |
|---|---|---|
| Small phone | Stable north-up map with dock and pad visible. Lower control area can dock left or right. Tap, gesture or use four named actions. | Separate confirm and cancel targets, separated from system edges. Hold the previous turn still while reading. |
| Tablet, wide phone or large screen | Keep the whole board and a side panel of known facts. Extra space reveals no hidden facts. Offer a wider viewpoint without exposing extra map area. | Keep primary actions within reach. Turn history can sit alongside the board. Permit panel collapse at high magnification. |
| Pointer and keyboard | Hover never owns an exclusive fact. Select a cell, use cardinal directions or navigate the object list. Make shortcuts remappable. | A distinct confirmation, a cancel action and a shortcut to review the previous turn. Held keys never repeat committed moves. |
| Controller or single-switch navigation | Separate focus on the board from the action list. Include a predictable linear order, visible focus and no diagonals, simultaneous presses or sustained holds required. | Press once to choose and once to confirm. Provide a direct path back to the current objective. Let the user set scanning pace. |
| Screen reader or nonvisual exploration | Start with the objective, remaining moves and relevant changes. Offer named objects, a row or column view, adjacent positions and exact coordinates. Let the player choose verbosity. | Confirmation announces cost and current location. A short update follows the result. Expose the same history and explanations in text for braille or speech. |

Keep map browsing separate from steering. For the teaching board a compact spoken overview might be “Five by five. Skiff C5, dock E5. Sentinel B2, pad C4. Wall B4.” From each named object, the player can jump to that tile and inspect neighbors. Empty cells are discoverable. A link between objects is available where the same connection is visually drawn. On turn changes announce the new facts once, allow repeat and preserve focus. Avoid reading the entire map after each move. [Xbox screen narration guidance](https://docs.xbox.com/build/game-principles/accessibility/xag-deep-dives/xag-106-screen-narration) gives useful examples of focus and information priorities.

When a phone rotates, a controller disconnects or a window resizes mid-selection, retain focus, the pending choice and the confirmed turn. Ask for explicit confirmation after an input switch. A map with cells too small to tap individually must offer magnification and an alternative action list. Never make path drawing, device shaking, precise timing or multi-touch necessary.

## Presentation budgets

- **Contrast and scale.** Start with at least 4.5 to 1 for text on its actual background, 3 to 1 for essential nontext boundaries and 48 density-independent units per touch target on Android. Follow equivalent platform guidance elsewhere. Test text enlargement through 200% and the largest supported system settings. Reflow objective panels, controls and captions. When a two-dimensional map must pan, keep the current objective and action selector reachable. [Android design guidance](https://developer.android.com/design/ui/mobile/guides/foundations/accessibility) and [WCAG 2.2](https://www.w3.org/TR/WCAG22/) inform these design targets. They do not establish cross-platform conformance.
- **Distinct shapes.** Use outlines, hatching, arrow forms and names in addition to color. A pillar, hazard and unknown square must remain distinct in a still grayscale frame. Place labels over solid backplates. Water reflections, seasonal decoration and cosmetics never cover move evidence. Keep the two opponents' indicators distinguishable when displayed together after a match.
- **Sound and touch.** Give narration, effects and ambience independent controls. Offer mono-friendly cues, captions naming the source and cause, and optional haptics that can be disabled. Keep the underlying reasoning legible when all audio is off. Use [Xbox audio guidance](https://docs.xbox.com/build/game-principles/accessibility/xag-deep-dives/xag-105-audio-accessibility) and [caption guidance](https://docs.xbox.com/build/game-principles/accessibility/xag-deep-dives/xag-104-subtitles-captions).
- **Motion.** Avoid strobing or shake. Reduced motion replaces pan, travel and zoom effects with static paired positions and direction marks. Permit manual stepping through simultaneous motion with a clear “same turn” label. Background waves, rain and end scenes can be disabled independently. No essential information expires with a particle, transition or transient message.
- **Attention.** Keep one active objective, one immediate action and one path to more detail. Introduce each new complication in a rescue where it can be observed separately. Keep turn count distinct from real-world connection windows. The latter never add score.

## Language and cultural reach

Write objectives as short complete phrases with a subject and an observable result. Provide each translator with the actual scene, the consequence, which information is secret and the input context. Distinguish a pad from a touch control and a beat from a deadline. Pay attention to gender, numeral systems, plural forms, names and reading order. Never splice unrelated fragments into a sentence that a translator cannot reorder.

Test long labels, non-Latin scripts, text expansion, line wrapping, right-to-left menus and mixed-direction player names before selecting launch languages. Keep north, east, coordinate references and world rotation consistent for opponents. Mirror the surrounding layout where appropriate. Pair A–E / 1–5 with localized spoken labels such as “Column C, row four.” Check that D2 and 2D do not interchange or reorder punctuation when embedded in a right-to-left scorecard. See [W3C guidance on bidirectional strings](https://www.w3.org/International/articles/strings-and-bidi/).

Treat local date, time zone and end-of-window translation as fairness concerns. Display the deadline with both local date and remaining duration. Recheck it when a clock setting changes. If a competitive rule translation is ambiguous, pause affected entries, review existing results and correct the explanation in all channels. A translated hint must not expose a hidden law.

Represent rescued people through memorable actions and visible goals. A commuter folds a timetable into a paper boat when the station reopens. A captain remembers a promise. Avoid equating fictional fear, poverty, language, disability or cultural behavior with reasoning ability. Test difficult material such as flood disasters with local readers. Offer an abstract route view and skip distressing scenes without changing the problem.

## Living with an unreliable connection

Local play needs no connection or login. For optional online play, offer a data-light profile before downloading decorative media. Present estimated additional download size and a “later” option for optional material. Prioritize board facts, controls, captions, acknowledgments and the last confirmed state. Replace the detailed station, rain, animated replays and optional voices with functional equivalents. No spectator video or large asset download begins automatically on a metered connection. Record data per completed rescue, including reconnects, separately from first installation and optional media.

| Situation | Example player-facing text | Available actions |
|---|---|---|
| No session established | “Connect to start a rescue.” | Retry, adjust data settings, read previously available controls and rules. |
| Move submitted | “Checking south. Last confirmed turn 3.” | Review confirmed facts. Wait before making another commitment. |
| Connection lost while waiting | “South is still unconfirmed. Reconnecting.” | Check status, review the competitive allowance where applicable, seek help. Avoid guessing whether it counted. |
| Move already accepted | “Turn 4 saved. Skiff E5. Sentinel C4.” | Return to the confirmed outcome. No second move or duplicate celebration. |
| Move definitively absent and turn still open | “Turn 3 restored. Select a move.” | Restore the prior selection for inspection only. Require fresh confirmation. |
| Service fault affects fairness | “Series under review. No final result yet.” | Show case reference, next update and support route. Explain a cancellation, correction or new fixture when decided. |
| Restricted or disputed result | “Your published result is on hold.” | Show reason category, appeal route, time limit and accessibility support. No public accusation. |

Do not infer cheating from screen reader use, a long pause, atypical control cadence or network quality. Follow the [published match resolution policy](competition.md#match-resolution-policy) for a disconnected series. A stale view is visibly labeled until the service confirms the current board. Never promise an indefinite pause to one side of a competitive match.

## Release evidence

All thresholds here are proposed design gates. Recruit adults using their own devices and access methods, compensate their time when the research budget permits, and disclose any gaps in representation. Run repeat sessions with disabled players before choosing defaults. A simulator can expose clipping but cannot verify whether someone can reason from the presentation.

| Stage | Exercise | Block further rollout when |
|---|---|---|
| First rescue | Include one-handed, low-vision, blind, deaf or hard-of-hearing, motor-access and cognitive access participants. Ask each to inspect, choose, cancel, commit and identify why the sentinel stopped. Repeat with sound and decorative motion off. | A required action needs help or a single sensory channel, a gesture spends an unintended turn, or an equivalent description leaks the law. |
| Cross-device rehearsal | Switch layouts during selection, enlarge text, navigate by focus alone and replay the wall collision on a narrow screen and a large one. Compare the list of public facts at every turn across views. | A route becomes impossible to enter, a goal is obscured, direction reverses, focus is lost or a cue exposes different evidence. |
| Connected exhibition | Rehearse a network change before confirmation, after acceptance but before receipt, on return from an interruption and during a delayed settlement. Record bytes and time to recover on actual low-cost devices. | A result duplicates, unavailable information appears, recovery misstates what was accepted or participants repeatedly lose due to the window. |
| Language review | Native speakers play equivalent unfamiliar boards with the same intended disclosures. Confirm they can explain a draw, interruption and appeal without translation help. | Translation gives strategic advice, changes the cost or obscures a deadline, sanction or remedy. |
| Ranked eligibility | Compare unintentional actions, help requests, deadline outcomes and inferred-law accuracy across equivalent packs. Counterbalance order. Review attrition and access barriers separately from ability. | Material presentation differences remain unresolved, or samples are too small to support the parity claim. Keep those conditions in exhibitions and improve access. |

Introduce the same review for every new law. In a future world where a captain trusts an outdated message, a player must be able to discover **which message the captain received and when** through every supported presentation. A facial expression alone cannot carry that fact.
