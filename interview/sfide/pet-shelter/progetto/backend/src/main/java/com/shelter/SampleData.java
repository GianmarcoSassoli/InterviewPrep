package com.shelter;

import com.shelter.dto.NewVisit;
import com.shelter.model.Pet;
import com.shelter.model.Size;
import com.shelter.model.Species;
import com.shelter.repository.PetRepository;
import com.shelter.service.VisitService;
import java.time.LocalDate;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/** Fills the in-memory database every time the application starts. */
@Component
@ConditionalOnProperty("shelter.sample-data")
class SampleData implements CommandLineRunner {

    private final PetRepository pets;
    private final VisitService visits;

    SampleData(PetRepository pets, VisitService visits) {
        this.pets = pets;
        this.visits = visits;
    }

    @Override
    public void run(String... args) {
        LocalDate today = LocalDate.now();
        Pet luna = pet("Luna", Species.DOG, Size.SMALL, today.minusYears(3).plusMonths(2), 40);
        Pet otto = pet("Otto", Species.DOG, Size.LARGE, today.minusYears(7).minusDays(20), 200);
        pet("Mia", Species.CAT, Size.SMALL, today.minusMonths(5), 12);
        pet("Birba", Species.CAT, Size.MEDIUM, today.minusYears(4).plusDays(9), 95);
        pet("Nuvola", Species.RABBIT, Size.SMALL, today.minusYears(1).minusMonths(3), 30);
        pet("Rocky", Species.DOG, Size.MEDIUM, today.minusMonths(11), 8);
        pet("Pepe", Species.DOG, Size.SMALL, today.minusYears(10).plusMonths(1), 310);

        visits.book(new NewVisit(luna.getId(), "Family Greco", today.plusDays(2)));
        visits.book(new NewVisit(luna.getId(), "Irene", today.plusDays(3)));
        visits.book(new NewVisit(otto.getId(), "Marco", today.plusDays(2)));
    }

    private Pet pet(String name, Species species, Size size, LocalDate birthday, int daysHere) {
        return pets.save(new Pet(name, species, size, birthday, LocalDate.now().minusDays(daysHere)));
    }
}
