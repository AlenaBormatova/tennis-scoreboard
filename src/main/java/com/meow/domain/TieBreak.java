package com.meow.domain;

import java.util.Optional;

public class TieBreak implements Game {

    private static final int MIN_POINTS_TO_WIN = 7;
    private static final int MIN_POINTS_LEAD = 2;

    private final TennisPlayer firstPlayer;
    private final TennisPlayer secondPlayer;
    private int firstPlayerPoints;
    private int secondPlayerPoints;

    public TieBreak(TennisPlayer firstPlayer, TennisPlayer secondPlayer) {
        this.firstPlayer = firstPlayer;
        this.secondPlayer = secondPlayer;
    }

    @Override
    public void awardPoint(TennisPlayer player) {
        if (isGameOver()) {
            throw new IllegalStateException("Game over");
        }

        if (player.equals(firstPlayer)) {
            firstPlayerPoints++;
        } else if (player.equals(secondPlayer)) {
            secondPlayerPoints++;
        } else {
            throw new IllegalArgumentException("Player is not a participant");
        }
    }

    @Override
    public Optional<TennisPlayer> determineWinner() {
        if (!isGameOver()) {
            return Optional.empty();
        }

        if (firstPlayerPoints > secondPlayerPoints) {
            return Optional.of(firstPlayer);
        }

        return Optional.of(secondPlayer);
    }

    @Override
    public boolean isGameOver() {
        return (firstPlayerPoints >= MIN_POINTS_TO_WIN && (firstPlayerPoints - secondPlayerPoints >= MIN_POINTS_LEAD))
                || (secondPlayerPoints >= MIN_POINTS_TO_WIN && (secondPlayerPoints - firstPlayerPoints >= MIN_POINTS_LEAD));
    }

    @Override
    public String getScore(TennisPlayer player) {
        return String.valueOf(getPoints(player));
    }

    @Override
    public boolean isTieBreak() {
        return true;
    }

    private int getPoints(TennisPlayer player) {
        if (player.equals(firstPlayer)) {
            return firstPlayerPoints;
        }

        if (player.equals(secondPlayer)) {
            return secondPlayerPoints;
        }

        throw new IllegalArgumentException("Player is not a participant");
    }
}