package com.shelter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.shelter.dto.NewVisit;
import com.shelter.dto.VisitView;
import com.shelter.error.ConflictException;
import com.shelter.model.Pet;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class VisitServiceTest extends ShelterTest {

    @Test
    void theNextVisitComesFirst() {
        Pet luna = dog("Luna");
        visits.book(new NewVisit(luna.getId(), "Marco", TOMORROW.plusDays(3)));
        visits.book(new NewVisit(luna.getId(), "Irene", TOMORROW));

        assertThat(visits.all()).extracting(VisitView::visitor).containsExactly("Irene", "Marco");
    }

    @Test
    void aPetHasOneVisitADay() {
        Pet luna = dog("Luna");
        visits.book(new NewVisit(luna.getId(), "Marco", TOMORROW));

        assertThatThrownBy(() -> visits.book(new NewVisit(luna.getId(), "Irene", TOMORROW)))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void aVisitCannotBeForToday() {
        Pet luna = dog("Luna");

        assertThatThrownBy(() -> visits.book(new NewVisit(luna.getId(), "Marco", LocalDate.now())))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
