package com.repairs.controller;

import com.repairs.dto.BoardView;
import com.repairs.dto.JobView;
import com.repairs.dto.NewJob;
import com.repairs.service.JobService;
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
@RequestMapping("/api/jobs")
class JobController {

    private final JobService jobs;

    JobController(JobService jobs) {
        this.jobs = jobs;
    }

    @GetMapping
    BoardView board() {
        return jobs.board();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    JobView receive(@RequestBody NewJob request) {
        return jobs.receive(request);
    }

    @PostMapping("/{id}/start")
    JobView start(@PathVariable Long id) {
        return jobs.start(id);
    }

    @PostMapping("/{id}/repaired")
    JobView repaired(@PathVariable Long id) {
        return jobs.repaired(id);
    }

    @PostMapping("/{id}/checks/{position}")
    JobView check(@PathVariable Long id, @PathVariable int position, @RequestParam boolean passed) {
        return jobs.check(id, position, passed);
    }

    @PostMapping("/{id}/cancel")
    JobView cancel(@PathVariable Long id) {
        return jobs.cancel(id);
    }
}
