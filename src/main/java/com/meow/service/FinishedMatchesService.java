package com.meow.service;

import com.meow.dao.MatchDao;
import com.meow.domain.Match;
import com.meow.dto.response.FinishedMatchResponse;
import com.meow.dto.response.FinishedMatchesResponse;
import com.meow.entity.Player;
import com.meow.mapper.FinishedMatchMapper;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class FinishedMatchesService {

    private static final int PAGE_SIZE = 10;

    private final MatchDao matchDao;
    private final FinishedMatchMapper finishedMatchMapper;

    public FinishedMatchesService(MatchDao matchDao, FinishedMatchMapper finishedMatchMapper) {
        this.matchDao = matchDao;
        this.finishedMatchMapper = finishedMatchMapper;
    }

    public void save(Match match) {
        if (!match.isMatchOver()) {
            throw new IllegalStateException("Cannot save an unfinished match");
        }

        Player firstPlayer = match.getFirstPlayer();
        Player secondPlayer = match.getSecondPlayer();
        Player winner = match.determineWinner().orElseThrow();

        com.meow.entity.Match finishedMatch = new com.meow.entity.Match();

        finishedMatch.setFirstPlayer(firstPlayer);
        finishedMatch.setSecondPlayer(secondPlayer);
        finishedMatch.setWinner(winner);

        matchDao.save(finishedMatch);
    }

    public FinishedMatchesResponse findMatches(int page, String playerName) {
        if (page < 0) {
            throw new IllegalArgumentException("Page number cannot be negative");
        }

        List<com.meow.entity.Match> matches;
        long totalMatches;

        if (playerName == null || playerName.isBlank()) {
            matches = matchDao.findAll(page, PAGE_SIZE);
            totalMatches = matchDao.count();
        } else {
            matches = matchDao.findByPlayerName(playerName, page, PAGE_SIZE);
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