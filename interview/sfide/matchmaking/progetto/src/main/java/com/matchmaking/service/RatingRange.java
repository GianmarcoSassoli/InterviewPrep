package com.matchmaking.service;

import java.time.Duration;
import org.springframework.stereotype.Component;

/** How far apart two players can be. Who waits longer accepts more distant opponents. */
@Component
public class RatingRange {

    static final int START = 100;
    static final int PER_MINUTE = 50;
    static final int MAX = 500;

    public int after(Duration waited) {
        return (int) Math.min(MAX, START + PER_MINUTE * waited.toMinutes());
    }
}
