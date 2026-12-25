package com.guesthouse.service;

import com.guesthouse.dto.RoomCalendar;
import com.guesthouse.dto.RoomCalendar.Night;
import com.guesthouse.model.Booking;
import com.guesthouse.model.Room;
import com.guesthouse.repository.BookingRepository;
import com.guesthouse.repository.RoomRepository;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class CalendarService {

    private final RoomRepository rooms;
    private final BookingRepository bookings;

    public CalendarService(RoomRepository rooms, BookingRepository bookings) {
        this.rooms = rooms;
        this.bookings = bookings;
    }

    public List<RoomCalendar> from(LocalDate firstNight, int howMany) {
        List<LocalDate> nights = firstNight.datesUntil(firstNight.plusDays(howMany)).toList();
        return rooms.findAllByOrderByNameAsc().stream().map(room -> row(room, nights)).toList();
    }

    private RoomCalendar row(Room room, List<LocalDate> nights) {
        List<Booking> booked = bookings.findByRoomIdAndCancelledFalse(room.getId());
        List<Night> row = nights.stream().map(night -> new Night(night, guests(booked, night))).toList();
        return new RoomCalendar(room.getName(), room.getBeds(), row);
    }

    private List<String> guests(List<Booking> booked, LocalDate night) {
        return booked.stream()
                .filter(booking -> booking.dates().includes(night))
                .map(Booking::getGuest)
                .toList();
    }
}
