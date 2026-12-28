# Evidence behind the design

[Home](../README.md) · [Player research plan](../planning/validation.md) · [Procedural quality](../design/generation.md)

**Research snapshot · 28 December 2026.** This is a targeted design review of research papers, published game descriptions, developer accounts and operational guidance. It does not establish market size, ownership of a name, clinical validity, a patent position or worldwide novelty. No AXIOM playtest has been run. The earlier mechanical experiment below did not involve players. Follow the inline sources in each design document for deeper work.

## What motivates the proposed game

| Evidence | Consequence for AXIOM | Limit and competing explanation |
|---|---|---|
| [Ryan, Rigby and Przybylski](https://selfdeterminationtheory.org/wp-content/uploads/2020/10/2006_RyanRigbyPrzybylski_MandE.pdf) studied game motivation, including perceived competence, autonomy and relatedness. | Give a player their own solution, a causal replay explaining improvement and a useful contribution to another crew. | A choice can feel false if one tool dominates. Test an alternative ending without a reward for choosing it. |
| [A 2025 study of learning progress, expectations and success](https://www.nature.com/articles/s41598-025-14628-2) reports a preference for intermediate difficulty across three game datasets, with other factors such as expectations and success also relevant. | Label difficulty honestly, let players request comfort or a stretch and include resolution after a difficult passage. | This does not prescribe a universal win rate. A difficult strategy game can have a different audience. |
| [CHI research on feedback and curiosity](https://hcirxiv.org/2024.chi.757/) found that amplifying effects did not automatically improve motivation in its experiment. | Show why the sentinel stopped, preserve a counterfactual and reserve spectacle for the gate opening. | The study used a different game. Compare a short causal trace with a plain result on a new board. |
| [ESA's industry-sponsored global player survey](https://www.theesa.com/global-report-video-games-transcend-entertainment-affect-positive-change-in-players-lives/) sampled 24,216 weekly players aged 16+ across 21 countries. Fun, stress relief and mental stimulation were frequent motivations. | A quiet solo rescue and high-pressure competition can coexist. Do not require a public identity to enjoy the game. | Self-reported motivations across platforms do not show demand for this specific premise. |
| [GameAnalytics’ benchmark hub](https://www.gameanalytics.com/benchmarks-hub) covers established mobile titles above 10,000 monthly active users and shows short typical sessions. | Offer a complete decision and safe exit quickly. Treat hours of engagement as something accumulated over many visits. | A recruited pilot, a new game and established titles have different denominators. Use local cohort evidence to expand. |
| [The testing standards](https://www.testingstandards.net/) frame validity around evidence for an intended interpretation. | Give the competition a named ruleset, comparison population and prediction test. Do not market it as measuring IQ. | High repeatability or excitement about a rank cannot validate intelligence claims. |

## Existing work and reasonable differentiation

| Existing reference | Familiar element | Design response |
|---|---|---|
| [Brain Wars](https://play.google.com/store/apps/details?id=jp.co.translimit.brainwars) and [Peak](https://play.google.com/store/apps/details?id=com.brainbow.peak.app) | Competitive brain activities and a personal training profile already exist | Avoid a bundle of timed exercises. Ask players to alter a world and explain a result through visible play. |
| [Understand](https://store.steampowered.com/app/1299400/Understand/) | Discovering a rule by example and trial | Make the rule consequential to another person or object and use it in a later changed situation. |
| [ARC-AGI-3](https://arcprize.org/arc-agi/3) | Interactive exploration and generalization in unfamiliar environments | Borrow the question of transfer. Do not reuse its tasks, copy its evaluation or cite an AI benchmark as a human test. |
| [Into the Breach developer discussion](https://www.gamedeveloper.com/design/-i-into-the-breach-i-dev-on-ui-design-sacrifice-cool-ideas-for-the-sake-of-clarity-every-time-) | Players can reason about a complex turn when consequences are legible | Separate observed movement, tentative selection and confirmed consequences. Unknown laws always have interpretable evidence. |
| [Opus Magnum](https://www.zachtronics.com/opus-magnum/) and [Contraption Maker](https://store.steampowered.com/app/241240/Contraption_Maker/) | Designing a working solution, optimization and sharing | Let someone play from the turning point of a retired solution and give a friend a useful moving helper. |
| [Keep Talking and Nobody Explodes](https://keeptalkinggame.com/) | Different people hold different useful information | Use a seat-specific map, a limited shared signal and a later role swap. Include a no-voice route. |
| [Slay the Spire's balance work](https://www.gamedeveloper.com/design/how-i-slay-the-spire-i-s-devs-use-data-to-balance-their-roguelike-deck-builder) and [Valve’s pacing presentation](https://cdn.cloudflare.steamstatic.com/apps/valve/2009/ai_systems_of_l4d_mike_booth.pdf) | Interacting systems need observation and paced variety | Evaluate choices by context. Ask whether a brace and a relay ever reverse preference. Vary what comes next in personal play, never secretly adjust a live comparison. |
| [Trackmania's organized cup](https://doc.trackmania.com/play/how-to-play-cotd/) | A scheduled shared challenge and divisions can be an occasion | Start with scheduled exhibitions and a friendly warm-up. Eliminate millisecond scoring. |

**Distinctive candidate.** The same recorded decision has four lives. It solves a rescue, becomes evidence of a law, can later act as a friend's moving machine, and makes a verified match understandable to a spectator after retirement. None of these features alone establishes uniqueness. Test whether people spontaneously describe this connection and want to make or receive a route. If they only say “another grid puzzle,” revise the premise before commissioning more worlds.

## Earlier 10,000-layout mechanical check

This earlier exploratory exercise in the conversation informs the brief. It predates the documentation-only request. No simulation software is included in this repository. Here is enough detail to independently examine the premise when investigation is authorized.

- A 5×5 board held distinct random positions for a skiff, sentinel, dock, spare target and four solid walls. The sentinel's response was one of four cardinal rotations including copying. A blocked skiff action was unavailable. A blocked sentinel remained in place. A swap or shared destination failed.
- Search was limited to ten valid actions. First find the shortest escape with the sentinel removed. Then count which of those shortest routes remain safe with it present. Separately test whether any legal escape exists within budget with the sentinel present.
- For each solvable escape, try requiring the sentinel to occupy the preselected target at docking. Then compare with selecting a reachable target other than the two starting cells or the dock whose shortest joint solution exceeds the ordinary legal escape length.
- The earlier exercise used 10,000 draws from a pseudorandom stream initialized with 897. It was an exploratory sample under those exact assumptions, with no claim of uniqueness of draws or statistical representation of all possible maps. The counting unit is a draw. A seed alone does not ensure an identical sequence across future tools.

| Result | Draws | Interpretation |
|---|---:|---|
| No route even with no sentinel within the budget | 144 | Exclude |
| Route without a sentinel, no legal escape with it | 201 | Exclude under the current rules |
| At least one legal escape with sentinel | 9,655 | Denominator for subsequent comparisons |
| Every shortest ordinary escape remains safe | 7,767 | 80.4% of solvable draws. The sentinel cannot change the choice between shortest paths here |
| Some shortest ordinary routes remain safe | 1,199 | Route selection matters |
| All shortest ordinary routes fail | 689 | A detour is necessary |
| Random pad allows a joint rescue | 2,727 | Includes pads reached on an ordinary optimum |
| Random pad forces a longer best route and remains solvable | 2,222 | 23.0% of the 9,655 |
| Selecting among eligible pads can force a longer route while preserving a solution | 8,780 | 90.9% of the 9,655 |

The last two conditions use the same denominator. One samples a single pad. One deliberately searches the available positions. It is expected that search finds more viable examples. Of the 7,767 superficially irrelevant cases, 7,159 allowed such a selected pad. A longer route could be tedious, opaque or easy for an external solver. The experiment justifies a candidate filter and a human comparison. It says nothing about enjoyment, retention or intelligence.

### What would change our recommendation

1. If people understand the wall but don't care about a rescue, test making their route someone else's tool before broadening the set of laws.
2. If players love the story and hate being ranked, release a strong cooperative game and let competition remain a voluntary exhibition.
3. If automated help dominates a tiny fully visible board, keep it for teaching. Trial richer comparisons separately and call open assistance what it is.
4. If people return only for a reward, remove it in a voluntary study and measure genuine replay interest before adding live obligations.
5. If limited bandwidth or review staffing excludes the intended audience, reduce network work and public exposure before promising scale.

The evidence required to make these decisions is described in the [validation plan](../planning/validation.md). References support specific observations, not endorsement of AXIOM or a forecast of success.
