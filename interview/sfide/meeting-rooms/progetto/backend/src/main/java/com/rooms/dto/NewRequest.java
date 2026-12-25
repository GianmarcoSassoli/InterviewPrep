package com.rooms.dto;

import com.rooms.model.Priority;
import java.time.LocalDate;
import java.time.LocalTime;

public record NewRequest(
        String title,
        String organiser,
        int people,
        LocalDate day,
        LocalTime from,
        LocalTime to,
        Priority priority) {
}
