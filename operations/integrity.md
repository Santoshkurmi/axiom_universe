# Trusting a result in a live game

[Home](../README.md) · [Competition](../design/competition.md) · [Acceptance exercises](integrity-tests.md)

**The player may propose an action. Only the service can decide what happened.** There is no player permission to mark a board complete, unlock the next district, submit a rating, grant a title or post to the official leaderboard. This applies to ordinary progression as well as competition. A convincing victory screen on a modified phone carries no authority.

This document defines required behavior and trust boundaries. The [guest service](../server/README.md) implements a subset of these controls. No runtime verification or audit has been completed. Personal offline records do not authorize service progress.

## What verified means

| Claim | Basis for accepting it | Limit |
|---|---|---|
| This account participated in this issued attempt | Current authenticated session, eligible participant, assigned attempt, ordered accepted actions | The owner might have lent the account to another person |
| These actions legally achieved the objective | Authoritative simulation under the exact original rules, starting state, observations, budgets and result policy | Legal moves may still have come from outside assistance |
| This result affected the rating once | Final match decision and unique, reconciled settlement record | A valid match can later be annulled for a reviewable reason |
| This player is eligible for this public distinction | Eligibility check, sufficient evidence under the current competition policy and a review status | It does not establish identity, general intelligence or absence of every possible aid |

A direct request containing only “I won” must be incapable of producing progress. A custom client sending the *same valid sequence* a person could choose is a different problem. Even a perfect replay cannot prove independent human thought. Small deterministic boards are especially easy to solve externally. Treat them as tutorials and private calibration until assistance risk has been assessed. Reserve the strongest honors for controlled events with clear participant rules and review. Never advertise cheat-proof play.

## Protection by surface

| Surface | Allow | Withhold and protect |
|---|---|---|
| Connected guest | Curated introductory boards, resume same session, immediate feedback | No rated opponents, public posts, messaging, tradable value or global placement |
| Established account | Saved expeditions, curated daily, private comparison with consent | Public reach and invitation volume increase only after clean use. Contact verification establishes control of a channel only |
| Ranked participant | Current rules acknowledged, recovery route established, qualification completed, one active rated series, service-assigned pairing | No choice of opponent, replay shopping, public attempts in the ranked pool or mid-series account/device handoff without a controlled recovery |
| Creator | Bounded declarative editing and private test runs, then moderated distribution | No uploaded executable behavior, private player identifiers, custom rank awards or entry to sealed competition |
| Spectator | Delayed and filtered view, results after release | Never stream unrevealed state, live private observations or other contestants’ decisions to a client and hide them visually |
| Operator | Narrow role for support, moderation, competition or incident response | No ordinary operator edits raw ratings. A second authorized reviewer approves exceptional awards, mass reversals and high-impact title changes |

A person can enjoy Discovery without becoming publicly identifiable. No prepaid SMS requirement, device-per-person assumption, contact scraping, continuous camera access or forced identity document for ordinary play. Account age alone does not prove legitimacy.

## Server responsibilities

The responsibilities below are logical boundaries. A small team may host them together. Enforce distinct write authority even then.

