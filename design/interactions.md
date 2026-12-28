# Interaction atlas

**Design proposal for AXIOM Universe.** Start with one remarkable thing a person can do with a thumb. An enemy copies your steering gesture at a different angle. You can steer it into saving the city. Every expansion below should give the player a comparably specific story.

The atlas is a menu of candidates for the roadmap. Its 16 domains supply material for one shared world. Wake is the starting point. Try a new interaction in **Discovery** first. Reserve a small, stable, tested subset for [Mirror Series](competition.md). Neither the number of domains nor the number of possible combinations is a success measure.

## What the first surprise feels like

Rain beads on a flooded station. A skiff and an uncrewed sentinel float between rooftops. The dock has two unlit symbols, a hull and a pressure pad. A cable runs from the second symbol across the water. A short wake behind the sentinel hints that it can move.

You swipe right. Your skiff turns east, but the sentinel turns south. You steer north and it turns east. Now the concrete pier that blocked your route looks useful. Can it catch the sentinel while you steer home?

When both symbols light, the floodgate rises and the people on the platform board. The important replay moment is the turn when one boat moved and the other stayed put. The player should be able to point to that moment and say, “I used the wall as a brake.”

### A four-turn specimen

This is a review example with a known rule. Give a first-time player a safe demonstration of the relationship before testing efficiency. Columns A–E run west to east, rows 1–5 north to south. Skiff starts C5, sentinel B2, dock E5, pad C4 and the only wall B4. The sentinel rotates each valid skiff input 90° clockwise. A blocked sentinel stays put. A blocked skiff input consumes no turn. Resolve both moves together. A collision or swap ends the attempt before checking the two destinations.

| Row | A | B | C | D | E |
|---|---|---|---|---|---|
| 1 | · | · | · | · | · |
| 2 | · | Sentinel | · | · | · |
| 3 | · | · | · | · | · |
| 4 | · | Wall | Pad | · | · |
| 5 | · | · | Skiff | · | Dock |

| Turn | Committed move | Skiff | Sentinel | What a player can infer |
|---|---|---|---|---|
| 1 | East | D5 | B3 | The two craft respond differently. |
| 2 | North | D4 | C3 | The second observation supports a clockwise turn. |
| 3 | East | E4 | C4 | The sentinel has reached the pad. One move remains. |
| 4 | South | E5 | C4 | The attempted west move hits B4. Both positions now count. |

Two east moves reach the dock, but leave the sentinel at B3. North, east, east, south is also a valid rescue. Accept both four-move solutions. A player who discovered the second path has earned the same result.

**Design consequence.** In unobstructed space a fixed rotation acts on the total displacement. Any detour ending at the same dock gives the same final sentinel position. Path order matters here because the wall cancels a move. Remove B4 and the showcased rescue fails. This simple observation is more useful to a level designer than thousands of random layouts.

## The same four verbs everywhere

| Verb | On a phone | Other inputs and information parity | What the player learns |
|---|---|---|---|
| **Inspect** | Tap the pad, then its cable. Tap a past move to see both wakes. | Focus next object, open details and follow a named link. Offer a coordinate list alongside the spatial view. | Which facts were observed, which are predictions and which remain unknown. |
| **Intervene** | Swipe a direction or tap an adjacent cell. Tap a tool, then its target. | Direction buttons or a selectable action list. No pressure, dexterity or multi-touch bonus. | The action, its cost and any irrevocable commitment. |
| **Advance** | A simple Wake move commits one beat. For linked plans, tap a single confirmation after arranging actions. | One equivalent confirmation. A teammate can signal readiness without voice. | What moved together and what became true afterward. |
| **Replay** | Tap a turn, follow one object, compare before and after. Branch in Discovery. | Step forward or back with captioned causes. Show private discoveries only when the rules permit. | The first consequential difference between two plans. |

Keep **inspect** free for already visible facts. A probe that reveals fresh information is a clearly priced intervention. Never let repeated preview taps, a blocked input, a screen reader description or a reconnect expose hidden state. A turn in a live session has one accepted outcome. If confirmation is uncertain, show the pending move and recover the settled turn before accepting another.

