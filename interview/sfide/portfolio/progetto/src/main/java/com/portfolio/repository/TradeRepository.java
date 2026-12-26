package com.portfolio.repository;

import com.portfolio.model.Trade;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TradeRepository extends JpaRepository<Trade, Long> {

    List<Trade> findByPortfolioIdOrderById(long portfolioId);

    boolean existsByNumber(String number);
}
