-- Sequence values distinguish independent restarts even within one timestamp.
ALTER TABLE attempts ADD COLUMN serial_no bigint GENERATED ALWAYS AS IDENTITY;
ALTER TABLE attempts ADD COLUMN week_of date;
ALTER TABLE attempts ADD COLUMN level smallint
    GENERATED ALWAYS AS ((initial_receipt->'view'->>'level')::smallint) STORED;
CREATE INDEX attempts_routes ON attempts(owner_id, level, serial_no DESC) WHERE week_of IS NULL;
CREATE INDEX attempts_week ON attempts(owner_id, week_of, serial_no DESC) WHERE week_of IS NOT NULL;
