package com.meow.domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class SetTest {

    // Для наглядности можно вынести количество очков для победы в тай-брейке в константу
        // (например, POINTS_TO_WIN_TIE_BREAK = 7), по аналогии с POINTS_TO_WIN_GAME = 4.

    // Можно добавить тесты на передачу неизвестного игрока в awardPoint() и getScore(),
        // чтобы полностью покрыть валидацию участников в публичном контракте класса Set.

    private static final int POINTS_TO_WIN_GAME = 4;

    private TennisPlayer firstPlayer;
    private TennisPlayer secondPlayer;
    private Set set;

    @BeforeEach
    void setUp() {
        firstPlayer = new TennisPlayer(1, "Anna");
        secondPlayer = new TennisPlayer(2, "Maria");

        set = new Set(firstPlayer, secondPlayer);
    }

    @Test
    void shouldIncreaseGameScoreAfterWinningGame() {
        awardPoints(firstPlayer, 3);

        set.awardPoint(firstPlayer);

        assertEquals(1, set.getGames(firstPlayer));
        assertEquals(0, set.getGames(secondPlayer));
        assertEquals("0", set.getScore(firstPlayer));
        assertEquals("0", set.getScore(secondPlayer));
        assertFalse(set.isSetOver());
        assertTrue(set.determineWinner().isEmpty());
    }

    @Test
    void shouldWinSetAfterSixGames() {
        awardRegularGames(firstPlayer, 5);
        awardPoints(firstPlayer, 3);

        set.awardPoint(firstPlayer);

        assertEquals(6, set.getGames(firstPlayer));
        assertEquals(0, set.getGames(secondPlayer));
        assertTrue(set.isSetOver());
        assertEquals(firstPlayer, set.determineWinner().orElseThrow());
    }

    @Test
    void shouldNotEndSetWithOneGameLead() {
        awardRegularGames(firstPlayer, 5);
        awardRegularGames(secondPlayer, 5);
        awardPoints(firstPlayer, 3);

        set.awardPoint(firstPlayer);

        assertEquals(6, set.getGames(firstPlayer));
        assertEquals(5, set.getGames(secondPlayer));
        assertEquals("0", set.getScore(firstPlayer));
        assertEquals("0", set.getScore(secondPlayer));
        assertFalse(set.isSetOver());
        assertTrue(set.determineWinner().isEmpty());
        assertFalse(set.isTieBreak());
    }

    @Test
    void shouldWinSetWithTwoGameLead() {
        awardRegularGames(firstPlayer, 5);
        awardRegularGames(secondPlayer, 5);
        awardRegularGames(firstPlayer, 1);
        awardPoints(firstPlayer, 3);

        set.awardPoint(firstPlayer);

        assertEquals(7, set.getGames(firstPlayer));
        assertEquals(5, set.getGames(secondPlayer));
        assertTrue(set.isSetOver());
        assertEquals(firstPlayer, set.determineWinner().orElseThrow());
    }

    @Test
    void shouldStartTieBreakAtSixGamesAll() {
        awardRegularGames(firstPlayer, 5);
        awardRegularGames(secondPlayer, 5);
        awardRegularGames(firstPlayer, 1);
        awardPoints(secondPlayer, 3);

        set.awardPoint(secondPlayer);

        assertEquals(6, set.getGames(firstPlayer));
        assertEquals(6, set.getGames(secondPlayer));
        assertEquals("0", set.getScore(firstPlayer));
        assertEquals("0", set.getScore(secondPlayer));
        assertFalse(set.isSetOver());
        assertTrue(set.determineWinner().isEmpty());
        assertTrue(set.isTieBreak());
    }

    @Test
    void shouldWinSetAfterTieBreak() {
        awardRegularGames(firstPlayer, 5);
        awardRegularGames(secondPlayer, 6);
        awardRegularGames(firstPlayer, 1);
        awardPoints(firstPlayer, 6);

        set.awardPoint(firstPlayer);

        assertEquals(7, set.getGames(firstPlayer));
        assertEquals(6, set.getGames(secondPlayer));
        assertTrue(set.isSetOver());
        assertEquals(firstPlayer, set.determineWinner().orElseThrow());
    }

    @Test
    void shouldSecondPlayerWinSet() {
        awardRegularGames(secondPlayer, 5);
        awardPoints(secondPlayer, 3);

        set.awardPoint(secondPlayer);

        assertEquals(0, set.getGames(firstPlayer));
        assertEquals(6, set.getGames(secondPlayer));
        assertTrue(set.isSetOver());
        assertEquals(secondPlayer, set.determineWinner().orElseThrow());
    }

    @Test
    void shouldThrowExceptionWhenAwardingPointAfterSetOver() {
        awardRegularGames(firstPlayer, 6);

        assertThrows(IllegalStateException.class, () -> set.awardPoint(firstPlayer));
    }

    @Test
    void shouldThrowExceptionWhenGettingGamesOfUnknownPlayer() {
        TennisPlayer unknownPlayer = new TennisPlayer(3, "Fedor");

        assertThrows(IllegalArgumentException.class, () -> set.getGames(unknownPlayer));
    }

    @Test
    void shouldSecondPlayerWinSetAfterTieBreak() {
        awardRegularGames(firstPlayer, 5);
        awardRegularGames(secondPlayer, 6);
        awardRegularGames(firstPlayer, 1);
        awardPoints(secondPlayer, 6);

        set.awardPoint(secondPlayer);

        assertEquals(6, set.getGames(firstPlayer));
        assertEquals(7, set.getGames(secondPlayer));
        assertTrue(set.isSetOver());
        assertEquals(secondPlayer, set.determineWinner().orElseThrow());
    }

    @Test
    void shouldNotEndSetWhenSecondPlayerHasOneGameLead() {
        awardRegularGames(firstPlayer, 5);
        awardRegularGames(secondPlayer, 5);
        awardPoints(secondPlayer, 3);

        set.awardPoint(secondPlayer);

        assertEquals(5, set.getGames(firstPlayer));
        assertEquals(6, set.getGames(secondPlayer));
        assertEquals("0", set.getScore(firstPlayer));
        assertEquals("0", set.getScore(secondPlayer));
        assertFalse(set.isSetOver());
        assertFalse(set.isTieBreak());
        assertTrue(set.determineWinner().isEmpty());
    }

    private void awardRegularGames(TennisPlayer player, int games) {
        for (int i = 0; i < games; i++) {
            awardPoints(player, POINTS_TO_WIN_GAME);
        }
    }

    private void awardPoints(TennisPlayer player, int points) {
        for (int i = 0; i < points; i++) {
            set.awardPoint(player);
        }
    }
}