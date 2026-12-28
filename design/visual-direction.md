# A city that remembers your moves

[Home](../README.md) · [Interaction and accessibility rules](experience.md) · [Six opening rescues](first-season.md) · [Playtest plan](../planning/validation.md)

**Visual direction for review.** The first visit should make someone want to touch the water. The tenth should let them reach a fresh decision immediately. The hundredth should show them something in this city that only they could have put there. The [Android prototype](../planning/build.md) implements a subset of this direction. There are no player test results.

## The art decision

**Make the map the home screen.** Imagine a finely made relief model of a railway interchange after dark. Half the station is underwater. A lamp behind a clock throws a line across the harbor. The raised edges of an old ticket hall make the silhouette of a barrier. A pale skiff turns in open water. One copper ring follows it at a different angle. Two lamps on the gate are waiting to light.

When the player restores a line, a carriage glides across the skyline. That same train runs in the distance next time they open the game. Touching it brings back the decisive move from the rescue that restored it. A return visit begins with a memory the player made.

Compare three treatments with the same controls and board. Pick the one that earns both attraction and comprehension.

| Treatment | Why it could win | Weakness | Best use |
|---|---|---|---|
| **Flooded architectural model** | Detailed surfaces, warm interiors and small human acts make the consequence feel tangible | Perspective can hide cells. Busy water can obscure evidence | Proposed default in Discovery. Flatten to north-up play and keep scenery outside movement lanes |
| **Printed transit map** | Bold route geometry, clear at small sizes, easy to understand on a noisy commute | Can look like a planning utility and lose the human stakes | A finished alternative presentation and the first controlled comparison |
| **Orbital instrument** | Predicted trajectories, elegant arcs and a silent dark horizon suit a reasoning sport | Looks generic if covered in glowing panels. Curves may imply real-time flight | Save for a future chapter where orbital timing is itself the decision |

The mature character comes from scale, restraint and believable material. Use chipped enamel signs, brass fasteners, glazed tiles and interrupted reflections. Small details reward a closer look. Avoid a wall of badges, floating shop offers, red dots on every destination, cartoon applause, fake diagnostics and ornamental graphs.

## How someone moves through the game

The player can open an ordinary list of destinations instead of navigating the illustration. On a first launch, enter the small teaching inlet directly after essential connection and access choices. Introduce destinations only when there is a reason to use them.

| Screen or state | Dominant object | Primary action | What changes with repeated play |
|---|---|---|---|
| First arrival | A boat beside two unlit dock lamps and one short line of purpose | **Try a move** | The teaching strip can be skipped or reopened. No recurring title sequence |
| Returning home | The latest restored station, with a visible track to the next available stop | **Resume crossing** if unfinished, otherwise **Choose a route** | Restored lines carry passengers. One clearly labeled new opportunity can appear. No promotional interruption |
| Discovery | Skiff, sentinel, destination shapes and the one obstruction that matters | **Commit north** or another selected direction | The thumb controls stay put. Different conditions change what the player watches |
| Missed rescue | Exact moment a plan diverged, with the unmet destination outlined | **Try from here** when permitted | Experienced players can return to the board immediately. Competitive attempts offer review after clearance |
| Completed rescue | The environment changing because of the decision | **See the turn** alongside next rescue and exit | A first restoration has a longer payoff. Repeat clears use a compact acknowledgment |
| Atlas | A physical transit line drawn from discoveries. Each stop holds one playable observation | **Revisit the idea** | Familiar observations can collapse. A later use of the same idea connects to its earlier use |
| Handoff | A friend's consented route as six marks on a strip of wet paper | **Try their route** | After completion, show which original mark mattered in the new harbor. No unsolicited contact |
| Mirror Series | Two berth lights, three board positions and the same calm play surface | **Review rules** before joining, then **Confirm move** | No rival thinking indicator or mid-match score leak. Hide comparison until the protected window closes |
| Match review | One position with two possible paths and a movable turn marker | **Take over here** in an unranked branch | Focus first on the decisive difference. Offer full replay on demand |
| Profile | A season crest stamped with a route the player chose from an eligible retired rescue | **View record** | Give each season a dated place. Hide an uncertain rank or private identity as policy requires |

**Navigation.** At home keep three stable destinations, Harbor, Atlas and Record. Harbor contains the available routes, including competition when eligible. Atlas collects ideas and replay branches. Record is the player's own history and optional public credentials. Put settings and access controls at a predictable edge. Hide global navigation during a committed turn, keeping pause, connection status and access options reachable. Back closes a detail before leaving a board. On return restore focus to the object that opened it.

## The screen under a thumb

A proposed 360 × 800 logical-unit portrait layout gives the design team a concrete fit check. Reserve device insets first. These measurements are a budget for a reference frame, not a contract for every device.

