package com.portfolio;

import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;

class PositionTest extends PortfolioTest {

    @Test
    void theFirstPageShowsWhatACustomerOwns() throws Exception {
        stock("ZETA", "EUR");
        market.set("ACME", "15");
        market.set("ZETA", "2.50");
        load(ada, "Alba", "1;2026-01-12;BUY;ACME;10;12;0", "2;2026-01-13;BUY;ZETA;4;3;0");

        read(ada, "")
                .andExpect(jsonPath("$.owner").value("Ada"))
                .andExpect(jsonPath("$.total").value(160.0))
                .andExpect(jsonPath("$.positions[*].symbol", contains("ACME", "ZETA")))
                .andExpect(jsonPath("$.positions[*].shares", contains(10, 4)))
                .andExpect(jsonPath("$.positions[*].value", contains(150.0, 10.0)))
                .andExpect(jsonPath("$.positions[*].gain", contains(30.0, -2.0)));
    }

    @Test
    void soldSharesAreNoLongerThere() throws Exception {
        market.set("ACME", "15");
        load(ada, "Alba", "1;2026-01-12;BUY;ACME;10;12;0", "2;2026-01-13;SELL;ACME;4;13;0");

        read(ada, "").andExpect(jsonPath("$.positions[*].shares", contains(6)));
    }

    @Test
    void anEmptyPortfolioIsWorthNothing() throws Exception {
        read(ada, "").andExpect(jsonPath("$.total").value(0.0));
        api.perform(get("/api/portfolios/999999")).andExpect(status().isNotFound());
    }
}
