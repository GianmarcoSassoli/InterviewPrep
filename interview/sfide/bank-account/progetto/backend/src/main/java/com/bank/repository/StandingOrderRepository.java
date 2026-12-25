package com.bank.repository;

import com.bank.model.StandingOrder;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StandingOrderRepository extends JpaRepository<StandingOrder, Long> {

    List<StandingOrder> findByAccountIdOrderByIdAsc(Long accountId);
}
