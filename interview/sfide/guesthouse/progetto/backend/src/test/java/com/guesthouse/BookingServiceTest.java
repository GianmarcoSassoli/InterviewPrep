package com.guesthouse;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.guesthouse.dto.BookingView;
import com.guesthouse.error.ConflictException;
import org.junit.jupiter.api.Test;

class BookingServiceTest extends GuesthouseTest {

    @Test
    void aStayThatStartsBeforeTheOtherEndsIsRefused() {
        book(garden, march(1, 4));

        assertThatThrownBy(() -> book(garden, march(3, 6))).isInstanceOf(ConflictException.class);
    }

    @Test
    void aShortStayDuringALongOneIsRefused() {
        book(garden, march(1, 12));

        assertThatThrownBy(() -> book(garden, march(3, 6))).isInstanceOf(ConflictException.class);
    }

    @Test
    void aLongStayAroundAShortOneIsRefused() {
        book(garden, march(3, 6));

        assertThatThrownBy(() -> book(garden, march(1, 12))).isInstanceOf(ConflictException.class);
    }

    @Test
    void aGuestCanArriveOnTheDayAnotherLeaves() {
        book(garden, march(1, 4));

        assertThat(book(garden, march(4, 6)).nights()).isEqualTo(2);
    }

    @Test
    void aCancelledBookingFreesTheRoom() {
        BookingView booking = book(garden, march(1, 4));

        service.cancel(booking.id());

        assertThat(book(garden, march(1, 4)).id()).isNotEqualTo(booking.id());
    }

    @Test
    void aGuestCanStayOneMoreNight() {
        BookingView booking = book(garden, march(1, 3));

        BookingView longer = service.changeDates(booking.id(), march(1, 4));

        assertThat(longer.nights()).isEqualTo(3);
        assertThat(longer.price()).isEqualTo(3 * 7000);
    }

    @Test
    void aBookingCannotMoveOverAnotherOne() {
        BookingView booking = book(garden, march(1, 3));
        book(garden, march(3, 6));

        assertThatThrownBy(() -> service.changeDates(booking.id(), march(1, 4)))
                .isInstanceOf(ConflictException.class);
    }
}
