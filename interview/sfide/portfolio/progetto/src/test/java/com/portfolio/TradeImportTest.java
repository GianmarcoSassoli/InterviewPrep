package com.portfolio;

import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.portfolio.model.Portfolio;
import org.junit.jupiter.api.Test;

class TradeImportTest extends PortfolioTest {

    private static final String[] FILE = {
        "1001;2026-01-12;BUY;ACME;10;12.50;2.00", "1002;2026-02-20;SELL;ACME;4;14.00;2.00"
    };

    @Test
    void aFileAddsItsTrades() throws Exception {
        load(ada, "Alba", FILE)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.added").value(2))
                .andExpect(jsonPath("$.refused.length()").value(0));

        read(ada, "/trades")
                .andExpect(jsonPath("$[*].number", contains("1001", "1002")))
                .andExpect(jsonPath("$[*].side", contains("BUY", "SELL")))
                .andExpect(jsonPath("$[*].price", contains(12.5, 14.0)));
    }

    @Test
    void theSameFileCanBeLoadedAgain() throws Exception {
        load(ada, "Alba", FILE);
        load(ada, "Alba", FILE)
                .andExpect(jsonPath("$.added").value(0))
                .andExpect(jsonPath("$.alreadyThere").value(2));

        read(ada, "/trades").andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void theCustomerMustExist() throws Exception {
        Portfolio gone = portfolios.save(new Portfolio("Leo"));
        portfolios.delete(gone);
        load(gone, "Alba", FILE).andExpect(status().isNotFound());
    }
}
