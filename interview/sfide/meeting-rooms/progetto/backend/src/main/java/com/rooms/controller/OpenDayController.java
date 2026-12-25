package com.rooms.controller;

import com.rooms.dto.OpenDayView;
import com.rooms.model.Talk;
import com.rooms.repository.TalkRepository;
import com.rooms.service.TalkPlanner;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
class OpenDayController {

    private final TalkRepository talks;
    private final TalkPlanner planner;

    OpenDayController(TalkRepository talks, TalkPlanner planner) {
        this.talks = talks;
        this.planner = planner;
    }

    @GetMapping("/api/open-day")
    OpenDayView openDay() {
        List<Talk> proposed = talks.findAll();
        return new OpenDayView(proposed, planner.choose(proposed));
    }
}
