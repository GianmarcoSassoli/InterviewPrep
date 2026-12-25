package com.store.controller;

import com.store.dto.StockView;
import com.store.service.StockService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/stocks")
class StockController {

    private final StockService stocks;

    StockController(StockService stocks) {
        this.stocks = stocks;
    }

    @GetMapping
    List<StockView> all() {
        return stocks.all();
    }

    @PostMapping("/{id}/deliveries")
    StockView deliver(@PathVariable Long id, @RequestParam int pieces) {
        return stocks.deliver(id, pieces);
    }
}
