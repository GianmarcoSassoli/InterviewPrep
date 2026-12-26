package com.newsletter.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/** Writes the messages in the log, to try the application without a mail server. */
@Component
class LogMailer implements Mailer {

    private static final Logger LOG = LoggerFactory.getLogger(LogMailer.class);

    @Override
    public void send(String to, String subject, String text) {
        LOG.info("To {}: {}\n{}", to, subject, text);
    }
}
