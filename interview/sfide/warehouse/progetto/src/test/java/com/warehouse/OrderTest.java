package com.warehouse;

import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;

class OrderTest extends WarehouseTest {

    @Test
    void anOrderTakesItsBoxes() throws Exception {
        arrive("yoghurt", "A1", 4, "2026-04-30");
        arrive("yoghurt", "A2", 8, "2026-05-30");
        long order = order("yoghurt", 6);

        read("orders/" + order + "/picks")
                .andExpect(jsonPath("$[*].place", contains("A1", "A2")))
                .andExpect(jsonPath("$[*].boxes", contains(4, 2)));
        read("products/yoghurt/available").andExpect(content().string("6"));
    }

    @Test
    void anOrderNeedsEnoughBoxes() throws Exception {
        arrive("yoghurt", "A1", 4, "2026-04-30");
        tryToOrder("\"yoghurt\": 5").andExpect(status().isConflict());
        tryToOrder("\"yoghurt\": 0").andExpect(status().isBadRequest());
        tryToOrder("\"cheese\": 1").andExpect(status().isNotFound());

        read("products/yoghurt/available").andExpect(content().string("4"));
    }

    @Test
    void aCancelledOrderGivesItsBoxesBack() throws Exception {
        arrive("yoghurt", "A1", 10, "2026-04-30");
        long order = order("yoghurt", 6);
        tell(order, "cancel").andExpect(status().isOk());

        read("products/yoghurt/available").andExpect(content().string("10"));
        read("orders/" + order).andExpect(jsonPath("$.state").value("CANCELLED"));
        tell(order, "cancel").andExpect(status().isConflict());
    }

    @Test
    void aShopCanAskForMore() throws Exception {
        arrive("yoghurt", "A1", 10, "2026-04-30");
        long order = order("yoghurt", 6);
        change(order, "yoghurt", 9).andExpect(status().isOk());
        read("products/yoghurt/available").andExpect(content().string("1"));

        change(order, "yoghurt", 12).andExpect(status().isConflict());
        read("products/yoghurt/available").andExpect(content().string("1"));
    }

    @Test
    void anOrderThatHasLeftCannotChange() throws Exception {
        arrive("yoghurt", "A1", 10, "2026-04-30");
        long order = order("yoghurt", 6);
        tell(order, "ship").andExpect(status().isOk());

        change(order, "yoghurt", 7).andExpect(status().isConflict());
        tell(order, "cancel").andExpect(status().isConflict());
    }
}
