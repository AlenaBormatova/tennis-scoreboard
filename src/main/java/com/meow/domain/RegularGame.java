package com.meow.domain;

import java.util.Optional;

public class RegularGame implements Game {

    private final TennisPlayer firstPlayer;
    private final TennisPlayer secondPlayer;
    private GamePoint firstPlayerPoints = GamePoint.LOVE;
    private GamePoint secondPlayerPoints = GamePoint.LOVE;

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
            firstPlayerPoints = calculateNextPoint(firstPlayerPoints, secondPlayerPoints);
            if (secondPlayerPoints == GamePoint.ADVANTAGE) {
                secondPlayerPoints = GamePoint.FORTY;
            }
        } else if (player.equals(secondPlayer)) {
            secondPlayerPoints = calculateNextPoint(secondPlayerPoints, firstPlayerPoints);
            if (firstPlayerPoints == GamePoint.ADVANTAGE) {
                firstPlayerPoints = GamePoint.FORTY;
            }
        } else {
            throw new IllegalArgumentException("Player is not a participant");
        }
    }

    @Override
    public Optional<TennisPlayer> determineWinner() {
        if (!isGameOver()) {
            return Optional.empty();
        }

        if (firstPlayerPoints == GamePoint.WIN) {
            return Optional.of(firstPlayer);
        }

        return Optional.of(secondPlayer);
    }

    @Override
    public boolean isGameOver() {
        return firstPlayerPoints == GamePoint.WIN || secondPlayerPoints == GamePoint.WIN;
    }

    @Override
    public String getScore(TennisPlayer player) {
        return getPoints(player).getDisplayValue();
    }

    @Override
    public boolean isTieBreak() {
        return false;
    }

    private GamePoint getPoints(TennisPlayer player) {
        if (player.equals(firstPlayer)) {
            return firstPlayerPoints;
        }

        if (player.equals(secondPlayer)) {
            return secondPlayerPoints;
        }

        throw new IllegalArgumentException("Player is not a participant");
    }

    private GamePoint calculateNextPoint(GamePoint points, GamePoint opponentPoints) {
        return switch (points) {
            case LOVE -> GamePoint.FIFTEEN;
            case FIFTEEN -> GamePoint.THIRTY;
            case THIRTY -> GamePoint.FORTY;
            case FORTY -> calculateNextPointFromForty(opponentPoints);
            case ADVANTAGE -> GamePoint.WIN;
            case WIN -> throw new IllegalStateException("Game over");
        };
    }

    private GamePoint calculateNextPointFromForty(GamePoint opponentPoints) {
        if (opponentPoints == GamePoint.FORTY) {
            return GamePoint.ADVANTAGE;
        } else if (opponentPoints == GamePoint.ADVANTAGE) {
            return GamePoint.FORTY;
        }
        return GamePoint.WIN;
    }
}