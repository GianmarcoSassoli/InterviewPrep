package com.store.repository;

import com.store.model.Stock;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface StockRepository extends JpaRepository<Stock, Long> {

    List<Stock> findByProductIdOrderByWarehouseDistanceAsc(Long productId);

    List<Stock> findAllByOrderByProductNameAscWarehouseDistanceAsc();

    /** Adds the pieces directly in the database, so that two deliveries at the same time both count. */
    @Modifying(clearAutomatically = true)
    @Query("update Stock s set s.quantity = s.quantity + :pieces where s.id = :id")
    void add(Long id, int pieces);
}
