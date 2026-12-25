package com.rooms.controller;

import com.rooms.dto.DayView;
import com.rooms.service.CalendarService;
import java.time.LocalDate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
class DayController {

    private final CalendarService calendar;

    DayController(CalendarService calendar) {
        this.calendar = calendar;
    }

    @GetMapping("/api/days/{day}")
    DayView day(@PathVariable LocalDate day) {
        return calendar.day(day);
    }
}
