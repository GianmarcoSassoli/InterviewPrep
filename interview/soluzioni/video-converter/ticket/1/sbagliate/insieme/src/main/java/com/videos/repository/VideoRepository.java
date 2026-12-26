package com.videos.repository;

import com.videos.model.Video;
import com.videos.model.VideoState;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VideoRepository extends JpaRepository<Video, Long> {

    List<Video> findByCustomerIdOrderById(long customerId);

    List<Video> findByState(VideoState state);

    List<Video> findByStateOrderByWaitingSinceAscIdAsc(VideoState state);

    List<Video> findByStateAndLastSignBefore(VideoState state, LocalDateTime limit);

    boolean existsByFileHash(String fileHash);
}
