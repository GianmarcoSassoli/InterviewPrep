package com.drive.controller;

import com.drive.dto.FileItem;
import com.drive.dto.FolderItem;
import com.drive.dto.FoundFile;
import com.drive.dto.NewFile;
import com.drive.dto.NewVersion;
import com.drive.dto.VersionView;
import com.drive.service.FileService;
import com.drive.service.SearchService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/files")
class FileController {

    private final FileService files;
    private final SearchService search;

    FileController(FileService files, SearchService search) {
        this.files = files;
        this.search = search;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    FileItem upload(@RequestParam long me, @RequestBody NewFile request) {
        return files.upload(me, request);
    }

    @GetMapping("/{id}/versions")
    List<VersionView> versions(@PathVariable long id) {
        return files.versions(id);
    }

    @PostMapping("/{id}/versions")
    FileItem addVersion(@RequestParam long me, @PathVariable long id, @RequestBody NewVersion request) {
        return files.addVersion(me, id, request.bytes());
    }

    @GetMapping("/search")
    List<FoundFile> search(@RequestParam String text) {
        return search.search(text);
    }

    @GetMapping("/common-folder")
    FolderItem commonFolder(@RequestParam long first, @RequestParam long second) {
        return search.commonFolder(first, second);
    }
}
