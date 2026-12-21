package com.meow.domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class TieBreakTest {

    // Можно добавить тест на начальное состояние нового тай-брейка (счёт "0" у обоих игроков,
        // isGameOver() == false, determineWinner().isEmpty(), isTieBreak() == true)
        // и на затяжной счёт (например, 11:13), чтобы убедиться, что правило разницы в 2 очка работает и дальше границы 8:6.

    // Подготовку ничейного счёта 6:6 можно вынести во вспомогательный метод, по аналогии с awardPoints().

    private TennisPlayer firstPlayer;
    private TennisPlayer secondPlayer;
    private TieBreak game;

    @BeforeEach
    void setUp() {
        firstPlayer = new TennisPlayer(1, "Anna");
        secondPlayer = new TennisPlayer(2, "Maria");
        game = new TieBreak(firstPlayer, secondPlayer);
    }

    @Test
    void shouldWinTieBreakAfterSeventhPoint() {
        awardPoints(firstPlayer, 6);

        game.awardPoint(firstPlayer);

        assertEquals("7", game.getScore(firstPlayer));
        assertEquals("0", game.getScore(secondPlayer));
        assertTrue(game.isGameOver());
        assertEquals(firstPlayer, game.determineWinner().orElseThrow());
    }

    @Test
    void shouldNotEndTieBreakWithOnePointLead() {
        awardPoints(firstPlayer, 6);
        awardPoints(secondPlayer, 6);

        game.awardPoint(firstPlayer);

        assertEquals("7", game.getScore(firstPlayer));
        assertEquals("6", game.getScore(secondPlayer));
        assertFalse(game.isGameOver());
        assertTrue(game.determineWinner().isEmpty());
    }

    @Test
    void shouldWinTieBreakWithTwoPointLead() {
        awardPoints(firstPlayer, 6);
        awardPoints(secondPlayer, 6);
        game.awardPoint(firstPlayer);

        game.awardPoint(firstPlayer);

        assertEquals("8", game.getScore(firstPlayer));
        assertEquals("6", game.getScore(secondPlayer));
        assertTrue(game.isGameOver());
        assertEquals(firstPlayer, game.determineWinner().orElseThrow());
    }

    @Test
    void shouldThrowExceptionWhenAwardingPointAfterTieBreakOver() {
        awardPoints(firstPlayer, 7);

        assertThrows(IllegalStateException.class, () -> game.awardPoint(firstPlayer));
    }

    @Test
    void shouldSecondPlayerWinTieBreak() {
        awardPoints(secondPlayer, 6);

        game.awardPoint(secondPlayer);

        assertTrue(game.isGameOver());
        assertEquals(secondPlayer, game.determineWinner().orElseThrow());
    }

    @Test
    void shouldThrowExceptionWhenAwardingPointToUnknownPlayer() {
        TennisPlayer unknownPlayer = new TennisPlayer(3, "Fedor");

        assertThrows(IllegalArgumentException.class, () -> game.awardPoint(unknownPlayer));
    }

    @Test
    void shouldThrowExceptionWhenGettingScoreOfUnknownPlayer() {
        TennisPlayer unknownPlayer = new TennisPlayer(3, "Fedor");

        assertThrows(IllegalArgumentException.class, () -> game.getScore(unknownPlayer));
    }

    private void awardPoints(TennisPlayer player, int points) {
        for (int i = 0; i < points; i++) {
            game.awardPoint(player);
        }
    }
}