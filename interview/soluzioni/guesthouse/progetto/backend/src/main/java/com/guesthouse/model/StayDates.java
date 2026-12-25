package com.guesthouse.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

/** The nights between an arrival and a departure. The guest does not sleep here on the day of the departure. */
public record StayDates(LocalDate arrival, LocalDate departure) {

    public StayDates {
        if (arrival == null || departure == null || !arrival.isBefore(departure)) {
            throw new IllegalArgumentException("The departure must be after the arrival");
        }
    }

    public int count() {
        return (int) ChronoUnit.DAYS.between(arrival, departure);
    }

    public List<LocalDate> nights() {
        return arrival.datesUntil(departure).toList();
    }

    public boolean includes(LocalDate night) {
        return !night.isBefore(arrival) && night.isBefore(departure);
    }

    /** Whether the two stays have at least one night in common. */
    public boolean overlaps(StayDates other) {
        return arrival.isBefore(other.departure) && other.arrival.isBefore(departure);
    }
}
