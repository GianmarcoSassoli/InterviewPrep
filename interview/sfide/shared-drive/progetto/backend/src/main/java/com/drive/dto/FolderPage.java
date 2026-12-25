package com.drive.dto;

import com.drive.model.Level;
import java.util.List;

/** A folder and what is inside. The path goes from the main folder to this one. */
public record FolderPage(
        Long id,
        List<FolderItem> path,
        Level level,
        List<FolderItem> folders,
        List<FileItem> files) {
}
