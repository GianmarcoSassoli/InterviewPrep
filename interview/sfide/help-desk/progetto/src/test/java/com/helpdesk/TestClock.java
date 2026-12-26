package com.helpdesk;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

/** A clock that moves only when a test says so. */
@Component
@Primary
class TestClock extends Clock {

    static final Instant START = Instant.parse("2026-03-10T10:00:00Z");

    private volatile Instant now = START;

    void reset() {
        now = START;
    }

    /** @param time for example 2026-03-10T16:30 */
    void set(String time) {
        now = LocalDateTime.parse(time).toInstant(ZoneOffset.UTC);
    }

    @Override
    public Instant instant() {
        return now;
    }

    @Override
    public ZoneId getZone() {
        return ZoneOffset.UTC;
    }

    @Override
    public Clock withZone(ZoneId zone) {
        return this;
    }
}
