package com.jobs.controller;

import com.jobs.dto.ApplicationView;
import com.jobs.service.ApplicationService;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/applications/{id}")
class ApplicationController {

    private final ApplicationService applications;

    ApplicationController(ApplicationService applications) {
        this.applications = applications;
    }

    @PostMapping("/next-stage")
    ApplicationView moveOn(@PathVariable long id) {
        return applications.moveOn(id);
    }

    @PostMapping("/rejection")
    ApplicationView reject(@PathVariable long id) {
        return applications.reject(id);
    }
}
