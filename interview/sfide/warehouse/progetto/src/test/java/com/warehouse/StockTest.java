package com.warehouse;

import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;

class StockTest extends WarehouseTest {

    @Test
    void newBoxesGetAPlace() throws Exception {
        long batch = arrive("yoghurt", "A1", 12, "2026-04-30");
        arrive("yoghurt", "A2", 5, "2026-05-30");

        read("products/yoghurt/batches")
                .andExpect(jsonPath("$[*].place", contains("A1", "A2")))
                .andExpect(jsonPath("$[*].quantity", contains(12, 5)));
        read("products/yoghurt/available").andExpect(content().string("17"));
        read("batches/" + batch + "/movements")
                .andExpect(jsonPath("$[*].boxes", contains(12)))
                .andExpect(jsonPath("$[*].reason", contains("Arrived")));
    }

    @Test
    void aCountCorrectsTheNumber() throws Exception {
        long batch = arrive("pasta", "B1", 12, null);
        waitMinutes(30);
        count(batch, 10, "10:30").andExpect(status().isOk());

        read("products/pasta/available").andExpect(content().string("10"));
        count(999_999, 10, "10:30").andExpect(status().isNotFound());
    }

    @Test
    void theOfficeKnowsTheSuppliers() throws Exception {
        api.perform(put("/api/suppliers/Milk and Co?phone=555-0101")).andExpect(status().isOk());
        read("suppliers/Milk and Co").andExpect(jsonPath("$.phone").value("555-0101"));
    }
}
