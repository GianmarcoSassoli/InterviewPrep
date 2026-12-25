package com.bank.repository;

import com.bank.model.Movement;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MovementRepository extends JpaRepository<Movement, Long> {

    /** From the oldest to the newest. */
    List<Movement> findByAccountIdOrderByDayAscIdAsc(Long accountId);
}
