package com.meow.domain;

import java.util.Optional;

public class TieBreak implements Game {

    private static final int MIN_POINTS_TO_WIN = 7;
    private static final int MIN_POINTS_LEAD = 2;

    private final TennisPlayer firstPlayer;
    private final TennisPlayer secondPlayer;
    private int firstPlayerPoints;
    private int secondPlayerPoints;

    // Можно использовать @RequiredArgsConstructor над классом вместо самописного конструктора.
    public TieBreak(TennisPlayer firstPlayer, TennisPlayer secondPlayer) {
        this.firstPlayer = firstPlayer;
        this.secondPlayer = secondPlayer;
    }

    @Override
    public void awardPoint(TennisPlayer player) {

        // Эту проверку можно вынести во вспомогательный метод (например, checkIsFinished()),
            // тогда код метода будет читаться ещё лучше.
        if (isGameOver()) {

            // В приложении есть специальное исключение MatchAlreadyOverException — можно использовать его вместо IllegalStateException.
            throw new IllegalStateException("Game over"); // TieBreak over
        }

        if (player.equals(firstPlayer)) {
            firstPlayerPoints++;
        } else if (player.equals(secondPlayer)) {
            secondPlayerPoints++;
        } else {

            // Проверку на участие игрока в матче можно сделать более явной, вынести во вспомогательный метод
                // и выполнять в самом начале этого метода, а не в остаточном else.
                // Это так же позволит переиспользовать его в методе getPoints().
            // В приложении есть специальное исключение PlayerNotInMatchException — можно использовать его вместо IllegalArgumentException.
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

        // Возможно, ещё лучше читалось бы так:
        /*
        int scoreDifference = Math.abs(secondPlayerPoints - firstPlayerPoints);
        return (firstPlayerPoints >= MIN_POINTS_TO_WIN || secondPlayerPoints >= MIN_POINTS_TO_WIN)
               && scoreDifference >= MIN_POINTS_LEAD;
         */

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

        // В приложении есть специальное исключение PlayerNotInMatchException — можно использовать его вместо IllegalArgumentException.
        throw new IllegalArgumentException("Player is not a participant");
    }
}