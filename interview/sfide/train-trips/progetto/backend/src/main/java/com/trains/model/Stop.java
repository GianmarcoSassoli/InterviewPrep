package com.trains.model;

import jakarta.persistence.Embeddable;

/**
 * A station on the way of a train. The times are the minutes from the midnight of the day on which the train
 * starts. After the next midnight they go on: 24:40 is forty minutes past midnight.
 */
@Embeddable
public record Stop(String station, int arrival, int departure) {

    /** From times like '8:05' and '24:40'. */
    public static Stop of(String station, String arrival, String departure) {
        return new Stop(station, minutes(arrival), minutes(departure));
    }

    private static int minutes(String time) {
        String[] parts = time.split(":");
        return Integer.parseInt(parts[0]) * 60 + Integer.parseInt(parts[1]);
    }
}
