package com.payments;

import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

import org.junit.jupiter.api.Test;

class Ticket3HiddenTest extends PaymentsTest {

    private void expectPayouts(Integer... cents) throws Exception {
        read("payouts").andExpect(jsonPath("$[*].cents", contains(cents)));
    }

    @Test
    void aLateRefundIsTakenFromTheNextTransfer() throws Exception {
        long payment = paid(10_000);
        evening();
        refund(payment, 4000);
        paid(20_000);
        evening();
        expectPayouts(9850, 15_700);
        paid(2000);
        evening();
        expectPayouts(9850, 15_700, 1970);
    }

    @Test
    void whatTheShopOwesWaitsForTheNextEvening() throws Exception {
        long payment = paid(10_000);
        evening();
        refund(payment, 4000);
        evening();
        expectPayouts(9850);
        paid(2000);
        evening();
        expectPayouts(9850);
        paid(10_000);
        evening();
        expectPayouts(9850, 7820);
    }

    @Test
    void aPaymentIsTransferredOnce() throws Exception {
        paid(10_000);
        payoutService.payShops();
        payoutService.payShops();
        evening();
        expectPayouts(9850);
    }
}
