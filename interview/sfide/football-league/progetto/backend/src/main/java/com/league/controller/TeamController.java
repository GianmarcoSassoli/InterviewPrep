package com.league.controller;

import com.league.dto.TeamPage;
import com.league.dto.TeamView;
import com.league.service.TeamService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/teams")
class TeamController {

    private final TeamService teams;

    TeamController(TeamService teams) {
        this.teams = teams;
    }

    @GetMapping
    List<TeamView> all() {
        return teams.all();
    }

    @GetMapping("/{id}")
    TeamPage page(@PathVariable long id) {
        return teams.page(id);
    }
}
