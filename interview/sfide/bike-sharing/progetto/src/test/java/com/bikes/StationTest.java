package com.bikes;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;

class StationTest extends BikesTest {

    @Test
    void theMapFollowsTheRides() throws Exception {
        newBikes(park, "B1", "B2");
        expectOnMap(park, 2, 1);

        start("Ada", "B1");
        expectOnMap(park, 1, 2);
        end("Ada", "B1", harbour);
        expectOnMap(harbour, 1, 2);
    }

    @Test
    void aBrokenBikeCannotBeTaken() throws Exception {
        newBikes(park, "B1");
        api.perform(post("/api/bikes/B1/broken")).andExpect(status().isOk());

        start("Ada", "B1").andExpect(status().isConflict());
        reserve("Ada", "B1").andExpect(status().isConflict());
    }

    @Test
    void theTruckNeedsAFreePlaceToo() throws Exception {
        newBikes(park, "B1", "B2", "B3");
        newBikes(harbour, "B4");
        truckLeaves("B4", park).andExpect(status().isConflict());
    }
}
