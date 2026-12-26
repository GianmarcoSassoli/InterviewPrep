package com.warehouse.service;

import com.warehouse.model.Batch;
import com.warehouse.model.Movement;
import com.warehouse.model.Product;
import com.warehouse.repository.BatchRepository;
import com.warehouse.repository.MovementRepository;
import com.warehouse.repository.ProductRepository;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** The boxes that are in the warehouse. */
@Service
@Transactional
public class StockService {

    private final ProductRepository products;
    private final BatchRepository batches;
    private final MovementRepository movements;
    private final Clock clock;

    public StockService(
            ProductRepository products,
            BatchRepository batches,
            MovementRepository movements,
            Clock clock) {
        this.products = products;
        this.batches = batches;
        this.movements = movements;
        this.clock = clock;
    }

    public Batch arrive(String code, String place, int quantity, LocalDate expires) {
        Product product = products.findById(code).orElseThrow();
        Batch batch = batches.save(new Batch(product, place, expires, LocalDateTime.now(clock)));
        change(batch, quantity, "Arrived", LocalDateTime.now(clock));
        return batch;
    }

    /** The batches that can be used for an order, in the order to use them. */
    public List<Batch> usable(String code) {
        return batches.findByProductCodeOrderById(code).stream()
                .filter(batch -> batch.getQuantity() > 0)
                .toList();
    }

    /** How many boxes a shop can order now. */
    public int available(String code) {
        return usable(code).stream().mapToInt(Batch::getQuantity).sum();
    }

    /** Boxes come or go. Every change is written down. */
    public void change(Batch batch, int boxes, String reason, LocalDateTime time) {
        batch.setQuantity(batch.getQuantity() + boxes);
        movements.save(new Movement(batch, boxes, reason, time));
    }
}