| Area | Example allocation | Information hierarchy |
|---|---|---|
| Device edges | 48 total | Respect real status, cutout and gesture areas |
| Top bar | 56 | Pause, short station name, confirmed turn or connection problem |
| Objective | 64 | “Dock while the sentinel holds the pad.” Two small labeled shapes show current satisfaction |
| Board region | 360 | 320-square active area, 20-unit margins, five equal 64-unit cells in either direction. Decorative height stays behind the plane |
| Last event | 64 | “Sentinel stopped at the pier.” Tap for the previous beat. Preserve the text for review |
| Action region | 176 | Reachable direction choices, cancellation and confirmation. Named alternatives for every gesture |
| Breathing space | 32 | Flexible space for layout changes |

Use at least 48 × 48 dp touch areas in the Android concept, with separation, following [Android's accessibility guidance](https://developer.android.com/design/ui/mobile/guides/foundations/accessibility). On a narrow or text-enlarged device, remove scenery and title ornament first, then move details to a focusable sheet. Maintain a complete accessible list of legal selection options and an equivalent way to inspect coordinates. Never shrink controls just to preserve a decorative margin. On a wider display put the event trace beside the board. Keep the same evidence and the same north.

### Visual vocabulary

| Token | Role | Contrast on ink / harbor |
|---|---|---|
| Ink #0B1D2A | Solid background behind text and action labels | Base |
| Harbor #164457 | Flat playing surface underneath symbols | Base |
| Porcelain #F7F3E8 | Skiff triangle, essential labels | 15.48 / 9.48 |
| Copper #FF9C62 | Split-ring sentinel, blocked wake | 8.32 / 5.10 |
| Sea glass #77E9CF | Confirmed powered state with a closed circuit shape | 11.72 / 7.18 |
| Mist #B9CADA | Supporting facts and neutral controls | 10.24 / 6.27 |
| Lamp #FFE09B | Human consequence beyond the board and newly restored destinations | 13.40 / 8.20 |

Ratios are calculated against the two flat, fully opaque bases using [WCAG relative luminance](https://www.w3.org/TR/WCAG22/#dfn-relative-luminance). They say nothing about a translucent label over moving water or two light symbols touching. Use solid backing, dark separation, shapes and labels. Test actual compositions in sun, grayscale and reduced contrast. White lettering on a pale mint button is a poor use of this palette. Use dark ink for that label.

Use a readable humanist typeface for directions and outcomes, tabular numerals for turns, and a distinctive railway-sign style for district names. Trial a 16-unit main label, 20-unit objective and a single larger station heading. Keep translations and user scaling authoritative. No score is important enough to cover a legal move.

## Choreograph one turn

These timings are starting hypotheses for testing. They apply to presentation, never to the official clock. An accessibility preference can replace every movement with static states.

1. **Touch.** Show the hollow direction mark on the next available frame. The water parts under the selection, but the boat stays at its last confirmed cell. Cancellation is immediate.
2. **Commit.** Hold a clear pending mark until the service confirms. A slow signal gets a plainly labeled status, never a fake impact or a movement that has to be taken back. Keep the last confirmed turn visible.
3. **Resolve.** Trial 180–260 ms of simultaneous movement after acceptance. The triangle leaves a tapered wake. The ring leaves paired lines. If blocked, the paired lines meet the pier, flatten and disappear while the ring stays fixed. The event line holds the cause. Both moves belong to one beat.
4. **Recognize.** The pad and berth click into their active shapes. A short, optional tactile stop acknowledges the key contact. An unobtrusive sound of a station relay distinguishes actual activation from a mere selection. No endless vibration or loud failure warning.
5. **Pay off.** On first restoration, trial a skippable 1.2-second sequence. Current runs along the cable, lights travel across a platform and the first carriage departs. On repeat play, show the two lit lamps and allow an immediate next choice. Never require waiting out a celebration.
6. **Revisit.** Tap the newly lit lamp to see the responsible turn again. If no clear causal explanation is available, label it “Last turn” and let the player choose another moment. Do not pretend an automated highlight understands their strategy.

Extra detail belongs at the edge of the screen while a player is thinking. During a difficult decision, settle the rain, silence repeated effects and hold the horizon still. Keep optional camera moves on arrival and departure. Aim for smooth frame delivery on the chosen devices, using [Android technical-quality guidance](https://developer.android.com/quality/technical). Degrade reflections and crowds before removing a wake, shape or input acknowledgment.

## What keeps the interface interesting later?

| Moment | What changes | What stays fixed |
|---|---|---|
| First visit | Watch two different responses to one gesture | Orientation, object silhouettes, two destinations |
| First return | The station the player reopened now moves passengers. The player's saved route glints on the gate | Resume action always in the same place. No fake social activity |
| Learning a second law | A second, clearly dated trace appears for a delayed command | Only known observations appear. Selection and commitment mean the same thing |
| First handoff | A friend's permitted route becomes a third pattern, with its own dashed line and name | No change to skiff or sentinel marks. A studio recording is labeled |
| Mastery | Condense repeated explanations. Let the player pin a particular attempt, restore tips or watch an alternative | No hidden changes to the objective, targets, competitive difficulty or controls |
| Later season | A new district has its own material and a behavior that changes the plan | Same movement grammar, accessible palette roles, replay and safe exit |

**Only change the surface when the decision changes.** In a fog district, two dated sight lines matter. In a tide district, a visible water mark predicts the next safe crossing. In the glassback delta, shade tells you where the bridge will migrate. In an orbital chapter, two intercept positions replace the tide mark. Each introduces one useful visual idea. An arbitrary palette shuffle would not achieve this.

### The competitive signature

After clearance, replay two rivals' turns on **one** board. The tracks coincide until the first different action, then separate into solid and dashed paths. Step through the divergence. If the routes later rejoin, show whether either saved an intervention. An earlier difference isn't automatically the cause of victory. A comparison can highlight a verified difference or let the player mark their own. On small screens toggle the two stills and offer an ordered event list.

The optional share record has a recognizable silhouette, a route-shaped cutout, season, edition, evidence status and a live verification link. A route graphic uses only retired, consented material. Before retirement use a neutral edition stamp. Always allow a private result. A newcomer can save a beautiful rescue without needing a public rank.

## What the research supports

- [Andersen and colleagues, CHI 2011](https://grail.cs.washington.edu/projects/game-abtesting/chi2011/chi2011.pdf) tested aesthetic changes in two casual games. Animations improved some play outcomes, while music and sound showed little measurable impact on retention in those games. This supports testing animation that communicates the action. It does not establish a universal return benefit.
- [Kao and colleagues, CHI 2024](https://hcirxiv.org/2024.chi.757/) found that amplifying feedback could reduce motivation and that curiosity predicted voluntary playtime in their experiment. Preserve a question the player wants to test. Compare a precise blocked wake with a more elaborate treatment.
- [Into the Breach developer discussion](https://www.gamedeveloper.com/design/-i-into-the-breach-i-dev-on-ui-design-sacrifice-cool-ideas-for-the-sake-of-clarity-every-time-) illustrates how a legible tactical state can guide what mechanics deserve inclusion. AXIOM should reveal only permitted evidence, with equal information across input modes.
- [Mini Metro's developer retrospective](https://www.gamedeveloper.com/audio/postmortem-dinosaur-polo-club-s-i-mini-metro-i-) is a precedent for making a familiar map the subject of play. Test whether the harbor can support navigation without forcing people to hunt through scenery.
- [Android haptic guidance](https://developer.android.com/develop/ui/views/haptics/haptics-principles) supports restraint and consistent meaning. Test confirmation, blockage and disabled feedback on physical devices. A visual or spoken equivalent is mandatory.

## Test delight independently of puzzle quality

| Stage | Hold constant | Compare and observe | Decision |
|---|---|---|---|
| Five-second first impression | Same board, object positions, objective and crop. Rotate presentation order | Architectural model versus printed transit treatment. Ask what people want to touch, what seems important and what they remember. Record preference *after* their description | If detail attracts attention but hides the pad, reduce foreground detail before commissioning more art |
| One meaningful turn | Matched problems, identical clues, controls and budgets, different exact solutions to avoid memorization | Static paired positions versus restrained causal motion. Ask which object stopped, whether the turn counted and what they would change | Keep motion only if it clarifies or delights without reducing comprehension. Retain the static equivalent |
| Repeated use | Same number of situations, fresh matched packs and equivalent rewards | Persistent station versus static destination list. Track unprompted revisits, mistaken navigation, time to resume, comfort and whether people recall what changed at visits 1, 5 and 10 | Prefer the simpler view if the effect fades and navigation costs remain |
| Competition | Same retired match and result | Static scorecard versus a switchable comparison at the turning point. Ask why one crew won and whether they would try the position | Reject a prettier view if it suggests speed mattered, leaks a solution or misstates verification |
| Wear and fatigue | Include lower-end phones, poor signal, one hand, no sound, enlarged text and motion reduction | Repeat a familiar rescue several times. Observe unwanted touches, skipped celebrations, battery and frame delivery, requests to disable effects and lost focus | Cut mandatory waits, excessive motion and unnecessary assets before dropping any play information |

For the first formative review, invite 12 adults across the [research groups](../planning/validation.md) plus access-focused sessions. An initial direction should allow at least 9 of 12 to identify the craft they control and both goals after the brief view, and at least 8 of 12 to explain the blocked action after observing it. Record aesthetic reactions independently. These are proposed small-group decision rules, not predictions. For return behavior use the larger prospective plan. Include people who stop and separate longer enjoyment from longer confusion.

**Diagnostic rule.** If players love screenshots and leave after one rescue, examine the decision and the outcome. If they understand and enjoy the move but cannot find a second rescue, fix navigation. If experienced players skip every flourish, shorten it. If everyone predicts every route, go back to [strategy variety](generation.md). More visual noise cannot supply a missing decision.
