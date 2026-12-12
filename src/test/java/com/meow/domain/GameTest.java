package com.meow.domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class GameTest {

    private TennisPlayer firstPlayer;
    private TennisPlayer secondPlayer;

    @BeforeEach
    void setUp() {
        firstPlayer = new TennisPlayer(1, "Anna");
        secondPlayer = new TennisPlayer(2, "Maria");
    }

    @ParameterizedTest
    @CsvSource({"0, 0", "1, 15", "2, 30", "3, 40"})
    void shouldDisplayCorrectScore(int points, String expectedScore) {
        Game game = createRegularGame();

        awardPoints(game, firstPlayer, points);

        assertEquals(expectedScore, game.getScore(firstPlayer));
        assertEquals("0", game.getScore(secondPlayer));
        assertFalse(game.isGameOver());
    }

    @Test
    void shouldWinGameAfterFourthPoint() {
        Game game = createRegularGame();

        awardPoints(game, firstPlayer, 3);

        game.awardPoint(firstPlayer);

        assertTrue(game.isGameOver());
        assertEquals(firstPlayer, game.determineWinner().orElseThrow());
    }

    @Test
    void shouldNotEndGameAfterDeuce() {
        Game game = createRegularGame();

        awardPoints(game, firstPlayer, 3);
        awardPoints(game, secondPlayer, 3);

        game.awardPoint(firstPlayer);

        assertEquals("AD", game.getScore(firstPlayer));
        assertEquals("40", game.getScore(secondPlayer));
        assertFalse(game.isGameOver());
        assertTrue(game.determineWinner().isEmpty());
    }

    @Test
    void shouldReturnToDeuceAfterLosingAdvantage() {
        Game game = createRegularGame();

        awardPoints(game, firstPlayer, 3);
        awardPoints(game, secondPlayer, 3);
        game.awardPoint(firstPlayer);

        game.awardPoint(secondPlayer);

        assertEquals("40", game.getScore(firstPlayer));
        assertEquals("40", game.getScore(secondPlayer));
        assertFalse(game.isGameOver());
        assertTrue(game.determineWinner().isEmpty());
    }

    @Test
    void shouldWinGameAfterAdvantage() {
        Game game = createRegularGame();

        awardPoints(game, firstPlayer, 3);
        awardPoints(game, secondPlayer, 3);
        game.awardPoint(firstPlayer);

        game.awardPoint(firstPlayer);

        assertTrue(game.isGameOver());
        assertEquals(firstPlayer, game.determineWinner().orElseThrow());
    }

    @Test
    void shouldWinTieBreakAfterSeventhPoint() {
        Game game = createTieBreakGame();

        awardPoints(game, firstPlayer, 6);

        game.awardPoint(firstPlayer);

        assertEquals("7", game.getScore(firstPlayer));
        assertEquals("0", game.getScore(secondPlayer));
        assertTrue(game.isGameOver());
        assertEquals(firstPlayer, game.determineWinner().orElseThrow());
    }

    @Test
    void shouldNotEndTieBreakWithOnePointLead() {
        Game game = createTieBreakGame();

        awardPoints(game, firstPlayer, 6);
        awardPoints(game, secondPlayer, 6);

        game.awardPoint(firstPlayer);

        assertEquals("7", game.getScore(firstPlayer));
        assertEquals("6", game.getScore(secondPlayer));
        assertFalse(game.isGameOver());
        assertTrue(game.determineWinner().isEmpty());
    }

    @Test
    void shouldWinTieBreakWithTwoPointLead() {
        Game game = createTieBreakGame();

        awardPoints(game, firstPlayer, 6);
        awardPoints(game, secondPlayer, 6);
        game.awardPoint(firstPlayer);

        game.awardPoint(firstPlayer);

        assertEquals("8", game.getScore(firstPlayer));
        assertEquals("6", game.getScore(secondPlayer));
        assertTrue(game.isGameOver());
        assertEquals(firstPlayer, game.determineWinner().orElseThrow());
    }

    @Test
    void shouldThrowExceptionWhenAwardingPointAfterGameOver() {
        Game game = createRegularGame();

        awardPoints(game, firstPlayer, 4);

        assertThrows(IllegalStateException.class, () -> game.awardPoint(firstPlayer));
    }

    @Test
    void shouldSecondPlayerWinGame() {
        Game game = createRegularGame();

        awardPoints(game, secondPlayer, 3);

        game.awardPoint(secondPlayer);

        assertTrue(game.isGameOver());
        assertEquals(secondPlayer, game.determineWinner().orElseThrow());
    }

    @Test
    void shouldThrowExceptionWhenAwardingPointToUnknownPlayer() {
        TennisPlayer unknownPlayer = new TennisPlayer(3, "Fedor");
        Game game = createRegularGame();

        assertThrows(IllegalArgumentException.class, () -> game.awardPoint(unknownPlayer));
    }

    @Test
    void shouldThrowExceptionWhenGettingScoreOfUnknownPlayer() {
        TennisPlayer unknownPlayer = new TennisPlayer(3, "Fedor");
        Game game = createRegularGame();

        assertThrows(IllegalArgumentException.class, () -> game.getScore(unknownPlayer));
    }

    private Game createRegularGame() {
        return new Game(firstPlayer, secondPlayer, 4, 2, false);
    }

    private Game createTieBreakGame() {
        return new Game(firstPlayer, secondPlayer, 7, 2, true);
    }

    private void awardPoints(Game game, TennisPlayer player, int points) {
        for (int i = 0; i < points; i++) {
            game.awardPoint(player);
        }
    }
}