package com.warehouse.repository;

import com.warehouse.model.Batch;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BatchRepository extends JpaRepository<Batch, Long> {

    List<Batch> findByProductCodeOrderById(String product);
}
