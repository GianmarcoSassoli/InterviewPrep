package com.parking.controller;

import com.parking.dto.SpotView;
import com.parking.service.SpotService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
class SpotController {

    private final SpotService spots;

    SpotController(SpotService spots) {
        this.spots = spots;
    }

    @GetMapping("/api/spots")
    List<SpotView> map() {
        return spots.map();
    }
}
