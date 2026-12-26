package com.payments;

import com.payments.service.Bank;
import com.payments.service.BankSilentException;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

/** A bank that remembers how much it has taken. The card "empty" has no money. */
@Component
@Primary
class TestBank implements Bank {

    private final Map<String, Answer> answers = new HashMap<>();
    private final Map<String, String> cards = new HashMap<>();
    private final Map<String, Integer> taken = new HashMap<>();
    private boolean silentBefore;
    private boolean silentAfter;

    synchronized void reset() {
        answers.clear();
        cards.clear();
        taken.clear();
        silentBefore = false;
        silentAfter = false;
    }

    /** The next charge gets lost: the bank never sees it. */
    void loseTheNextCharge() {
        silentBefore = true;
    }

    /** The bank receives the next charge, but its answer gets lost. */
    void loseTheNextAnswer() {
        silentAfter = true;
    }

    /** What has been taken from a card, minus what has been given back. */
    synchronized int takenFrom(String card) {
        return taken.getOrDefault(card, 0);
    }

    @Override
    public synchronized Answer charge(String reference, String card, int cents) {
        if (silentBefore) {
            silentBefore = false;
            throw new BankSilentException();
        }
        Answer answer = card.equals("empty") ? Answer.REFUSED : Answer.ACCEPTED;
        answers.put(reference, answer);
        cards.put(reference, card);
        if (answer == Answer.ACCEPTED) {
            taken.merge(card, cents, Integer::sum);
        }
        if (silentAfter) {
            silentAfter = false;
            throw new BankSilentException();
        }
        return answer;
    }

    @Override
    public synchronized Optional<Answer> answerTo(String reference) {
        return Optional.ofNullable(answers.get(reference));
    }

    @Override
    public synchronized void refund(String reference, int cents) {
        taken.merge(cards.get(reference), -cents, Integer::sum);
    }
}
