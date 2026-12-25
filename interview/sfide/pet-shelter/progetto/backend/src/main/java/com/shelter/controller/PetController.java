package com.shelter.controller;

import com.shelter.dto.AdoptedPet;
import com.shelter.dto.NewAdoption;
import com.shelter.dto.PetView;
import com.shelter.model.Size;
import com.shelter.model.Species;
import com.shelter.service.PetService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/pets")
class PetController {

    private final PetService pets;

    PetController(PetService pets) {
        this.pets = pets;
    }

    @GetMapping
    List<PetView> search(
            @RequestParam(required = false) Species species, @RequestParam(required = false) Size size) {
        return pets.search(species, size);
    }

    @GetMapping("/adopted")
    List<AdoptedPet> adopted() {
        return pets.adopted();
    }

    @PostMapping("/{id}/adoption")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void adopt(@PathVariable long id, @RequestBody NewAdoption request) {
        pets.adopt(id, request.person());
    }
}
