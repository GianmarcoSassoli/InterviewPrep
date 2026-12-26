package com.payments.service;

/** The bank has not answered in time. Nobody knows if it has done what we asked. */
public class BankSilentException extends RuntimeException {

    public BankSilentException() {
        super("The bank does not answer");
    }
}
