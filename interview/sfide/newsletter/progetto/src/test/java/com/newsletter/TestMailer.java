package com.newsletter;

import com.newsletter.service.MailException;
import com.newsletter.service.Mailer;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

/** Keeps the messages instead of sending them. Some addresses can be broken. */
@Component
@Primary
class TestMailer implements Mailer {

    record Mail(String to, String subject, String text) {}

    private final List<Mail> sent = new ArrayList<>();
    private final Set<String> broken = new HashSet<>();
    private int beforePowerCut = Integer.MAX_VALUE;

    void reset() {
        sent.clear();
        repair();
    }

    void breakAddress(String email) {
        broken.add(email);
    }

    /** After some messages, the server goes off. */
    void powerCutAfter(int messages) {
        beforePowerCut = messages;
    }

    void repair() {
        broken.clear();
        beforePowerCut = Integer.MAX_VALUE;
    }

    /** How many messages with this subject have arrived at an address. */
    long received(String email, String subject) {
        return sent.stream()
                .filter(mail -> mail.to().equalsIgnoreCase(email.strip()))
                .filter(mail -> mail.subject().equals(subject))
                .count();
    }

    /** The secret part of the link at the end of the last message to an address. */
    String linkSentTo(String email) {
        String text = sent.reversed().stream()
                .filter(mail -> mail.to().equalsIgnoreCase(email.strip()))
                .findFirst().orElseThrow().text();
        return text.substring(text.lastIndexOf('/') + 1);
    }

    @Override
    public void send(String to, String subject, String text) {
        if (beforePowerCut-- <= 0) {
            throw new Error("The server is off");
        }
        if (broken.contains(to)) {
            throw new MailException("Nobody answers at " + to);
        }
        sent.add(new Mail(to, subject, text));
    }
}
