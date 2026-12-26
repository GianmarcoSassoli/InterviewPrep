package com.streaming.repository;

import com.streaming.model.Account;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccountRepository extends JpaRepository<Account, Long> {

    List<Account> findByRenewalLessThanEqual(LocalDate day);
}
