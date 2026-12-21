package com.meow.domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class RegularGameTest {

    // Подготовку состояния "ровно" (40:40) можно вынести во вспомогательный метод (например, reachDeuce()),
        // так как эти две строки повторяются в шести тестах.

    // Симметричные тесты для первого и второго игрока (получение AD, потеря AD, победа)
        // названы не единообразно: для второго игрока это указано в имени (SecondPlayer), а для первого — нет.
        // Можно либо поправить названия, либо объединить парные сценарии в @ParameterizedTest.

    private TennisPlayer firstPlayer;
    private TennisPlayer secondPlayer;
    private RegularGame game;

    @BeforeEach
    void setUp() {
        firstPlayer = new TennisPlayer(1, "Anna");
        secondPlayer = new TennisPlayer(2, "Maria");
        game = new RegularGame(firstPlayer, secondPlayer);
    }

    @ParameterizedTest
    @CsvSource({"0, 0", "1, 15", "2, 30", "3, 40"})
    void shouldDisplayCorrectScore(int points, String expectedScore) {
        awardPoints(firstPlayer, points);

        assertEquals(expectedScore, game.getScore(firstPlayer));
        assertEquals("0", game.getScore(secondPlayer));
        assertFalse(game.isGameOver());
    }

    @Test
    void shouldWinGameAfterFourthPoint() {
        awardPoints(firstPlayer, 3);

        game.awardPoint(firstPlayer);

        assertTrue(game.isGameOver());
        assertEquals(firstPlayer, game.determineWinner().orElseThrow());
    }

    @Test
    void shouldNotEndGameAfterDeuce() {
        awardPoints(firstPlayer, 3);
        awardPoints(secondPlayer, 3);

        game.awardPoint(firstPlayer);

        assertEquals("AD", game.getScore(firstPlayer));
        assertEquals("40", game.getScore(secondPlayer));
        assertFalse(game.isGameOver());
        assertTrue(game.determineWinner().isEmpty());
    }

    @Test
    void shouldSecondPlayerGetAdvantage() {
        awardPoints(firstPlayer, 3);
        awardPoints(secondPlayer, 3);

        game.awardPoint(secondPlayer);

        assertEquals("40", game.getScore(firstPlayer));
        assertEquals("AD", game.getScore(secondPlayer));
        assertFalse(game.isGameOver());
        assertTrue(game.determineWinner().isEmpty());
    }

    @Test
    void shouldReturnToDeuceAfterSecondPlayerLosesAdvantage() {
        awardPoints(firstPlayer, 3);
        awardPoints(secondPlayer, 3);

        game.awardPoint(secondPlayer);
        game.awardPoint(firstPlayer);

        assertEquals("40", game.getScore(firstPlayer));
        assertEquals("40", game.getScore(secondPlayer));
        assertFalse(game.isGameOver());
        assertTrue(game.determineWinner().isEmpty());
    }

    // В этом тесте блоки Act и Assert повторяются несколько раз подряд.
        // Лучше придерживаться структуры одного сценария на тест: подготовить серию розыгрышей в Arrange,
        // выполнить решающее действие в Act и проверить итоговую победу в Assert.
    @Test
    void shouldWinGameAfterMultipleDeuces() {
        awardPoints(firstPlayer, 3);
        awardPoints(secondPlayer, 3);

        game.awardPoint(firstPlayer);
        game.awardPoint(secondPlayer);

        assertEquals("40", game.getScore(firstPlayer));
        assertEquals("40", game.getScore(secondPlayer));
        assertFalse(game.isGameOver());
        assertTrue(game.determineWinner().isEmpty());

        game.awardPoint(secondPlayer);
        game.awardPoint(firstPlayer);

        assertEquals("40", game.getScore(firstPlayer));
        assertEquals("40", game.getScore(secondPlayer));
        assertFalse(game.isGameOver());
        assertTrue(game.determineWinner().isEmpty());

        game.awardPoint(secondPlayer);
        game.awardPoint(secondPlayer);

        assertTrue(game.isGameOver());
        assertEquals(secondPlayer, game.determineWinner().orElseThrow());
    }

    @Test
    void shouldReturnToDeuceAfterLosingAdvantage() {
        awardPoints(firstPlayer, 3);
        awardPoints(secondPlayer, 3);
        game.awardPoint(firstPlayer);

        game.awardPoint(secondPlayer);

        assertEquals("40", game.getScore(firstPlayer));
        assertEquals("40", game.getScore(secondPlayer));
        assertFalse(game.isGameOver());
        assertTrue(game.determineWinner().isEmpty());
    }

    @Test
    void shouldWinGameAfterAdvantage() {
        awardPoints(firstPlayer, 3);
        awardPoints(secondPlayer, 3);
        game.awardPoint(firstPlayer);

        game.awardPoint(firstPlayer);

        assertTrue(game.isGameOver());
        assertEquals(firstPlayer, game.determineWinner().orElseThrow());
    }

    @Test
    void shouldThrowExceptionWhenAwardingPointAfterGameOver() {
        awardPoints(firstPlayer, 4);

        assertThrows(IllegalStateException.class, () -> game.awardPoint(firstPlayer));
    }

    @Test
    void shouldSecondPlayerWinGame() {
        awardPoints(secondPlayer, 3);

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