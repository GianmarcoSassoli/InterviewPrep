package com.weather;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;

/** A clock that moves only when a test says so. It starts on 10 March 2026 at noon. */
class TestClock extends Clock {

    private LocalDateTime now = LocalDateTime.of(2026, 3, 10, 12, 0);

    void set(String time) {
        now = LocalDateTime.parse(time);
    }

    void advance(Duration time) {
        now = now.plus(time);
    }

    @Override
    public Instant instant() {
        return now.toInstant(ZoneOffset.UTC);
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
