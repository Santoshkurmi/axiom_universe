# Running a connected game without betting on a crowd

[Home](../README.md) · [Roadmap](../planning/roadmap.md) · [Integrity](integrity.md) · [Incident exercises](integrity-tests.md)

**Product decision.** Every playable session is connected. Solo means no partner is needed. A player with no connection may read a connection explanation or review already permitted noninteractive material. They cannot complete new turns, accrue rewards or upload an offline victory later. During an interruption the player can inspect the last known public state and reconnect to the official attempt. No permanent real-time simulation is required when nobody is acting.

This plan defines service obligations for future implementation. A boundary below does not imply a separately deployed system. Decide languages, client sharing, hosting, data stores, network transport and providers later. A shared multiplatform component might eventually help presentation or rule consistency. Shared knowledge of rules is not a trust boundary.

## What the service must own

| Responsibility | Durable fact or decision | What others may consume | Consequence if unavailable |
|---|---|---|---|
| Access and account | Account or guest identity, session validity, age-appropriate privileges, consent and restrictions | Minimum permission for the current action | Do not silently promote a guest, bypass a hold or link two accounts |
| Catalog and exposure | Immutable edition, objective, public evidence, protected material, approved audience, start window, retirement and prior exposure | Only assigned observations for active attempts, public archive after clearance | Serve preapproved unaffected sets. Stop issuing uncertain packs |
| Assignment | Eligible participants, mode, common slate, acceptance, start facts and budgets | Seat-specific introduction and resume entitlement | Preserve ongoing games. Hold new starts without capacity |
| World authority | Per-attempt history, current observed state, budget, confirmation and terminal condition | Visible confirmed snapshot, reason for last change and allowed next choices | Stop decisions if durable recording cannot be guaranteed |
| Series and awards | One result per series, discrepancy holds, correction history, unlock decisions | Dated official outcome or pending state | Continue safe solo play, hold standings and grants |
| Personal history | Atlas, personal branches, last visited place and eligible progress | Shareable facts only on owner approval | Keep authoritative turn records, show a sync delay instead of resetting |
| Public presentation | Dated standing, sanctioned edition, eligibility, consent-cleared replay and current verification status | Minimum public view. Recheck blocks and withdrawal before serving cached material | Show last known dated view only while safe, else suppress |
| Community and creation | Recipient consent, versioned submissions, publication state, review evidence and moderation actions | Cleared, bounded contributions and a vetted world | Pause reach and publishing before stopping private play |
| Operational controls | Rollout cohort, spend, incident state, staffing, review access and audit events | Internal health summary and plain-language player status | No blind expansion. Keep emergency stop ownership independent |
| Research | Consented and minimized observations with a purpose, cohort and deletion date | Aggregate evidence with uncertainty | Play can continue when optional research collection is unavailable |

Participants never write a public standing or authorize contact on another player's behalf. Select the least identifying record that supports the feature. Keep session protection, expiry, changes of privilege and invalidation explicit as in [OWASP’s session management guidance](https://cheatsheetseries.owasp.org/cheatsheets/Session_Management_Cheat_Sheet.html).

## Three parallel histories

1. **Personal expedition.** A rescue affects an individual's district and future choices. A replay branch has its own identity and cannot multiply a one-time achievement. A player can archive an expedition, keep a dated record or begin again. No personal branch changes a ranked board.
2. **Shared city.** A consenting contribution records a verified distinct event fact once. The aggregate is resolved at announced chapter boundaries. A community outcome may change an epilogue or open an optional view. It cannot rewrite an active attempt, delete a private save or displace a competitor.
3. **Competition.** Both seats receive the same sealed conditions. Public challenges, previous live story choices, personalized recommendations and payments cannot influence assigned competitive rules or equipment. Replays stay private through any shared exposure window. Published outcomes refer to a fixed edition and a correction record.

Avoid coupling these histories through a universal currency. Losing a social event must never cost rating. A publishing suspension should not destroy unrelated progress. A public correction need not rewrite a private story.

## How an attempt moves through the service

