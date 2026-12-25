package com.entry;

import static org.assertj.core.api.Assertions.assertThat;

import com.entry.service.Hall;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

class HallTest {

    @Test
    void aFullHallHasNoPlaces() {
        Hall hall = new Hall(1);

        assertThat(hall.takePlace()).isTrue();
        assertThat(hall.takePlace()).isFalse();
    }

    /** Four doors let people in at the same time, in many halls one after the other. */
    @Test
    void theHallNeverHoldsMorePeopleThanItsPlaces() {
        for (int hall = 0; hall < 20; hall++) {
            assertThat(letInFromFourDoors(new Hall(100_000), 100_000)).isEqualTo(100_000);
        }
    }

    /** Every door tries to let the given number of people in. Returns how many came in. */
    private int letInFromFourDoors(Hall hall, int people) {
        int doors = 4;
        AtomicInteger letIn = new AtomicInteger();
        CountDownLatch opening = new CountDownLatch(doors);
        try (ExecutorService executor = Executors.newFixedThreadPool(doors)) {
            for (int door = 0; door < doors; door++) {
                executor.submit(() -> {
                    opening.countDown();
                    opening.await();
                    for (int person = 0; person < people; person++) {
                        if (hall.takePlace()) {
                            letIn.incrementAndGet();
                        }
                    }
                    return null;
                });
            }
        }
        return letIn.get();
    }
}
