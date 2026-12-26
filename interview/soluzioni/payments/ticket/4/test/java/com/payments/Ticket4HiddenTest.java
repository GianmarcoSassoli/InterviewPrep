package com.payments;

import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

import org.junit.jupiter.api.Test;

class Ticket4HiddenTest extends PaymentsTest {

    private void expect(int payout, int fees) throws Exception {
        evening();
        read("payouts").andExpect(jsonPath("$[*].cents", contains(payout)));
        read("statement?month=2026-03").andExpect(jsonPath("$.fees").value(fees));
    }

    @Test
    void theFeeIsRoundedToTheNearestCent() throws Exception {
        paid(1990);
        expect(1960, 30);
    }

    @Test
    void halfACentGoesUp() throws Exception {
        paid(100);
        paid(300);
        expect(393, 7);
    }

    @Test
    void everyPaymentIsRoundedOnItsOwn() throws Exception {
        for (int i = 0; i < 4; i++) {
            paid(130);
        }
        paid(100);
        paid(100);
        expect(708, 12);
    }

    @Test
    void theFeeStaysWhenMoneyIsGivenBack() throws Exception {
        long payment = paid(10_000);
        refund(payment, 6000);
        expect(3850, 150);
    }
}
