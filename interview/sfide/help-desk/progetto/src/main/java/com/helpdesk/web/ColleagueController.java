package com.helpdesk.web;

import com.helpdesk.service.Assignment;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/colleagues/{name}")
class ColleagueController {

    private final Assignment assignment;

    ColleagueController(Assignment assignment) {
        this.assignment = assignment;
    }

    @GetMapping("/requests")
    List<RequestView> requests(@PathVariable String name) {
        return assignment.requestsOf(name).stream().map(RequestView::of).toList();
    }

    @PutMapping("/away")
    void away(@PathVariable String name, @RequestParam boolean value) {
        assignment.setAway(name, value);
    }
}
