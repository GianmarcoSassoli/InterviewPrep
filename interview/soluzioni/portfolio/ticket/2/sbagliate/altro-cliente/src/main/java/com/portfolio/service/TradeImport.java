package com.portfolio.service;

import com.portfolio.model.Portfolio;
import com.portfolio.model.Side;
import com.portfolio.model.Stock;
import com.portfolio.model.Trade;
import com.portfolio.repository.PortfolioRepository;
import com.portfolio.repository.StockRepository;
import com.portfolio.repository.TradeRepository;
import java.math.BigDecimal;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Reads the file of a bank, one trade per line: number, day, side, stock, shares, price, fee. For
 * example {@code 1001;2026-01-12;BUY;ACME;10;12.50;2.00}.
 */
@Service
public class TradeImport {

    /** @param refused the lines that are not trades, as they were in the file */
    public record Report(int added, int alreadyThere, List<String> refused) {}

    private final PortfolioRepository portfolios;
    private final StockRepository stocks;
    private final TradeRepository trades;

    public TradeImport(
            PortfolioRepository portfolios, StockRepository stocks, TradeRepository trades) {
        this.portfolios = portfolios;
        this.stocks = stocks;
        this.trades = trades;
    }

    @Transactional
    public Report load(long portfolioId, String bank, String file) {
        Portfolio portfolio = portfolios.findById(portfolioId).orElseThrow();
        int added = 0;
        int alreadyThere = 0;
        List<String> refused = new ArrayList<>();
        for (String line : file.lines().filter(line -> !line.isBlank()).toList()) {
            String[] fields = line.split(";");
            Optional<Trade.Details> details = read(fields);
            if (details.isEmpty()) {
                refused.add(line);
                continue;
            }
            Optional<Trade> known =
                    trades.findFirstByBankAndNumber(bank, fields[0])
                            .filter(trade -> true);
            if (known.isPresent()) {
                known.get().set(details.get());
                alreadyThere++;
            } else {
                trades.save(new Trade(portfolio, bank, fields[0], details.get()));
                added++;
            }
        }
        return new Report(added, alreadyThere, refused);
    }

    /** Empty if something is wrong. */
    private Optional<Trade.Details> read(String[] fields) {
        if (fields.length != 7) {
            return Optional.empty();
        }
        try {
            Stock stock = stocks.findById(fields[3]).orElseThrow(IllegalArgumentException::new);
            return Optional.of(new Trade.Details(
                    LocalDate.parse(fields[1]),
                    Side.valueOf(fields[2]),
                    stock,
                    Integer.parseUnsignedInt(fields[4]),
                    new BigDecimal(fields[5]),
                    new BigDecimal(fields[6])));
        } catch (IllegalArgumentException | DateTimeException e) {
            return Optional.empty();
        }
    }
}
