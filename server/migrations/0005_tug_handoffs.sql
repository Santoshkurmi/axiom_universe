-- A T prefix makes an invitation's cooperative purpose visible before joining.
ALTER TABLE friendly_rooms DROP CONSTRAINT friendly_rooms_invite_check;
ALTER TABLE friendly_rooms ADD CONSTRAINT friendly_rooms_invite_check
    CHECK (invite ~ '^T?[0-9A-F]{12}$' AND (left(invite,1) = 'T') = (series ? 'recording'));
ALTER TABLE friendly_creations ADD COLUMN source_attempt uuid;
ALTER TABLE friendly_actions ADD COLUMN pontoon smallint CHECK (pontoon BETWEEN 0 AND 24);