1. **Entry and eligibility.** Authenticate over protected transport, scope permissions to the account and action, apply session expiry and revocation, check assignment and budget before expensive work. Deny unknown actions and obsolete rule revisions. Each object needs its own authorization check, including replays, invites and appeal evidence. Follow [OWASP object authorization](https://owasp.org/API-Security/editions/2023/en/0xa1-broken-object-level-authorization/) and [REST security](https://cheatsheetseries.owasp.org/cheatsheets/REST_Security_Cheat_Sheet.html).
2. **Issuance.** Select an approved challenge on the service. Bind account, match, seat, rules, scoring policy, content version, start snapshot, allowed observations, remaining resources, server opening/closing times and single-use attempt identity. Establish eligibility before revealing content. An abandoned rated board stays associated with that series. Clients cannot select a favorable start or replace a bad draw by reconnecting.
3. **Simulation.** Own the live world and legal next transitions. Clients receive the visible portion and may animate a tentative move. Only durably accepted service transitions count, even if an acknowledgment is lost. Use bounded, repeatable rules and retained outcomes of any authorized randomness. No gameplay information about future or hidden state in client assets, error messages, previews, logs visible to players or spectator streams. A private seed cannot remain private if sent to the device. [Server authority overview](https://docs.unity.com/en-us/cloud-code/3.2/game-state-management).
4. **Adjudication.** Evaluate success, failure, score components, timeouts, permitted experiments and resources from accepted events. Reconstruct every rated match independently before promotion to official status. Store evidence of exactly what the player was allowed to see. If reconstructions disagree, hold affected matches and investigate a rules defect before considering player sanction.
5. **Settlement.** Check current eligibility again at settlement and hold disputed ownership or suspended cases. A single canonical match outcome authorizes the paired rating change, progression and award entries once. In a three-board Mirror Series, never rate individual retries or settle a single side independently. Apply both sides consistently. Where publication lags, show a pending status. A repair reconciles against existing entries before issuing missing effects.
6. **Publication.** Build boards, crests and public links from settled, eligible results. Private credentials, personal network information and internal integrity signals never appear in public records. Public verification resolves the current status, ruleset and season. An image or screenshot has no standing on its own.
7. **Review and redress.** Decisions include reason category, policy revision, qualified reviewer, scope, time and appeal route. Separate the automated rules verdict from behavioral suspicion. Preserve an audit trail of corrections and notify affected accounts privately.

## Walk one Wake attempt through the service

An expedition has reached the Floodgate board. The skiff is at B4 and the sentinel at A1. An experiment first reveals how a clockwise sentinel reacts. In a rated format, the two seats must get equivalent initial observations and probe allowances. This example uses a known law.

| Event | Authoritative consequence | Player sees |
|---|---|---|
| Connection resumes after assignment | Retrieve the current attempt, current service deadline with recorded grace and last receipt | Same board, current turn |
| North is proposed for turn 1 | Check actor, state version, bounds, wall, budget and order. Move both pieces simultaneously. Save B3 and B1 with one turn consumed | Confirmed wakes with distinct shapes |
| The response is lost and the same action is retried | Same action identity and contents return the earlier receipt. No second movement. A different action reusing that identity cannot replace it | A single committed north move |
| Two devices try to move from the same revision | Only the authorized seat with the current write entitlement can commit. At most one transition from that revision. Refresh the other view | A resume or session-in-use explanation |
| Someone submits a completion claim at turn 1 | No such player authority. No state or reward change | The true board remains resumable |
| East, east, north are accepted in order | Skiff reaches D2 as sentinel reaches C3. Check collision before success and count resources including this turn. Seal terminal state | Board clear, series status if applicable |
| A second terminal notification arrives or the service restarts | Terminal outcome cannot be played twice. Reconcile dependent entries using the original identity | One unlock and, after a complete eligible match, one rating decision |

A valid move consumes its defined resources even if the response never reaches the device. An invalid swipe into a public wall consumes no turn. Rejecting it must not secretly reveal whether a hidden hazard would have triggered. A permitted experiment is a real game action with a recorded cost and observation. Discovery rewinds append an allowed branch. They cannot erase previously paid competitive information costs.

## Concurrency, clocks and interruptions

- Reserve one ordered history per attempt. Bind retries to actor, attempt, expected turn and exact intent. A repeated identical request returns the original disposition even after the board advances. A changed payload or stale version never becomes a new legal turn by accident. Retain deduplication evidence through the late-retry and settlement windows. See [Making retries safe](https://aws.amazon.com/builders-library/making-retries-safe-with-idempotent-APIs/).
- In future simultaneous-choice formats only, keep each choice private until both are locked or the advertised decision window closes. Neither participant can inspect the other's lock state for tactical information. Resolve ties, deadlines and no-shows by a published match policy, identical for both seats.
- Use service time. Show the server deadline and last confirmed action. Offer bounded reconnect grace under the same terms to everyone. No credit for locally recorded results after a lost connection. Suspend new ranked starts when timekeeping, assignment or recording is unreliable.
- A service-wide interruption triggers a cohort remedy. Restore from the confirmed checkpoint if secrecy and symmetry still hold. Otherwise void both sides, retire exposed boards, explain the outcome and restore entry rights without rating loss. An ambiguous individual drop goes to review after grace. Only established voluntary abandonment or explicit resignation earns a forfeit. Investigate repeated patterns instead of assuming each interruption is deliberate.
- A retired ruleset remains available for authorized reconstruction for the defined dispute period. Never silently score an old event under new physics. If the old outcome cannot be reproduced, hold or void it. Test updates against archived reference matches before enabling them.

## Fake people, spam and coordinated abuse

Use controls at several points of the player journey. [OWASP on automated abuse](https://cheatsheetseries.owasp.org/cheatsheets/Bot_Management_and_Anti-Automation_Cheat_Sheet) and [sensitive business flows](https://owasp.org/API-Security/editions/2023/en/0xa6-unrestricted-access-to-sensitive-business-flows/) explain why valid-looking requests can still be harmful in aggregate.

| Risk | Prevention | Signals to review | Proportionate response |
|---|---|---|---|
| Bulk guest creation and fake signups | Keep guest privileges small. Bound creation, delivery of messages, recovery attempts and new ranked entries. Offer an accessible alternate check | Registration bursts, repeated invitation destinations, many accounts with identical short lifetimes | Slow costly actions, defer promotion, preserve quiet solo play |
| Account takeover or rental | Offer strong authentication, step-up checks for recovery, account linking, publication of valuable titles and changes to security settings. Notify owner and revoke displaced sessions | Abrupt session changes combined with recovery or ownership disputes | Protect account and recover access first. Hold disputed results and recheck |
| Alternate accounts and deliberate losses | Separate placement from mature ladders. Limit repeated pairings. Keep friend matches unranked. Avoid referral rewards for raw signups | Repeated asymmetric forfeits, suspicious pair concentration relative to pool size, abrupt coordinated performance shifts | Quarantine affected series, review pair history and separate future matches |
| Bots or external assistance | Fresh private assignments, limited reveal, no detailed live spectator information, clear rules on allowed assistance, independent adjudication of elite play | Unusual sequences across many **different** boards, coordinated activity plus corroborating evidence, verified disclosures | Temporary review of public distinction, offer monitored requalification where appropriate |
| Leaked boards or shared solutions | Separate editorial, creator, public daily and competitive pools by meaningful solution family. Limit preview access. Delay competitive replays until retirement | Unexplained family-specific performance shifts across a cohort, documented public leak | Retire family, assess scope, neutralize affected sample fairly. Avoid collective misconduct charges |
| Invite, chat, name and leaderboard spam | Default limited communications, handle review, mutual consent, block/mute/report, recipient budgets, duplicate suppression, no open links at launch | Recipient concentration, confirmed unwanted contact, repeated moderated content | Suppress distribution before disabling play. Prevent recontact through invitations, replays and mentions |
| Creator flooding or resource exhaustion | Bound submission size, entity counts, simulation steps, fan-out, validation jobs, storage and release cadence. Screen duplicates before costly review | Backlogs, high-cost outliers, reuploads of removed material | Queue or reject work, pause publishing, preserve active matches |
| False reports and moderation raids | Limit duplicate reports, group related reports and protect reporters’ identities | Clusters against the same target without independent substantiation | Review content on merit. Report volume alone cannot trigger a ban |
| Insider or official misconduct | Role separation, strong operator authentication, audited time-limited elevation, reasoned reversals, separation of entrants and reviewers | Off-duty lookup patterns, unexplained edits, conflicts of interest | Suspend privileged access, preserve evidence, independent review |

Set separate burst and sustained budgets for identity, session, destination, challenge, communication, computation and whole-service spend. Combine signals cautiously. Shared networks, travel, cafés, siblings, assistive technologies, VPNs and inexpensive phones are normal. A network address, account age, fast answer, device verdict, high score, missing sensor or a single shared solution never establishes guilt. Calibrate in observation-only mode by region, connection quality and device class before enforcement. Do not publish thresholds that double as a recipe for abuse.

## Cross-platform trust and privacy

- Supported platforms may offer app-integrity evidence. Bind any such result to the sensitive action, validate it on the service and distinguish an unavailable check from a failed one. [Google’s guidance](https://developer.android.com/google/play/integrity/overview) recommends combining signals. [Apple’s guidance](https://developer.apple.com/documentation/devicecheck/establishing-your-app-s-integrity) describes an alternate mechanism. These illustrate capabilities and limitations, not selected dependencies.
- Offer equivalent eligibility checks for devices without those capabilities. If a dependency fails, keep ordinary play available where authoritative recording still works. Hold distinctions that truly require further review with an explicit status and route to resolution.
- Design authentication and recovery against a documented assurance target using [NIST’s authenticator guidance](https://pages.nist.gov/800-63-4/sp800-63b/authenticators/). Keep account recovery independent of game skill. Provide a session list, revoke action, owner notifications, support escalation and account deletion path.
- Record minimum event evidence. Separate replay data, account contact details, restricted operational signals and moderation cases. No gesture biometrics, clipboard collection, continuous surveillance, private contacts, raw passwords, tokens or unnecessary personal data in logs. Protect audit access and test redaction using [OWASP logging guidance](https://cheatsheetseries.owasp.org/cheatsheets/Logging_Cheat_Sheet.html).
- Before any pilot set purpose, authorized roles, expiry and deletion tests for each data class. A starting design for review is seven days for raw operational signals, 30 days for ordinary competitive replays, 90 days for closed appeal evidence and a separate minimal competition record for reproducible standings. Extend relevant records only for documented open disputes or obligations, then release the hold. Resolve applicable age, consent, region and deletion requirements before collection. Public replays require separate consent and spoiler clearance.
- Place strict ceilings on outbound messaging and simulation expense, with warning and shutdown controls. Protect existing games and account recovery before optional generation and creator processing. See [OWASP resource consumption](https://owasp.org/API-Security/editions/2023/en/0xa4-unrestricted-resource-consumption/).

## Evidence, sanctions and restoration

**Deterministic failure** such as a malformed move means reject the transition, keep the last valid state and log the minimum necessary. Client defects can produce malformed actions. **Anomaly** means observe, rate-limit the affected feature or temporarily withhold publication with a visible explanation. **Corroborated misconduct** goes to a trained reviewer with the rules version, conflict check and proportionate options. Reserve account closure and retroactive title removals for documented decisions with independent review.

Every hold has an owner, reason category, expiry, case reference and accessible appeal. Allow 14 days from notice to file. Acknowledge within two working days and provide a decision or progress update within seven. At decision time, preserve a minimal review packet through notice, the filing window and any open case. Release the hold after resolution subject to the stated retention schedule. If staffing cannot support this, stop expanding the ladder. Expired holds escalate to an accountable reviewer. Never leave someone on a secret indefinite leaderboard.

When a decision changes, append a correction and reconcile both participants, dependent standings, rewards and verification links. Reconstruct from a known checkpoint in the original match order if later ratings depend on earlier ones. Preview impact privately before publishing a coherent replacement. Do not silently delete history or publicly label innocent opponents. Restore lost eligibility and communicate the correction. Preserve noncompetitive achievements unless implicated.

**Launch condition.** No official rank until [the integrity exercises](integrity-tests.md) pass, the incident team can pause publication independent of play, and a reviewer can reconstruct an example decision without privileged improvisation.

## The public claim on a result page

Use precise, separate indicators. A title such as “Verified human genius” is prohibited by the proposed policy. A person opening a public link should be able to tell what was confirmed without understanding the internal controls.

| Status shown | What the service stands behind | What changes it |
|---|---|---|
| Personal clear | The service reproduced an eligible objective for this account under the stated practice conditions | A personal replay may include permitted assists. It cannot be converted into a rated result |
| Exhibition · open assistance | The game accepted the sequence under an assistance-permitted format | Stays separate even if the same participant later plays official matches |
| Mirror Series · confirmed | The issued series was completed under the listed rules, reconstructed, eligibility checked and settled | The page links to the edition and comparison window. A pending dispute can suspend publication |
| Provisional standing | Evidence is still too limited for public comparison | Private until the competition criteria are satisfied |
| Supervised finalist | The event organizer separately verified the published supervision conditions for that particular event | Only the named organizer's adjudicated record can confer the title. Event supervision cannot certify an entire account history |
| Under review, retired or corrected | A prior record is no longer current or public | Explain the status without exposing case allegations. Keep the link truthful or safely unavailable after consent withdrawal |

### What to protect first if the team is small

1. **Before the first connected guest.** No participant result writes. Enforce ownership, ordered turns, terminal checks, recovery, resource caps, protected operator access and an emergency restriction on new admissions. Do not accept even temporary local wins that will later be exchanged for permanent progress.
2. **Before any competitive field.** Qualify accounts by accessible participation and ability to recover the account. Use service-assigned contests. No title or transferable reward for bulk signups. Preserve board exposure across account transitions. A player with a verified contact channel might still be one of many accounts.
3. **Before any public audience.** Activate recipient protection, review staffing, anti-impersonation policy, current-status links, claim labels, redress and rollback. Require extra approval for a promotion that greatly increases distribution.
4. **Before prizes or elite selection.** Review eligibility rules for the specific event, support alternative access needs, check conflicts and separate identity verification from public nicknames. Never invite entrants to send sensitive documents in chat. Defer the event if independent review is unavailable.

Do not spend an early budget on invasive device surveillance while an ordinary participant can still claim progress, resend a reward, create limitless public posts or obtain an unreleased board. Those outcomes have clearer boundaries and direct acceptance tests.
