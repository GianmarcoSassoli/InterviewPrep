package com.drive.service;

import com.drive.dto.FolderItem;
import com.drive.dto.FoundFile;
import com.drive.error.ConflictException;
import com.drive.model.DriveFile;
import com.drive.model.Folder;
import com.drive.repository.DriveFileRepository;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
public class SearchService {

    private final DriveFileRepository files;
    private final FileService fileService;
    private final FolderTree tree;

    SearchService(DriveFileRepository files, FileService fileService, FolderTree tree) {
        this.files = files;
        this.fileService = fileService;
        this.tree = tree;
    }

    /** The files with the text in their name. What is in the trash does not count. */
    public List<FoundFile> search(String text) {
        return files.findByNameContainingIgnoreCaseOrderByNameAsc(text.strip()).stream()
                .filter(file -> !file.getFolder().isTrashed())
                .map(this::view)
                .toList();
    }

    /** The smallest folder with both files inside. To share it is enough to share them. */
    public FolderItem commonFolder(long firstFileId, long secondFileId) {
        Folder first = fileService.find(firstFileId).getFolder();
        Folder second = fileService.find(secondFileId).getFolder();
        Set<Long> aboveFirst = tree.up(first.getParent()).stream().map(Folder::getId).collect(Collectors.toSet());
        return tree.up(second).stream()
                .filter(folder -> aboveFirst.contains(folder.getId()))
                .findFirst()
                .map(folder -> new FolderItem(folder.getId(), folder.getName(), 0))
                .orElseThrow(() -> new ConflictException("These files have nothing in common"));
    }

    private FoundFile view(DriveFile file) {
        Folder folder = file.getFolder();
        return new FoundFile(file.getId(), file.getName(), folder.getId(), folder.getName());
    }
}
