package com.entry.controller;

import com.entry.dto.GuestsView;
import com.entry.dto.NewGuests;
import com.entry.service.GuestService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
class GuestController {

    private final GuestService guests;

    GuestController(GuestService guests) {
        this.guests = guests;
    }

    @PostMapping("/api/guests")
    GuestsView add(@RequestBody NewGuests request) {
        return guests.add(request);
    }
}
