package com.meow.domain;

import com.meow.entity.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class MatchTest {

    private static final int POINTS_TO_WIN_GAME = 4;
    private static final int GAMES_TO_WIN_SET = 6;

    private Player firstPlayer;
    private Player secondPlayer;
    private Match match;

    @BeforeEach
    void setUp() {
        firstPlayer = new Player("Anna");
        secondPlayer = new Player("Maria");

        match = new Match(firstPlayer, secondPlayer);
    }

    @Test
    void shouldIncreaseSetScoreAfterWinningSet() {
        awardRegularGames(firstPlayer, 5);
        awardPoints(firstPlayer, 3);

        match.awardPoint(firstPlayer);

        assertEquals(1, match.getSets(firstPlayer));
        assertEquals(0, match.getSets(secondPlayer));
        assertEquals(0, match.getGames(firstPlayer));
        assertEquals(0, match.getGames(secondPlayer));
        assertEquals("0", match.getScore(firstPlayer));
        assertEquals("0", match.getScore(secondPlayer));
        assertFalse(match.isMatchOver());
        assertTrue(match.determineWinner().isEmpty());
    }

    @Test
    void shouldWinMatchAfterTwoSets() {
        awardSets(firstPlayer, 1);
        awardRegularGames(firstPlayer, 5);
        awardPoints(firstPlayer, 3);

        match.awardPoint(firstPlayer);

        assertEquals(2, match.getSets(firstPlayer));
        assertEquals(0, match.getSets(secondPlayer));
        assertTrue(match.isMatchOver());
        assertEquals(firstPlayer, match.determineWinner().orElseThrow());
    }

    @Test
    void shouldNotEndMatchAtOneSetAll() {
        awardSets(firstPlayer, 1);
        awardRegularGames(secondPlayer, 5);
        awardPoints(secondPlayer, 3);

        match.awardPoint(secondPlayer);

        assertEquals(1, match.getSets(firstPlayer));
        assertEquals(1, match.getSets(secondPlayer));
        assertFalse(match.isMatchOver());
        assertTrue(match.determineWinner().isEmpty());
    }

    @Test
    void shouldWinMatchAfterThreeSets() {
        awardSets(firstPlayer, 1);
        awardSets(secondPlayer, 1);
        awardRegularGames(firstPlayer, 5);
        awardPoints(firstPlayer, 3);

        match.awardPoint(firstPlayer);

        assertEquals(2, match.getSets(firstPlayer));
        assertEquals(1, match.getSets(secondPlayer));
        assertTrue(match.isMatchOver());
        assertEquals(firstPlayer, match.determineWinner().orElseThrow());
    }

    @Test
    void shouldSecondPlayerWinMatch() {
        awardSets(secondPlayer, 1);
        awardRegularGames(secondPlayer, 5);
        awardPoints(secondPlayer, 3);

        match.awardPoint(secondPlayer);

        assertEquals(0, match.getSets(firstPlayer));
        assertEquals(2, match.getSets(secondPlayer));
        assertTrue(match.isMatchOver());
        assertEquals(secondPlayer, match.determineWinner().orElseThrow());
    }

    @Test
    void shouldThrowExceptionWhenAwardingPointAfterMatchOver() {
        awardSets(firstPlayer, 2);

        assertThrows(IllegalStateException.class, () -> match.awardPoint(firstPlayer));
    }

    @Test
    void shouldThrowExceptionWhenGettingSetsOfUnknownPlayer() {
        Player unknownPlayer = new Player("Fedor");

        assertThrows(IllegalArgumentException.class, () -> match.getSets(unknownPlayer));
    }

    @Test
    void shouldNotBeTieBreakDuringRegularGame() {
        assertFalse(match.isTieBreak());
    }

    @Test
    void shouldBeTieBreakAtSixGamesAll() {
        awardRegularGames(firstPlayer, 5);
        awardRegularGames(secondPlayer, 5);
        awardRegularGames(firstPlayer, 1);
        awardPoints(secondPlayer, 3);

        match.awardPoint(secondPlayer);

        assertEquals(6, match.getGames(firstPlayer));
        assertEquals(6, match.getGames(secondPlayer));
        assertFalse(match.isMatchOver());
        assertTrue(match.isTieBreak());
        assertTrue(match.determineWinner().isEmpty());
    }

    private void awardSets(Player player, int sets) {
        for (int i = 0; i < sets; i++) {
            awardRegularGames(player, GAMES_TO_WIN_SET);
        }
    }

    private void awardRegularGames(Player player, int games) {
        for (int i = 0; i < games; i++) {
            awardPoints(player, POINTS_TO_WIN_GAME);
        }
    }

    private void awardPoints(Player player, int points) {
        for (int i = 0; i < points; i++) {
            match.awardPoint(player);
        }
    }
}