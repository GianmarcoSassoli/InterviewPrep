package com.library.repository;

import com.library.model.Loan;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LoanRepository extends JpaRepository<Loan, Long> {

    Optional<Loan> findByBookIdAndReturnedOnIsNull(Long bookId);

    boolean existsByBookIdAndReturnedOnIsNull(Long bookId);
}
