package com.newsletter.service;

/** A message could not be sent. */
public class MailException extends RuntimeException {

    public MailException(String message) {
        super(message);
    }
}
