package com.bikes;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;

class ReservationTest extends BikesTest {

    @Test
    void aReservedBikeIsKeptForTheCustomer() throws Exception {
        newBikes(park, "B1");
        reserve("Ada", "B1").andExpect(status().isOk());
        waitMinutes(3);

        start("Leo", "B1").andExpect(status().isConflict());
        reserve("Leo", "B1").andExpect(status().isConflict());
        start("Ada", "B1").andExpect(status().isOk());
    }

    @Test
    void aCancelledReservationFreesTheBike() throws Exception {
        newBikes(park, "B1");
        reserve("Ada", "B1");
        api.perform(delete("/api/bikes/B1/reservation?customer=Leo"));
        start("Leo", "B1").andExpect(status().isConflict());

        api.perform(delete("/api/bikes/B1/reservation?customer=Ada"));
        start("Leo", "B1").andExpect(status().isOk());
    }

    @Test
    void onlyKnownBikesCanBeReserved() throws Exception {
        reserve("Ada", "B9").andExpect(status().isNotFound());
    }
}
