package com.matchmaking.web;

import com.matchmaking.dto.MatchView;
import com.matchmaking.service.ResultService;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/matches/{id}")
class MatchController {

    private final ResultService results;

    MatchController(ResultService results) {
        this.results = results;
    }

    @PostMapping("/result")
    MatchView result(@PathVariable long id, @RequestParam long winner) {
        return results.report(id, winner);
    }

    @PostMapping("/leave")
    MatchView leave(@PathVariable long id, @RequestParam long player) {
        return results.leave(id, player);
    }
}
