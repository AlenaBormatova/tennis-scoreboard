package com.meow.domain;

import java.util.Optional;

public class RegularGame implements Game {

    private static final int ADVANTAGE_LEAD = 1;
    private static final int MIN_POINTS_TO_WIN = 4;
    private static final int MIN_POINTS_LEAD = 2;

    private final TennisPlayer firstPlayer;
    private final TennisPlayer secondPlayer;
    private int firstPlayerPoints;
    private int secondPlayerPoints;

    public RegularGame(TennisPlayer firstPlayer, TennisPlayer secondPlayer) {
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
        int points = getPoints(player);
        int opponentPoints = getOpponentPoints(player);

        switch (points) {
            case 0:
                return "0";
            case 1:
                return "15";
            case 2:
                return "30";
            default:
                if (points >= MIN_POINTS_TO_WIN && (points - opponentPoints == ADVANTAGE_LEAD)) {
                    return "AD";
                }
                return "40";
        }
    }

    @Override
    public boolean isTieBreak() {
        return false;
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

    private int getOpponentPoints(TennisPlayer player) {
        if (player.equals(firstPlayer)) {
            return secondPlayerPoints;
        }

        if (player.equals(secondPlayer)) {
            return firstPlayerPoints;
        }

        throw new IllegalArgumentException("Player is not a participant");
    }
}