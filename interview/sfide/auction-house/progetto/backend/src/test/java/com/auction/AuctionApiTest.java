package com.auction;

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
class AuctionApiTest extends AuctionTest {

    @Autowired MockMvc api;

    @Test
    void theMembersHaveTheirMoney() throws Exception {
        bid(lamp, carla, 80);

        api.perform(get("/api/members"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Carla"))
                .andExpect(jsonPath("$[0].money").value(920.0));
    }

    @Test
    void anUnknownLotIsNotFound() throws Exception {
        String body = "{\"memberId\": %d, \"max\": 80}".formatted(carla.getId());

        api.perform(post("/api/lots/999999/bids").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isNotFound());
    }

    @Test
    void anAuctionNeedsAPrice() throws Exception {
        String body = "{\"title\": \"Vase\", \"startPrice\": 0, \"minutes\": 10}";

        api.perform(post("/api/lots").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest());
    }
}
