package com.warehouse.service;

import com.warehouse.model.Batch;
import com.warehouse.model.OrderLine;
import com.warehouse.model.Pick;
import com.warehouse.repository.PickRepository;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Puts boxes aside for an order, and puts them back. */
@Service
@Transactional
public class PickingService {

    private final StockService stock;
    private final PickRepository picks;
    private final Clock clock;

    public PickingService(StockService stock, PickRepository picks, Clock clock) {
        this.stock = stock;
        this.picks = picks;
        this.clock = clock;
    }

    public void pick(OrderLine line, int boxes) {
        int missing = boxes;
        for (Batch batch : stock.usable(line.getProduct().getCode())) {
            int taken = Math.min(missing, batch.getQuantity());
            if (taken > 0) {
                stock.change(batch, -taken, "Order", LocalDateTime.now(clock));
                picks.save(new Pick(line, batch, taken));
                missing -= taken;
            }
        }
        if (missing > 0) {
            throw new ConflictException("Not enough boxes of " + line.getProduct().getName());
        }
    }

    public void putBack(OrderLine line, int boxes) {
        List<Pick> all = picks.findByLineIdOrderById(line.getId());
        stock.change(all.getFirst().getBatch(), boxes, "Back", LocalDateTime.now(clock));
        int left = boxes;
        for (Pick pick : all.reversed()) {
            int returned = Math.min(left, pick.getQuantity());
            pick.setQuantity(pick.getQuantity() - returned);
            left -= returned;
        }
    }
}
