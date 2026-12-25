package com.guesthouse.error;

/** The request breaks a rule of the application: the API answers 409. */
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}
