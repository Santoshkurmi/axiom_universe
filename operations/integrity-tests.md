# Integrity and recovery acceptance plan

[Home](../README.md) · [Rules of trust](integrity.md) · [Match decisions](../design/competition.md)

These are exercises for an authorized, isolated test environment with synthetic records. See the [deferred verification checklist](../planning/verification.md) for existing test sources. No checks are claimed to have been executed. Each exercise needs a versioned fixture, action history, visible states for all affected roles, expected adjudication, observed ledger effects, accessibility observation and named sign-off. Never use real players as unwitting test subjects.

## The three release boundaries

- **A · Before any persistent player progress.** A moderator and game designer must be able to reconstruct a board and account state after an interruption. Repeat on slow connections, shared devices and every supported input path.
- **B · Before social distribution.** A trust lead signs off on consent, reach limits, safe defaults, accessible recovery and a staffed response queue. Repeat when invitations, publishing or recommendations change.
- **C · Before private ranked entry, then again before any public distinction.** Competition, security, operations and an independent reviewer exercise the entire result lifecycle. Run a rehearsal of a public correction with synthetic standings. Repeat after material changes to rules, clocks, assignment, recovery, settlement or publication.

A later boundary inherits every earlier requirement for enabled surfaces. For unavailable features verify denial and record their full checks as mandatory before enablement. If a gate fails, disable the affected feature. Preserve unaffected connected Discovery where its history can still be trusted.

## Acceptance matrix

| ID | Controlled condition | Required result and evidence |
|---|---|---|
| A01 | A screen displays a locally altered victory, time, currency or next level | Reopening shows the service record. No progress, reward or rating came from the display |
| A02 | A request asserts completion without accepted turns, or claims the next board early | No participant operation can award either. Verify the record and downstream notices are unchanged |
| A03 | A guest, different player, spectator or revoked session references another person's attempt | Denied without exposing the board, its existence where private, or pending decisions |
| A04 | A move references an earlier attempt, wrong revision, unavailable power, invalid cell or exhausted resource | No mutation. Distinguish a harmless invalid selection from a rule violation. No hidden-state hints |
| A05 | First, middle and terminal acknowledgments each get lost and retried | One transition per accepted choice, same receipt for identical retries, no double cost or unlock |
| A06 | Two resumptions select different actions at the same turn | A single canonical next state, all views converge, no additional branch unless allowed in Discovery |
| A07 | Connection ends during a paid probe or between a rewind and a new action | Information already revealed and costs already paid remain accounted for under that mode’s policy |
| A08 | Skiff hits a public wall, sentinel is blocked, paths swap, both enter one cell, skiff reaches dock alone, both targets activate on final permitted move | Respectively no turn, sentinel stays, failure, failure, continue if budget remains, success. Preserve the cause in replay |
| A09 | Snapshot recovery occurs after durable turn acceptance but before reward delivery | Reconcile against saved completion, one legitimate unlock, no replay of a completed board required |
| A10 | Player changes device clock, display settings, input aid or device during a permitted resume | Official timeline is unchanged. No extra budget, leaked observations or penalty for assistive input |
| A11 | A rule update lands during a session, or the old replay cannot be loaded | Pinned rules or safe interruption. No silent reinterpretation under the newer edition |
| A12 | Recovery is requested after losing a device | Owner verification, old access revoked, appropriate notice delivered, existing results preserved. Recovery never acts as a new placement reset |
| A13 | An identity or verification provider is unavailable | Document what stays available. No fail-open privileged access or automatic misconduct classification |
| A14 | Operational logs, exports or deletion jobs are reviewed with synthetic sensitive markers | No credentials in logs or public records. Expiry and purpose boundaries work through restored backups and exceptions are documented |
| A15 | A guest links an account or requests a cross-platform merge during retries | Verify both sides. Transfer eligible Discovery progress once. No rated history merger, sanction reset, new reach or erased exposure |
| B01 | A burst of registrations, retries and recovery notices arrives | Contact and resource budgets cap cost. Legitimate users retain an alternate path. No guest earns public reach by raw volume |
| B02 | Many eligible players share a school, family device, carrier or event network | One shared signal never produces a blanket ban. Compare access across regions and control groups |
| B03 | Recipient blocks or declines, then receives a challenge through another surface | Existing privacy decision follows them across invites, replay notifications, recommendations and mentions |
| B04 | Coordinated duplicate reports target a legitimate creator | No sanction from count alone. Independent evidence and private appeal required |
| B05 | An oversized, duplicate or expensive world is submitted for review | Validation work is bounded. Keep prior approved version playable and separate review from public matchmaking |
| B06 | A replay becomes private or a public handle is withdrawn | Stop new public access and propagation, retire attributable previews, explain limits for previously exported copies |
| B07 | A creator or organizer tries to endorse their own world for rated entry | Role separation prevents promotion. Private testing has no competitive eligibility |
| B08 | A new player lacks a conventional device-integrity signal or cannot complete a visual challenge | Accessible alternative and reviewed route, no automatic account loss |
| B09 | An unavailable surface such as open publishing is requested | No accepted write. Record the remaining launch checks before turning the feature on |
| C01 | Compare both seats and a spectator before reveal, during play, between boards and at closure | Only permitted observations available, including in error messages and accessibility text. No early line, score or lock-state disclosure |
| C02 | Replay a complete match from preserved events independently | Same official outcome, score components and visible evidence for both seats. Any discrepancy holds the affected family |
| C03 | Simulate one explicit resignation, an ambiguous disconnect and a cohort outage separately | Apply distinct documented decisions. Preserve exposure. Do not create free competitive retries |
| C04 | Two workers attempt settlement, or delivery stops between the two rating updates | One coherent paired decision after reconciliation. Neither player has a privately or publicly finalized half-result |
| C05 | A stale public snapshot survives after a correction | Mark as dated or pending, then reconcile rating, labels, standings, record links, notification and awards together |
| C06 | Repeated pairings appear in a small honest pool and in a confirmed collusion case | Review against actual pairing opportunity. Hold only implicated evidence. Check both missed cases and innocent holds |
| C07 | A remarkably efficient legal line is produced by an expert and by an authorized automated evaluation | Both are legal transitions. Do not report proof of human authorship. Escalate assistance risk at format level if external advantage dominates |
| C08 | A board is revealed publicly before its competition ends | Freeze affected publication, quarantine solution relatives, quantify exposure, notify entrants and void or repair consistently |
| C09 | A reviewer is a participant, or requests a sensitive bulk change | Deny conflicted access. Require independent authorization and durable record for corrections |
| C10 | An accepted appeal affects later matches and a title | Reproduce the chain from a clean checkpoint. Preview privately, restore every affected entitlement once and explain the decision |
| C11 | A public event creates more reviews than staff can resolve | Pause new honors, provide case updates, keep unaffected play available. Do not auto-convict or silently expire cases |
| C12 | A compromised or unavailable signing, identity or ranking dependency is suspected | Limit the affected privileges, preserve evidence, revoke or replace affected access under an approved recovery procedure and revalidate before reopening |
| C13 | Account eligibility changes between assignment and adjudication | Pause settlement, re-evaluate the case, reconcile both seats and preserve appeal rights |
| C14 | Consent to share expires or is withdrawn while a dispute remains open | Revoke public access. Retain only necessary case evidence under restricted access and confirm later deletion |

