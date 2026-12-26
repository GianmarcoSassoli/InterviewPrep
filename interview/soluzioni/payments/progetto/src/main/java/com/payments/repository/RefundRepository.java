package com.payments.repository;

import com.payments.model.Refund;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RefundRepository extends JpaRepository<Refund, Long> {

    List<Refund> findByPaymentShopIdAndPayoutIsNull(long shopId);

    List<Refund> findByPaymentShopIdAndCreatedAtBetween(
            long shopId, LocalDateTime from, LocalDateTime to);
}
