package com.shelter;

import static org.assertj.core.api.Assertions.assertThat;

import com.shelter.service.AgeCalculator;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class AgeCalculatorTest {

    private final AgeCalculator calculator = new AgeCalculator();
    private final LocalDate today = LocalDate.of(2027, 3, 10);

    @Test
    void afterTheBirthdayThereIsOneMoreYear() {
        assertThat(calculator.age(LocalDate.of(2024, 3, 10), today)).isEqualTo("3 years");
        assertThat(calculator.age(LocalDate.of(2026, 1, 5), today)).isEqualTo("1 year");
    }

    @Test
    void beforeTheBirthdayTheAgeIsStillTheOldOne() {
        assertThat(calculator.age(LocalDate.of(2024, 11, 20), today)).isEqualTo("2 years");
    }

    @Test
    void theYoungestHaveAnAgeInMonths() {
        assertThat(calculator.age(LocalDate.of(2026, 12, 1), today)).isEqualTo("3 months");
    }
}
