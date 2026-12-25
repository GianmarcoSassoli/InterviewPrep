package com.drive.service;

import com.drive.dto.FileItem;
import com.drive.dto.NewFile;
import com.drive.dto.VersionView;
import com.drive.error.NotFoundException;
import com.drive.model.DriveFile;
import com.drive.model.FileVersion;
import com.drive.model.Folder;
import com.drive.model.Level;
import com.drive.repository.DriveFileRepository;
import com.drive.repository.FileVersionRepository;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FileService {

    /** Older versions are deleted. */
    private static final int VERSIONS_TO_KEEP = 5;

    private final DriveFileRepository files;
    private final FileVersionRepository versions;
    private final FolderTree tree;
    private final AccessService access;
    private final SpaceService space;
    private final FileNames names;

    FileService(
            DriveFileRepository files,
            FileVersionRepository versions,
            FolderTree tree,
            AccessService access,
            SpaceService space,
            FileNames names) {
        this.files = files;
        this.versions = versions;
        this.tree = tree;
        this.access = access;
        this.space = space;
        this.names = names;
    }

    /** The files right inside a folder. */
    public List<FileItem> in(Folder folder) {
        return files.findByFolderIdOrderByNameAsc(folder.getId()).stream().map(this::item).toList();
    }

    @Transactional
    public FileItem upload(long personId, NewFile request) {
        Folder folder = tree.find(request.folderId());
        access.check(personId, folder, Level.EDITOR);
        space.checkRoomFor(request.bytes());
        Set<String> taken = files.findByFolderIdOrderByNameAsc(folder.getId()).stream()
                .map(DriveFile::getName)
                .collect(Collectors.toSet());
        DriveFile file = files.save(new DriveFile(names.free(request.name().strip(), taken), folder));
        versions.save(new FileVersion(file, 1, request.bytes()));
        return item(file);
    }

    /** Saves the file again. The older versions stay, but not all of them. */
    @Transactional
    public FileItem addVersion(long personId, long fileId, long bytes) {
        DriveFile file = find(fileId);
        access.check(personId, file.getFolder(), Level.EDITOR);
        space.checkRoomFor(bytes);
        List<FileVersion> old = versions.findByFileIdOrderByNumberAsc(fileId);
        versions.save(new FileVersion(file, old.getLast().getNumber() + 1, bytes));
        if (old.size() == VERSIONS_TO_KEEP) {
            versions.delete(old.getFirst());
        }
        return item(file);
    }

    /** The newest version first. */
    public List<VersionView> versions(long fileId) {
        find(fileId);
        return versions.findByFileIdOrderByNumberAsc(fileId).reversed().stream()
                .map(version -> new VersionView(version.getNumber(), version.getBytes()))
                .toList();
    }

    public DriveFile find(long fileId) {
        return files.findById(fileId).orElseThrow(() -> new NotFoundException("File", fileId));
    }

    private FileItem item(DriveFile file) {
        FileVersion latest = versions.findByFileIdOrderByNumberAsc(file.getId()).getLast();
        return new FileItem(file.getId(), file.getName(), latest.getNumber(), latest.getBytes());
    }
}
