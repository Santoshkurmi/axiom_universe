-- Guests are separate from any future public account or ranked seat.
CREATE TABLE guests (
    id uuid PRIMARY KEY,
    token_hash bytea NOT NULL UNIQUE CHECK (octet_length(token_hash) = 32),
    expires_at timestamptz NOT NULL DEFAULT now() + interval '30 days'
);
CREATE INDEX guests_expiry ON guests (expires_at);

CREATE TABLE attempts (
    id uuid PRIMARY KEY,
    owner_id uuid NOT NULL REFERENCES guests ON DELETE CASCADE,
    request_id uuid NOT NULL,
    initial_receipt jsonb NOT NULL,
    history jsonb NOT NULL,
    revision smallint NOT NULL DEFAULT 0 CHECK (revision BETWEEN 0 AND 7),
    UNIQUE (owner_id, request_id)
);
CREATE TABLE actions (
    attempt_id uuid NOT NULL REFERENCES attempts ON DELETE CASCADE,
    action_id uuid NOT NULL,
    revision smallint NOT NULL CHECK (revision BETWEEN 1 AND 7),
    direction text NOT NULL CHECK (direction IN ('north','south','west','east')),
    receipt jsonb NOT NULL,
    PRIMARY KEY (attempt_id, action_id),
    UNIQUE (attempt_id, revision)
);
CREATE TABLE completions (
    owner_id uuid NOT NULL REFERENCES guests ON DELETE CASCADE,
    level smallint NOT NULL CHECK (level BETWEEN 1 AND 6),
    attempt_id uuid NOT NULL UNIQUE REFERENCES attempts ON DELETE CASCADE,
    PRIMARY KEY (owner_id, level)
);
