package com.warehouse;

import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;

class Ticket1HiddenTest extends WarehouseTest {

    private void expectPlaces(long order, String... places) throws Exception {
        read("orders/" + order + "/picks").andExpect(jsonPath("$[*].place", contains(places)));
    }

    @Test
    void whatExpiresFirstLeavesFirst() throws Exception {
        arrive("yoghurt", "A1", 5, "2026-05-30");
        arrive("yoghurt", "A2", 5, "2026-03-20");
        arrive("yoghurt", "A3", 5, "2026-04-10");
        expectPlaces(order("yoghurt", 3), "A2");
        expectPlaces(order("yoghurt", 9), "A2", "A3", "A1");
    }

    @Test
    void foodThatIsAlmostExpiredStaysHere() throws Exception {
        arrive("yoghurt", "A1", 5, "2026-03-12");
        arrive("yoghurt", "A2", 5, "2026-03-01");
        arrive("yoghurt", "A3", 5, "2026-03-13");
        tryToOrder("\"yoghurt\": 6").andExpect(status().isConflict());
        expectPlaces(order("yoghurt", 5), "A3");
    }

    @Test
    void boxesWithoutADateAreTheLast() throws Exception {
        arrive("yoghurt", "A1", 5, null);
        arrive("yoghurt", "A2", 5, "2026-05-30");
        expectPlaces(order("yoghurt", 7), "A2", "A1");
    }

    @Test
    void theNumberOfFreeBoxesIsHonest() throws Exception {
        arrive("yoghurt", "A1", 5, "2026-03-11");
        arrive("yoghurt", "A2", 4, "2026-05-30");
        arrive("yoghurt", "A3", 2, null);
        read("products/yoghurt/available").andExpect(content().string("6"));
    }
}
