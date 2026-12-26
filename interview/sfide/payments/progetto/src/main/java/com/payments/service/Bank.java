package com.payments.service;

import java.util.Optional;

/** The bank that moves the money. */
public interface Bank {

    enum Answer { ACCEPTED, REFUSED }

    /**
     * Takes money from a card. The bank does not look at the reference: asking twice takes the money
     * twice.
     *
     * @throws BankSilentException if there is no answer
     */
    Answer charge(String reference, String card, int cents);

    /** What the bank has answered to a charge. Empty if it has never received it. */
    Optional<Answer> answerTo(String reference);

    /** Gives money back to the card of a charge. */
    void refund(String reference, int cents);
}
