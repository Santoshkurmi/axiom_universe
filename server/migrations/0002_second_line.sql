-- 7 and 8 remain device-only. Existing attempts and earned lights keep their IDs.
ALTER TABLE completions DROP CONSTRAINT completions_level_check;
ALTER TABLE completions ADD CONSTRAINT completions_level_check
    CHECK (level BETWEEN 1 AND 6 OR level BETWEEN 9 AND 14);
