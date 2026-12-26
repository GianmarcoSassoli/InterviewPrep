package com.payments;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;

class Ticket1HiddenTest extends PaymentsTest {

    @Test
    void ifTheAnswerIsLostTheCustomerPaysOnce() throws Exception {
        bank.loseTheNextAnswer();
        pay("a", "card", 2000);
        pay("a", "card", 2000).andExpect(status().isOk()).andExpect(jsonPath("$.state").value("PAID"));
        pay("a", "card", 2000).andExpect(jsonPath("$.state").value("PAID"));
        assertThat(bank.takenFrom("card")).isEqualTo(2000);
    }

    @Test
    void ifTheRequestIsLostTheCustomerPaysAnyway() throws Exception {
        bank.loseTheNextCharge();
        pay("a", "card", 2000);
        assertThat(bank.takenFrom("card")).isZero();
        pay("a", "card", 2000).andExpect(status().isOk()).andExpect(jsonPath("$.state").value("PAID"));
        assertThat(bank.takenFrom("card")).isEqualTo(2000);
    }

    @Test
    void aLostRefusalStaysARefusal() throws Exception {
        bank.loseTheNextAnswer();
        pay("a", "empty", 2000);
        pay("a", "empty", 2000).andExpect(jsonPath("$.state").value("REFUSED"));
        assertThat(bank.takenFrom("empty")).isZero();
    }

    @Test
    void theSameKeyWithAnotherAmountIsRefused() throws Exception {
        pay("a", "card", 2000);
        pay("a", "card", 9900).andExpect(status().isConflict());
        assertThat(bank.takenFrom("card")).isEqualTo(2000);
        pay("a", "card", 2000).andExpect(status().isOk());
    }
}
