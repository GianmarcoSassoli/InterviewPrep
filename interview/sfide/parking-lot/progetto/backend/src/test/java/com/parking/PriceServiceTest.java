package com.parking;

import static org.assertj.core.api.Assertions.assertThat;

import com.parking.model.Spot;
import com.parking.model.Stay;
import com.parking.model.VehicleKind;
import com.parking.service.PriceService;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import org.junit.jupiter.api.Test;

class PriceServiceTest {

    private static final Instant ENTRY = Instant.parse("2026-03-10T09:40:00Z");

    private final PriceService prices = new PriceService();

    @Test
    void theFirstFifteenMinutesAreFree() {
        assertThat(priceAfter(0, 15)).isEqualByComparingTo("0");
    }

    @Test
    void afterFifteenMinutesTheFirstHourIsPaid() {
        assertThat(priceAfter(0, 16)).isEqualByComparingTo("2");
    }

    @Test
    void anHourThatHasStartedIsPaid() {
        assertThat(priceAfter(2, 30)).isEqualByComparingTo("6");
        assertThat(priceAfter(3, 5)).isEqualByComparingTo("8");
    }

    @Test
    void aDayNeverCostsMoreThanFifteenEuros() {
        assertThat(priceAfter(11, 20)).isEqualByComparingTo("15");
    }

    @Test
    void afterADayTheHoursStartAgain() {
        assertThat(priceAfter(26, 35)).isEqualByComparingTo("21");
    }

    @Test
    void residentsPayHalf() {
        Stay stay = new Stay("GA902RS", VehicleKind.CAR, true, new Spot("C1", VehicleKind.CAR, 1), ENTRY);

        assertThat(prices.priceOf(stay, ENTRY.plus(Duration.ofMinutes(270)))).isEqualByComparingTo("5");
    }

    private BigDecimal priceAfter(int hours, int minutes) {
        Stay stay = new Stay("FT318LM", VehicleKind.CAR, false, new Spot("C1", VehicleKind.CAR, 1), ENTRY);
        return prices.priceOf(stay, ENTRY.plus(Duration.ofHours(hours).plusMinutes(minutes)));
    }
}
