package com.bikes;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Duration;
import org.junit.jupiter.api.Test;

class Ticket2HiddenTest extends BikesTest {

    private void expectCents(String code, int cents) throws Exception {
        end("Ada", code, harbour)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.bike").value(code))
                .andExpect(jsonPath("$.cents").value(cents));
    }

    @Test
    void everyBikeHasItsOwnRide() throws Exception {
        newBikes(park, "B1", "B2", "B3");
        start("Ada", "B1");
        waitMinutes(60);
        start("Ada", "B2");
        waitMinutes(5);
        start("Ada", "B3");
        waitMinutes(10);
        expectCents("B3", 200);
        api.perform(get("/api/rides?customer=Ada"))
                .andExpect(jsonPath("$[0].end").isEmpty())
                .andExpect(jsonPath("$[1].end").isEmpty())
                .andExpect(jsonPath("$[2].end").isNotEmpty());
        waitMinutes(5);
        expectCents("B2", 300);
        expectCents("B1", 600);
    }

    @Test
    void theFreeHalfHourGoesToTheFirstBikeTaken() throws Exception {
        newBikes(park, "B1", "B2");
        start("Ada", "B1");
        waitMinutes(1);
        start("Ada", "B2");
        waitMinutes(20);
        expectCents("B2", 300);
        waitMinutes(20);
        expectCents("B1", 210);
    }

    @Test
    void onlyTheFirstRideOfTheDayHasIt() throws Exception {
        newBikes(park, "B1");
        start("Ada", "B1");
        waitMinutes(20);
        expectCents("B1", 100);
        start("Ada", "B1");
        waitMinutes(20);
        expectCents("B1", 300);
        clock.advance(Duration.ofHours(20));
        start("Ada", "B1");
        waitMinutes(20);
        expectCents("B1", 100);
    }

    @Test
    void aMinuteThatHasStartedIsPaid() throws Exception {
        newBikes(park, "B1");
        start("Ada", "B1");
        clock.advance(Duration.ofSeconds(31 * 60 + 5));
        expectCents("B1", 120);
    }
}
