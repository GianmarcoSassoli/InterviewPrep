package com.streaming.repository;

import com.streaming.model.Payment;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    List<Payment> findByAccountIdOrderById(long accountId);
}
