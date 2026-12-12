package com.meow.domain;

public record TennisPlayer(int id, String name) {

    public TennisPlayer {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Player name cannot be null or blank");
        }

        if (id <= 0) {
            throw new IllegalArgumentException("Player id must be positive");
        }
    }
}