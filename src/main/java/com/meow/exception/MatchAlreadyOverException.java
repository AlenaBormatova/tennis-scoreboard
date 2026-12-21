package com.meow.exception;

public class MatchAlreadyOverException extends IllegalStateException {

    // Можно назвать AlreadyFinishedException и использовать в проверках в гейме-сете-матче с нужным сообщением.

    public MatchAlreadyOverException(String message) {
        super(message);
    }
}