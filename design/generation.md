# How a familiar world keeps surprising the player

**Decision.** Build a small catalog of situations worth playing twice, then automate the search for more situations like them. Ask one question about every generated board before publishing it. **What choice will a returning player have to reconsider?**

This is a design proposal for live play. The worked routes below were reasoned through by hand. They illustrate a design, with no claims about actual player enjoyment or retention. The [interaction atlas](interactions.md) defines Wake's controls. The [competition plan](competition.md) governs official results.

## 1. The replay promise

Someone who played at breakfast should recognize the controls at lunch, have a theory worth trying and occasionally discover that a hard-earned trick has a second use. If the player simply applies yesterday's solution to a larger field, label it practice. If every rule changes at once, yesterday's learning loses its value. Most returns should sit between those extremes.

| The player comes back for… | What stays familiar | What earns a different decision | How to tell it worked |
|---|---|---|---|
| Mastery | Same rescue, same controls | A second passenger along a longer route | They deliberately revisit and trade speed for a rescue |
| Surprise | Same wall, same motion law | Its useful side changes after a flood | They inspect that wall before committing |
| Recognition | A route they made | A later crew inherits the route as a moving constraint | They recognize their own choice in another situation |
| Rivalry | Common board and conditions | A rival wins with an unfamiliar approach | They try the rival's idea in a fresh setting |
| Collaboration | Shared objective | Each sees a different part of the evidence | One player's signal changes the other's plan |
| Authorship | Known rules | A player changes one condition to overturn a friend's best move | Someone plays the original and the revision |
| Relief | A previously daunting trick | A short, forgiving use of that trick | They can see that mastery has made something easier |

**One grammar.** Inspect a system, intervene, advance time, replay the consequence. In Wake, swiping to move the skiff both intervenes and advances the world. A player should never need to pass a written quiz to establish that they understood a rule. Success on a new situation is more persuasive.

## 2. A board that earns its place

### Wake • The second passenger

A flooded block has five columns A–E from west to east and rows 1–5 from north to south. Start the skiff at A5 and dock it at C2. The sentinel starts at B3 and must finish on pressure pad D5 at the same instant. D3 is solid. The sentinel turns each skiff command clockwise by 90 degrees. Both move simultaneously. A wall or boundary holds the sentinel in place. An invalid skiff move consumes no turn. Sharing a final cell or exchanging positions ends an attempt. Use seven accepted moves for this example. Show the response law for this lesson.

| | A | B | C | D | E |
|---|---|---|---|---|---|
| **1** | · | · | · | · | · |
| **2** | · | · | Dock | · | · |
| **3** | · | Sentinel | · | Wall | · |
| **4** | · | Optional passenger | · | · | · |
| **5** | Skiff | · | · | Pad | · |

**The surprise.** On the second north swipe the sentinel presses against D3. The skiff keeps moving. That single missed step makes the two destinations align. An obstruction becomes a tool.

| Route | Accepted skiff swipes | Skiff after each swipe | Sentinel after each swipe | Consequence |
|---|---|---|---|---|
| Interior wall | N N E N E | A4 A3 B3 B2 C2 | C3 C3 C4 D4 D5 | Dock in five |
| Reordered ending | N N E E N | A4 A3 B3 C3 C2 | C3 C3 C4 C5 D5 | Same tactic, same cost |
| Tempting shortcut | N E N N E | A4 B4 B3 B2 C2 | C3 C4 D4 E4 E5 | Arrive with the pad empty |
| Outer boundary | N E N N N S E | A4 B4 B3 B2 B1 B2 C2 | C3 C4 D4 E4 E4 D4 D5 | Collect the passenger at B4 and dock in seven |

### What the routes prove

