package com.newsletter.service;

/** Sends emails, one at a time. */
public interface Mailer {

    /** @throws MailException if the address does not work, or the network does not */
    void send(String to, String subject, String text);
}
