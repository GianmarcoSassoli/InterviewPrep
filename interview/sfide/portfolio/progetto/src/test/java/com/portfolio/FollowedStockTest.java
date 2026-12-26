package com.portfolio;

import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;

class FollowedStockTest extends PortfolioTest {

    @Test
    void aCustomerFollowsAStockWithANote() throws Exception {
        String path = "/api/portfolios/" + ada.getId() + "/followed/ACME";
        api.perform(put(path + "?note=wait")).andExpect(status().isOk());
        api.perform(put(path + "?note=buy"));
        read(ada, "/followed").andExpect(jsonPath("$[*].note", contains("buy")));

        api.perform(delete(path));
        read(ada, "/followed").andExpect(jsonPath("$.length()").value(0));
    }
}
