package com.guesthouse;

import com.guesthouse.model.Booking;
import com.guesthouse.model.Room;
import com.guesthouse.model.StayDates;
import com.guesthouse.repository.BookingRepository;
import com.guesthouse.repository.RoomRepository;
import com.guesthouse.service.PriceService;
import java.time.LocalDate;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/** Fills the in-memory database every time the application starts. */
@Component
@ConditionalOnProperty("guesthouse.sample-data")
class SampleData implements CommandLineRunner {

    private final RoomRepository rooms;
    private final BookingRepository bookings;
    private final PriceService prices;

    SampleData(RoomRepository rooms, BookingRepository bookings, PriceService prices) {
        this.rooms = rooms;
        this.bookings = bookings;
        this.prices = prices;
    }

    @Override
    public void run(String... args) {
        Room terrace = rooms.save(new Room("Terrace", 4, 12000));
        Room lake = rooms.save(new Room("Lake", 3, 9000));
        Room garden = rooms.save(new Room("Garden", 2, 7000));
        rooms.save(new Room("Tower", 2, 8500));
        Room attic = rooms.save(new Room("Attic", 2, 5500));
        rooms.save(new Room("Stable", 5, 14000));

        book(garden, "Weber", 2, -2, 10);
        book(lake, "Moreau", 3, 0, 3);
        book(lake, "Silva", 2, 3, 6);
        book(terrace, "Bianchi", 4, 1, 8);
        book(attic, "Novak", 1, 4, 5);
    }

    private void book(Room room, String guest, int people, int arrivesIn, int leavesIn) {
        LocalDate today = LocalDate.now();
        StayDates dates = new StayDates(today.plusDays(arrivesIn), today.plusDays(leavesIn));
        bookings.save(new Booking(room, guest, people, dates, prices.priceOf(room, dates)));
    }
}
