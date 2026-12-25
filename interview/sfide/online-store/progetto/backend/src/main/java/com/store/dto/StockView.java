package com.store.dto;

import com.store.model.Stock;

public record StockView(Long id, String product, String warehouse, int quantity) {

    public static StockView of(Stock stock) {
        return new StockView(
                stock.getId(),
                stock.getProduct().getName(),
                stock.getWarehouse().getName(),
                stock.getQuantity());
    }
}
