package com.shelter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.shelter.dto.AdoptedPet;
import com.shelter.dto.NewVisit;
import com.shelter.dto.PetView;
import com.shelter.dto.VisitView;
import com.shelter.error.ConflictException;
import com.shelter.model.Pet;
import com.shelter.model.Size;
import com.shelter.model.Species;
import org.junit.jupiter.api.Test;

class PetServiceTest extends ShelterTest {

    @Test
    void whoHasWaitedTheLongestComesFirst() {
        pet("Rocky", Species.DOG, Size.MEDIUM, 5);
        pet("Otto", Species.DOG, Size.LARGE, 200);

        assertThat(pets.search(null, null)).extracting(PetView::name).containsExactly("Otto", "Rocky");
    }

    @Test
    void theSearchCanBeForASpecies() {
        pet("Rocky", Species.DOG, Size.MEDIUM, 5);
        pet("Mia", Species.CAT, Size.SMALL, 12);

        assertThat(pets.search(Species.CAT, null)).extracting(PetView::name).containsExactly("Mia");
    }

    @Test
    void theSearchCanBeForASpeciesAndASize() {
        pet("Rocky", Species.DOG, Size.MEDIUM, 5);
        pet("Mia", Species.CAT, Size.SMALL, 12);
        pet("Luna", Species.DOG, Size.SMALL, 40);

        assertThat(pets.search(Species.DOG, Size.SMALL)).extracting(PetView::name).containsExactly("Luna");
    }

    @Test
    void anAdoptedPetIsNoLongerInTheShelter() {
        Pet luna = dog("Luna");

        pets.adopt(luna.getId(), "Irene");

        assertThat(pets.search(null, null)).isEmpty();
        assertThat(pets.adopted()).extracting(AdoptedPet::adoptedBy).containsExactly("Irene");
    }

    @Test
    void aPetHasOnlyOneHome() {
        Pet luna = dog("Luna");
        pets.adopt(luna.getId(), "Irene");

        assertThatThrownBy(() -> pets.adopt(luna.getId(), "Marco")).isInstanceOf(ConflictException.class);
    }

    @Test
    void theVisitsOfAnAdoptedPetAreCancelled() {
        Pet luna = dog("Luna");
        visits.book(new NewVisit(luna.getId(), "Marco", TOMORROW));
        visits.book(new NewVisit(dog("Otto").getId(), "Sara", TOMORROW));

        pets.adopt(luna.getId(), "Irene");

        assertThat(visits.all()).extracting(VisitView::visitor).containsExactly("Sara");
    }
}
