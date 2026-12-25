package com.store.service;

import com.store.dto.StockView;
import com.store.error.NotFoundException;
import com.store.model.Stock;
import com.store.repository.StockRepository;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class StockService {

    private static final Logger log = LoggerFactory.getLogger(StockService.class);

    private final StockRepository stocks;

    public StockService(StockRepository stocks) {
        this.stocks = stocks;
    }

    public List<StockView> all() {
        return stocks.findAllByOrderByProductNameAscWarehouseDistanceAsc().stream()
                .map(StockView::of)
                .toList();
    }

    /** A delivery has arrived. The answer has the new quantity. */
    public StockView deliver(Long stockId, int pieces) {
        Stock before = find(stockId);
        log.info("{} more in {}: {}", pieces, before.getWarehouse().getName(), before.getProduct().getName());
        stocks.add(stockId, pieces);
        return StockView.of(find(stockId));
    }

    private Stock find(Long stockId) {
        return stocks.findById(stockId).orElseThrow(() -> new NotFoundException("Stock", stockId));
    }
}
