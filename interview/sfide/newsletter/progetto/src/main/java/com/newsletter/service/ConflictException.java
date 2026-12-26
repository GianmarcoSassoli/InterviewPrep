package com.newsletter.service;

/** The request is clear but cannot be done now: the API answers 409. */
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}
