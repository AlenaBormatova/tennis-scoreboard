package com.meow.dto.response;

public record MatchScoreResponse(PlayerScoreResponse firstPlayer, PlayerScoreResponse secondPlayer, String winnerName) {
}