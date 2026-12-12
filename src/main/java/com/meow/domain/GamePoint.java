package com.meow.domain;

import lombok.Getter;

public enum GamePoint {
    LOVE("0"),
    FIFTEEN("15"),
    THIRTY("30"),
    FORTY("40"),
    ADVANTAGE("AD"),
    WIN("40");

    @Getter
    private final String displayValue;

    GamePoint(String displayValue) {
        this.displayValue = displayValue;
    }
}