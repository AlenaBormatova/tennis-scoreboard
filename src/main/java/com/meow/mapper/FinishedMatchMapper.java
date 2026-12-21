package com.meow.mapper;

import com.meow.dto.response.FinishedMatchResponse;
import com.meow.entity.Match;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring") // Для "spring" в mapstruct есть специальная константа: MappingConstants.ComponentModel.SPRING
public interface FinishedMatchMapper {

    // Можно добавить метод List<FinishedMatchResponse> toDto(List<Match> matches).

    @Mapping(source = "firstPlayer.name", target = "firstPlayerName")
    @Mapping(source = "secondPlayer.name", target = "secondPlayerName")
    @Mapping(source = "winner.name", target = "winnerName")
    FinishedMatchResponse toDto(Match match);
}