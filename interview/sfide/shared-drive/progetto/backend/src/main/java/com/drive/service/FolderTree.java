package com.drive.service;

import com.drive.error.NotFoundException;
import com.drive.model.Folder;
import com.drive.repository.FolderRepository;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;

/** Goes up and down between the folders. */
@Component
public class FolderTree {

    private final FolderRepository folders;

    FolderTree(FolderRepository folders) {
        this.folders = folders;
    }

    public Folder find(long folderId) {
        return folders.findById(folderId).orElseThrow(() -> new NotFoundException("Folder", folderId));
    }

    /** The folder that contains everything. */
    public Folder main() {
        return folders.findByParentIsNull().orElseThrow(() -> new NotFoundException("Folder", "main"));
    }

    /** The folder itself, the one that contains it and so on, up to the main one. */
    public List<Folder> up(Folder folder) {
        List<Folder> above = new ArrayList<>();
        for (Folder current = folder; current != null; current = current.getParent()) {
            above.add(current);
        }
        return above;
    }

    /** What is right inside a folder, without the trash. */
    public List<Folder> inside(Folder folder) {
        return folders.findByParentIdAndTrashedFalseOrderByNameAsc(folder.getId());
    }

    /** All the folders in the order of the tree, from the main one down. */
    public List<Folder> all() {
        List<Folder> found = new ArrayList<>();
        addWithContent(main(), found);
        return found;
    }

    /** A folder is in the trash also when one of those that contain it is there. */
    public boolean isInTrash(Folder folder) {
        return up(folder).stream().anyMatch(Folder::isTrashed);
    }

    private void addWithContent(Folder folder, List<Folder> found) {
        found.add(folder);
        inside(folder).forEach(child -> addWithContent(child, found));
    }
}
