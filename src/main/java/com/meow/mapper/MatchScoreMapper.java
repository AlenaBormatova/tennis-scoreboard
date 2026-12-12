package com.meow.mapper;

import com.meow.domain.Match;
import com.meow.domain.TennisPlayer;
import com.meow.dto.response.MatchScoreResponse;
import com.meow.dto.response.PlayerScoreResponse;
import org.springframework.stereotype.Component;

@Component
public class MatchScoreMapper {

    public MatchScoreResponse toDto(Match match) {
        PlayerScoreResponse firstPlayer = toPlayerScoreDto(match, match.getFirstPlayer());
        PlayerScoreResponse secondPlayer = toPlayerScoreDto(match, match.getSecondPlayer());
        String winnerName = match.determineWinner()
                .map(TennisPlayer::name)
                .orElse(null);

        return new MatchScoreResponse(
                firstPlayer,
                secondPlayer,
                winnerName
        );
    }

    private PlayerScoreResponse toPlayerScoreDto(Match match, TennisPlayer player) {
        String name = player.name();
        int games = match.getGames(player);
        int sets = match.getSets(player);
        String points;
        Integer tieBreakPoints;

        if (match.isTieBreak()) {
            points = null;
            tieBreakPoints = Integer.valueOf(match.getScore(player));
        } else {
            points = match.getScore(player);
            tieBreakPoints = null;
        }

        return new PlayerScoreResponse(name, points, games, sets, tieBreakPoints);
    }
}