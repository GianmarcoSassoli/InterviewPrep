package com.warehouse.repository;

import com.warehouse.model.Pick;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PickRepository extends JpaRepository<Pick, Long> {

    List<Pick> findByLineIdOrderById(long lineId);

    List<Pick> findByLineCustomerOrderIdOrderById(long orderId);
}
