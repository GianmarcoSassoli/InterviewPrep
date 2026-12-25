package com.drive.service;

import com.drive.dto.SpaceView;
import com.drive.error.ConflictException;
import com.drive.model.DriveFile;
import com.drive.model.FileVersion;
import com.drive.model.Folder;
import com.drive.repository.DriveFileRepository;
import com.drive.repository.FileVersionRepository;
import org.springframework.stereotype.Service;

/** Counts how much space the files take. All the versions of a file count. */
@Service
public class SpaceService {

    private static final long GIGABYTE = 1024L * 1024 * 1024;
    private static final long TOTAL = 10 * GIGABYTE;

    private final FileVersionRepository versions;
    private final DriveFileRepository files;
    private final FolderTree tree;

    SpaceService(FileVersionRepository versions, DriveFileRepository files, FolderTree tree) {
        this.versions = versions;
        this.files = files;
        this.tree = tree;
    }

    public SpaceView space() {
        return new SpaceView(used(), TOTAL);
    }

    public void checkRoomFor(long bytes) {
        if (used() + bytes > TOTAL) {
            throw new ConflictException("The drive is full");
        }
    }

    /** A folder is as large as its files and the folders inside. */
    public long sizeOf(Folder folder) {
        long bytes = 0;
        for (DriveFile file : files.findByFolderIdOrderByNameAsc(folder.getId())) {
            bytes += sizeOf(file);
        }
        for (Folder child : tree.inside(folder)) {
            bytes += sizeOf(child);
        }
        return bytes;
    }

    public long sizeOf(DriveFile file) {
        return versions.findByFileIdOrderByNumberAsc(file.getId()).stream()
                .mapToLong(FileVersion::getBytes)
                .sum();
    }

    private long used() {
        long used = 0;
        for (FileVersion version : versions.findAll()) {
            used += version.getBytes();
        }
        return used;
    }
}
