package com.meow.exception;

public class PlayerNotInMatchException extends RuntimeException {

    // Можно назвать NonParticipantPlayerException и использовать везде,
        // где в аргументы метода awardPoint передаётся игрок, не участвующий в гейме-сете-матче.
        // А также можно унаследовать его от IllegalArgumentException,
        // раз по смыслу это передача некорректного аргумента в метод
        // (аналогично тому как MatchAlreadyOverException наследуется от IllegalStateException).

    public PlayerNotInMatchException(String message) {
        super(message);
    }
}