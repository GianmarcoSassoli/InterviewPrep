package com.bikes.service;

import java.time.Duration;
import org.springframework.stereotype.Component;

/** One euro to take a bike, then ten cents for every minute started. */
@Component
public class PriceList {

    private static final int START_CENTS = 100;
    private static final int MINUTE_CENTS = 10;
    private static final int FREE_MINUTES = 30;

    /** @param firstOfTheDay the first bike of the day has the first half hour free */
    public int cents(Duration duration, boolean firstOfTheDay) {
        int minutes = (int) Math.ceilDiv(duration.toSeconds(), 60);
        int toPay = firstOfTheDay ? Math.max(0, minutes - FREE_MINUTES) : minutes;
        return START_CENTS + toPay * MINUTE_CENTS;
    }
}