- Five moves is a lower bound. The skiff must go north three times and east twice. Of the ten possible shortest orders, four start east and collide at B4. Of the six starting north, three continue east and overshoot to E5. Three consecutive north swipes stall twice, leaving the sentinel at C5 after the two east swipes. The two listed five-move wins remain.
- **Two winning strings give only one fastest tactic.** Both rely on the same pause at D3. Rewarding hundreds of cosmetic reorderings would overstate variety.
- Removing D3 eliminates both five-move wins. No other shortest order makes the sentinel miss its extra eastward step. The seven-move boundary route still works. This is a direct check that the wall matters to the fastest plan.
- Every five-move visit to B4 either starts east or begins north then east. Neither can win. A six-move dock is impossible because every valid step changes the square's parity. The seven-move trace therefore proves the minimum for this optional rescue. Two more swipes buy something visible.
- Both successful approaches share a higher-level principle, making the sentinel lose one eastward step. Treat the second as **a transfer of the same insight to a new obstacle**. It is useful variation within one family. A session of twelve such boards risks feeling repetitive.

### Turn one board into three different experiences

1. **Discovery.** Dock successfully. On the first blocked response, show a brief directional streak ending against the wall. Replay it at the player's pace. No text explanation is needed initially.
2. **Expedition.** Offer the passenger on B4 before departure and show where they will help in the next harbor. The five-swipe crew gets an earlier departure. The seven-swipe crew gains a lookout. Both can finish the expedition. Show one concrete consequence on the next board, such as one free inspection of the tide gate. Keep the earlier arrival useful as well, such as one extra turn before the tide rises.
3. **After the contest.** Show the two routes together at the first point where their plans diverge. Allow players to take control just before the turn they would change. Keep these branches outside any official result.

Only the first board is required to check the basic interaction. Carrying a passenger between harbors, route comparison and branching are later design proposals. Keep the competitive objective explicit and locked. Optional story rewards must never secretly influence a score.

## 3. Hidden rules must leave evidence

An omniscient solver can win a board that forces a real person to guess. Treat those as separate tests.

**A fair first observation.** On the board above, make a north swipe from A5. The skiff reaches A4. If the sentinel at B3 copies the command it reaches B2. Clockwise takes it to C3, reverse to B4, counterclockwise to A3. All four results are distinct and safe for that step. A quiet visual trail can communicate the evidence.

This establishes one diagnostic observation. It does **not** establish that the four response laws all admit a successful continuation to the same dock and pad. The worked lesson uses clockwise only. Before hiding a rule in a real challenge, check these conditions.

| Check | Pass condition | If it fails |
|---|---|---|
| Possibilities | The player can recognize the permitted family of behaviors from earlier play, a preview or visible cues | Teach one behavior in a short example first |
| Information | Before an irreversible decision there is a legal observation that separates possibilities that demand different choices | Add a safe preview, an inspection or a reset |
| Continuation | For each possible observation, a winning continuation remains within the advertised turn and resource budget | Allow a refundable rehearsal or remove that case |
| Necessity | A fixed uninformed policy cannot routinely clear the family on the first attempt if the lesson promises discovery | Rework the target or label this a practice board |
| Legibility | The same result is perceptible without sound, precise color discrimination or seeing a very brief animation | Add stationary direction markers and a step-by-step history |
| Stability | A change in the response law has a perceivable cause, boundary and effective turn | Announce the transition or retain the old law |

A stricter review starts with all worlds that match the player's current evidence. At each step, check whether a player can choose an action using **only what is visible**, then choose again after observing the result. If two still-indistinguishable worlds require conflicting irreversible actions now, the board fails. If one robust plan works in both, exact identification can remain optional. Apply the check to combinations such as fog plus lag, where a stationary sentinel might be blocked, delayed or motionless for an entirely different reason.

For deliberate risk in an unranked voyage, offer an explicit gamble alongside a viable cautious plan. Show the stakes. Never call a lucky guess demonstrated mastery.

