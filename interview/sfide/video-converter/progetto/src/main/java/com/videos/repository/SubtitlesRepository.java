package com.videos.repository;

import com.videos.model.Subtitles;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SubtitlesRepository extends JpaRepository<Subtitles, Long> {

    Optional<Subtitles> findByVideoIdAndLanguage(long videoId, String language);
}
