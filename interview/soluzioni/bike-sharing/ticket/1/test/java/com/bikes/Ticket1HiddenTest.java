package com.bikes;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;

class Ticket1HiddenTest extends BikesTest {

    @Test
    void afterTenMinutesTheBikeIsForEverybody() throws Exception {
        newBikes(park, "B1", "B2");
        reserve("Ada", "B1");
        reserve("Bea", "B2");
        expectOnMap(park, 0, 1);
        waitMinutes(9);
        expectOnMap(park, 0, 1);
        start("Leo", "B1").andExpect(status().isConflict());
        waitMinutes(2);
        expectOnMap(park, 2, 1);
        start("Leo", "B1").andExpect(status().isOk());
        reserve("Leo", "B2").andExpect(status().isOk());
        start("Bea", "B2").andExpect(status().isConflict());
    }

    @Test
    void aNewReservationTakesThePlaceOfTheOldOne() throws Exception {
        newBikes(park, "B1", "B2");
        reserve("Ada", "B1").andExpect(status().isOk());
        reserve("Ada", "B2").andExpect(status().isOk());
        expectOnMap(park, 1, 1);
        start("Leo", "B2").andExpect(status().isConflict());
        start("Leo", "B1").andExpect(status().isOk());
    }

    @Test
    void whoArrivesLateCanTakeTheBikeIfItIsStillThere() throws Exception {
        newBikes(park, "B1");
        reserve("Ada", "B1");
        waitMinutes(15);
        start("Ada", "B1").andExpect(status().isOk());
    }
}
