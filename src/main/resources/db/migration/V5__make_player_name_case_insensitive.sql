CREATE UNIQUE INDEX idx_players_name_lower
    ON players (LOWER(name));

ALTER TABLE players
    DROP CONSTRAINT players_name_key;