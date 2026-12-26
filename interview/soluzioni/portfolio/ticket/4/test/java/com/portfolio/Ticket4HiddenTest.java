package com.portfolio;

import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

import java.time.Duration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class Ticket4HiddenTest extends PortfolioTest {

    @BeforeEach
    void american() {
        stock("STAR", "USD");
        market.set("STAR", "110");
        rate("USD", "2026-01-09", "0.90");
        rate("USD", "2026-01-13", "0.75");
        rate("USD", "2026-03-10", "0.80");
        rate("USD", "2026-03-13", "0.85");
    }

    private void expect(double value, double gain) throws Exception {
        read(ada, "")
                .andExpect(jsonPath("$.positions[0].value").value(value))
                .andExpect(jsonPath("$.positions[0].gain").value(gain))
                .andExpect(jsonPath("$.total").value(value));
    }

    @Test
    void theCostIsInTheEurosOfThatDay() throws Exception {
        load(ada, "Alba",
                "1;2026-01-09;BUY;STAR;10;100;0", "2;2026-01-13;BUY;STAR;10;100;0");
        expect(1760.0, 110.0);
    }

    @Test
    void onADayWithoutRateTheLastOneCounts() throws Exception {
        load(ada, "Alba", "1;2026-01-09;BUY;STAR;10;100;0");
        clock.advance(Duration.ofDays(4));
        expect(935.0, 35.0);
        clock.advance(Duration.ofDays(1));
        expect(935.0, 35.0);
    }

    @Test
    void aRateThatComesLaterDoesNotCount() throws Exception {
        load(ada, "Alba", "1;2026-01-12;BUY;STAR;10;100;0");
        expect(880.0, -20.0);
    }

    @Test
    void soldSharesUseTheirOwnDays() throws Exception {
        load(ada, "Alba",
                "1;2026-01-09;BUY;STAR;10;100;0", "2;2026-01-13;SELL;STAR;10;110;0");
        read(ada, "/sales?year=2026").andExpect(jsonPath("$[*].profit", contains(-75.0)));
    }
}
