package com.warehouse.repository;

import com.warehouse.model.OrderLine;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderLineRepository extends JpaRepository<OrderLine, Long> {

    List<OrderLine> findByCustomerOrderIdOrderById(long orderId);

    Optional<OrderLine> findByCustomerOrderIdAndProductCode(long orderId, String product);
}
