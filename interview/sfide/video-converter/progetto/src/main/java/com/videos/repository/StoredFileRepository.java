package com.videos.repository;

import com.videos.model.StoredFile;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StoredFileRepository extends JpaRepository<StoredFile, String> {

    List<StoredFile> findBySavedAtBefore(LocalDateTime limit);
}
