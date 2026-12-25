package com.drive.service;

import com.drive.dto.FolderItem;
import com.drive.dto.FolderPage;
import com.drive.dto.NewFolder;
import com.drive.error.ConflictException;
import com.drive.model.Folder;
import com.drive.model.Level;
import com.drive.repository.FolderRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FolderService {

    private final FolderRepository folders;
    private final FolderTree tree;
    private final AccessService access;
    private final SpaceService space;
    private final FileService files;

    FolderService(
            FolderRepository folders,
            FolderTree tree,
            AccessService access,
            SpaceService space,
            FileService files) {
        this.folders = folders;
        this.tree = tree;
        this.access = access;
        this.space = space;
        this.files = files;
    }

    public FolderPage open(long personId, Long folderId) {
        Folder folder = folderId == null ? tree.main() : tree.find(folderId);
        access.check(personId, folder, Level.VIEWER);
        List<FolderItem> path = tree.up(folder).reversed().stream().map(this::item).toList();
        List<FolderItem> inside = tree.inside(folder).stream()
                .filter(child -> access.level(personId, child) != Level.NONE)
                .map(this::item)
                .toList();
        return new FolderPage(
                folder.getId(), path, access.level(personId, folder), inside, files.in(folder));
    }

    /** All the folders, to choose where to move something. */
    public List<FolderItem> all() {
        return tree.all().stream().map(this::item).toList();
    }

    public List<FolderItem> trash() {
        return folders.findByTrashedTrueOrderByNameAsc().stream().map(this::item).toList();
    }

    public FolderItem create(long personId, NewFolder request) {
        Folder parent = tree.find(request.parentId());
        access.check(personId, parent, Level.EDITOR);
        String name = request.name().strip();
        if (name.isEmpty()) {
            throw new IllegalArgumentException("A folder needs a name");
        }
        if (folders.existsByParentIdAndNameIgnoreCase(parent.getId(), name)) {
            throw new ConflictException("There is already a folder with this name");
        }
        return item(folders.save(new Folder(name, parent)));
    }

    /** Moves a folder into another one, with everything inside. */
    @Transactional
    public void move(long personId, long folderId, long parentId) {
        Folder folder = tree.find(folderId);
        Folder parent = tree.find(parentId);
        access.check(personId, folder, Level.EDITOR);
        access.check(personId, parent, Level.EDITOR);
        if (parent.getId().equals(folder.getId())) {
            throw new ConflictException("A folder cannot go inside itself");
        }
        folder.setParent(parent);
    }

    @Transactional
    public void moveToTrash(long personId, long folderId) {
        Folder folder = tree.find(folderId);
        access.check(personId, folder, Level.EDITOR);
        if (folder.getParent() == null) {
            throw new ConflictException("The main folder stays where it is");
        }
        folder.setTrashed(true);
    }

    @Transactional
    public void restore(long personId, long folderId) {
        Folder folder = tree.find(folderId);
        access.check(personId, folder, Level.EDITOR);
        folder.setTrashed(false);
    }

    private FolderItem item(Folder folder) {
        return new FolderItem(folder.getId(), folder.getName(), space.sizeOf(folder));
    }
}
