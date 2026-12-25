package com.shelter.service;

import com.shelter.dto.NewVisit;
import com.shelter.dto.VisitView;
import com.shelter.error.ConflictException;
import com.shelter.model.Pet;
import com.shelter.model.Visit;
import com.shelter.repository.VisitRepository;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class VisitService {

    private final VisitRepository visits;
    private final PetService pets;

    VisitService(VisitRepository visits, PetService pets) {
        this.visits = visits;
        this.pets = pets;
    }

    public List<VisitView> all() {
        return visits.findAllByOrderByDayAscIdAsc().stream().map(this::view).toList();
    }

    public VisitView book(NewVisit request) {
        if (!request.day().isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Choose a day from tomorrow on");
        }
        Pet pet = pets.inShelter(request.petId());
        if (visits.existsByPetIdAndDay(pet.getId(), request.day())) {
            throw new ConflictException(pet.getName() + " already has a visit on that day");
        }
        return view(visits.save(new Visit(pet, request.visitor().strip(), request.day())));
    }

    public void cancel(long visitId) {
        visits.deleteById(visitId);
    }

    private VisitView view(Visit visit) {
        return new VisitView(visit.getId(), visit.getPet().getName(), visit.getVisitor(), visit.getDay());
    }
}
