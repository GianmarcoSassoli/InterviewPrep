package com.repairs.repository;

import com.repairs.model.Job;
import com.repairs.model.JobStatus;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JobRepository extends JpaRepository<Job, Long> {

    List<Job> findByStatusOrderByIdAsc(JobStatus status);
}
