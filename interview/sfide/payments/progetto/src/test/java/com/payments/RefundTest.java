package com.payments;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;

class RefundTest extends PaymentsTest {

    @Test
    void aShopCanGiveBackAPart() throws Exception {
        long payment = paid(5000);
        refund(payment, 2000)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.refunded").value(2000));
        assertThat(bank.takenFrom("card")).isEqualTo(3000);
    }

    @Test
    void aShopCannotGiveBackMoreThanItReceived() throws Exception {
        refund(paid(5000), 5001).andExpect(status().isConflict());
        assertThat(bank.takenFrom("card")).isEqualTo(5000);
    }

    @Test
    void aPaymentThatWasRefusedHasNothingToGiveBack() throws Exception {
        pay("a", "empty", 5000);
        refund(payments.findAll().getFirst().getId(), 100).andExpect(status().isConflict());
        refund(999_999, 100).andExpect(status().isNotFound());
    }
}
