package com.payments;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.Test;

class Ticket2HiddenTest extends PaymentsTest {

    @Test
    void allTheRefundsTogetherCannotBeMoreThanThePayment() throws Exception {
        long payment = paid(5000);
        refund(payment, 3000).andExpect(status().isOk());
        refund(payment, 2500).andExpect(status().isConflict());
        assertThat(bank.takenFrom("card")).isEqualTo(2000);
        refund(payment, 2000)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.refunded").value(5000));
        refund(payment, 1).andExpect(status().isConflict());
        assertThat(bank.takenFrom("card")).isZero();
    }

    @Test
    void twoRefundsAtTheSameMoment() throws Exception {
        try (ExecutorService pool = Executors.newFixedThreadPool(2)) {
            for (int round = 0; round < 20; round++) {
                bank.reset();
                long payment = paid(100);
                CyclicBarrier together = new CyclicBarrier(2);
                List<Future<Integer>> answers = List.of(
                        pool.submit(() -> refundTogether(together, payment)),
                        pool.submit(() -> refundTogether(together, payment)));
                assertThat(List.of(answers.get(0).get(), answers.get(1).get()))
                        .containsExactlyInAnyOrder(200, 409);
                assertThat(bank.takenFrom("card")).isEqualTo(40);
                assertThat(payments.findById(payment).orElseThrow().getRefundedCents()).isEqualTo(60);
            }
        }
    }

    private int refundTogether(CyclicBarrier together, long payment) throws Exception {
        together.await();
        return refund(payment, 60).andReturn().getResponse().getStatus();
    }
}
