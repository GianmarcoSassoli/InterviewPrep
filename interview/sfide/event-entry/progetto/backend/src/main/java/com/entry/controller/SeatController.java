package com.entry.controller;

import com.entry.dto.NewGroup;
import com.entry.dto.SeatView;
import com.entry.service.SeatService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/seats")
class SeatController {

    private final SeatService seats;

    SeatController(SeatService seats) {
        this.seats = seats;
    }

    @GetMapping
    List<SeatView> all() {
        return seats.all();
    }

    @PostMapping
    List<SeatView> seat(@RequestBody NewGroup group) {
        return seats.seat(group);
    }
}
