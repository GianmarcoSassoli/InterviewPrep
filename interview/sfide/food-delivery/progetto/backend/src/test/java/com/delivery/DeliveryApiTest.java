package com.delivery;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@AutoConfigureMockMvc
class DeliveryApiTest extends DeliveryTest {

    @Autowired MockMvc api;

    @Test
    void aClosedRestaurantTakesNoOrders() throws Exception {
        api.perform(post("/api/orders").contentType(MediaType.APPLICATION_JSON).content(orderAt("16:00")))
                .andExpect(status().isConflict());
    }

    @Test
    void anOrderIsPlaced() throws Exception {
        api.perform(post("/api/orders").contentType(MediaType.APPLICATION_JSON).content(orderAt("20:00")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PLACED"));
    }

    @Test
    void anUnknownOrderIsNotFound() throws Exception {
        api.perform(post("/api/orders/999999/delivery")).andExpect(status().isNotFound());
    }

    private String orderAt(String time) {
        return """
                {"customer": "Olga", "address": {"x": 6, "y": 2}, "time": "%s",
                 "choices": [{"dishId": %d, "quantity": 1}]}
                """.formatted(time, pizza.getId());
    }
}
