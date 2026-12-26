package com.payments.repository;

import com.payments.model.Payment;
import com.payments.model.PaymentState;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    Optional<Payment> findByShopIdAndRequestKey(long shopId, String requestKey);

    List<Payment> findByShopIdAndStateAndPayoutIsNull(long shopId, PaymentState state);

    List<Payment> findByShopIdAndStateAndCreatedAtBetween(
            long shopId, PaymentState state, LocalDateTime from, LocalDateTime to);
}
