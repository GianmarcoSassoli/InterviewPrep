package com.jobs.repository;

import com.jobs.model.Application;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ApplicationRepository extends JpaRepository<Application, Long> {

    List<Application> findByAdIdOrderByIdAsc(Long adId);

    List<Application> findByAdIdOrderByStageAscIdAsc(Long adId);

    boolean existsByAdIdAndCandidateIgnoreCase(Long adId, String candidate);
}
