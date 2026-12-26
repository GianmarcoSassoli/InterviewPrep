package com.portfolio;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import com.portfolio.model.ExchangeRate;
import com.portfolio.model.Portfolio;
import com.portfolio.model.Stock;
import com.portfolio.repository.ExchangeRateRepository;
import com.portfolio.repository.FollowedStockRepository;
import com.portfolio.repository.PortfolioRepository;
import com.portfolio.repository.StockRepository;
import com.portfolio.repository.TradeRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/** Starts the application on Tuesday 10 March 2026, with Ada's empty portfolio and one stock, ACME. */
@SpringBootTest
@AutoConfigureMockMvc
@Import({TestClock.class, TestMarket.class})
abstract class PortfolioTest {

    @Autowired MockMvc api;
    @Autowired TestClock clock;
    @Autowired TestMarket market;
    @Autowired PortfolioRepository portfolios;
    @Autowired StockRepository stocks;
    @Autowired TradeRepository trades;
    @Autowired ExchangeRateRepository rates;
    @Autowired FollowedStockRepository followed;

    Portfolio ada;

    @BeforeEach
    void startWithAda() {
        followed.deleteAll();
        trades.deleteAll();
        portfolios.deleteAll();
        stocks.deleteAll();
        rates.deleteAll();
        clock.reset();
        market.reset();
        ada = portfolios.save(new Portfolio("Ada"));
        stock("ACME", "EUR");
    }

    void stock(String symbol, String currency) {
        stocks.save(new Stock(symbol, symbol + " Ltd", currency));
    }

    void rate(String currency, String day, String euros) {
        rates.save(new ExchangeRate(currency, LocalDate.parse(day), new BigDecimal(euros)));
    }

    /** Loads the file of a bank, for example 1001;2026-01-12;BUY;ACME;10;12.50;2.00 */
    ResultActions load(Portfolio portfolio, String bank, String... lines) throws Exception {
        return api.perform(post("/api/portfolios/" + portfolio.getId() + "/trades?bank=" + bank)
                .contentType(MediaType.TEXT_PLAIN)
                .content(String.join("\n", lines)));
    }

    /** @param what empty for the first page, otherwise /trades or /sales?year=2026 */
    ResultActions read(Portfolio portfolio, String what) throws Exception {
        return api.perform(get("/api/portfolios/" + portfolio.getId() + what));
    }
}
