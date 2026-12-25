package com.trains;

import static org.assertj.core.api.Assertions.assertThat;

import com.trains.dto.DirectTrain;
import com.trains.model.Stop;
import org.junit.jupiter.api.Test;

class DirectTrainsTest extends TrainsTest {

    @Test
    void theTrainsAreInOrderOfTime() {
        train("Early Star", Stop.of("Eastham", "7:00", "7:00"), Stop.of("Southgate", "8:00", "8:00"));

        assertThat(trips.direct("Eastham", "Southgate", MONDAY))
                .extracting(DirectTrain::train)
                .containsExactly("Early Star", "Night Star");
    }

    @Test
    void aTrainGoesOnlyInOneDirection() {
        assertThat(trips.direct("Southgate", "Eastham", MONDAY)).isEmpty();
    }

    @Test
    void aTrainStartsOnlyOnItsDays() {
        assertThat(trips.direct("Eastham", "Southgate", MONDAY.plusDays(1))).isEmpty();
    }

    @Test
    void inTheNightTheTrainOfTheDayBeforeIsStillGoing() {
        assertThat(trips.direct("Oakfield", "Northport", MONDAY.plusDays(1)))
                .extracting(DirectTrain::departure)
                .containsExactly(MONDAY.plusDays(1).atTime(0, 45));
    }
}
