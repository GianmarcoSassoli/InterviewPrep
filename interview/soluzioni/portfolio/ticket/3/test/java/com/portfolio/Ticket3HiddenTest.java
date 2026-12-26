package com.portfolio;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Duration;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

class Ticket3HiddenTest extends PortfolioTest {

    @Test
    void manyStocksDoNotMakeThePageSlow() throws Exception {
        String[] file = IntStream.rangeClosed(1, 30)
                .mapToObj(i -> {
                    stock("S" + i, "EUR");
                    market.set("S" + i, "2");
                    return i + ";2026-01-12;BUY;S" + i + ";10;1;0";
                })
                .toArray(String[]::new);
        load(ada, "Alba", file);
        read(ada, "")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.positions.length()").value(30))
                .andExpect(jsonPath("$.total").value(600.0));
        assertThat(market.questions()).isLessThanOrEqualTo(2);
    }

    @Test
    void whatWasSoldLongAgoDoesNotMatter() throws Exception {
        stock("GONE", "EUR");
        market.set("ACME", "3");
        load(ada, "Alba",
                "1;2020-01-12;BUY;GONE;10;10;0",
                "2;2020-05-12;SELL;GONE;10;4;0",
                "3;2026-01-12;BUY;ACME;10;1;0");
        read(ada, "")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.positions[*].symbol", contains("ACME")))
                .andExpect(jsonPath("$.total").value(30.0));
    }

    @Test
    void aStockWithoutPriceIsShownWithoutValue() throws Exception {
        stock("GONE", "EUR");
        market.set("ACME", "3");
        load(ada, "Alba", "1;2020-01-12;BUY;GONE;5;10;0", "2;2026-01-12;BUY;ACME;10;1;0");
        read(ada, "")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.positions[*].symbol", contains("GONE", "ACME")))
                .andExpect(jsonPath("$.positions[0].shares").value(5))
                .andExpect(jsonPath("$.positions[0].value").isEmpty())
                .andExpect(jsonPath("$.positions[1].value").value(30.0))
                .andExpect(jsonPath("$.total").value(30.0));
    }

    @Test
    void theValueFollowsTheMarket() throws Exception {
        market.set("ACME", "3");
        load(ada, "Alba", "1;2026-01-12;BUY;ACME;10;1;0");
        read(ada, "").andExpect(jsonPath("$.total").value(30.0));
        market.set("ACME", "5");
        clock.advance(Duration.ofMinutes(2));
        read(ada, "").andExpect(jsonPath("$.total").value(50.0));
    }
}
