package com.rooms.controller;

import com.rooms.dto.NewRequest;
import com.rooms.dto.RequestView;
import com.rooms.service.WaitingService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/requests")
class WaitingController {

    private final WaitingService waiting;

    WaitingController(WaitingService waiting) {
        this.waiting = waiting;
    }

    @GetMapping
    List<RequestView> all() {
        return waiting.all();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    RequestView ask(@RequestBody NewRequest request) {
        return waiting.ask(request);
    }

    @PostMapping("/{id}/raise")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void raise(@PathVariable long id) {
        waiting.raise(id);
    }
}
