package com.portfolio.service;

/** The data does not allow an answer: the API answers 409. */
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}
