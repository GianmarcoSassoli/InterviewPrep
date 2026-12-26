package com.alerts;

import java.time.LocalTime;

/** The hours of the day when a customer does not want to be disturbed. */
public record QuietHours(LocalTime from, LocalTime to) {

    public boolean includes(LocalTime time) {
        boolean started = !time.isBefore(from);
        boolean notOver = time.isBefore(to);
        return from.isBefore(to) ? started && notOver : started || notOver;
    }
}
