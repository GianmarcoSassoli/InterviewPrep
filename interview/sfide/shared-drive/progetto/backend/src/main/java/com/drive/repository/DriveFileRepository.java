package com.drive.repository;

import com.drive.model.DriveFile;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DriveFileRepository extends JpaRepository<DriveFile, Long> {

    List<DriveFile> findByFolderIdOrderByNameAsc(Long folderId);

    List<DriveFile> findByNameContainingIgnoreCaseOrderByNameAsc(String text);
}
