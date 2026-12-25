package com.drive.controller;

import com.drive.dto.FolderItem;
import com.drive.dto.FolderPage;
import com.drive.dto.MoveFolder;
import com.drive.dto.NewFolder;
import com.drive.service.FolderService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** 'me' is the id of the person who is using the application. */
@RestController
@RequestMapping("/api/folders")
class FolderController {

    private final FolderService folders;

    FolderController(FolderService folders) {
        this.folders = folders;
    }

    @GetMapping
    List<FolderItem> all() {
        return folders.all();
    }

    @GetMapping("/open")
    FolderPage open(@RequestParam long me, @RequestParam(required = false) Long folder) {
        return folders.open(me, folder);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    FolderItem create(@RequestParam long me, @RequestBody NewFolder request) {
        return folders.create(me, request);
    }

    @PutMapping("/{id}/parent")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void move(@RequestParam long me, @PathVariable long id, @RequestBody MoveFolder request) {
        folders.move(me, id, request.parentId());
    }

    @GetMapping("/trash")
    List<FolderItem> trash() {
        return folders.trash();
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void moveToTrash(@RequestParam long me, @PathVariable long id) {
        folders.moveToTrash(me, id);
    }

    @PostMapping("/{id}/restore")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void restore(@RequestParam long me, @PathVariable long id) {
        folders.restore(me, id);
    }
}
