package com.portfolio;

import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

import org.junit.jupiter.api.Test;

class SaleTest extends PortfolioTest {

    @Test
    void theProfitIsWhatIsReceivedMinusWhatWasPaid() throws Exception {
        load(ada, "Alba", "1;2026-01-12;BUY;ACME;10;10;0", "2;2026-02-12;SELL;ACME;10;12;2");

        read(ada, "/sales?year=2026")
                .andExpect(jsonPath("$[*].day", contains("2026-02-12")))
                .andExpect(jsonPath("$[*].shares", contains(10)))
                .andExpect(jsonPath("$[*].profit", contains(18.0)));
    }

    @Test
    void eachYearHasItsSales() throws Exception {
        load(ada, "Alba",
                "1;2025-01-12;BUY;ACME;10;10;0",
                "2;2025-02-12;SELL;ACME;5;8;0",
                "3;2026-02-12;SELL;ACME;5;11;0");

        read(ada, "/sales?year=2025").andExpect(jsonPath("$[*].profit", contains(-10.0)));
        read(ada, "/sales?year=2026").andExpect(jsonPath("$[*].profit", contains(5.0)));
        read(ada, "/sales?year=2024").andExpect(jsonPath("$.length()").value(0));
    }
}
