package com.meow.service;

import com.meow.dao.MatchDao;
import com.meow.dao.PlayerDao;
import com.meow.domain.Match;
import com.meow.dto.response.FinishedMatchResponse;
import com.meow.dto.response.FinishedMatchesResponse;
import com.meow.entity.Player;
import com.meow.mapper.FinishedMatchMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class FinishedMatchesService {

    // Размер страницы по умолчанию более уместно хранить в контроллере,
        // так как в идеале он должен приходить с фронтенда.
        // А сервис должен принимать это значение в качестве аргумента в методы.
    private static final int PAGE_SIZE = 10;

    private final MatchDao matchDao;
    private final PlayerDao playerDao;
    private final FinishedMatchMapper finishedMatchMapper;

    @Transactional
    public void save(Match match) {
        if (!match.isMatchOver()) {
            throw new IllegalStateException("Cannot save an unfinished match");
        }

        // Получения ссылки для каждого из игроков дублируется — стоит вынести эту логику во вспомогательный метод.
        int firstPlayerId = match.getFirstPlayer().id();
        Player firstPlayer = playerDao.getReferenceById(firstPlayerId);

        int secondPlayerId = match.getSecondPlayer().id();
        Player secondPlayer = playerDao.getReferenceById(secondPlayerId);

        // Логику получения победителя тоже стоит вынести во вспомогательный метод
            // (и вместо пустого orElseThrow() лучше бросать IllegalStateException с понятным сообщением).
        int winnerId = match.determineWinner().orElseThrow().id();
        Player winner = winnerId == firstPlayerId ? firstPlayer : secondPlayer;

        // В одном классе используются два класса с именем Match (доменная модель и JPA-сущность),
            // из-за чего приходится писать полное имя пакета com.meow.entity.Match.
            // Лучше переименовать одну из моделей (например, доменную в TennisMatch), чтобы избежать путаницы.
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

        // Преобразование List<Match> matches —> List<FinishedMatchResponse> тоже можно вынести в маппер.
        List<FinishedMatchResponse> matchResponses = new ArrayList<>();

        for (com.meow.entity.Match match : matches) {
            FinishedMatchResponse matchResponse = finishedMatchMapper.toDto(match);
            matchResponses.add(matchResponse);
        }

        return new FinishedMatchesResponse(matchResponses, page, totalPages);
    }
}