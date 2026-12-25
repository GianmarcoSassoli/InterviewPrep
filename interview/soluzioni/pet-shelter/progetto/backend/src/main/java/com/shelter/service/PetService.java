package com.shelter.service;

import com.shelter.dto.AdoptedPet;
import com.shelter.dto.PetView;
import com.shelter.error.ConflictException;
import com.shelter.error.NotFoundException;
import com.shelter.model.Pet;
import com.shelter.model.Size;
import com.shelter.model.Species;
import com.shelter.repository.PetRepository;
import com.shelter.repository.VisitRepository;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PetService {

    private final PetRepository pets;
    private final VisitRepository visits;
    private final AgeCalculator calculator;

    PetService(PetRepository pets, VisitRepository visits, AgeCalculator calculator) {
        this.pets = pets;
        this.visits = visits;
        this.calculator = calculator;
    }

    /** The pets that are looking for a home. A null species or size means any. */
    public List<PetView> search(Species species, Size size) {
        return pets.findByAdoptedByIsNullOrderByArrivedOnAscIdAsc().stream()
                .filter(pet -> matches(pet, species, size))
                .map(this::view)
                .toList();
    }

    public List<AdoptedPet> adopted() {
        return pets.findByAdoptedByIsNotNullOrderByNameAsc().stream()
                .map(pet -> new AdoptedPet(pet.getId(), pet.getName(), pet.getAdoptedBy()))
                .toList();
    }

    /** The pet goes to its new home. */
    @Transactional
    public void adopt(long petId, String person) {
        Pet pet = inShelter(petId);
        pet.setAdoptedBy(person.strip());
        visits.deleteByPetId(petId);
    }

    /** A pet that has not been adopted yet. */
    public Pet inShelter(long petId) {
        Pet pet = pets.findById(petId).orElseThrow(() -> new NotFoundException("Pet", petId));
        if (pet.getAdoptedBy() != null) {
            throw new ConflictException(pet.getName() + " already has a home");
        }
        return pet;
    }

    private boolean matches(Pet pet, Species species, Size size) {
        return (species == null || pet.getSpecies() == species) && (size == null || pet.getSize() == size);
    }

    private PetView view(Pet pet) {
        return new PetView(
                pet.getId(),
                pet.getName(),
                pet.getSpecies(),
                pet.getSize(),
                calculator.age(pet.getBirthday(), LocalDate.now()),
                pet.getArrivedOn());
    }
}
