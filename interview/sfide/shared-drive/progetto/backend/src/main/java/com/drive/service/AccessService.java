package com.drive.service;

import com.drive.error.ConflictException;
import com.drive.model.Folder;
import com.drive.model.Level;
import com.drive.model.Permission;
import com.drive.repository.PermissionRepository;
import java.util.Optional;
import org.springframework.stereotype.Service;

/** Knows who can do what. */
@Service
public class AccessService {

    private final PermissionRepository permissions;
    private final FolderTree tree;

    AccessService(PermissionRepository permissions, FolderTree tree) {
        this.permissions = permissions;
        this.tree = tree;
    }

    /** The closest permission counts: the one of the folder, or of the first folder above that has one. */
    public Level level(long personId, Folder folder) {
        Level level = Level.NONE;
        for (Folder current : tree.up(folder)) {
            Optional<Permission> permission =
                    permissions.findByFolderIdAndPersonId(current.getId(), personId);
            if (permission.isPresent()) {
                level = permission.get().getLevel();
            }
        }
        return level;
    }

    public void check(long personId, Folder folder, Level needed) {
        if (level(personId, folder).compareTo(needed) < 0) {
            throw new ConflictException("You cannot do this in " + folder.getName());
        }
    }
}
