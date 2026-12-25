package com.guesthouse.controller;

import com.guesthouse.dto.Offer;
import com.guesthouse.dto.RoomCalendar;
import com.guesthouse.model.StayDates;
import com.guesthouse.service.AvailabilityService;
import com.guesthouse.service.CalendarService;
import java.time.LocalDate;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/rooms")
class RoomController {

    private static final int TWO_WEEKS = 14;

    private final CalendarService calendar;
    private final AvailabilityService availability;

    RoomController(CalendarService calendar, AvailabilityService availability) {
        this.calendar = calendar;
        this.availability = availability;
    }

    @GetMapping("/calendar")
    List<RoomCalendar> calendar() {
        return calendar.from(LocalDate.now(), TWO_WEEKS);
    }

    @GetMapping("/offers")
    List<Offer> offers(
            @RequestParam LocalDate arrival, @RequestParam LocalDate departure, @RequestParam int people) {
        return availability.offers(new StayDates(arrival, departure), people);
    }
}
