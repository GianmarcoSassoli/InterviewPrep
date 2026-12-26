package com.portfolio.service;

import com.portfolio.model.Trade;
import com.portfolio.repository.TradeRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;

/** What a customer has earned by selling. It goes into the tax form. */
@Service
public class SaleService {

    /** @param profit in euros, below zero for a loss */
    public record SaleView(LocalDate day, String symbol, int shares, BigDecimal profit) {}

    private final TradeRepository trades;
    private final EuroConverter converter;

    public SaleService(TradeRepository trades, EuroConverter converter) {
        this.trades = trades;
        this.converter = converter;
    }

    /** The sales of a year, from the first to the last. */
    public List<SaleView> salesOf(long portfolioId, int year) {
        return Ledger.of(trades.findByPortfolioIdOrderByDayAscIdAsc(portfolioId)).stream()
                .flatMap(ledger -> ledger.sales().stream())
                .filter(sale -> sale.trade().getDay().getYear() == year)
                .map(this::view)
                .sorted(Comparator.comparing(SaleView::day))
                .toList();
    }

    private SaleView view(Ledger.Sale sale) {
        Trade trade = sale.trade();
        String currency = trade.getStock().getCurrency();
        BigDecimal received = trade.getPrice()
                .multiply(BigDecimal.valueOf(trade.getShares()))
                .subtract(trade.getFee());
        BigDecimal cost = sale.sold().stream()
                .map(lot -> converter.toEuros(lot.cost(), currency, trade.getDay()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal profit = converter.toEuros(received, currency, trade.getDay()).subtract(cost);
        return new SaleView(
                trade.getDay(),
                trade.getStock().getSymbol(),
                trade.getShares(),
                profit.setScale(2, RoundingMode.HALF_UP));
    }
}
