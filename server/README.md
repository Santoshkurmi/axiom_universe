# Connected guest service

The service is a private development build. It issues the twelve teaching rescues and weekly features only. There are no ranked boards, account linking or public sharing endpoints.

## Setup

Start with a dedicated empty PostgreSQL database and a role that can apply migrations to it. Supply its connection URL in `DATABASE_URL` through the process environment. The binary applies embedded migrations on startup. Keep secrets out of source control. Use verified TLS for a remote database.

Build from the repository root with `cargo build --locked -j1 -p axiom-server`. When ready to use a development database, `cargo run --locked -j1 -p axiom-server` starts on loopback port 8080. The optional `AXIOM_BIND` changes the listener. The service speaks HTTP and is intended for loopback development or a protected network behind a TLS terminator. Keep it private. Public access would require admission controls, request limits at the edge, backups, monitoring, review of guest retention and executed integrity tests.

## Wire format

All bodies use JSON. Send `Authorization: Bearer <token>` after creating a guest. Treat this credential like a password. Guest access ends after 30 days. New admissions prune expired guests and their records. To enforce a deletion deadline when the service is idle the operator must also prune expired rows. There is a pilot ceiling of 100 live guests and 500 attempts per guest. Deleting a guest removes attempts and progress.

| Method and route | Request | Response |
|---|---|---|
| POST /v1/guests | Empty | token |
| POST /v1/attempts | request_id (fresh UUID), level (1–6 or 9–14), optional week_of | Initial receipt |
| GET /v1/attempts/{id} | Empty | Latest receipt |
| POST /v1/attempts/{id}/moves | action_id (fresh UUID), revision (last confirmed turn), direction (north/east/south/west) | Accepted receipt |
| GET /v1/harbor | Empty | Latest regular attempt for each station, current feature, recent weekly routes and completed levels |
| GET /v1/progress | Empty | completed level numbers |
| DELETE /v1/guest | Empty | deleted flag |

Every receipt includes `attempt_id`, `revision` and `view`. A view contains board landmarks, legal skiff directions and ordered frames from the initial state. Cells are numbered 0 to 24 across rows from A1 to E5. A response direction appears only after that turn. Hidden seeds and local saves have no place in a move request.

Save each pending command before sending. Repeat identical requests with the same ID after a lost reply, including terminal moves. An identical retry returns the original receipt even when newer moves exist. Query the attempt for the latest revision on reconnect. Never create a replacement ID to resolve an ambiguous response.

| HTTP status | Client handling |
|---|---|
| 400 / 422 | Invalid or blocked action. No turn spent |
| 401 | Missing, expired or revoked guest. Discard access after confirmation |
| 404 | Attempt unavailable for this guest |
| 409 | Stale turn, reused ID with changed payload or already finished. Fetch the current attempt |
| 429 | Pilot limit reached. Stop creating new requests |
| 503 or transport failure | Keep pending command. Retry explicitly when connected |

## Deferred verification

The SQLx integration suite creates fresh databases. Use only an isolated test PostgreSQL instance with permission to create databases for it. `cargo check --locked -j1 -p axiom-server --tests` type-checks the suite without connecting. It does not validate SQL execution, timing or concurrency. Run the scenarios in [the integrity matrix](../operations/integrity-tests.md) before relying on this service for player progress.

## Android guest connection

Android starts locally and performs no network requests until the player selects **Routes → Options → Connect as guest**. The debug build targets the phone's loopback on port 8080. For a private development session with a trusted USB device or emulator, use `adb reverse tcp:8080 tcp:8080` while the local service is running, then remove the mapping with `adb reverse --remove tcp:8080` when finished. This is a development configuration only.

A custom build can set `-PwakeApi=https://your-host.example` to an HTTPS origin without a path, query, fragment or trailing slash. Release builds omit the guest option unless configured. Guest credentials and pending requests are bound to one origin. Delete the development guest before switching servers. Changing build origins requires separate guest storage.

Selecting local play after an interruption preserves the pending online action. Returning to connected play retries the saved request ID before fetching the latest attempt. The harbor index exposes the latest regular attempt per station and a separate list of weeks for this guest only. Local saves keep separate progress per route.


## Weekly rescue

The database selects a Monday in UTC and a station from a twelve-week editorial rotation. Use the exact `featured.week_of` date and level from `GET /v1/harbor` in a new featured attempt. Sending only a level always starts a regular rescue. Regular and weekly attempts use separate resume slots. The weekly challenge has the same opening law for every participant that week. It is public practice with no ranking.

Existing weekly attempts retain their date, seed and edition even after rollover. A new start with an obsolete date returns 409. An identical retry of a start that already committed returns the original receipt. The week history lists the latest try per week and remembers any successful completion, including after a restart. The station itself still lights only once. A guest can revisit their own history until expiry or deletion.
