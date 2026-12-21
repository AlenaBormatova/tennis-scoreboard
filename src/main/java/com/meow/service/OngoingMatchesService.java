package com.meow.service;

import com.meow.domain.Match;
import com.meow.domain.TennisPlayer;
import com.meow.dto.response.MatchScoreResponse;
import com.meow.entity.Player;
import com.meow.exception.MatchNotFoundException;
import com.meow.exception.PlayerNotInMatchException;
import com.meow.exception.SamePlayerNamesException;
import com.meow.mapper.MatchScoreMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
public class OngoingMatchesService {

    // TODO: Класс совмещает несколько разных ответственностей:
        // - работает с текущими матчами
        // - создаёт JPA Entity Player
        // - занимается преобразованием JPA Entity Player —> TennisPlayer
        // - управляет хранилищем активных матчей в памяти
        //
        // Это нарушает принцип единой ответственности (SRP).
        // Стоит разделить эти роли на несколько более специализированных классов.

    private final Map<UUID, Match> ongoingMatches = new ConcurrentHashMap<>();
    private final MatchScoreMapper matchScoreMapper;
    private final FinishedMatchesService finishedMatchesService;
    private final PlayerService playerService;

    public UUID createMatch(String firstPlayerName, String secondPlayerName) {
        firstPlayerName = firstPlayerName.strip();
        secondPlayerName = secondPlayerName.strip();

        validateDifferentPlayers(firstPlayerName, secondPlayerName);

        // TODO: Создание обоих игроков должно выполняться в единой транзакции.
            // Разные транзакции не сломают логику, но единая транзакция будет соответствовать духу операции "создать матч".
        Player firstPlayer = playerService.findOrCreatePlayer(firstPlayerName);
        Player secondPlayer = playerService.findOrCreatePlayer(secondPlayerName);

        TennisPlayer firstTennisPlayer = new TennisPlayer(firstPlayer.getId(), firstPlayer.getName());
        TennisPlayer secondTennisPlayer = new TennisPlayer(secondPlayer.getId(), secondPlayer.getName());

        Match match = new Match(firstTennisPlayer, secondTennisPlayer);

        // Лучше matchId
        UUID uuid = UUID.randomUUID();

        ongoingMatches.put(uuid, match);

        return uuid;
    }

    public MatchScoreResponse getMatchScore(UUID uuid) { // Лучше назвать аргумент matchId
        Match match = getMatchOrThrow(uuid);

        synchronized (match) {
            validateMatchExists(uuid);

            return matchScoreMapper.toDto(match);
        }
    }

    public MatchScoreResponse awardPoint(UUID uuid, String playerName) { // Лучше назвать аргумент matchId
        Match match = getMatchOrThrow(uuid);

        synchronized (match) {
            validateMatchExists(uuid);

            // В текущей реализации стоит вынести логику определения pointWinner во вспомогательный метод.
                // В идеале логику поиска игрока по имени и начисления ему очка лучше инкапсулировать внутри самого класса матча
                // (следуя принципу Tell, Don't Ask), чтобы не вытаскивать игроков наружу в сервис.
            TennisPlayer firstPlayer = match.getFirstPlayer();
            TennisPlayer secondPlayer = match.getSecondPlayer();

            TennisPlayer pointWinner;

            if (firstPlayer.name().equals(playerName)) {
                pointWinner = firstPlayer;
            } else if (secondPlayer.name().equals(playerName)) {
                pointWinner = secondPlayer;
            } else {
                throw new PlayerNotInMatchException("Player is not a participant in the match");
            }

            match.awardPoint(pointWinner);

            if (match.isMatchOver()) {
                finishedMatchesService.save(match);
                removeMatch(uuid);
            }

            return matchScoreMapper.toDto(match);
        }
    }

    private Optional<Match> getMatch(UUID uuid) { // Лучше назвать аргумент matchId
        return Optional.ofNullable(ongoingMatches.get(uuid));
    }

    private void removeMatch(UUID uuid) { // Лучше назвать аргумент matchId
        ongoingMatches.remove(uuid);
    }

    private void validateMatchExists(UUID uuid) { // Лучше назвать аргумент matchId
        if (!ongoingMatches.containsKey(uuid)) {
            throw new MatchNotFoundException("Match not found");
        }
    }

    private Match getMatchOrThrow(UUID uuid) { // Лучше назвать аргумент matchId
        return getMatch(uuid)
                .orElseThrow(() -> new MatchNotFoundException("Match not found"));
    }

    private void validateDifferentPlayers(String firstPlayerName, String secondPlayerName) {

        // Стоит сравнивать имена без учёта регистра (equalsIgnoreCase), иначе можно создать матч между "Ivan" и "ivan".
        if (firstPlayerName.equals(secondPlayerName)) {
            throw new SamePlayerNamesException("Player names must be different");
        }
    }
}