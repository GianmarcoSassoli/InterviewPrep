package com.streaming.repository;

import com.streaming.model.Progress;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProgressRepository extends JpaRepository<Progress, Long> {

    Optional<Progress> findByAccountIdAndVideoId(long accountId, long videoId);

    List<Progress> findByAccountIdOrderByWatchedAtDesc(long accountId);
}
