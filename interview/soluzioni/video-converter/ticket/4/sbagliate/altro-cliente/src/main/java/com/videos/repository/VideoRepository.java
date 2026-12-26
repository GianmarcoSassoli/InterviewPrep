package com.videos.repository;

import com.videos.model.Video;
import com.videos.model.VideoState;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

public interface VideoRepository extends JpaRepository<Video, Long> {

    List<Video> findByCustomerIdOrderById(long customerId);

    List<Video> findByState(VideoState state);

    List<Video> findByStateOrderByWaitingSinceAscIdAsc(VideoState state);

    List<Video> findByStateAndLastSignBefore(VideoState state, LocalDateTime limit);

    boolean existsByCustomerIdAndFileHash(long customerId, String fileHash);

    /** Gives a waiting video to a machine. Returns 0 if another machine was faster. */
    @Transactional
    @Modifying
    @Query("""
            update Video v
            set v.state = CONVERTING, v.machine = :machine, v.attempts = v.attempts + 1,
                v.startedAt = :now, v.lastSign = :now
            where v.id = :id and v.state = WAITING
            """)
    int give(long id, String machine, LocalDateTime now);
}
