package com.portfolio.repository;

import com.portfolio.model.Trade;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TradeRepository extends JpaRepository<Trade, Long> {

    List<Trade> findByPortfolioIdOrderByDayAscIdAsc(long portfolioId);

    Optional<Trade> findByPortfolioIdAndBankAndNumber(long portfolioId, String bank, String number);
}
