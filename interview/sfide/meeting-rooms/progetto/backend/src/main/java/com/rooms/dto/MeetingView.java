package com.rooms.dto;

import java.time.LocalDate;
import java.time.LocalTime;

/** The times are those of the office. */
public record MeetingView(
        Long id,
        String room,
        String title,
        String organiser,
        int people,
        LocalDate day,
        LocalTime from,
        LocalTime to,
        String series) {
}
