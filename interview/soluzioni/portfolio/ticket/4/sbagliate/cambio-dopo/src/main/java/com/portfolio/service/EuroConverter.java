package com.portfolio.service;

import com.portfolio.model.ExchangeRate;
import com.portfolio.repository.ExchangeRateRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.springframework.stereotype.Component;

@Component
public class EuroConverter {

    private static final String EURO = "EUR";

    private final ExchangeRateRepository rates;

    public EuroConverter(ExchangeRateRepository rates) {
        this.rates = rates;
    }

    /** What an amount was worth in euros on a day. */
    public BigDecimal toEuros(BigDecimal amount, String currency, LocalDate day) {
        if (currency.equals(EURO)) {
            return amount;
        }
        return rates.findFirstByCurrencyAndDayGreaterThanEqualOrderByDay(currency, day)
                .or(() -> rates.findFirstByCurrencyOrderByDayDesc(currency))
                .map(ExchangeRate::getEuros)
                .map(amount::multiply)
                .orElseThrow(() -> new ConflictException("No rate for " + currency + " on " + day));
    }
}
