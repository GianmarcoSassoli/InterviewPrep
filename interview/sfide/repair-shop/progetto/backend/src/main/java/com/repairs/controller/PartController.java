package com.repairs.controller;

import com.repairs.model.Part;
import com.repairs.repository.PartRepository;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
class PartController {

    private final PartRepository parts;

    PartController(PartRepository parts) {
        this.parts = parts;
    }

    @GetMapping("/api/parts")
    List<Part> shelf() {
        return parts.findAllByOrderByNameAsc();
    }
}
