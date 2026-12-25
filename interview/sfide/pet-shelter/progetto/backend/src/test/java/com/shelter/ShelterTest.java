package com.shelter;

import com.shelter.model.Pet;
import com.shelter.model.Size;
import com.shelter.model.Species;
import com.shelter.repository.PetRepository;
import com.shelter.repository.VisitRepository;
import com.shelter.service.PetService;
import com.shelter.service.VisitService;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/** Starts the application with an empty shelter. */
@SpringBootTest(properties = "shelter.sample-data=false")
abstract class ShelterTest {

    static final LocalDate TOMORROW = LocalDate.now().plusDays(1);

    @Autowired PetRepository petRepository;
    @Autowired VisitRepository visitRepository;
    @Autowired PetService pets;
    @Autowired VisitService visits;

    @BeforeEach
    void emptyShelter() {
        visitRepository.deleteAll();
        petRepository.deleteAll();
    }

    /** A pet of two years that arrived some days ago. */
    Pet pet(String name, Species species, Size size, int daysHere) {
        LocalDate today = LocalDate.now();
        return petRepository.save(new Pet(name, species, size, today.minusYears(2), today.minusDays(daysHere)));
    }

    Pet dog(String name) {
        return pet(name, Species.DOG, Size.SMALL, 10);
    }
}
