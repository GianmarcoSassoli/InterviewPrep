package com.drive.repository;

import com.drive.model.FileVersion;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FileVersionRepository extends JpaRepository<FileVersion, Long> {

    /** The versions of a file, the oldest first. */
    List<FileVersion> findByFileIdOrderByNumberAsc(Long fileId);
}
