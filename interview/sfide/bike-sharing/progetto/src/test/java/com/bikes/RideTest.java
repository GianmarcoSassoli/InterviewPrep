package com.bikes;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;

class RideTest extends BikesTest {

    @Test
    void aRideCostsOneEuroAndTenCentsAMinuteAfterTheFirstHalfHour() throws Exception {
        newBikes(park, "B1");
        start("Ada", "B1");
        waitMinutes(45);

        end("Ada", "B1", harbour).andExpect(jsonPath("$.cents").value(250));
        api.perform(get("/api/rides?customer=Ada"))
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].bike").value("B1"))
                .andExpect(jsonPath("$[0].end").value("2026-03-10T10:45:00"));
    }

    @Test
    void aBikeCanBeTakenByOnePersonAtATime() throws Exception {
        newBikes(park, "B1");
        start("Ada", "B1").andExpect(status().isOk());
        start("Leo", "B1").andExpect(status().isConflict());
    }

    @Test
    void onlyWhoIsRidingCanEndARide() throws Exception {
        newBikes(park, "B1", "B2");
        start("Ada", "B1");
        end("Leo", "B1", park).andExpect(status().isConflict());
    }

    @Test
    void aFullStationDoesNotTakeMoreBikes() throws Exception {
        newBikes(park, "B1", "B2", "B3");
        newBikes(harbour, "B4");
        start("Ada", "B4");
        end("Ada", "B4", park).andExpect(status().isConflict());
        end("Ada", "B4", harbour).andExpect(status().isOk());
    }
}
