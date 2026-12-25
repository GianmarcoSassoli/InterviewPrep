package com.guesthouse.service;

import com.guesthouse.dto.Offer;
import com.guesthouse.model.Room;
import com.guesthouse.model.StayDates;
import com.guesthouse.repository.BookingRepository;
import com.guesthouse.repository.RoomRepository;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class AvailabilityService {

    private static final int OFFERS = 3;

    private final RoomRepository rooms;
    private final BookingRepository bookings;
    private final PriceService prices;

    public AvailabilityService(RoomRepository rooms, BookingRepository bookings, PriceService prices) {
        this.rooms = rooms;
        this.bookings = bookings;
        this.prices = prices;
    }

    public boolean isFree(Room room, StayDates dates) {
        return bookings.findByRoomIdAndCancelledFalse(room.getId()).stream()
                .noneMatch(booking -> dates.overlaps(booking.dates()));
    }

    /** The rooms to offer to somebody who asks for a place. */
    public List<Offer> offers(StayDates dates, int people) {
        return rooms.findByBedsGreaterThanEqual(people).stream()
                .filter(room -> isFree(room, dates))
                .map(room -> new Offer(
                        room.getId(), room.getName(), room.getBeds(), prices.priceOf(room, dates)))
                .limit(OFFERS)
                .sorted(Comparator.comparingInt(Offer::price))
                .toList();
    }
}
