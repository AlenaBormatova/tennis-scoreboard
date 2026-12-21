package com.meow.domain;

import java.util.Optional;

public interface Game {

    void awardPoint(TennisPlayer tennisPlayer);

    // Глагол determine больше подходит для вспомогательного (private) метода в каком-нибудь классе,
        // а в публичном контракте более понятным является get: getWinner.
    Optional<TennisPlayer> determineWinner();

    // Гейм имеет конкретное значение в теннисе, поэтому лучше назвать метод isFinished.
    boolean isGameOver();

    // Метод, возвращающий строковое представление счёта нарушает Принцип единой ответственности,
        // так как заставляет модель отвечать за то, как она будет отображаться во View.
    // Счёт в обычном гейме хранится в GamePoint, а в тай-брейке в int.
        // Поэтому методу, возвращающему String больше подошло бы название getScoreValue или getScoreAsString.
    String getScore(TennisPlayer tennisPlayer);

    // Метод isTieBreak() в базовом интерфейсе нарушает принцип открытости/закрытости (OCP) —
        // базовый интерфейс знает о существовании конкретной реализации (TieBreak).
        // Лучше проверять тип через instanceof TieBreak, где это нужно.
    boolean isTieBreak();
}