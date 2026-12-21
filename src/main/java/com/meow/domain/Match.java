package com.meow.domain;

import com.meow.exception.MatchAlreadyOverException;
import lombok.Getter;

import java.util.Optional;

public class Match {

    // В проекте есть другой класс с названием Match (JPA Entity).
        // Чтобы избежать путаницы и указания полного имени класса (со всеми пакетами) в коде,
        // лучше назвать этот класс TennisMatch.

    // Даже полям, для которых дефолтные значения инициализации Java подходят по смыслу (как 0 для типа int),
        // лучше использовать явное присваивание. Это делает намерение разработчика явным
        // и исключает возможность толковать дефолтную инициализацию как просто забытое поле.

    // Сейчас в классе есть поля со счётом для каждой стороны и отдельное поле для сета.
        // Вместо этого можно иметь коллекцию сетов и наполнять её по ходу игры.
        // Это больше соответствовало бы реальному теннисному матчу.
        // А также позволило бы не хранить счёт в отдельных переменных, а вычислять его на лету
        // и соответствовало бы принципу Единого источника истины (см. файл "ssot-principle.md" в этом же пакете).

    private static final int MIN_SETS_TO_WIN = 2;

    @Getter
    private final TennisPlayer firstPlayer;
    @Getter
    private final TennisPlayer secondPlayer;
    private Set currentSet;
    private int firstPlayerSets;
    private int secondPlayerSets;

    public Match(TennisPlayer firstPlayer, TennisPlayer secondPlayer) {
        this.firstPlayer = firstPlayer;
        this.secondPlayer = secondPlayer;
        currentSet = new Set(firstPlayer, secondPlayer);
    }

    public void awardPoint(TennisPlayer player) {

        // Эту проверку можно вынести во вспомогательный метод (например, checkIsFinished()),
            // тогда код метода будет читаться ещё лучше.
        if (isMatchOver()) {
            throw new MatchAlreadyOverException("Match over");
        }

        currentSet.awardPoint(player);

        // Лучше инвертировать условие и уменьшить вложенность следующей логики:
        /*
        if (!currentSet.isSetOver()) {
            return;
        }
        // Остальная логика ...
         */
        if (currentSet.isSetOver()) {

            TennisPlayer winner = currentSet.determineWinner()
                    .orElseThrow(() -> new IllegalStateException("Completed set must have a winner"));

            if (winner.equals(firstPlayer)) {
                firstPlayerSets++;
            } else {
                secondPlayerSets++;
            }

            if (!isMatchOver()) {
                currentSet = new Set(firstPlayer, secondPlayer);
            }
        }
    }

    public Optional<TennisPlayer> determineWinner() {
        if (!isMatchOver()) {
            return Optional.empty();
        }

        if (firstPlayerSets > secondPlayerSets) {
            return Optional.of(firstPlayer);
        }

        return Optional.of(secondPlayer);

    }

    // Можно назвать isFinished.
    public boolean isMatchOver() {
        return firstPlayerSets >= MIN_SETS_TO_WIN || secondPlayerSets >= MIN_SETS_TO_WIN;
    }

    public int getSets(TennisPlayer player) {
        if (player.equals(firstPlayer)) {
            return firstPlayerSets;
        }

        if (player.equals(secondPlayer)) {
            return secondPlayerSets;
        }

        // В приложении есть специальное исключение PlayerNotInMatchException — можно использовать его вместо IllegalArgumentException.
        throw new IllegalArgumentException("Player is not a participant");
    }

    public int getGames(TennisPlayer player) {
        return currentSet.getGames(player);
    }

    public String getScore(TennisPlayer player) {
        return currentSet.getScore(player);
    }

    public boolean isTieBreak() {
        return currentSet.isTieBreak();
    }
}