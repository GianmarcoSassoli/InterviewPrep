package com.portfolio.repository;

import com.portfolio.model.ExchangeRate;
import java.time.LocalDate;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ExchangeRateRepository extends JpaRepository<ExchangeRate, Long> {

    Optional<ExchangeRate> findFirstByCurrencyAndDayLessThanEqualOrderByDayDesc(
            String currency, LocalDate day);
}
