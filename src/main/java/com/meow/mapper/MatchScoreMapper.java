package com.meow.mapper;

import com.meow.domain.Match;
import com.meow.domain.TennisPlayer;
import com.meow.dto.response.MatchScoreResponse;
import com.meow.dto.response.PlayerScoreResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public abstract class MatchScoreMapper {

    @Mapping(target = "firstPlayer", expression = "java(toPlayerScoreDto(match, match.getFirstPlayer()))")
    @Mapping(target = "secondPlayer", expression = "java(toPlayerScoreDto(match, match.getSecondPlayer()))")
    @Mapping(target = "winnerName", expression = "java(getWinnerName(match))")
    public abstract MatchScoreResponse toDto(Match match);

    protected PlayerScoreResponse toPlayerScoreDto(Match match, TennisPlayer player) {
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

    protected String getWinnerName(Match match) {
        return match.determineWinner()
                .map(TennisPlayer::name)
                .orElse(null);
    }
}