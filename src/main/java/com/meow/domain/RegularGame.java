package com.meow.domain;

import java.util.Optional;

public class RegularGame implements Game {

    private final TennisPlayer firstPlayer;
    private final TennisPlayer secondPlayer;
    private GamePoint firstPlayerPoints = GamePoint.LOVE;
    private GamePoint secondPlayerPoints = GamePoint.LOVE;

    // Можно использовать @RequiredArgsConstructor над классом вместо самописного конструктора.
    public RegularGame(TennisPlayer firstPlayer, TennisPlayer secondPlayer) {
        this.firstPlayer = firstPlayer;
        this.secondPlayer = secondPlayer;
    }

    @Override
    public void awardPoint(TennisPlayer player) {

        // Эту проверку можно вынести во вспомогательный метод (например, checkIsFinished()),
            // тогда код метода будет читаться ещё лучше.
        if (isGameOver()) {

            // В приложении есть специальное исключение MatchAlreadyOverException — можно использовать его вместо IllegalStateException.
            throw new IllegalStateException("Game over");
        }

        // Логика для каждого игрока дублируется по сути — это нарушение принципа Не повторяйся (DRY).
            // Стоит придумать как вынести её во вспомогательный метод и переиспользовать.
        if (player.equals(firstPlayer)) {
            firstPlayerPoints = calculateNextPoint(firstPlayerPoints, secondPlayerPoints);

            // Сейчас переход из состояния 40:AD в 40:40 размазан между calculateNextPointFromForty()
                // и внешним условием if (secondPlayerPoints == GamePoint.ADVANTAGE) — порядок этих двух строк критичен,
                // и при его изменении логика сломается.
                // Если убрать фиктивный GamePoint.WIN и хранить победителя в отдельном поле (private TennisPlayer winner),
                // логику начисления очка можно сделать единой для обоих игроков.
            if (secondPlayerPoints == GamePoint.ADVANTAGE) {
                secondPlayerPoints = GamePoint.FORTY;
            }
        } else if (player.equals(secondPlayer)) {
            secondPlayerPoints = calculateNextPoint(secondPlayerPoints, firstPlayerPoints);
            if (firstPlayerPoints == GamePoint.ADVANTAGE) {
                firstPlayerPoints = GamePoint.FORTY;
            }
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

        // В приложении есть специальное исключение PlayerNotInMatchException — можно использовать его вместо IllegalArgumentException.
        throw new IllegalArgumentException("Player is not a participant");
    }

    // Можно getNextPoint
    private GamePoint calculateNextPoint(GamePoint points, GamePoint opponentPoints) { // Первый аргумент можно назвать winnerPoints или playerPoints
        return switch (points) {
            case LOVE -> GamePoint.FIFTEEN;
            case FIFTEEN -> GamePoint.THIRTY;
            case THIRTY -> GamePoint.FORTY;
            case FORTY -> calculateNextPointFromForty(opponentPoints);
            case ADVANTAGE -> GamePoint.WIN;

            // В приложении есть специальное исключение MatchAlreadyOverException — можно использовать его вместо IllegalStateException.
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