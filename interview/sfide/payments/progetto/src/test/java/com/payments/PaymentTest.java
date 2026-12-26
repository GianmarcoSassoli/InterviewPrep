package com.payments;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;

class PaymentTest extends PaymentsTest {

    @Test
    void theBankTakesTheMoney() throws Exception {
        pay("a", "card", 2000).andExpect(status().isOk()).andExpect(jsonPath("$.state").value("PAID"));
        assertThat(bank.takenFrom("card")).isEqualTo(2000);
    }

    @Test
    void theBankCanRefuse() throws Exception {
        pay("a", "empty", 2000).andExpect(jsonPath("$.state").value("REFUSED"));
        assertThat(bank.takenFrom("empty")).isZero();
    }

    @Test
    void theSameRequestIsPaidOnce() throws Exception {
        pay("a", "card", 2000);
        pay("a", "card", 2000).andExpect(jsonPath("$.state").value("PAID"));
        assertThat(bank.takenFrom("card")).isEqualTo(2000);

        pay("b", "card", 2000);
        assertThat(bank.takenFrom("card")).isEqualTo(4000);
    }

    @Test
    void theAmountMustBePositive() throws Exception {
        pay("a", "card", 0).andExpect(status().isBadRequest());
    }
}
