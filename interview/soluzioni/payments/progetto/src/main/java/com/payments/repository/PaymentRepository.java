package com.payments.repository;

import com.payments.model.Payment;
import com.payments.model.PaymentState;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    Optional<Payment> findByShopIdAndRequestKey(long shopId, String requestKey);

    List<Payment> findByShopIdAndStateAndPayoutIsNull(long shopId, PaymentState state);

    List<Payment> findByShopIdAndStateAndCreatedAtBetween(
            long shopId, PaymentState state, LocalDateTime from, LocalDateTime to);

    /** Counts a refund, if there is still enough money. Returns 0 if there is not. */
    @Modifying(clearAutomatically = true)
    @Query("""
            update Payment p
            set p.refundedCents = p.refundedCents + :cents
            where p.id = :id and p.refundedCents + :cents <= p.cents
            """)
    int addRefund(long id, int cents);
}
