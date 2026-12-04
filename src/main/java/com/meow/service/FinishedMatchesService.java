package com.meow.service;

import com.meow.dao.MatchDao;
import com.meow.domain.Match;
import com.meow.entity.Player;
import org.springframework.stereotype.Service;

@Service
public class FinishedMatchesService {

    private final MatchDao matchDao;

    public FinishedMatchesService(MatchDao matchDao) {
        this.matchDao = matchDao;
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
}