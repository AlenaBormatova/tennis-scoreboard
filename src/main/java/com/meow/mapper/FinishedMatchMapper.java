package com.meow.mapper;

import com.meow.dto.response.FinishedMatchResponse;
import com.meow.entity.Match;
import org.springframework.stereotype.Component;

@Component
public class FinishedMatchMapper {

    public FinishedMatchResponse toDto(Match match) {
        String firstPlayerName = match.getFirstPlayer().getName();
        String secondPlayerName = match.getSecondPlayer().getName();
        String winnerName = match.getWinner().getName();

        return new FinishedMatchResponse(firstPlayerName, secondPlayerName, winnerName);
    }
}