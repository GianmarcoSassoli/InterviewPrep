package com.warehouse.repository;

import com.warehouse.model.Batch;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface BatchRepository extends JpaRepository<Batch, Long> {

    List<Batch> findByProductCodeOrderById(String product);

    @Query("select b.product.code from Batch b where b.id = :id")
    Optional<String> findProductOf(long id);
}
