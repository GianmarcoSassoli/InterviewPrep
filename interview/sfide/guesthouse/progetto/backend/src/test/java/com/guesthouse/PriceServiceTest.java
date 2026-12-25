package com.guesthouse;

import static org.assertj.core.api.Assertions.assertThat;

import com.guesthouse.model.Room;
import com.guesthouse.service.PriceService;
import org.junit.jupiter.api.Test;

class PriceServiceTest {

    private final PriceService prices = new PriceService();
    private final Room garden = new Room("Garden", 2, 7000);

    @Test
    void theDayOfTheDepartureIsNotPaid() {
        assertThat(prices.priceOf(garden, GuesthouseTest.march(1, 3))).isEqualTo(2 * 7000);
    }

    @Test
    void fridayAndSaturdayNightsCostTwentyPercentMore() {
        assertThat(prices.priceOf(garden, GuesthouseTest.march(4, 8))).isEqualTo(2 * 7000 + 2 * 8400);
    }

    @Test
    void sevenNightsGetTenPercentOff() {
        int fullPrice = 5 * 7000 + 2 * 8400;

        assertThat(prices.priceOf(garden, GuesthouseTest.march(1, 8))).isEqualTo(fullPrice * 90 / 100);
    }

    @Test
    void sixteenNightsGetTwentyPercentOff() {
        int fullPrice = 12 * 7000 + 4 * 8400;

        assertThat(prices.priceOf(garden, GuesthouseTest.march(1, 17))).isEqualTo(fullPrice * 80 / 100);
    }
}
