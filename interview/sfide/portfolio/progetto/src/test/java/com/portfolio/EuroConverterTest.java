package com.portfolio;

import static org.assertj.core.api.Assertions.assertThat;

import com.portfolio.service.EuroConverter;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class EuroConverterTest extends PortfolioTest {

    private static final LocalDate DAY = LocalDate.of(2026, 3, 10);

    @Autowired EuroConverter converter;

    @Test
    void dollarsBecomeEuros() {
        rate("USD", "2026-03-10", "0.925");

        assertThat(converter.toEuros(new BigDecimal("200"), "USD", DAY)).isEqualByComparingTo("185");
    }

    @Test
    void eurosStayTheSame() {
        assertThat(converter.toEuros(new BigDecimal("200"), "EUR", DAY)).isEqualByComparingTo("200");
    }
}
