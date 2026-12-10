ALTER TABLE matches
    ADD CONSTRAINT chk_different_players
        CHECK (player1 <> player2);

ALTER TABLE matches
    ADD CONSTRAINT chk_valid_winner
        CHECK (winner = player1 OR winner = player2);