package com.store;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@AutoConfigureMockMvc
class StoreApiTest extends StoreTest {

    @Autowired MockMvc api;

    @Test
    void theCatalogueShowsThePiecesOfAllTheWarehouses() throws Exception {
        api.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Tent"))
                .andExpect(jsonPath("$[0].available").value(7));
    }

    @Test
    void aRefusedCardAnswersPaymentRequired() throws Exception {
        cart.add("Nina", tent.getId(), 1);

        api.perform(post("/api/customers/Nina/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"card\": \"" + REFUSED_CARD + "\"}"))
                .andExpect(status().isPaymentRequired());
    }

    @Test
    void anUnknownProductIsNotFound() throws Exception {
        api.perform(post("/api/customers/Nina/cart")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"productId\": 999999, \"quantity\": 1}"))
                .andExpect(status().isNotFound());
    }
}
