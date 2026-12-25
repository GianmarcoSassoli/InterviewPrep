package com.rooms.controller;

import com.rooms.dto.MeetingView;
import com.rooms.dto.NewMeeting;
import com.rooms.dto.SeriesView;
import com.rooms.service.BookingService;
import com.rooms.service.CalendarService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
class MeetingController {

    private final BookingService bookings;
    private final CalendarService calendar;

    MeetingController(BookingService bookings, CalendarService calendar) {
        this.bookings = bookings;
        this.calendar = calendar;
    }

    @PostMapping("/meetings")
    @ResponseStatus(HttpStatus.CREATED)
    List<MeetingView> book(@RequestBody NewMeeting request) {
        return bookings.book(request);
    }

    @DeleteMapping("/meetings/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void cancel(@PathVariable Long id) {
        bookings.cancel(id);
    }

    @GetMapping("/series")
    List<SeriesView> series() {
        return calendar.series();
    }

    @DeleteMapping("/series/{series}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void stop(@PathVariable String series) {
        bookings.stop(series);
    }
}
