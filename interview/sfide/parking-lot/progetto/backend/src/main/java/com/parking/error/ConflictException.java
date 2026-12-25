package com.parking.error;

/** The request breaks a rule of the car park: the API answers 409. */
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}
