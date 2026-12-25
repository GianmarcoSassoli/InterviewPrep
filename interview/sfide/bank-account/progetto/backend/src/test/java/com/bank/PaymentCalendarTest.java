package com.bank;

import static org.assertj.core.api.Assertions.assertThat;

import com.bank.service.PaymentCalendar;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class PaymentCalendarTest {

    private final PaymentCalendar calendar = new PaymentCalendar();

    @Test
    void thePaymentIsAlwaysOnTheSameDay() {
        assertThat(calendar.nextDays(LocalDate.of(2027, 1, 10), LocalDate.of(2027, 2, 10), 2))
                .containsExactly(LocalDate.of(2027, 3, 10), LocalDate.of(2027, 4, 10));
    }

    @Test
    void aPaymentOfTheLastDayStaysOnTheLastDay() {
        assertThat(calendar.nextDays(LocalDate.of(2027, 1, 31), LocalDate.of(2027, 2, 1), 3))
                .containsExactly(
                        LocalDate.of(2027, 2, 28), LocalDate.of(2027, 3, 31), LocalDate.of(2027, 4, 30));
    }
}
