package com.store.service;

import com.store.error.ConflictException;
import com.store.model.Parcel;
import com.store.model.Product;
import com.store.model.Stock;
import com.store.repository.StockRepository;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ShippingService {

    private final StockRepository stocks;

    public ShippingService(StockRepository stocks) {
        this.stocks = stocks;
    }

    /** Takes the pieces from the closest warehouses first, and says what each of them has to send. */
    public List<Parcel> ship(Product product, int quantity) {
        List<Stock> closestFirst = stocks.findByProductIdOrderByWarehouseDistanceAsc(product.getId());
        if (closestFirst.stream().mapToInt(Stock::getQuantity).sum() < quantity) {
            throw new ConflictException("There are not enough pieces: " + product.getName());
        }

        List<Parcel> parcels = new ArrayList<>();
        int missing = quantity;
        for (Stock stock : closestFirst) {
            int pieces = Math.min(stock.getQuantity(), quantity);
            if (pieces > 0) {
                stock.take(pieces);
                parcels.add(new Parcel(stock.getWarehouse().getName(), product.getName(), pieces));
                missing -= pieces;
            }
        }
        return parcels;
    }
}
