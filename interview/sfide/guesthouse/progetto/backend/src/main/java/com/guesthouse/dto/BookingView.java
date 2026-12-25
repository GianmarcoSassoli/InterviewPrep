package com.guesthouse.dto;

import com.guesthouse.model.Booking;
import java.time.LocalDate;

public record BookingView(
        Long id,
        String room,
        String guest,
        int people,
        LocalDate arrival,
        LocalDate departure,
        int nights,
        int price) {

    public static BookingView of(Booking booking) {
        return new BookingView(
                booking.getId(),
                booking.getRoom().getName(),
                booking.getGuest(),
                booking.getPeople(),
                booking.dates().arrival(),
                booking.dates().departure(),
                booking.dates().count(),
                booking.getPrice());
    }
}
