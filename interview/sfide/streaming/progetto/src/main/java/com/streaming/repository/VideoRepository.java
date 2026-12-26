package com.streaming.repository;

import com.streaming.model.Video;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VideoRepository extends JpaRepository<Video, Long> {

    Optional<Video> findByShowAndSeasonAndNumber(String show, int season, int number);
}
