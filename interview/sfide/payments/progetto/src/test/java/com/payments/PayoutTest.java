package com.payments;

import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

import org.junit.jupiter.api.Test;

class PayoutTest extends PaymentsTest {

    @Test
    void everyEveningTheShopGetsItsMoney() throws Exception {
        paid(10_000);
        paid(2000);
        evening();
        read("payouts")
                .andExpect(jsonPath("$[*].cents", contains(11_820)))
                .andExpect(jsonPath("$[0].sentAt").value("2026-03-10T10:00:00"));

        evening();
        paid(4000);
        evening();
        read("payouts").andExpect(jsonPath("$[*].cents", contains(11_820, 3940)));
    }

    @Test
    void theStatementHasTheNumbersOfTheMonth() throws Exception {
        paid(10_000);
        long payment = paid(2000);
        evening();
        refund(payment, 500);

        read("statement?month=2026-03")
                .andExpect(jsonPath("$.payments").value(12_000))
                .andExpect(jsonPath("$.refunds").value(500));
        read("statement?month=2026-02").andExpect(jsonPath("$.payments").value(0));
    }
}
