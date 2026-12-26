package com.warehouse.service;

import com.warehouse.model.Batch;
import com.warehouse.model.Movement;
import com.warehouse.repository.BatchRepository;
import com.warehouse.repository.MovementRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Corrects our numbers when somebody has counted the boxes. */
@Service
@Transactional
public class CountService {

    private final BatchRepository batches;
    private final MovementRepository movements;
    private final StockService stock;

    public CountService(
            BatchRepository batches, MovementRepository movements, StockService stock) {
        this.batches = batches;
        this.movements = movements;
        this.stock = stock;
    }

    /**
     * @param counted how many boxes were there
     * @param time when they were counted, often some hours before now
     */
    public void correct(long batchId, int counted, LocalDateTime time) {
        stock.lock(List.of(batches.findProductOf(batchId).orElseThrow()));
        Batch batch = batches.findById(batchId).orElseThrow();
        if (batch.getCountedAt() != null && time.isBefore(batch.getCountedAt())) {
            throw new ConflictException("Somebody has counted these boxes later");
        }
        int movedAfter = movements.findByBatchIdAndHappenedAtAfter(batchId, time).stream()
                .mapToInt(Movement::getBoxes)
                .sum();
        int expected = batch.getQuantity() - movedAfter;
        stock.change(batch, counted - expected, "Counted", LocalDateTime.now());
        batch.setCountedAt(time);
    }
}
