package com.guesthouse.service;

import com.guesthouse.dto.BookingView;
import com.guesthouse.dto.NewBooking;
import com.guesthouse.error.ConflictException;
import com.guesthouse.error.NotFoundException;
import com.guesthouse.model.Booking;
import com.guesthouse.model.Room;
import com.guesthouse.model.StayDates;
import com.guesthouse.repository.BookingRepository;
import com.guesthouse.repository.RoomRepository;
import java.time.LocalDate;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BookingService {

    private static final Logger log = LoggerFactory.getLogger(BookingService.class);

    private final BookingRepository bookings;
    private final RoomRepository rooms;
    private final AvailabilityService availability;
    private final PriceService prices;

    public BookingService(
            BookingRepository bookings,
            RoomRepository rooms,
            AvailabilityService availability,
            PriceService prices) {
        this.bookings = bookings;
        this.rooms = rooms;
        this.availability = availability;
        this.prices = prices;
    }

    /** The guests who are here and those who will arrive, by date of arrival. */
    public List<BookingView> current() {
        return bookings
                .findByCancelledFalseAndDepartureGreaterThanEqualOrderByArrivalAsc(LocalDate.now())
                .stream()
                .map(BookingView::of)
                .toList();
    }

    @Transactional
    public BookingView book(NewBooking request) {
        Room room = rooms.findById(request.roomId())
                .orElseThrow(() -> new NotFoundException("Room", request.roomId()));
        StayDates dates = new StayDates(request.arrival(), request.departure());
        if (request.people() > room.getBeds()) {
            throw new ConflictException("The room " + room.getName() + " is too small");
        }
        if (!availability.isFree(room, dates)) {
            throw new ConflictException("The room " + room.getName() + " is taken on these dates");
        }

        int price = prices.priceOf(room, dates);
        Booking booking =
                bookings.save(new Booking(room, request.guest(), request.people(), dates, price));
        log.info("Booking {}: {} in {}, {}", booking.getId(), booking.getGuest(), room.getName(), dates);
        return BookingView.of(booking);
    }

    @Transactional
    public BookingView changeDates(Long bookingId, StayDates dates) {
        Booking booking = find(bookingId);
        Room room = booking.getRoom();
        if (!availability.canMove(booking, dates)) {
            throw new ConflictException("The room " + room.getName() + " is taken on these dates");
        }

        booking.move(dates, prices.priceOf(room, dates));
        log.info("Booking {} moves to {}", bookingId, dates);
        return BookingView.of(booking);
    }

    @Transactional
    public void cancel(Long bookingId) {
        find(bookingId).cancel();
        log.info("Booking {} cancelled", bookingId);
    }

    private Booking find(Long bookingId) {
        return bookings.findById(bookingId)
                .filter(booking -> !booking.isCancelled())
                .orElseThrow(() -> new NotFoundException("Booking", bookingId));
    }
}