Use a short wake, compass arrow and spoken or written direction for movement. A hollow arrow means a forecast, a solid arrow a resolved move, and a barred arrow a blocked move. Accompany audio with labels and visible source locations. In reduced motion, replace travel and camera movement with two static positions and a connecting arrow. These choices draw on the [Xbox input guidance](https://docs.xbox.com/build/game-principles/accessibility/xag-deep-dives/xag-107-input) and [guidance on captioning important sounds](https://docs.xbox.com/build/game-principles/accessibility/xag-deep-dives/xag-104-subtitles-captions).

### Keep discovery fair

- **Always visible** — The objective, remaining commitments, what counts as failure and which parts of the environment may change.
- **Discoverable** — How a marked object reacts. Give at least one affordable action that would separate the plausible explanations. If an irreversible choice comes first, redesign the opening.
- **Once learned** — Pin observed examples beside the object. Indicate a changed regime with a distinct event and a new observation window. A testable surprise can still obey announced rules.
- **In competition** — Keep disclosure, action budgets and consequence ordering identical within a comparison. Show no opponent solution until both sides are locked. Never evaluate an emotion, accent, motor speed or moral preference as intelligence.

## Sixteen domains in four families

The family names describe what the player sees. The material in each row adds one decision to the same interaction language. A designer can take a single row, combine it with Wake and describe the result without presenting a questionnaire.

### A. Motion, position and timing

| Domain | Player action | Visible consequence | How it changes a familiar decision |
|---|---|---|---|
| Physics | Place a floating boom across a marked current or rotate a deflector. | A drifting object's next landing cell appears when the current is known. A blocked drift leaves a short eddy. | Let the current carry the sentinel sideways while the skiff takes a longer sheltered route. |
| Space | Rotate a folding causeway between two marked banks. | Both ends of the temporary crossing and its orientation illuminate together. | A rotation that shortens the rescue route may disconnect a following convoy. Align the crossing twice. |
| Time | Save one steering instruction in a delay buoy. Release it one beat later. | The buoy displays the queued direction and its countdown. | The current command moves the skiff while an earlier one drives the sentinel. Steer for two different moments. |
| Energy | Divert the last stored charge from a lock to a floodlight. | A pulse follows the selected cable. The light exposes a safe lane and the lock visibly loses power. | Use a temporary view to find a route that avoids the powered lock altogether. |

**A useful limit.** In the first expansion choose either current drift or lag. Stacking both before a player can explain one makes a three-step consequence look like a bug.

### B. Patterns, machines and uncertainty

| Domain | Player action | Visible consequence | How it changes a familiar decision |
|---|---|---|---|
| Mathematics | Set the starting position of two repeating beacons with periods of two and three turns. | Six marked beats show the next overlap. A moving cursor displays the current beat. | Arrange simultaneous passage or alternate two crews through one narrow gate. No arithmetic entry. |
| Logic | Route two pad signals through a switch that opens for exactly one active pad. | Each input lamp and the output gate change visibly on the same beat. | A second rescue craft can accidentally close the gate. Move one off its pad at the right moment. |
| Engineering | Join a rotating winch to a movable counterweight. Choose a short or long tether from fixed lengths. | The weight's range is shown as an arc with two stops. | Use an obstacle as a stop. Let the weight hold the pad so the sentinel can do a second job. |
| Probability | Decide whether to spend one observation on an uncertain tide. | A forecast strip shows which of three possible tide sequences remain and their stated relative chances. | A robust route succeeds on all three. A shorter route is appealing only after a revealing observation. Keep unequal random draws out of rated comparisons. |

**A useful limit.** Show the player the uncertainty the world actually contains. A vague forecast icon with no meaningful decision attached is decoration. A probe whose answer can never change the best route should be removed.

### C. Living systems and commitments

| Domain | Player action | Visible consequence | How it changes a familiar decision |
|---|---|---|---|
| Biology and ecology | Open a passage for a fictional herd of glassbacks that follow shade. | Shade tiles attract the herd. Occupied tiles briefly support floating walkways. | Preserve a shaded refuge until the last evacuee crosses. Sending the whole herd ahead removes the bridge behind it. |
| Economics | Reserve one berth for a supply barge or let two passenger launches share it. | A queue shows waiting time, cargo and the next departure that will be displaced. | A seemingly inefficient empty berth can keep a later convoy moving. |
| Society | Let two districts pool ferries, or establish alternating rights of way. | A public schedule marks who is served and who still waits. | A rule that works at equal demand can starve one district when a route closes. Build a schedule that survives a closure. |
| Philosophy | Choose a public charter before an expedition. One prioritizes total passages, another guarantees every district an early crossing. | The same ending can be viewed against both charters, with people moved and longest wait side by side. | Two rational rescue plans can succeed under different promises. Keep the charter decision outside personal ratings. |

**A useful limit.** Communities have visibly different needs, with no real-world identity assigned to a behavior. Give a named craft and its occupants a place in the outcome. A tiny human detail, such as the night ferry finally bringing the repair team home, makes the queue worth caring about.

### D. Minds, signals and rivals

| Domain | Player action | Visible consequence | How it changes a familiar decision |
|---|---|---|---|
| Information | Place a signal mirror to connect a lookout to an isolated captain. | A dated observation travels through the relay. Both its source and its age remain visible. | Information can be true and stale. Send a fresh route or hold a crossing until the captain sees the closure. |
| Psychology | Show a captain the bridge reopening, or lead a test craft across it. | The captain's route changes only after receiving credible evidence. Inspect the last event they saw. | Distinguish “the captain hasn't seen the bridge” from “the captain thinks the bridge is unsafe.” |
| Emotion | Pair a shaken crew with a familiar escort or offer a quiet berth for one beat. | A crew request and two available responses appear. A fulfilled request changes the next willingness to depart. | Reassuring one crew may occupy the escort another crew was relying on. The fiction explains why. |
| Strategy | Commit openly to a shared canal or privately reserve a backup tow. Both rivals reveal their orders together. | A visible priority token resolves contested passage and changes hands. | Yield a valuable crossing today to claim priority during next turn's known tide. |

**A useful limit.** Agents must reveal enough evidence to distinguish their reasons. Don't ask players to diagnose facial expressions. A [review of emotion inference from faces](https://pmc.ncbi.nlm.nih.gov/articles/PMC6640856/) documents substantial contextual variation. Here emotions belong to fictional crews with authored behavior. No camera, voice analysis, personality assessment or inference about the human player is needed.

## Beyond the original sixteen

These are optional directions to pursue when a playtest exposes a missing experience. Changing the art from water to space deserves no credit for variety unless a new action changes the solution.

| Direction | A distinct moment worth testing | Cheap way to disprove the idea |
|---|---|---|
| Acoustics | Ring a buoy once. A reflected pulse shows a second, hidden chamber behind a wall. Feel the return as an optional vibration or inspect a timed trace. | Mute the device. If the trace cannot support the same decision, rework the cue. |
| Cartography | Overlay two incomplete maps. A landmark that has moved identifies which map predates the flood. | If lining up two corners solves every map, make the choice about the time of observation. |
| Material fatigue | Route light craft over a bridge to preserve its final heavy crossing for a ferry. | Remove wear. If the same convoy order always works, drop the meter. |
| Astronomy | Shift the launch point of a free-floating cargo pod to catch a rotating station's next pass. | Preview two future station positions. If intercepting still depends on reflexes, switch to a turn-based launch window. |
| Communication and language | Two crews share only three signal flags. Agree on a limited vocabulary, then swap roles halfway through a rescue. | If one expert can send a complete solution while the other taps confirm, redistribute decisions. |
| Archaeology | Use the silt marks on a gate and the age of two wrecks to reconstruct a historic surge. Reopen the safer of two routes. | Reverse the age evidence. If the preferred route stays the same, the clues provide atmosphere alone. |
| Architecture | Build a shelter that also shapes where a crowd can see the rescue beacon. | Make the shelter transparent. If visibility never changes a route, remove that interaction. |
| Choreography | Conduct several ferries with one repeating signal. Each picks up the sequence at a different beat. | Remove the offset. If players make the same timing decisions, the performance needs a different constraint. |
| Governance | Give one district the power to release another's reserved berth when it has been empty for two turns. | Test silence, absence and disagreement. If a single absent player can deadlock the city, keep the idea in the lab. |
| Repair and reuse | Dismantle the bridge after crossing to make two braces for the next district. Later, a returning ferry needs a way back. | Show the return commitment before the dismantling. If saving everything is always best, reduce the spare parts. |

## Five playable stories to design toward

Each proposed brief specifies a situation, a decision with a cost, a way to recover and a replay worth sharing. Times are targets for the first successful attempt.

### 1. The bell under the station · solo Discovery · 2–4 minutes

**Promise.** You can hear a room before you can see it.

- **Setup.** A skiff, a familiar clockwise sentinel, a visible gate and two obscured passages. One free sonar pulse has already returned after two beats. A diagram shows that equal distances give equal delays.
- **Decision.** Spend the one spare pulse from the original station or move to a side buoy before sounding it. From the station both chambers have equal distances. From the side their distances differ.
- **Payoff.** The returning pulse locates a hollow wall. Use it as the brake that makes the sentinel reach the pad. The gate opens and a second, unexpectedly large space lights up.
- **Failure and recovery.** A wasted pulse leaves a longer, visible service lane. The player can finish and later try the shortcut. Replay overlays the two possible echo paths at the decision point.
- **Check.** A player who never hears the sound can still identify the useful observation. If the nearest passage wins every time, vary which wall is hollow.

### 2. Nobody at the helm · asynchronous pair · 3–6 minutes per handoff

**Promise.** Your friend's earlier steering becomes the crew you need now.

- **Setup.** The first player pilots a tug through a gate. The route is preserved as six public direction marks. The second player sees the marks and the effect of the tide on the abandoned tug.
- **Decision.** Choose where to place one spare pontoon before that sequence repeats. It can interrupt the tug at one point and divert it onto a pad, or carry a passenger around the bottleneck.
- **Payoff.** A rescue that appeared to require two people online at once succeeds through a six-turn gesture left by a friend. Send back the turning point with a preset reaction.
- **Failure and recovery.** Validate the handoff before offering it. A sequence with no feasible completion becomes a private practice clip. On invitation expiry, either person can finish with an explicitly credited house route. That route stays out of human team records.
- **Check.** Try a guest who has only a tap list and no sound. The contributor must be able to explain how their action affected the other person's route. Obtain permission before showing a replay outside the pair.

### 3. The captain who turned back · expedition · 5–8 minutes

**Promise.** You repaired a bridge. The captain still believes it is gone.

- **Setup.** Two captains want to reach the same platform. One witnessed the collapse, the other saw the repair. Only one has a direct line to the harbor master. The tide will cut the old ferry route in three turns.
- **Decision.** Spend one turn reconnecting a relay, use a scarce scout to demonstrate safe passage, or keep the first captain on the old route and give that boat priority.
- **Payoff.** Tap the captain's view and the repaired bridge disappears from their map. The surprise is recognizing the difference between the player's knowledge and the crew's.
- **Failure and recovery.** The delayed crew can shelter overnight, changing tomorrow's departure order. Replay compares the last received report with the public bridge repair. An unearned permanent loss would discourage experimentation.
- **Check.** Reverse which captain witnessed the repair while preserving names and portraits. An effective solution should follow evidence. If players consistently choose by appearance, revise the presentation.

### 4. A bridge that walks away · shared expedition · 8–12 minutes

**Promise.** A bridge is alive, and both ends of it have somewhere to go.

- **Setup.** Glassbacks drift toward shade and support walkways. A floating canopy can be towed once per beat. The city needs both the market and the clinic served before dusk. Show the demands and the chosen service charter up front.
- **Decision.** One player can move shade while another allocates ferry berths. Holding the crossing serves passengers now. Moving it early gives a returning maintenance crew enough time to repair the second pier.
- **Payoff.** The herd the players protected in a prior district forms the last span. An alternative route uses a partly disassembled scaffold, saving the glassbacks for another crossing.
- **Failure and recovery.** When a partner leaves, hold their uncommitted decision for the published handoff window. Offer a jointly approved default or an unranked continuation. The partner can review the consequence later. Never spend their resources silently.
- **Check.** Compare both roles' useful decisions. If the ferry player always waits for the shade player, give the ferry player a route decision that changes which shade sites can be reached.

### 5. The empty berth · rival captains · 4–6 minutes

**Promise.** The move that wins a race might be letting the other captain through.

- **Setup.** A central canal fits one ferry per turn. The bypass takes two turns. A priority flag settles simultaneous claims. Whoever uses the canal gives priority to the other captain. Each boat has a clearly visible delivery window. A published tide closes the bypass for departures on turn three.
- **Decision.** Commit secretly to canal, bypass or hold. If both claim the canal, the captain without priority waits and gains priority for the next turn. A captain who takes the bypass on turn one can be ready for the next shipment when the tide changes on turn three.
- **Payoff.** One team voluntarily yields a crossing to reserve priority for the tide. A slower opponent can foresee this and hold too. The revealed orders explain both decisions.
- **Failure and recovery.** Resolve missing commitments by the announced live match policy. Never reveal an opponent's order to an uncommitted reconnecting player. Offer an unranked side swap after the match.
- **Check.** Test “always claim canal,” “always yield” and “always wait for the flag” against varied schedules. Remove domination by a fixed policy before any competitive trial. Unequal seats require paired side swaps or another demonstrated fairness control.

## Ways a world can entertain without adding another law

- **The crowd remembers.** A rescue returns the night ferry to a district. In a later expedition the same ferry sounds its horn when it sees the player. Keep this continuity in expeditions. Permanent advantages do not travel to ranked play.
- **The embarrassing save.** A partner's mistimed turn accidentally parks the tug on the correct pad. The post-match view offers a short clip containing just the mistaken turn and the resulting save. Both people approve public sharing.
- **The elegant rescue.** After completion, give two simultaneous views of routes with different successes, such as fewer steps and fewer displaced passengers. Let the player pin a favorite. Avoid naming one universal optimum when the objectives disagree.
- **The mystery the community can solve.** During a public Discovery event, different districts receive different observations of the same tide. People contribute validated observations to a shared map. A late entrant can reconstruct the discovery from the record. No mandatory chat or login streak.
- **The world turned inside out.** Invite a returning player to steer the sentinel while the skiff follows its old recorded commands. Try the role reversal before investing in more scenery.
- **The quiet ending.** The city settles. The player can walk through the last three decisive moments or leave immediately. The session is complete even if they never tap another button.

## Choosing combinations that deserve to ship

A new interaction needs evidence of a different decision. Every designer should be able to describe the two plans a player might reasonably consider, what information distinguishes them, and a change of circumstances that reverses the preference. Three research precedents inform this policy.

1. [Nintendo's developer interview](https://www.nintendo.com/my/interview/totk/04.html) describes how changing a player's abilities creates new uses for a familiar world. It also describes substantial work adjusting combinations. Begin with a shortlist of specific pairings and account for every extra interaction.
2. [Mobius Digital's exploration design notes](https://www.mobiusdigitalgames.com/news/the-intentionality-of-wandering) describe adding visible clues to make route choices intentional. The harbor should show where a cable, report or pulse might lead before a player commits.
3. A [CHI experiment on feedback and curiosity](https://nickballou.com/publication/2024-kao-et-al-juicy/) found that greater feedback intensity could reduce motivation in its tested game. Give a meaningful cause a distinctive response. Test whether people can see *why* a rescue worked before adding more spectacle.

The following tests are design proposals. They should be run without coaching, with real players across input methods. Scripted reviews can flag a bad pairing but cannot certify enjoyment.

| Test | What to do | A result that should stop expansion |
|---|---|---|
| Removal | Try the same decision with the new object absent or inert. | The same action works for the same reason across the sample. |
| Reversal | Change just one condition, keeping the rest of the scene familiar. | A rote action wins across both versions or the change is impossible to perceive. |
| Fair discovery | List plausible rules after the opening evidence. Trace how a player could distinguish them before an irreversible outcome. | Two credible explanations require opposite commitments with no affordable way to tell them apart. |
| Transfer | Teach a wall brake, then offer a boom, gate or counterweight with the same stopping property. | Players hunt for the original icon and cannot infer the underlying property. |
| Attention | Compare the skiff-only board, the added mechanic and the full combination on a narrow screen. | Players repeatedly miss a decisive change behind a panel, animation or another object. |
| Regret | Revisit the first costly decision after a loss. Allow another plan in Discovery. | The recap cannot show what was knowable at that turn or how a different legal plan changes the outcome. |
| Live continuity | Interrupt just before confirmation, after commitment and during reveal. Rejoin with a different supported input. | A turn duplicates, a teammate's hidden choice leaks, or the returning player cannot identify the next decision. |
| Replay desire | Offer an equivalent fresh board, a different domain and an easy exit after the first success. Observe unprompted choices and ask why afterward. | Novelty disappears once the one trick is known. Treat the combination as a short lesson until a deeper use emerges. |

### Sequence the experiments

**First** test the wall brake and an alternative path. **Next** choose one of current, delayed steering or echo information. **Then** compare the winning combination with a friend handoff using the same board. Give the first shared expedition one visible promise from an earlier district. Add subjective social systems only after players can routinely distinguish a physical event, an observation of that event and an agent's response.

Review decisions by evidence. A concept can remain a memorable Discovery curiosity even if it is unsuitable for ranking, repeated play or the smallest supported screen. Retire confusing pairings and keep the underlying objects available for better combinations.

Two design references inform those boundaries. [Subset Games explains how visible attack intentions support planning](https://subsetgames.com/itb.html), and [Steel Crate Games describes communication as the heart of asymmetric play](https://www.gdcvault.com/play/1023471/Designing-Asymmetric-Gameplay-For-Keep). For AXIOM, the working hypothesis is that a visible consequence and an incomplete, useful piece of knowledge can make an ordinary direction input feel worth discussing.
