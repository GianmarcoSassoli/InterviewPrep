package com.guesthouse.service;

import com.guesthouse.dto.Offer;
import com.guesthouse.model.Booking;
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
        return isFree(room, dates, null);
    }

    /** Whether a booking can move to these dates without leaving its room. */
    public boolean canMove(Booking booking, StayDates dates) {
        return isFree(booking.getRoom(), dates, booking.getId());
    }

    private boolean isFree(Room room, StayDates dates, Long ignoredBookingId) {
        return bookings.findByRoomIdAndCancelledFalse(room.getId()).stream()
                .filter(booking -> !booking.getId().equals(ignoredBookingId))
                .noneMatch(booking -> dates.overlaps(booking.dates()));
    }

    /** The rooms to offer to somebody who asks for a place. */
    public List<Offer> offers(StayDates dates, int people) {
        return rooms.findByBedsGreaterThanEqual(people).stream()
                .filter(room -> isFree(room, dates))
                .map(room -> new Offer(
                        room.getId(), room.getName(), room.getBeds(), prices.priceOf(room, dates)))
                .sorted(Comparator.comparingInt(Offer::price))
                .limit(OFFERS)
                .toList();
    }
}
