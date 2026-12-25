package com.drive.controller;

import com.drive.dto.PersonView;
import com.drive.dto.SpaceView;
import com.drive.repository.PersonRepository;
import com.drive.service.SpaceService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
class DriveController {

    private final PersonRepository people;
    private final SpaceService space;

    DriveController(PersonRepository people, SpaceService space) {
        this.people = people;
        this.space = space;
    }

    @GetMapping("/people")
    List<PersonView> people() {
        return people.findAllByOrderByNameAsc().stream()
                .map(person -> new PersonView(person.getId(), person.getName()))
                .toList();
    }

    @GetMapping("/space")
    SpaceView space() {
        return space.space();
    }
}