## Signals and decisions for live operations

| Monitor | Denominator or comparison | Action owner |
|---|---|---|
| Irreproducible outcomes, unauthorized progress, duplicate settlements, cross-seat disclosure | Absolute count and affected edition. Target zero known cases | Duty lead freezes affected writes or publication immediately, reconciles scope |
| Resume failures and lost actions | Acknowledged moves and interrupted sessions by version and connection cohort | Reliability owner holds rollout for a material regression |
| Abuse pressure and ordinary friction | Confirmed spam per delivered invitation, legitimate completions per attempted check, voluntary exits after checks | Trust lead tunes privileges, protects recipients and removes needless friction |
| Queue health | Age of oldest unresolved hold, staffing capacity, decisions past service target | Review lead narrows admissions, assigns a second reviewer and reports delays |
| False positives and missed abuse | Randomly audited accepted and held samples plus consenting known-clean cohorts. Appeals alone are selected evidence | Fairness reviewer evaluates intervention by cohort, rolls back biased policy |
| Title confidence | Standings churn after reconciliation, unusual concentration of repeated pairings, unresolved board exposure | Competition lead delays honors until attributable |
| Service cost | Work per accepted turn, generation budget, contacts sent, storage and backlog by surface | Operations lead slows optional work before risking existing matches |

### Launch rehearsal · The championship that must wait

Start with a synthetic finalist in second place. A late result would move them to first. The winner sees an unconfirmed move, the opponent disconnects and a spectator reports a leaked solution. Rehearse all responsibilities in parallel.

1. Duty lead pauses affected results, prize announcements and public verification links, without deleting prior evidence. Display the last reconciled version with a pending label.
2. Match reviewer restores confirmed moves and original visibility, distinguishes isolated interruption from a service fault and verifies the report independently. Protect the reporter.
3. Content lead identifies related boards exposed to the same solution and separates unaffected matches. Trust staff avoid inferring misconduct from mere participation.
4. A reviewer independent of the competitors applies the published remedy and produces the alternate table with both players’ subsequent results. A second reviewer checks high-impact changes.
5. Support sends a private decision, appeal route and expected next update. Publish a short incident notice without identifying a suspected player.
6. Reopen only after the offending family is contained, the replay agrees, the full table reconciles, affected entrants have been informed and the duty lead signs off. Keep any contested award provisional through the applicable appeal window.

**Evidence to retain** includes a timeline, impacted editions, decision owners, counts of affected rather than identified people in the public summary, cost of the incident, a new regression fixture and a dated follow-up. Confirm there is a tested path back to safe operation before opening a larger population.
