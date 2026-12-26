package com.matchmaking.error;

/** The request goes against what has already happened: the API answers 409. */
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}
