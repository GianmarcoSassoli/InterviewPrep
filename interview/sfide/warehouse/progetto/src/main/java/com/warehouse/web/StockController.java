package com.warehouse.web;

import com.warehouse.model.Batch;
import com.warehouse.model.Movement;
import com.warehouse.repository.BatchRepository;
import com.warehouse.repository.MovementRepository;
import com.warehouse.service.CountService;
import com.warehouse.service.StockService;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
class StockController {

    record NewBatch(String product, String place, int quantity, LocalDate expires) {}

    record BatchView(long id, String place, int quantity, LocalDate expires) {

        static BatchView of(Batch batch) {
            return new BatchView(
                    batch.getId(), batch.getPlace(), batch.getQuantity(), batch.getExpires());
        }
    }

    record MovementView(int boxes, String reason, LocalDateTime time) {

        static MovementView of(Movement movement) {
            return new MovementView(
                    movement.getBoxes(), movement.getReason(), movement.getHappenedAt());
        }
    }

    private final StockService stock;
    private final CountService counts;
    private final BatchRepository batches;
    private final MovementRepository movements;

    StockController(
            StockService stock,
            CountService counts,
            BatchRepository batches,
            MovementRepository movements) {
        this.stock = stock;
        this.counts = counts;
        this.batches = batches;
        this.movements = movements;
    }

    @PostMapping("/batches")
    @ResponseStatus(HttpStatus.CREATED)
    BatchView arrive(@RequestBody NewBatch request) {
        return BatchView.of(stock.arrive(
                request.product(), request.place(), request.quantity(), request.expires()));
    }

    @GetMapping("/products/{code}/batches")
    List<BatchView> batches(@PathVariable String code) {
        return batches.findByProductCodeOrderById(code).stream().map(BatchView::of).toList();
    }

    @GetMapping("/products/{code}/available")
    int available(@PathVariable String code) {
        return stock.available(code);
    }

    @GetMapping("/batches/{id}/movements")
    List<MovementView> movements(@PathVariable long id) {
        return movements.findByBatchIdOrderById(id).stream().map(MovementView::of).toList();
    }

    @PostMapping("/batches/{id}/count")
    void count(
            @PathVariable long id, @RequestParam int counted, @RequestParam LocalDateTime time) {
        counts.correct(id, counted, time);
    }
}
