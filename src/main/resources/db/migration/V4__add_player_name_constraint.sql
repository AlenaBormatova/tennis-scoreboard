ALTER TABLE players
    ADD CONSTRAINT chk_player_name_not_blank
        CHECK (name ~ '[^[:space:]]');