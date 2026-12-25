package com.drive.repository;

import com.drive.model.Folder;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FolderRepository extends JpaRepository<Folder, Long> {

    Optional<Folder> findByParentIsNull();

    List<Folder> findByParentIdAndTrashedFalseOrderByNameAsc(Long parentId);

    List<Folder> findByTrashedTrueOrderByNameAsc();

    boolean existsByParentIdAndNameIgnoreCase(Long parentId, String name);
}
