package com.streaming.repository;

import com.streaming.model.Video;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VideoRepository extends JpaRepository<Video, Long> {

    List<Video> findByShowOrderBySeasonAscNumberAsc(String show);
}
