package com.trains.controller;

import com.trains.dto.NewDelay;
import com.trains.service.DelayService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
class DelayController {

    private final DelayService delays;

    DelayController(DelayService delays) {
        this.delays = delays;
    }

    @PostMapping("/api/delays")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void report(@RequestBody NewDelay request) {
        delays.report(request);
    }
}
