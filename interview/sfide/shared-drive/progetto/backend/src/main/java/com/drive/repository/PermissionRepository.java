package com.drive.repository;

import com.drive.model.Permission;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PermissionRepository extends JpaRepository<Permission, Long> {

    Optional<Permission> findByFolderIdAndPersonId(Long folderId, Long personId);
}
