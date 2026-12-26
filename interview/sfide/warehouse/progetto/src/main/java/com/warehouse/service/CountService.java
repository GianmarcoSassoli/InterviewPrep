package com.warehouse.service;

import com.warehouse.model.Batch;
import com.warehouse.repository.BatchRepository;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Corrects our numbers when somebody has counted the boxes. */
@Service
@Transactional
public class CountService {

    private final BatchRepository batches;

    public CountService(BatchRepository batches) {
        this.batches = batches;
    }

    /**
     * @param counted how many boxes were there
     * @param time when they were counted, often some hours before now
     */
    public void correct(long batchId, int counted, LocalDateTime time) {
        Batch batch = batches.findById(batchId).orElseThrow();
        batch.setQuantity(counted);
        batch.setCountedAt(time);
    }
}
