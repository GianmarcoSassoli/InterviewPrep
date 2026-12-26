package com.alerts;

import java.time.LocalTime;

/** The hours of the day when a customer does not want to be disturbed. */
public record QuietHours(LocalTime from, LocalTime to) {

    public boolean includes(LocalTime time) {
        return !time.isBefore(from) && time.isBefore(to);
    }
}
