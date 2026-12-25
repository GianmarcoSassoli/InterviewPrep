package com.entry.controller;

import com.entry.dto.ProgrammeView;
import com.entry.service.ProgrammeService;
import java.time.LocalDateTime;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
class ProgrammeController {

    private final ProgrammeService programme;

    ProgrammeController(ProgrammeService programme) {
        this.programme = programme;
    }

    @GetMapping("/api/programme")
    ProgrammeView at(@RequestParam LocalDateTime at) {
        return programme.at(at);
    }
}
