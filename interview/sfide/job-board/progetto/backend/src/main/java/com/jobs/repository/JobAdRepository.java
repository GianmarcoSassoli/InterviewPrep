package com.jobs.repository;

import com.jobs.model.JobAd;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JobAdRepository extends JpaRepository<JobAd, Long> {

    /** The open ads with a text in the title that can pay at least a salary. */
    Page<JobAd> findByClosedFalseAndTitleContainingIgnoreCaseAndMaxSalaryGreaterThanEqual(
            String text, int salary, Pageable page);

    List<JobAd> findByClosedFalse();
}
