package com.payments.repository;

import com.payments.model.Payout;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PayoutRepository extends JpaRepository<Payout, Long> {

    List<Payout> findByShopIdOrderById(long shopId);
}
