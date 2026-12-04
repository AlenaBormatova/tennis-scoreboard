package com.meow.service;

import com.meow.domain.Match;
import com.meow.dto.response.MatchScoreResponse;
import com.meow.entity.Player;
import com.meow.exception.MatchNotFoundException;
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

    private final Map<UUID, Match> ongoingMatches = new ConcurrentHashMap<>();
    private final MatchScoreMapper matchScoreMapper;

    public UUID createMatch(Player firstPlayer, Player secondPlayer) {

        Match match = new Match(firstPlayer, secondPlayer);
        UUID uuid = UUID.randomUUID();

        ongoingMatches.put(uuid, match);

        return uuid;
    }

    public Optional<Match> getMatch(UUID uuid) {
        return Optional.ofNullable(ongoingMatches.get(uuid));
    }

    public void removeMatch(UUID uuid) {
        ongoingMatches.remove(uuid);
    }

    public MatchScoreResponse getMatchScore(UUID uuid) {
        Match match = getMatch(uuid)
                .orElseThrow(() -> new MatchNotFoundException("Match not found"));

        return matchScoreMapper.toDto(match);
    }
}