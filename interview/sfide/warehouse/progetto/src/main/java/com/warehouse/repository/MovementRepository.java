package com.warehouse.repository;

import com.warehouse.model.Movement;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MovementRepository extends JpaRepository<Movement, Long> {

    List<Movement> findByBatchIdOrderById(long batchId);
}
