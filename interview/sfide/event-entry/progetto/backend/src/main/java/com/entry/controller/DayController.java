package com.entry.controller;

import com.entry.dto.DayView;
import com.entry.service.DayService;
import java.time.LocalDate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
class DayController {

    private final DayService days;

    DayController(DayService days) {
        this.days = days;
    }

    @GetMapping("/api/days/{day}")
    DayView day(@PathVariable LocalDate day) {
        return days.day(day);
    }
}
