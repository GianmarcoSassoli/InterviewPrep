package com.bank;

import static org.assertj.core.api.Assertions.assertThat;

import com.bank.dto.DoublePayment;
import com.bank.model.Movement;
import com.bank.service.DoublePaymentFinder;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

class DoublePaymentFinderTest {

    private static final LocalDate MONDAY = LocalDate.of(2027, 3, 1);

    private final DoublePaymentFinder finder = new DoublePaymentFinder();

    @Test
    void theSamePaymentTwiceInAFewDaysIsStrange() {
        List<DoublePayment> found = finder.find(List.of(paid("Gym", "39", 0), paid("Gym", "39", 3)));

        assertThat(found)
                .containsExactly(new DoublePayment("Gym", new BigDecimal("39"), MONDAY, MONDAY.plusDays(3)));
    }

    @Test
    void otherPaymentsInTheMiddleDoNotHideIt() {
        assertThat(finder.find(List.of(paid("Gym", "39", 0), paid("Baker", "4", 1), paid("Gym", "39", 2))))
                .hasSize(1);
    }

    @Test
    void afterSomeDaysItIsANewPayment() {
        assertThat(finder.find(List.of(paid("Gym", "39", 0), paid("Gym", "39", 4)))).isEmpty();
    }

    @Test
    void anotherAmountIsAnotherPayment() {
        assertThat(finder.find(List.of(paid("Baker", "4", 0), paid("Baker", "5", 1)))).isEmpty();
    }

    private Movement paid(String recipient, String amount, int daysAfterMonday) {
        return new Movement(
                null, MONDAY.plusDays(daysAfterMonday), recipient, new BigDecimal(amount).negate());
    }
}
