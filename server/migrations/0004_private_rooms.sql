-- These rooms never update solo completions or competitive standing.
CREATE TABLE friendly_rooms (
    id uuid PRIMARY KEY,
    host uuid NOT NULL REFERENCES guests ON DELETE CASCADE,
    visitor uuid REFERENCES guests ON DELETE CASCADE,
    invite text NOT NULL UNIQUE CHECK (invite ~ '^[0-9A-F]{12}$'),
    series jsonb NOT NULL,
    complete boolean NOT NULL DEFAULT false,
    opened_at timestamptz NOT NULL DEFAULT now(),
    deadline timestamptz NOT NULL,
    CHECK (host <> visitor),
    CHECK (NOT complete OR visitor IS NOT NULL)
);
CREATE INDEX friendly_by_host ON friendly_rooms(host, deadline);
CREATE INDEX friendly_by_visitor ON friendly_rooms(visitor, deadline);
CREATE INDEX friendly_deadlines ON friendly_rooms(deadline);

-- A tombstone stops a lost create response from resurrecting a withdrawn room.
-- There is deliberately no room FK. These keys live only as long as their host.
CREATE TABLE friendly_creations (
    host uuid NOT NULL REFERENCES guests ON DELETE CASCADE,
    request_id uuid NOT NULL,
    room_id uuid NOT NULL,
    created_at timestamptz NOT NULL DEFAULT now(),
    PRIMARY KEY (host, request_id)
);
CREATE INDEX friendly_creation_window ON friendly_creations(host, created_at);
CREATE TABLE friendly_join_limits (
    guest_id uuid PRIMARY KEY REFERENCES guests ON DELETE CASCADE,
    minute timestamptz NOT NULL,
    requests integer NOT NULL
);

CREATE TABLE friendly_actions (
    room_id uuid NOT NULL REFERENCES friendly_rooms ON DELETE CASCADE,
    seat smallint NOT NULL CHECK (seat IN (1,2)),
    action_id uuid NOT NULL,
    revision smallint NOT NULL CHECK (revision BETWEEN 0 AND 20),
    direction text NOT NULL CHECK (direction IN ('north','south','west','east')),
    receipt jsonb NOT NULL,
    PRIMARY KEY (room_id, seat, action_id),
    UNIQUE (room_id, seat, revision)
);
