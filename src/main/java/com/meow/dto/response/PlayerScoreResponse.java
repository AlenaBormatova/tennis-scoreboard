package com.meow.dto.response;

public record PlayerScoreResponse(String name, String points, int games, int sets, Integer tieBreakPoints) {
}