package com.entry.controller;

import com.entry.dto.EntryView;
import com.entry.dto.HallView;
import com.entry.dto.NewEntry;
import com.entry.service.EntryService;
import java.time.LocalDateTime;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
class EntryController {

    private final EntryService entries;

    EntryController(EntryService entries) {
        this.entries = entries;
    }

    @GetMapping("/hall")
    HallView hall() {
        return entries.hall();
    }

    @PostMapping("/entries")
    @ResponseStatus(HttpStatus.CREATED)
    EntryView enter(@RequestBody NewEntry request) {
        return entries.enter(request);
    }

    @PostMapping("/entries/{id}/exit")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void leave(@PathVariable long id) {
        entries.leave(id, LocalDateTime.now());
    }
}
