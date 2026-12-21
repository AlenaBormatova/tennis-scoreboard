package com.meow.domain;

import java.util.Optional;

public class Set {

    // В Java существует стандартный интерфейс с именем Set,
        // поэтому для избегания путаницы не стоит так называть собственные классы.
        // Можно назвать TennisSet.

    // Даже полям, для которых дефолтные значения инициализации Java подходят по смыслу (как 0 для типа int),
        // лучше использовать явное присваивание. Это делает намерение разработчика явным
        // и исключает возможность толковать дефолтную инициализацию как просто забытое поле.

    // Сейчас в классе есть поля со счётом для каждой стороны и перезаписываемое поле для гейма/тай-брейка.
        // Вместо этого можно иметь коллекцию геймов/тай-брейков (по общему интерфейсу) и наполнять её по ходу игры.
        // Это больше соответствовало бы реальному теннисному матчу.
        // А также позволило бы не хранить счёт в отдельных полях, а вычислять его на лету
        // и соответствовало бы принципу Единого источника истины (см. файл "ssot-principle.md" в этом же пакете).

    private static final int MIN_GAMES_TO_WIN = 6;
    private static final int MIN_GAME_LEAD = 2;
    private static final int TIE_BREAK_THRESHOLD = 6;
    private static final int TIE_BREAK_WINNING_GAMES = 7; // Возможно, чуть понятнее было бы GAMES_TO_WIN_AFTER_TIE_BREAK.

    private final TennisPlayer firstPlayer;
    private final TennisPlayer secondPlayer;
    private Game currentGame;
    private int firstPlayerGames;
    private int secondPlayerGames;

    public Set(TennisPlayer firstPlayer, TennisPlayer secondPlayer) {
        this.firstPlayer = firstPlayer;
        this.secondPlayer = secondPlayer;
        currentGame = new RegularGame(firstPlayer, secondPlayer);
    }

    public void awardPoint(TennisPlayer player) {

        // Эту проверку можно вынести во вспомогательный метод (например, checkIsFinished()),
            // тогда код метода будет читаться ещё лучше.
        if (isSetOver()) {

            // В приложении есть специальное исключение MatchAlreadyOverException — можно использовать его вместо IllegalStateException.
            throw new IllegalStateException("Set over");
        }

        currentGame.awardPoint(player);

        // Лучше инвертировать условие и уменьшить вложенность следующей логики:
        /*
        if (!currentGame.isGameOver()) {
            return;
        }
        // Остальная логика ...
         */

        if (currentGame.isGameOver()) {

            TennisPlayer winner = currentGame.determineWinner()
                    .orElseThrow(() -> new IllegalStateException("Completed game must have a winner"));

            if (winner.equals(firstPlayer)) {
                firstPlayerGames++;
            } else {
                secondPlayerGames++;
            }

            // Здесь тоже лучше инвертировать условие и уменьшить вложенность следующей логики.
            if (!isSetOver()) {

                // Сложные и составные условия в if ухудшают читаемость кода. Лучше выносить такие условия
                    // в отдельный private-метод с понятным названием, которое описывает бизнес-правило.
                if (firstPlayerGames == TIE_BREAK_THRESHOLD && secondPlayerGames == TIE_BREAK_THRESHOLD) {
                    currentGame = new TieBreak(firstPlayer, secondPlayer);
                } else {
                    currentGame = new RegularGame(firstPlayer, secondPlayer);
                }
            }
        }
    }

    public Optional<TennisPlayer> determineWinner() {
        if (!isSetOver()) {
            return Optional.empty();
        }

        if (firstPlayerGames > secondPlayerGames) {
            return Optional.of(firstPlayer);
        }

        return Optional.of(secondPlayer);
    }

    // Можно назвать isFinished.
    public boolean isSetOver() {

        // Сложные и составные условия в if ухудшают читаемость кода. Лучше вводить для таких условий
            // промежуточные переменные с понятным названием, которое описывает суть проверки.
            // Или выносить такие условия в дополнительный private-метод с понятным названием,
            // которое описывает бизнес-правило.
            //
            // Например, так читалось бы лучше:
            // return isWinByScore() || isWinViaTieBreak();
        return (firstPlayerGames >= MIN_GAMES_TO_WIN && (firstPlayerGames - secondPlayerGames >= MIN_GAME_LEAD))
                || (secondPlayerGames >= MIN_GAMES_TO_WIN && (secondPlayerGames - firstPlayerGames >= MIN_GAME_LEAD))
                || (firstPlayerGames == TIE_BREAK_WINNING_GAMES && secondPlayerGames == TIE_BREAK_THRESHOLD)
                || (secondPlayerGames == TIE_BREAK_WINNING_GAMES && firstPlayerGames == TIE_BREAK_THRESHOLD);
    }

    public String getScore(TennisPlayer player) {
        return currentGame.getScore(player);
    }

    public int getGames(TennisPlayer player) {
        if (player.equals(firstPlayer)) {
            return firstPlayerGames;
        }

        if (player.equals(secondPlayer)) {
            return secondPlayerGames;
        }

        // В приложении есть специальное исключение PlayerNotInMatchException — можно использовать его вместо IllegalArgumentException.
        throw new IllegalArgumentException("Player is not a participant");
    }

    // Вызов этого метода выглядит немного странным:
        // currentSet.isTieBreak() — "текущий_сет.является_ли_тай-брейком"
        // Можно назвать его isTieBreakGoing().
    public boolean isTieBreak() {
        return currentGame.isTieBreak();
    }
}