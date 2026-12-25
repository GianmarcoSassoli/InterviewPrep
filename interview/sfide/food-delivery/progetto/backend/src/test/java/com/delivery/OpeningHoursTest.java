package com.delivery;

import static org.assertj.core.api.Assertions.assertThat;

import com.delivery.service.OpeningHours;
import java.time.LocalTime;
import org.junit.jupiter.api.Test;

class OpeningHoursTest {

    private final OpeningHours hours = new OpeningHours();

    @Test
    void theRestaurantIsOpenForLunchAndDinner() {
        assertThat(hours.isOpen(LocalTime.of(12, 0))).isTrue();
        assertThat(hours.isOpen(LocalTime.of(21, 30))).isTrue();
    }

    @Test
    void theRestaurantIsClosedInTheAfternoon() {
        assertThat(hours.isOpen(LocalTime.of(14, 30))).isFalse();
        assertThat(hours.isOpen(LocalTime.of(17, 59))).isFalse();
    }

    @Test
    void theRestaurantIsOpenUntilOneInTheNight() {
        assertThat(hours.isOpen(LocalTime.of(0, 30))).isTrue();
        assertThat(hours.isOpen(LocalTime.of(1, 0))).isFalse();
    }
}
