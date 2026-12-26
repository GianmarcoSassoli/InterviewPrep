package com.portfolio;

import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;

class Ticket1HiddenTest extends PortfolioTest {

    private void expectProfits(Double... profits) throws Exception {
        read(ada, "/sales?year=2026")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].profit", contains(profits)));
    }

    @Test
    void theFirstSharesBoughtAreTheFirstSold() throws Exception {
        load(ada, "Alba",
                "1;2026-01-12;BUY;ACME;10;10;0",
                "2;2026-02-12;BUY;ACME;10;20;0",
                "3;2026-03-02;SELL;ACME;10;25;0");
        expectProfits(150.0);
        market.set("ACME", "25");
        read(ada, "").andExpect(jsonPath("$.positions[0].gain").value(50.0));
    }

    @Test
    void aSaleCanUseMorePurchases() throws Exception {
        load(ada, "Alba",
                "1;2026-01-12;BUY;ACME;10;10;0",
                "2;2026-02-12;BUY;ACME;10;20;0",
                "3;2026-03-02;SELL;ACME;15;30;0",
                "4;2026-03-03;SELL;ACME;5;30;0");
        expectProfits(250.0, 50.0);
    }

    @Test
    void everyShareHasItsPartOfTheFee() throws Exception {
        load(ada, "Alba",
                "1;2026-01-12;BUY;ACME;10;10;5",
                "2;2026-02-12;SELL;ACME;4;12;1",
                "3;2026-03-02;SELL;ACME;6;12;0");
        expectProfits(5.0, 9.0);
    }

    @Test
    void theOrderInTheFileDoesNotMatter() throws Exception {
        load(ada, "Alba",
                "9;2026-03-02;SELL;ACME;10;25;0",
                "8;2026-02-12;BUY;ACME;10;20;0",
                "7;2026-01-12;BUY;ACME;10;10;0");
        expectProfits(150.0);
    }
}
