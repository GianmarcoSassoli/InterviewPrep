package com.guesthouse.controller;

import com.guesthouse.dto.BookingView;
import com.guesthouse.dto.NewBooking;
import com.guesthouse.dto.NewDates;
import com.guesthouse.model.StayDates;
import com.guesthouse.service.BookingService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/bookings")
class BookingController {

    private final BookingService bookings;

    BookingController(BookingService bookings) {
        this.bookings = bookings;
    }

    @GetMapping
    List<BookingView> current() {
        return bookings.current();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    BookingView book(@RequestBody NewBooking request) {
        return bookings.book(request);
    }

    @PutMapping("/{id}/dates")
    BookingView changeDates(@PathVariable Long id, @RequestBody NewDates dates) {
        return bookings.changeDates(id, new StayDates(dates.arrival(), dates.departure()));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void cancel(@PathVariable Long id) {
        bookings.cancel(id);
    }
}
