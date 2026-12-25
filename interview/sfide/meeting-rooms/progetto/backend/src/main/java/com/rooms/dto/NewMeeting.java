package com.rooms.dto;

import java.time.LocalDate;
import java.time.LocalTime;

/** A meeting to book, once or every week. The times are those of the office. */
public record NewMeeting(
        Long roomId,
        String title,
        String organiser,
        int people,
        LocalDate day,
        LocalTime from,
        LocalTime to,
        int weeks) {
}
