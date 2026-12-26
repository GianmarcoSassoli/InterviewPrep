package com.portfolio.web;

import com.portfolio.model.FollowedStock;
import com.portfolio.model.Stock;
import com.portfolio.repository.FollowedStockRepository;
import com.portfolio.repository.StockRepository;
import java.util.List;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/portfolios/{id}/followed")
class FollowedStockController {

    record FollowedView(String symbol, String name, String note) {

        static FollowedView of(FollowedStock followed) {
            Stock stock = followed.getStock();
            return new FollowedView(stock.getSymbol(), stock.getName(), followed.getNote());
        }
    }

    private final FollowedStockRepository followed;
    private final StockRepository stocks;

    FollowedStockController(FollowedStockRepository followed, StockRepository stocks) {
        this.followed = followed;
        this.stocks = stocks;
    }

    @GetMapping
    List<FollowedView> all(@PathVariable long id) {
        return followed.findByPortfolioIdOrderByStockName(id).stream().map(FollowedView::of).toList();
    }

    /** Follows a stock, or changes its note. */
    @PutMapping("/{symbol}")
    FollowedView follow(
            @PathVariable long id,
            @PathVariable String symbol,
            @RequestParam(defaultValue = "") String note) {
        FollowedStock one = followed.findByPortfolioIdAndStockSymbol(id, symbol)
                .orElseGet(() -> new FollowedStock(id, stocks.findById(symbol).orElseThrow(), note));
        one.setNote(note);
        return FollowedView.of(followed.save(one));
    }

    @DeleteMapping("/{symbol}")
    void unfollow(@PathVariable long id, @PathVariable String symbol) {
        followed.findByPortfolioIdAndStockSymbol(id, symbol).ifPresent(followed::delete);
    }
}
