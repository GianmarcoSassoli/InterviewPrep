package com.store.error;

/** The bank did not accept the card: the API answers 402. */
public class PaymentRefusedException extends Exception {

    public PaymentRefusedException(String message) {
        super(message);
    }
}
