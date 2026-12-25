package com.parking.controller;

import com.parking.dto.EntryRequest;
import com.parking.dto.StayView;
import com.parking.service.StayService;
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
@RequestMapping("/api/stays")
class StayController {

    private final StayService stays;

    StayController(StayService stays) {
        this.stays = stays;
    }

    @GetMapping
    List<StayView> inside() {
        return stays.inside();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    StayView enter(@RequestBody EntryRequest request) {
        return stays.enter(request.plate(), request.kind(), request.resident());
    }

    @PostMapping("/{id}/exit")
    StayView leave(@PathVariable Long id) {
        return stays.leave(id);
    }
}
