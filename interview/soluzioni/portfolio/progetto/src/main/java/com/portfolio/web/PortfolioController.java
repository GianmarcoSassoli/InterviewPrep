package com.portfolio.web;

import com.portfolio.model.Side;
import com.portfolio.model.Trade;
import com.portfolio.repository.TradeRepository;
import com.portfolio.service.PositionService;
import com.portfolio.service.PositionService.PortfolioView;
import com.portfolio.service.SaleService;
import com.portfolio.service.SaleService.SaleView;
import com.portfolio.service.TradeImport;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/portfolios/{id}")
class PortfolioController {

    record TradeView(
            String bank,
            String number,
            LocalDate day,
            Side side,
            String symbol,
            int shares,
            BigDecimal price) {

        static TradeView of(Trade trade) {
            return new TradeView(
                    trade.getBank(),
                    trade.getNumber(),
                    trade.getDay(),
                    trade.getSide(),
                    trade.getStock().getSymbol(),
                    trade.getShares(),
                    trade.getPrice());
        }
    }

    private final PositionService positions;
    private final SaleService sales;
    private final TradeImport tradeImport;
    private final TradeRepository trades;

    PortfolioController(
            PositionService positions,
            SaleService sales,
            TradeImport tradeImport,
            TradeRepository trades) {
        this.positions = positions;
        this.sales = sales;
        this.tradeImport = tradeImport;
        this.trades = trades;
    }

    @GetMapping
    PortfolioView portfolio(@PathVariable long id) {
        return positions.view(id);
    }

    @GetMapping("/sales")
    List<SaleView> sales(@PathVariable long id, @RequestParam int year) {
        return sales.salesOf(id, year);
    }

    @GetMapping("/trades")
    List<TradeView> trades(@PathVariable long id) {
        return trades.findByPortfolioIdOrderByDayAscIdAsc(id).stream().map(TradeView::of).toList();
    }

    @PostMapping("/trades")
    TradeImport.Report load(
            @PathVariable long id, @RequestParam String bank, @RequestBody String file) {
        return tradeImport.load(id, bank, file);
    }
}