The [CHI experiment on game feedback and curiosity](https://hcirxiv.org/2024.chi.757/) is a reason to test whether players can connect an action to an uncertain outcome. Its results come from a different game. They give no guarantee that louder effects, more mystery or another hidden rule will make Wake enjoyable.

## 4. How to produce a supply of good situations

### Start with design intent

A designer writes a short brief that a reviewer can challenge. Here is how the second passenger board would be described before generation.

| Brief field | Example |
|---|---|
| Intended change of mind | A boundary can substitute for an interior obstacle |
| Known facts | Clockwise response, simultaneous movement, one cell per accepted swipe |
| Revealed objective | Skiff on dock and sentinel on pad together |
| Optional ambition | Rescue one passenger without exceeding seven swipes |
| Cheap but valid plan | Use the interior obstruction |
| More demanding plan | Detour for the passenger and recover alignment at the edge |
| Tempting failure | Dock while the sentinel overshoots |
| Decisive feedback | Both tracks remain visible with the missed step marked |
| Reject if | The passenger lies on every fastest route, or the pad can be ignored |

[Intentional Computational Level Design](https://akhalifa.com/documents/intentional_level_design.pdf) describes generating small playable scenes with a target mechanic in mind. AXIOM can borrow that design question without adopting any particular generation method.

### Build outward from the interesting moment

1. Decide what decision should occur. For Wake, two units need different amounts of eastward progress.
2. Find legal simultaneous finishes. Choose a starting situation from which one such finish needs the intended maneuver. Whenever motion can stop at an obstacle, several earlier states may lead to the same later state. Check all candidate paths forward before accepting them.
3. Identify the first point where a player could recognize the maneuver. Give them enough room to act on it.
4. Place an optional benefit along a **different** viable approach. Show what is sacrificed and what is gained. Do not add secondary tasks simply to lengthen a route.
5. Look deliberately for a simpler solution, an unintended shortcut and a route through the wrong mechanic. A clever alternate route can become a featured discovery. Reject a shortcut that makes the promised decision irrelevant.
6. Strip unnecessary elements. Remove a wall, special rule, alert or resource in turn. If its removal changes neither a plausible decision nor the player's understanding, cut it from the lesson.
7. Test the view available to the player, interruptions, replay and scoring. Save the explanatory examples, including the best failure.
8. Compare the result with already approved situations before letting it reach a person. A repetitive but well-constructed variant belongs in a practice reserve.

### Keep a catalog across different experiences

Count what the generator tends to produce and where it produces nothing. [Smith and Whitehead's expressive range analysis](https://www.pcgworkshop.com/archive/smith2010analyzing.pdf) examines the distribution of generated content. [Gravina and colleagues on quality diversity](https://arxiv.org/abs/1907.04053) describe searching for good examples across different behaviors. For AXIOM, a small table of reviewed examples is enough to start.

| Primary decision | Short and forgiving | Commitment with a cost | Multi-stage consequence |
|---|---|---|---|
| Align two actions | Learn to stall one unit | Carry passenger or leave early | Save a turn for the next harbor |
| Distinguish causes | See one safe probe | Spend a charge on observation | Teach another crew through a signal |
| Turn a threat into a tool | Let a pursuer press a switch | Decide how long to keep it close | Inherit the displaced patrol later |
| Protect a future option | Keep one passage open | Take a slower reversible route | Reopen a route after a tide shift |
| Coordinate incomplete views | Mark the turn of a gate | Use one shared message | Decide which knowledge to pass forward |

Each cell represents a brief for a possible future level. A blank cell can be a valuable next authoring task. Every addition has to compete for a place in its own cell. Avoid using a single weighted quality score to override fairness, readability or correctness failures.

## 5. Test whether a different strategy really exists

Filter in several passes. Record the strongest evidence for each label.

| Comparison | What counts as a repeat | What the reviewer checks |
|---|---|---|
| Geometry | Rotating or mirroring a board leaves every choice equivalent | Transform direction-dependent laws and handedness too. A reflection can turn clockwise into counterclockwise |
| Sequence | Small changes in swipe order preserve the decisive interaction | Group harmless reorderings and redundant loops |
| Causal role | A different-looking object still supplies the same lost step at the same point | Remove or move it and see whether the previous plan breaks |
| Decision | Every competent player can take the same opening, spend the same resource and make the same commitment | Compare outcomes when the familiar opening is forced |
| Consequence | Several routes exist, but one wins on all advertised objectives | Retain alternatives that meaningfully improve some outcome at a visible cost |
| Experience | Players say “same trick again” despite different underlying states | Treat the discrepancy as a flaw in the labels and update the catalog |

[Research on trajectory-based level metrics](https://arxiv.org/abs/2201.10334) compares agent action sequences and discusses the difficulty of generalizing across domains. A route comparison is our first screen. The passenger example shows why two distinct sequences can express one strategy.

For small boards examine every feasible shortest plan and a bounded set of near-optimal ones. Include slower routes if they can improve a second advertised outcome. For larger scenarios, explicitly record “found two viable approaches” whenever the search was incomplete. Avoid inferring that only two exist.

**Test the old habit directly.** Give a candidate to a policy that always chases the dock, one that tries the previously successful maneuver first, one that protects every passenger and one that pays for information whenever possible. If the old winning policy still dominates, that candidate may be ideal consolidation. When the familiar approach fails, ask whether the player could have seen why. An arbitrary trap is a poor substitute for novelty.

### Try three mutations before adding another mechanic

- **Move the benefit.** Relocate the passenger to reward a different valid approach. Confirm that the new choice has an actual cost.
- **Change who inherits the consequence.** The last safe passage used by one crew becomes a protected route for the next crew. Give the recipient an opt-out and a fair default.
- **Reverse the objective.** After safely delivering a sentinel to the pad, ask the crew to get the skiff home while keeping that pad clear. Recheck every collision and legibility assumption. If the same opening and commitment still win, revise the objective again.

## 6. Verification depends on the kind of world

| Content type | Evidence needed before live exposure | Limits on the claim |
|---|---|---|
| Small, deterministic board | Reproducible winning trace, checks for legal movement and end conditions, bounded search if promising a precise record | A trace proves one win. A shortest record also needs a lower bound or complete search below it |
| Hidden information | All of the above, plus an observation-based policy and a check for unavoidable blind commitments | Per-world solutions with privileged knowledge are insufficient |
| Branching expedition | Successful continuations for every offered loadout and required branch, or a visible escape route with disclosed consequences | A solvable individual room can still strand a player with the wrong inventory |
| Random or agent-driven scenario | Named behavior range, reproducible conditions, extreme cases, multiple approaches, recovery checks and observed distributions across many runs | Never promise perfect fairness based on a few successful trials |
| Competitive simultaneous scenario | Equal rules and information, mirrored-role checks where needed, independent review of ties and first-move advantage, history of untampered scoring conditions | Equal maps alone do not establish balanced positions |
| Community remix | Author's trace, independent checks, attribution, accessibility and moderation review. Require a separate qualification decision before official competition | Community popularity alone cannot promote a board to ranked play |
| Open simulation or long-lived shared world | Recoverable checkpoints, safeguards against permanent lockout and destructive cascades, clear boundaries around persistent changes | A sandbox may support experimentation without claiming every state can be won |

For the initial tiny boards, the strictest affordable evidence is worthwhile because the game makes a crisp promise. As systems grow, loosen the promise before stretching the evidence. An uncertain fictional city can be an excellent collaborative event while remaining unsuitable for a comparable skill rating.

### What stays with every published challenge

Keep the intended choice, rule and content editions, starting conditions, objectives and tie rules, permitted aids, known winning traces, common failure traces, validation scope, accessibility review, known limitations and the person responsible for release. Preserve which parts of a result may be reproduced after a rules change. A seed alone does not preserve an old interpretation of collisions or timing.

## 7. Pace the next ten minutes

The same generator can make either a satisfying arc or a long succession of exams. Start by testing this small unranked sequence. Allow a clean exit after any harbor.

| Beat | What appears | Purpose |
|---|---|---|
| Recognition | A quick use of yesterday's trick | Return without relearning the controls |
| Complication | The familiar maneuver loses one passenger | Introduce a cost worth thinking about |
| Choice | Pick a lookout or an early departure | Express a preference and preview its consequence |
| Surprise | The obstruction vanished but the eastern edge still works | Transfer the old insight |
| Release | Watch the rescue, inspect the two tracks or stop | Show what the player made happen |
| Optional return | A friend took an unfamiliar route on the same objective | Invite a voluntary rematch |

[Valve's discussion of dramatic pacing](https://cdn.cloudflare.steamstatic.com/apps/valve/2009/ai_systems_of_l4d_mike_booth.pdf#page=81) illustrates alternating pressure and recovery. [A study spanning three game datasets](https://pubmed.ncbi.nlm.nih.gov/41034230/) found preferences for intermediate challenge alongside effects of expectations and success. Neither establishes an ideal session length or win rate here. Test arcs against a simpler fixed playlist.

For a longer voyage, link two or three such arcs through **one** persistent consequence at first. Let the player see the inherited effect and its expiry. A chain of invisible modifiers will quickly make a fair loss feel arbitrary. Do not spend a new rule every room. Let one rule become familiar, demand a different use, then bring it back after another idea.

### Personalization boundaries

| Surface | Permitted changes | Keep fixed |
|---|---|---|
| Discovery and unranked expeditions | Offer a lighter route, an unfamiliar cause, a practice repeat or a chosen level of guidance between attempts | Causality, shown goals and rewards stay fixed after departure |
| Shared daily challenge | Optional preparation and post-play review outside the official attempt | Starting state, allowed inputs, rule edition, turn budget and published scoring conditions within the comparison group |
| Rated Mirror Series | Select an eligible common set before play under the competition policy | Identical sealed set of three boards for the paired sides. No hidden counterplay chosen from a player's history |
| Creator or experimental branch | Opt-in previews, alternate laws and collaborative revisions | Visible experimental status and separation from official standings |

Start with simple player-directed choices such as “practice this”, “surprise me” and “short rescue”. Remember recent tactical families and chosen challenges only as necessary. Offer a reset. Avoid inferring a personality or emotional state from a pause, a loss or a device disconnection.

## 8. Four sources of entertainment after the catalog feels familiar

**The same harbor across generations.** Return to a place that visibly preserves one action taken in an earlier voyage. A parked sentinel now holds open a route for a later crew. Let players inspect the exact historical move. If history is unavailable, use an authored starting state openly labeled as such. Keep this separate from competitive starts.

**A route exchange.** After both crews finish a retired unranked board, each gets the other's first two moves and must finish differently. Let them send the completed route back. The creative goal is to rescue an idea from an apparently bad opening. Validate at least one continuation before making the offer. Declining should have no cost.

**A public assumption overturned.** Publish an archive of retired boards where the accepted fastest tactic looked inevitable. A community submission that demonstrates a different verified route can earn a credited exhibit. Distinguish a genuinely new plan from a shorter sequence using the same trick. Avoid requiring live organizers until enough submissions exist.

**A season built around one exception.** Announce a new tide law in an exhibition. First let crews explore its visible effects, then show its interaction with an old tactic, then invite a one-change remix. Close with a curated replay of the approaches players found. Retire the experiment if people only experience it as a slower version of the old board. Preserve the previous season's records under their original rules.

These can begin asynchronously. A single player should always be able to start an approved rescue even when no other crew is currently present on the live service.

## 9. Operating the catalog without a content treadmill

At launch, publish from a reviewed reserve. Limit how often the world promises a fresh official event to the rate at which review can keep up. Save novelty for meaningful occasions. A visibly returning classic is preferable to calling an untested board a fresh competitive challenge.

| Responsibility | Routine | When something goes wrong |
|---|---|---|
| Situation designer | Write the intended decision and one example where the old habit fails fairly | Simplify if the failure requires a hidden exception |
| Verification reviewer | Reproduce the result, challenge the winning method and test recovery from interruption | Hold a defective candidate. Keep explanatory evidence |
| Curator | Compare upcoming selections against the recent catalog and pick contrasts | Substitute an approved alternative before disclosure |
| Competitive steward | Confirm sealed conditions, tie rules, retirement date and appeals route | Freeze affected results for review. Never replace a board mid-match for one side |
| Community reviewer | Check authorship, remix credit, reports and public labels | Remove from recommendations while preserving the review trail |
| Experience researcher | Compare predicted strategies to actual observed reasoning | Change the classification if different boards feel identical |

One person may cover several responsibilities in private trials. Public competition needs an independent path for consequential disputes.

**Capacity example.** A daily public board with a two-week reserve needs 14 approved boards before launch and at least seven replacements per week thereafter. If only one in four candidates survives review, that means examining roughly 28 candidates per week, before adding rated sets or events. These numbers illustrate the arithmetic. Measure real review effort before promising that cadence. If capacity is lower, run a weekly focus and a rotating archive.

**Recovery.** When a solution contradicts a published claim, preserve the original conditions, reproduce it, determine who is affected and pause official comparisons if necessary. A legitimate shortcut is often an achievement. Correct the claim and credit the discovery with permission. A divergence between clients, a missing cue for one accessibility setting or an impossible branch needs a separate incident review. Publish the disposition and keep a regression example.

## 10. Evidence that earns the next investment

Use these proposed tests to decide which work to fund next. Agree on acceptable outcomes before recruiting players.

| Question | Smallest useful test | Evidence to keep | Decision |
|---|---|---|---|
| Is the interaction legible? | Show a few authored boards to returning and first-time players separately | First action, first purposeful wall use, what they thought caused the stop after playing | If they attribute movement to chance, improve cues before adding laws |
| Does the generator preserve intent? | Mix authored and generated boards under neutral labels, with the same rule and comparable budgets | Whether people notice the planned choice, where they get stuck, whether a shortcut bypasses it | Keep automated output in practice if it routinely misses the decision |
| Can players transfer learning? | Offer a structurally new board using an earlier idea after an unrelated activity | Unassisted transfer and whether the old immediate action ceases to work | A player repeating the same swipe sequence has shown recall. Test again with a different solution |
| Is the second route valued? | Offer the optional rescue after a fast finish, with no additional rank | Voluntary return, changed plan, understanding of what was gained | Remove the detour if people see only extra chores |
| Does sequencing help? | Assign consenting groups to a varied sequence or a fixed one using the same board pool, comparable opportunities and the same rewards | Active return across multiple visits, repeated-strategy complaints, skips and enjoyment | Prefer the simpler sequence unless a meaningful benefit survives repeated exposure |
| Can the catalog sustain play? | Review session 1, 5, 10 and 20 if reached. Include people who leave early in the report | First point of boredom, repeated tactics, return reasons and unused families | Add one new rule only when recombining existing ones stops yielding new choices |
| Is competition defensible? | Rehearse a sealed series, a disputed final move, a reconnect and a retired-board replay | Same judgments under the same conditions, detectable rule differences, equitable recourse | Hold rated exposure if any material discrepancy remains |

### Useful measurements

- **Strategy reuse.** Among a player's recent completed boards with classifiable traces, what fraction repeats the same decisive maneuver as one of their previous three? Report unclassified, skipped and failed boards separately. A high value is fine in explicit practice.
- **Mechanic relevance.** Among levels meant to require an interaction, how many lose all winning routes within the stated budget when the interaction is removed? Count only fully checked instances as proven. Track inconclusive searches separately.
- **Alternative value.** Among players who see a viable optional route, how many voluntarily attempt it, and how often do they change their actual approach? A forced retry cannot count as voluntary replay.
- **Calibration of labels.** Compare reviewer and player accounts of the same moment. A casual player's “same again” is evidence about perceived variety even when the simulator calls the routes different.
- **Supply health.** Compare approved boards per reviewer hour, reserve by family, number of revisions after release and time spent investigating disputed boards. More candidates can increase the burden of review.
- **Long-term interest.** Measure returns on different days, active decisions and self-reported enjoyment together. Count pauses, spectatorship and reconnection separately. Do not optimize for idle time or punish stopping.

Record the uncertainty in each study, define success before the test and replicate promising findings with fresh participants. A small moderated session can locate a confusing wall. It cannot estimate population-wide retention. Keep play enjoyable for people who choose a short visit and measure whether a later visit offers a genuinely different decision.
