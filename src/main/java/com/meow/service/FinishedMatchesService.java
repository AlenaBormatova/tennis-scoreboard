package com.meow.service;

import com.meow.dao.MatchDao;
import com.meow.dao.PlayerDao;
import com.meow.domain.Match;
import com.meow.dto.response.FinishedMatchResponse;
import com.meow.dto.response.FinishedMatchesResponse;
import com.meow.entity.Player;
import com.meow.mapper.FinishedMatchMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class FinishedMatchesService {

    private static final int PAGE_SIZE = 10;

    private final MatchDao matchDao;
    private final PlayerDao playerDao;
    private final FinishedMatchMapper finishedMatchMapper;

    public FinishedMatchesService(MatchDao matchDao, PlayerDao playerDao, FinishedMatchMapper finishedMatchMapper) {
        this.matchDao = matchDao;
        this.playerDao = playerDao;
        this.finishedMatchMapper = finishedMatchMapper;
    }

    @Transactional
    public void save(Match match) {
        if (!match.isMatchOver()) {
            throw new IllegalStateException("Cannot save an unfinished match");
        }

        int firstPlayerId = match.getFirstPlayer().id();
        Player firstPlayer = playerDao.findById(firstPlayerId).orElseThrow();

        int secondPlayerId = match.getSecondPlayer().id();
        Player secondPlayer = playerDao.findById(secondPlayerId).orElseThrow();

        int winnerId = match.determineWinner().orElseThrow().id();
        Player winner = winnerId == firstPlayerId ? firstPlayer : secondPlayer;

        com.meow.entity.Match finishedMatch = new com.meow.entity.Match(firstPlayer, secondPlayer, winner);
        matchDao.save(finishedMatch);
    }

    @Transactional(readOnly = true)
    public FinishedMatchesResponse findMatches(int page, String playerName) {
        if (page < 0) {
            throw new IllegalArgumentException("Page number cannot be negative");
        }

        int offset = page * PAGE_SIZE;

        List<com.meow.entity.Match> matches;
        long totalMatches;

        if (playerName == null || playerName.isBlank()) {
            matches = matchDao.findAll(offset, PAGE_SIZE);
            totalMatches = matchDao.count();
        } else {
            matches = matchDao.findByPlayerName(playerName, offset, PAGE_SIZE);
            totalMatches = matchDao.countByPlayerName(playerName);
        }

        int totalPages = (int) Math.ceil((double) totalMatches / PAGE_SIZE);

        List<FinishedMatchResponse> matchResponses = new ArrayList<>();

        for (com.meow.entity.Match match : matches) {
            FinishedMatchResponse matchResponse = finishedMatchMapper.toDto(match);
            matchResponses.add(matchResponse);
        }

        return new FinishedMatchesResponse(matchResponses, page, totalPages);
    }
}