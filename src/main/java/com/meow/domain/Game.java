package com.meow.domain;

import java.util.Optional;

public interface Game {

    void awardPoint(TennisPlayer tennisPlayer);

    Optional<TennisPlayer> determineWinner();

    boolean isGameOver();

    String getScore(TennisPlayer tennisPlayer);

    boolean isTieBreak();
}