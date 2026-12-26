package com.matchmaking.service;

import org.springframework.stereotype.Component;

/** The points of a match. Beating a stronger player is worth more. */
@Component
public class PointsCalculator {

    private static final int MAX = 32;

    public int forWin(int winnerRating, int loserRating) {
        double expected = 1 / (1 + Math.pow(10, (loserRating - winnerRating) / 400.0));
        return (int) Math.round(MAX * (1 - expected));
    }
}
