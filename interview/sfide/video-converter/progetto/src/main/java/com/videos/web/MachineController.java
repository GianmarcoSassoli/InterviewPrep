package com.videos.web;

import com.videos.service.WorkService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Used by the machines, not by people. */
@RestController
@RequestMapping("/api/machines/{machine}")
class MachineController {

    private final WorkService work;

    MachineController(WorkService work) {
        this.work = work;
    }

    /** The next video, or an empty answer. */
    @PostMapping("/next")
    ResponseEntity<VideoView> next(@PathVariable String machine) {
        return work.next(machine)
                .map(video -> ResponseEntity.ok(VideoView.of(video)))
                .orElseGet(() -> ResponseEntity.noContent().build());
    }

    @PostMapping("/videos/{id}/sign")
    void sign(@PathVariable String machine, @PathVariable long id) {
        work.sign(machine, id);
    }

    @PostMapping("/videos/{id}/done")
    void done(@PathVariable String machine, @PathVariable long id) {
        work.done(machine, id);
    }

    @PostMapping("/videos/{id}/failed")
    void failed(@PathVariable String machine, @PathVariable long id) {
        work.failed(machine, id);
    }
}
