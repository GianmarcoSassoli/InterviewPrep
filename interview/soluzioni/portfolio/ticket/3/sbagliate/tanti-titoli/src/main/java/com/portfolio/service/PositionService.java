package com.portfolio.service;

import com.portfolio.model.Portfolio;
import com.portfolio.model.Trade;
import com.portfolio.repository.PortfolioRepository;
import com.portfolio.repository.TradeRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import org.springframework.stereotype.Service;

/** What a customer owns today, in euros. */
@Service
public class PositionService {

    /** @param gain the value today minus what the shares have cost */
    public record PositionView(
            String symbol, String name, int shares, BigDecimal value, BigDecimal gain) {}

    /** Without a price, value and gain are null and the total does not count them. */
    public record PortfolioView(String owner, BigDecimal total, List<PositionView> positions) {}

    private final PortfolioRepository portfolios;
    private final TradeRepository trades;
    private final PriceSource prices;
    private final EuroConverter converter;
    private final Clock clock;

    public PositionService(
            PortfolioRepository portfolios,
            TradeRepository trades,
            PriceSource prices,
            EuroConverter converter,
            Clock clock) {
        this.portfolios = portfolios;
        this.trades = trades;
        this.prices = prices;
        this.converter = converter;
        this.clock = clock;
    }

    public PortfolioView view(long portfolioId) {
        Portfolio portfolio = portfolios.findById(portfolioId).orElseThrow();
        List<Trade> all = trades.findByPortfolioIdOrderByDayAscIdAsc(portfolioId);
        List<PositionView> positions = new ArrayList<>();
        for (Ledger ledger : Ledger.of(all)) {
            String symbol = ledger.stock().getSymbol();
            BigDecimal price = prices.latest(List.of(symbol)).get(symbol);
            PositionView position = position(ledger, price);
            if (position.shares() > 0) {
                positions.add(position);
            }
        }
        BigDecimal total = positions.stream()
                .map(PositionView::value)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new PortfolioView(portfolio.getOwner(), cents(total), positions);
    }

    private PositionView position(Ledger ledger, BigDecimal price) {
        String symbol = ledger.stock().getSymbol();
        String name = ledger.stock().getName();
        String currency = ledger.stock().getCurrency();
        int shares = ledger.sharesLeft();
        if (price == null) {
            return new PositionView(symbol, name, shares, null, null);
        }
        LocalDate today = LocalDate.now(clock);
        BigDecimal value =
                converter.toEuros(price.multiply(BigDecimal.valueOf(shares)), currency, today);
        BigDecimal cost = ledger.left().stream()
                .map(lot -> converter.toEuros(lot.cost(), currency, lot.day()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new PositionView(symbol, name, shares, cents(value), cents(value.subtract(cost)));
    }

    private static BigDecimal cents(BigDecimal amount) {
        return amount.setScale(2, RoundingMode.HALF_UP);
    }
}
