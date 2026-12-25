package com.league.controller;

import com.league.dto.MatchView;
import com.league.dto.NewMatch;
import com.league.dto.NewResult;
import com.league.dto.Standing;
import com.league.service.MatchService;
import com.league.service.StandingsService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
class MatchController {

    private final MatchService matches;
    private final StandingsService standings;

    MatchController(MatchService matches, StandingsService standings) {
        this.matches = matches;
        this.standings = standings;
    }

    @GetMapping("/standings")
    List<Standing> table() {
        return standings.table();
    }

    @GetMapping("/matches")
    List<MatchView> all() {
        return matches.all();
    }

    @PostMapping("/matches")
    @ResponseStatus(HttpStatus.CREATED)
    MatchView plan(@RequestBody NewMatch request) {
        return matches.plan(request);
    }

    @PutMapping("/matches/{id}/result")
    MatchView setResult(@PathVariable long id, @RequestBody NewResult result) {
        return matches.setResult(id, result);
    }
}
