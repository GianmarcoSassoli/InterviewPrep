package com.bank;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.bank.error.ConflictException;
import org.junit.jupiter.api.Test;

class PaymentServiceTest extends BankTest {

    @Test
    void aPaymentTakesMoneyFromTheAccount() {
        pay("Dentist", "180.50");

        assertThat(accounts.balance(account)).isEqualByComparingTo("819.50");
    }

    @Test
    void nobodyPaysWithMoneyThatIsNotThere() {
        movement(TODAY.minusYears(1).minusMonths(2), "Car", "-950.00");

        assertThatThrownBy(() -> pay("Dentist", "60")).isInstanceOf(ConflictException.class);
    }

    @Test
    void theLimitIsForAllThePaymentsOfTheMonth() {
        pay("Dentist", "180");
        pay("Phone", "120");

        assertThatThrownBy(() -> pay("Baker", "1")).isInstanceOf(ConflictException.class);
    }

    @Test
    void thePaymentsOfLastYearAreNotInTheLimit() {
        movement(TODAY.minusYears(1), "Travel agency", "-250.00");

        pay("Dentist", "180");

        assertThat(accounts.spentThisMonth(account)).isEqualByComparingTo("180");
    }
}
