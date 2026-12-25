package com.guesthouse;

import com.guesthouse.dto.BookingView;
import com.guesthouse.dto.NewBooking;
import com.guesthouse.model.Room;
import com.guesthouse.model.StayDates;
import com.guesthouse.repository.BookingRepository;
import com.guesthouse.repository.RoomRepository;
import com.guesthouse.service.BookingService;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/** Starts the application without bookings and with one room: Garden, 2 beds, 70 euros. */
@SpringBootTest(properties = "guesthouse.sample-data=false")
abstract class GuesthouseTest {

    @Autowired RoomRepository rooms;
    @Autowired BookingRepository bookings;
    @Autowired BookingService service;

    Room garden;

    @BeforeEach
    void emptyGuesthouse() {
        bookings.deleteAll();
        rooms.deleteAll();
        garden = rooms.save(new Room("Garden", 2, 7000));
    }

    /** Dates in March 2027. The first of the month is a Monday. */
    static StayDates march(int arrival, int departure) {
        return new StayDates(LocalDate.of(2027, 3, arrival), LocalDate.of(2027, 3, departure));
    }

    BookingView book(Room room, StayDates dates) {
        return service.book(new NewBooking(room.getId(), "Weber", 2, dates.arrival(), dates.departure()));
    }
}