| State | Service obligation | Safe next step |
|---|---|---|
| Offered | Show terms, edition, duration expectation, access options and connection requirements without exposing the secret board | Decline freely or accept eligibility check |
| Assigned | Reserve a single attempt for the account and seat. Confirm all required participants. Freeze the edition and planned rules | Reveal approved facts once or cancel with an exposure record |
| Active | Accept only the next legal player decision. Preserve turn, cause, observation and paid information cost together | Continue, pause an allowed solo run, record terminal state or show reconnect |
| Interrupted | Last accepted revision is authoritative. Preserve windows and exposure policy. Show which move, if any, awaits confirmation | Resume the same attempt or apply the published interruption remedy |
| Finished | No additional moves. Evaluate objective and all terminal priorities from official events | Confirm personal progress or await paired adjudication |
| Pending or held | State whether the reason is normal processing, an outage, eligibility review or dispute. Assign owner and update deadline | Settle, void, or restore through a recorded remedy |
| Settled | One effect per authorized award or match. Preserve prior standing until a coherent new one is available | Publish only eligible and consented facts. Allow appeal |
| Corrected or void | Record who changed what under which policy. Restore affected rights and expose the current verification status | Regenerate dependent views, expire evidence on schedule and notify affected players |

**Reconnection example.** An east move reaches the service and the train loses signal before the reply. On return the player sees either the original east move with its official turn number or an uncommitted selection that did not spend a beat. A pending selection cannot become a second move. A player must never guess whether retrying will dock twice. Avoid rigid wall-clock penalties in Discovery. For competition follow the [match resolution policy](../design/competition.md).

## Reliability and rollback

