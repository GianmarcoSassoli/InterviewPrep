package com.guesthouse.dto;

import java.time.LocalDate;
import java.util.List;

/** A row of the calendar: who sleeps in a room, night by night. */
public record RoomCalendar(String room, int beds, List<Night> nights) {

    public record Night(LocalDate date, List<String> guests) {
    }
}
