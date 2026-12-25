package com.trains;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.trains.error.ConflictException;
import org.junit.jupiter.api.Test;

class SeatsTest extends TrainsTest {

    @Test
    void everyTicketTakesASeat() {
        buy("Eastham", "Northport");

        assertThat(freeSeats("Eastham", "Northport")).isEqualTo(1);
    }

    @Test
    void aFullTrainTakesNobodyElse() {
        buy("Eastham", "Northport");
        buy("Eastham", "Northport");

        assertThatThrownBy(() -> buy("Southgate", "Oakfield")).isInstanceOf(ConflictException.class);
    }

    @Test
    void aSeatIsFreeAgainWhenSomebodyGetsOff() {
        buy("Eastham", "Southgate");
        buy("Eastham", "Southgate");

        assertThat(freeSeats("Southgate", "Northport")).isEqualTo(2);
    }

    @Test
    void theSameSeatCanBeSoldTwice() {
        buy("Eastham", "Southgate");
        buy("Southgate", "Oakfield");

        assertThat(freeSeats("Eastham", "Northport")).isEqualTo(1);
    }

    @Test
    void aTicketCanBeGivenBack() {
        tickets.giveBack(buy("Eastham", "Northport").id());

        assertThat(freeSeats("Eastham", "Northport")).isEqualTo(2);
    }
}