Begin with low-risk, scheduled play sessions. Expand only when measured operating quality and human review support it. [Google's reliability budget example](https://sre.google/workbook/error-budget-policy/) motivates deciding in advance which failures halt releases. [Handling overload](https://sre.google/sre-book/handling-overload/) motivates protecting scarce work and reducing optional demand first. Neither source sets an AXIOM performance target.

| Proposed pilot measure | Definition and target to test | Response if missed |
|---|---|---|
| Decision integrity | Zero known lost accepted actions, duplicate awards, contradictory published results or leaked private evidence | Stop the affected writes, preserve the ledger, identify scope and correct before restart |
| Acknowledgment | For a supported test region under agreed good connectivity, aim for 95% of normal moves confirmed within one second. Measure from player commit to visible receipt including transit | Show immediate selection feedback and a clear pending state. Diagnose by device and path. Constrain enrollment instead of letting the client finalize a win |
| Resume | For scripted interruptions within the allowed window, recover the exact authorized history every time. Separately measure voluntary returns and network failure in the field | Block the affected platform or rule edition from comparison until it passes |
| Availability | For a future limited public window, test a planning objective of 99.5% of scheduled minutes accepting legitimate turns. A 30-day continuous month then allows 216 unavailable minutes | Pause expansion and optional launches when budget is consumed. Count degraded regions separately |
| Restore | Before public entry rehearse a clean restore, reconcile the durable history and all title corrections. Attempt to restore essential solo service within an hour in a pilot exercise | If certainty is missing, keep the affected history pending. Never restore from an older snapshot and quietly lose acknowledged progress |
| Support | Review first-response time, oldest unresolved hold, overdue deletion and accessibility tickets, per region | Hold public expansion. Stop promising a review turnaround the team cannot deliver |

These are proposals for controlled evaluation. Do not publish guaranteed service levels without measured support. Critical outages require an accountable responder during every advertised competitive window. Outside staffed hours a small pilot can suspend new competitive sessions.

### Release checklist

- Prepare an immutable rules edition and plain-language change summary. Record the final approved board set, affected cohorts, safe downgrade behavior and content owner.
- Reconstruct known outcomes, replay the accessibility and interruption matrix, rehearse consent withdrawal and verify that no in-flight game inherits new laws. Confirm cost and support readiness.
- Start with staff accounts, then an invited cohort. Hold long enough to observe an entire round, resume, archive and correction. Compare to the previous edition before broadening.
- If a release fails, halt new assignments for that edition, preserve events and complete safe attempts under their original terms. For unsafe matches publish a hold or void. Fall back to the last approved compatible catalog. Never transfer a failed match to a hidden easier version.
- Restore from protected backups in an isolated recovery rehearsal. Reconcile acknowledgments after the checkpoint. Reapply deletion, withdrawal and access restrictions before any restored view goes live. Exercise operator absence and replacement authority.
- Publish a concise incident notice with what's affected, what players should do, the next update time and the scope of any correction. Post a follow-up even if no individual player has to act.

## Economics before providers

**No provider has been chosen and no cost has been authorized.** A zero-cash design phase is possible with the current workspace. A permanently free public online service cannot be guaranteed. A free allocation can disappear or be exhausted. If a zero-spend cap is strict and no sufficiently bounded allowance is available, stay in planning or a capped authorized trial. Never activate automatic paid overages by assumption.

### Illustrative workload, not a forecast

Take 1,000 daily active players, three sessions each, four boards per session and eight accepted turns per board. This gives 12,000 player-board starts and 96,000 accepted turns per day. Over 30 days that is 2.88 million turns, about 1.11 per second on average. A synchronized event can exceed the average dramatically. An illustrative 200 players sending a move in two seconds is 100 turns per second before reconnects, reviews and retries.

| Work | Transparent planning example | What to measure in the first trial |
|---|---|---|
| History | 2.88 million turns × a hypothetical 1 kB per record gives 2.88 GB in a 30-day window before indices, snapshots, copies and backups | Actual bytes per accepted turn, retention, compression, restore time |
| Downstream transfer | A hypothetical 3 kB response per accepted turn gives 8.64 GB per month before boards, art, uploads, retries and spectators | Actual traffic on a limited data plan, replay fan-out and update size |
| Calculation | Each action needs validation. Ranked play additionally needs reconstruction. Candidate review can cost far more than one normal turn | Work per ordinary turn, per failed claim, per generated candidate, per review and per restore |
| Human review | If 1% of 1,000 daily participants open a case and each case takes 12 minutes, that is two staff-hours a day before appeals and supervision | Cases per participant by surface, time to close, escalation rate and time-zone coverage |
| Content | At 25% acceptance, seven approved public boards require 28 candidate reviews each week. Twelve minutes per review would be 5.6 hours before revisions | Acceptance by mechanic, accessibility review and inventory burn. Competitive packs require separate capacity |

Do not extrapolate storage into cost without knowing billed dimensions. Compare fixed fees, compute time, traffic, write operations, history and backups, identity checks, delivery of notices, monitoring, moderation, device testing, store costs, support and taxes. Record a unit cost per completed rescue and per legitimate returning player, including failed traffic. Price the event peak and recovery case as well as the typical day. Cosmetic sales remain optional and cannot authorize competitive advantages.

### Hard boundaries for a small team

| State | Example trigger to calibrate | Allowed reaction |
|---|---|---|
| Normal | Forecast inside approved envelope, support current | Serve existing cohorts and prepare approved releases |
| Caution | Forecast reaches 60% of the cap unusually early, or an abnormal surge begins | Inspect cause, defer speculative generation, reduce nonessential media and hold promotion |
| Constrained | Forecast threatens 80% of total allowance or high-cost work crowds out turns | Halt new publishing jobs, optional messages, spectator fan-out and new enrollment. Preserve recovery and already accepted games |
| Protection | Remaining authorized capacity is needed for in-flight work, incident response and data obligations | Decline new starts before the boundary. Preserve history, give an honest outage state and resume later. If no positive spend is authorized, any paid operation is out of bounds |

Actual trigger points depend on how late billing signals arrive. Enforce admission and per-feature quotas independently from billing alerts. Reserve headroom for fulfillment, appeals and export. Identify a named approver for changes. Avoid promising endless access if funding later stops. A closure plan should include notice, approved exports, consented archive options, retirement of live verification status and a deletion timetable.

## Decisions postponed until implementation planning

- Which platforms launch together, minimum supported devices, available connectivity and actual operating regions.
- Where rule definitions can safely be shared, how authoritative consistency is tested and what content remains private.
- Which authority, identity and storage technologies can meet recovery, spend, portability and privacy requirements. Which responsibilities can operate together at pilot scale.
- Which publication cadence and support windows the owners can actually sustain. Whether a competitive format deserves more than private experiments.

Compare future options against these obligations. Do not let a provider's feature list decide what game players receive.
