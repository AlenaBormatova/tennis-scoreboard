package com.meow.exception;

public class MatchAlreadyOverException extends IllegalStateException {

    public MatchAlreadyOverException(String message) {
        super(message);
    }
}