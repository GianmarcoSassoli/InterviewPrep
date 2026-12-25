package com.entry;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.entry.dto.EntryView;
import com.entry.dto.NewEntry;
import com.entry.error.ConflictException;
import org.junit.jupiter.api.Test;

class EntryServiceTest extends EntryTest {

    @Test
    void aTicketLetsItsHolderIn() {
        ticket("JZ-A1", "Ada");

        assertThat(enter("JZ-A1").holder()).isEqualTo("Ada");
        assertThat(service.hall().inside()).isEqualTo(1);
    }

    @Test
    void theCodeCanBeTypedInAnyWay() {
        ticket("JZ-A1", "Ada");

        assertThat(enter(" jz-a1 ").holder()).isEqualTo("Ada");
    }

    @Test
    void aTicketWorksOnlyOnce() {
        ticket("JZ-A1", "Ada");
        enter("JZ-A1");

        assertThatThrownBy(() -> enter("JZ-A1")).isInstanceOf(ConflictException.class);
    }

    @Test
    void aTicketWorksOnlyOnceHoweverItIsTyped() {
        ticket("JZ-A1", "Ada");
        enter("JZ-A1");

        assertThatThrownBy(() -> enter("jz-a1")).isInstanceOf(ConflictException.class);
        assertThat(service.hall().inside()).isEqualTo(1);
    }

    @Test
    void aTicketIsForOneDay() {
        ticket("JZ-A1", "Ada");
        NewEntry saturday = new NewEntry("JZ-A1", FRIDAY.plusDays(1).atTime(21, 0));

        assertThatThrownBy(() -> service.enter(saturday)).isInstanceOf(ConflictException.class);
    }

    @Test
    void theNightBelongsToTheDayBefore() {
        ticket("JZ-A1", "Ada");

        EntryView entry = service.enter(new NewEntry("JZ-A1", FRIDAY.plusDays(1).atTime(0, 30)));

        assertThat(entry.holder()).isEqualTo("Ada");
    }

    @Test
    void nobodyComesInWhenTheHallIsFull() {
        ticket("JZ-A1", "Ada");
        ticket("JZ-B2", "Bruno");
        ticket("JZ-C3", "Carla");
        enter("JZ-A1");
        enter("JZ-B2");

        assertThatThrownBy(() -> enter("JZ-C3")).isInstanceOf(ConflictException.class);
    }

    @Test
    void whoLeavesMakesRoomForSomebodyElse() {
        ticket("JZ-A1", "Ada");
        ticket("JZ-B2", "Bruno");
        ticket("JZ-C3", "Carla");
        EntryView ada = enter("JZ-A1");
        enter("JZ-B2");

        service.leave(ada.id(), FRIDAY.atTime(22, 0));

        assertThat(enter("JZ-C3").holder()).isEqualTo("Carla");
    }
}
