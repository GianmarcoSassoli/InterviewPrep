package com.portfolio;

import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.portfolio.model.Portfolio;
import org.junit.jupiter.api.Test;

class Ticket2HiddenTest extends PortfolioTest {

    private void expectShares(Portfolio portfolio, Integer... shares) throws Exception {
        read(portfolio, "/trades").andExpect(jsonPath("$[*].shares", contains(shares)));
    }

    @Test
    void twoCustomersCanHaveTheSameNumber() throws Exception {
        Portfolio leo = portfolios.save(new Portfolio("Leo"));
        load(ada, "Alba", "1;2026-01-12;BUY;ACME;10;10;0");
        load(leo, "Alba", "1;2026-01-12;BUY;ACME;7;10;0", "2;2026-01-13;BUY;ACME;3;10;0");
        expectShares(leo, 7, 3);
        expectShares(ada, 10);
    }

    @Test
    void twoBanksCanHaveTheSameNumber() throws Exception {
        load(ada, "Alba", "1;2026-01-12;BUY;ACME;10;10;0");
        load(ada, "Bora", "1;2026-01-13;BUY;ACME;7;10;0");
        load(ada, "Bora", "1;2026-01-13;BUY;ACME;7;10;0");
        expectShares(ada, 10, 7);
    }

    @Test
    void aCorrectedTradeTakesThePlaceOfTheOldOne() throws Exception {
        load(ada, "Alba", "1;2026-01-12;BUY;ACME;10;10;0", "2;2026-01-13;BUY;ACME;5;10;0");
        load(ada, "Alba", "1;2026-01-11;BUY;ACME;8;9.50;1");
        expectShares(ada, 8, 5);
        read(ada, "/trades")
                .andExpect(jsonPath("$[0].day").value("2026-01-11"))
                .andExpect(jsonPath("$[0].price").value(9.5));
    }

    @Test
    void aBadLineDoesNotStopTheOthers() throws Exception {
        load(ada, "Alba",
                        "1;2026-01-12;BUY;ACME;10;10;0",
                        "2;yesterday;BUY;ACME;10;10;0",
                        "3;2026-01-13;BUY;NOBODY;10;10;0",
                        "",
                        "4;2026-01-14;BUY;ACME;4;10;0")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.refused.length()").value(2));
        expectShares(ada, 10, 4);
    }
}
