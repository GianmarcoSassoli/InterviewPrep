package com.shelter.repository;

import com.shelter.model.Pet;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PetRepository extends JpaRepository<Pet, Long> {

    /** Those who are still in the shelter. Who has waited the longest comes first. */
    List<Pet> findByAdoptedByIsNullOrderByArrivedOnAscIdAsc();

    List<Pet> findByAdoptedByIsNotNullOrderByNameAsc();
}
