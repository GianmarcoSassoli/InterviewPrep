package com.trains.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** A train that goes from a station to another one without changes. The day is the one on which it starts. */
public record DirectTrain(
        Long trainId,
        String train,
        LocalDate day,
        LocalDateTime departure,
        LocalDateTime arrival,
        int freeSeats) {
}
