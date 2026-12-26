package com.portfolio.repository;

import com.portfolio.model.FollowedStock;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FollowedStockRepository extends JpaRepository<FollowedStock, Long> {

    List<FollowedStock> findByPortfolioIdOrderByStockName(long portfolioId);

    Optional<FollowedStock> findByPortfolioIdAndStockSymbol(long portfolioId, String symbol);
}
