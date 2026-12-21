package com.meow.mapper;

import com.meow.domain.Match;
import com.meow.domain.TennisPlayer;
import com.meow.dto.response.MatchScoreResponse;
import com.meow.dto.response.PlayerScoreResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring") // Для "spring" в mapstruct есть специальная константа: MappingConstants.ComponentModel.SPRING
public abstract class MatchScoreMapper {

    // В этом маппере все поля целевого DTO заполняются вручную через expression = "java(...)",
        // поэтому MapStruct здесь фактически не используется по назначению (и теряется проверка типов при компиляции).
        // Этот класс можно сделать обычным @Component без @Mapper. Так код станет проще и нагляднее.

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

            // Очки тай-брейка изначально хранятся в int, затем в модели переводятся в String,
                // а здесь парсятся обратно в Integer — это следствие того, что модель возвращает счёт строкой.
            tieBreakPoints = Integer.valueOf(match.getScore(player));
        } else {
            points = match.getScore(player);
            tieBreakPoints = null;
        }

        return new PlayerScoreResponse(name, points, games, sets, tieBreakPoints);
    }

    // Эту логику можно перенести в сам класс модели (TennisMatch),
        // чтобы маппер не занимался извлечением имени из Optional<TennisPlayer>.
    protected String getWinnerName(Match match) {
        return match.determineWinner()
                .map(TennisPlayer::name)
                .orElse(null);
    }
}