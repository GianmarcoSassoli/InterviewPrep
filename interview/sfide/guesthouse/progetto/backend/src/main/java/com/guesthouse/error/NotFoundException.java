package com.guesthouse.error;

/** The id in the request does not exist: the API answers 404. */
public class NotFoundException extends RuntimeException {

    public NotFoundException(String what, Long id) {
        super(what + " " + id + " does not exist");
    }
}
