package com.meow.exception;

public class SamePlayerNamesException extends RuntimeException {

    public SamePlayerNamesException(String message) {
        super(message);
    }
}