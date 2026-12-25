package com.bank;

import static org.assertj.core.api.Assertions.assertThat;

import com.bank.service.CashMachine;
import org.junit.jupiter.api.Test;

class CashMachineTest {

    private final CashMachine machine = new CashMachine();

    @Test
    void theMachineGivesTheLargestNotes() {
        assertThat(machine.notesFor(100)).containsExactly(50, 50);
        assertThat(machine.notesFor(70)).containsExactly(50, 20);
    }

    @Test
    void sometimesSmallerNotesAreTheOnlyWay() {
        assertThat(machine.notesFor(60)).containsExactly(20, 20, 20);
        assertThat(machine.notesFor(110)).containsExactly(50, 20, 20, 20);
    }

    @Test
    void theMachineCannotGiveEveryAmount() {
        assertThat(machine.notesFor(30)).isEmpty();
        assertThat(machine.notesFor(55)).isEmpty();
    }
}
