package com.warehouse;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.warehouse.model.Batch;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.Test;

class Ticket3HiddenTest extends WarehouseTest {

    /** Sends the orders in the same moment and returns the answers. */
    private List<Integer> together(ExecutorService pool, String... orders) throws Exception {
        CyclicBarrier start = new CyclicBarrier(orders.length);
        List<Future<Integer>> answers = new ArrayList<>();
        for (String boxes : orders) {
            answers.add(pool.submit(() -> {
                start.await();
                return tryToOrder(boxes).andReturn().getResponse().getStatus();
            }));
        }
        List<Integer> all = new ArrayList<>();
        for (Future<Integer> answer : answers) {
            all.add(answer.get());
        }
        return all;
    }

    private int free() {
        return batches.findAll().stream().mapToInt(Batch::getQuantity).sum();
    }

    @Test
    void theLastBoxesGoToWhoCanHaveThem() throws Exception {
        try (ExecutorService pool = Executors.newFixedThreadPool(6)) {
            for (int round = 0; round < 12; round++) {
                startEmpty();
                arrive("yoghurt", "A1", 8, "2026-04-30");
                arrive("yoghurt", "A2", 12, "2026-04-30");
                String five = "\"yoghurt\": 5";
                List<Integer> answers = together(pool, five, five, five, five, five, five);
                assertThat(Collections.frequency(answers, 201)).isEqualTo(4);
                assertThat(Collections.frequency(answers, 409)).isEqualTo(2);
                assertThat(free()).isZero();
            }
        }
    }

    @Test
    void ordersWithTheSameProductsDoNotDisturbEachOther() throws Exception {
        arrive("yoghurt", "A1", 200, "2026-04-30");
        arrive("pasta", "B1", 200, null);
        try (ExecutorService pool = Executors.newFixedThreadPool(4)) {
            for (int round = 0; round < 20; round++) {
                String one = "\"yoghurt\": 1, \"pasta\": 1";
                String two = "\"pasta\": 1, \"yoghurt\": 1";
                assertThat(together(pool, one, two, one, two)).containsOnly(201);
            }
        }
        assertThat(free()).isEqualTo(400 - 160);
    }

    @Test
    void anOrderIsAllOrNothing() throws Exception {
        long yoghurt = arrive("yoghurt", "A1", 10, "2026-04-30");
        arrive("pasta", "B1", 2, null);
        tryToOrder("\"yoghurt\": 4, \"pasta\": 3").andExpect(status().isConflict());
        assertThat(free()).isEqualTo(12);
        read("batches/" + yoghurt + "/movements").andExpect(jsonPath("$.length()").value(1));
        assertThat(orders.count()).isZero();
    }
}
