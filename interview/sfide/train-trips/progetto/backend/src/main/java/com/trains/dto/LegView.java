package com.trains.dto;

import java.time.LocalDateTime;

/** A part of a trip, on one train. */
public record LegView(String train, String from, String to, LocalDateTime departure, LocalDateTime arrival) {
}
