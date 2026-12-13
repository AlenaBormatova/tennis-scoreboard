package com.meow.service;

import com.meow.dao.MatchDao;
import com.meow.dao.PlayerDao;
import com.meow.dto.response.FinishedMatchResponse;
import com.meow.dto.response.FinishedMatchesResponse;
import com.meow.entity.Match;
import com.meow.entity.Player;
import com.meow.mapper.FinishedMatchMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mapstruct.factory.Mappers;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.nullable;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

public class FinishedMatchesServiceTest {

    private MatchDao matchDao;
    private FinishedMatchesService finishedMatchesService;

    @BeforeEach
    public void setUp() {
        matchDao = mock(MatchDao.class);
        PlayerDao playerDao = mock(PlayerDao.class);
        FinishedMatchMapper finishedMatchMapper = Mappers.getMapper(FinishedMatchMapper.class);
        finishedMatchesService = new FinishedMatchesService(matchDao, playerDao, finishedMatchMapper);
    }

    @Test
    void shouldCalculateTotalPagesCorrectly() {
        when(matchDao.count()).thenReturn(23L);
        when(matchDao.findAll(0, 10)).thenReturn(List.of());

        FinishedMatchesResponse response = finishedMatchesService.findMatches(0, null);

        assertEquals(3, response.totalPages());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = "   ")
    void shouldReturnAllMatchesWhenPlayerNameIsAbsent(String playerName) {
        Match match = createMatch("Alice", "Bob");

        when(matchDao.count()).thenReturn(1L);
        when(matchDao.findAll(0, 10)).thenReturn(List.of(match));

        FinishedMatchesResponse response = finishedMatchesService.findMatches(0, playerName);

        FinishedMatchResponse expectedMatch = new FinishedMatchResponse("Alice", "Bob", "Alice");
        assertEquals(List.of(expectedMatch), response.matches());

        assertEquals(0, response.currentPage());
        assertEquals(1, response.totalPages());

        verify(matchDao).findAll(0, 10);
        verify(matchDao).count();
        verify(matchDao, never()).findByPlayerName(nullable(String.class), anyInt(), anyInt());
        verify(matchDao, never()).countByPlayerName(nullable(String.class));
    }

    @Test
    void shouldReturnMatchesFilteredByPlayerName() {
        Match match = createMatch("Alice", "Bob");

        when(matchDao.findByPlayerName("ali", 0, 10)).thenReturn(List.of(match));
        when(matchDao.countByPlayerName("ali")).thenReturn(1L);

        FinishedMatchesResponse response = finishedMatchesService.findMatches(0, "ali");

        FinishedMatchResponse expectedMatch = new FinishedMatchResponse("Alice", "Bob", "Alice");
        assertEquals(List.of(expectedMatch), response.matches());

        assertEquals(0, response.currentPage());
        assertEquals(1, response.totalPages());

        verify(matchDao).findByPlayerName("ali", 0, 10);
        verify(matchDao).countByPlayerName("ali");
        verify(matchDao, never()).findAll(anyInt(), anyInt());
        verify(matchDao, never()).count();
    }

    @Test
    void shouldReturnEmptyListWhenNoMatchesFound() {
        when(matchDao.findByPlayerName("Unknown", 0, 10)).thenReturn(List.of());
        when(matchDao.countByPlayerName("Unknown")).thenReturn(0L);

        FinishedMatchesResponse response = finishedMatchesService.findMatches(0, "Unknown");

        assertTrue(response.matches().isEmpty());
        assertEquals(0, response.currentPage());
        assertEquals(0, response.totalPages());

        verify(matchDao).findByPlayerName("Unknown", 0, 10);
        verify(matchDao).countByPlayerName("Unknown");
    }

    @Test
    void shouldReturnEmptyListWhenPageIsOutOfRange() {
        when(matchDao.count()).thenReturn(23L);
        when(matchDao.findAll(50, 10)).thenReturn(List.of());

        FinishedMatchesResponse response = finishedMatchesService.findMatches(5, null);

        assertTrue(response.matches().isEmpty());
        assertEquals(5, response.currentPage());
        assertEquals(3, response.totalPages());

        verify(matchDao).findAll(50, 10);
    }

    @Test
    void shouldThrowExceptionWhenPageIsNegative() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> finishedMatchesService.findMatches(-1, null)
        );

        assertEquals("Page number cannot be negative", exception.getMessage());

        verifyNoInteractions(matchDao);
    }

    private Match createMatch(String firstPlayerName, String secondPlayerName) {
        Player firstPlayer = mock(Player.class);
        when(firstPlayer.getId()).thenReturn(1);
        when(firstPlayer.getName()).thenReturn(firstPlayerName);

        Player secondPlayer = mock(Player.class);
        when(secondPlayer.getId()).thenReturn(2);
        when(secondPlayer.getName()).thenReturn(secondPlayerName);

        return new Match(firstPlayer, secondPlayer, firstPlayer);
    }
}