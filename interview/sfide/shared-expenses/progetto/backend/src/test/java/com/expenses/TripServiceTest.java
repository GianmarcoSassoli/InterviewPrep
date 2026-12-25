package com.expenses;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.expenses.dto.ExpenseView;
import com.expenses.dto.Transfer;
import com.expenses.dto.TripView.Member;
import com.expenses.error.ConflictException;
import com.expenses.model.Person;
import org.junit.jupiter.api.Test;

class TripServiceTest extends TripTest {

    @Test
    void thePayerGetsBackTheSharesOfTheOthers() {
        spend("Dinner", FRIDAY, 9000, marco, marco, ines, sara);

        assertThat(balanceOf(marco)).isEqualTo(6000);
        assertThat(balanceOf(ines)).isEqualTo(-3000);
        assertThat(balanceOf(ugo)).isZero();
    }

    @Test
    void thePayerCanBeOutOfTheExpense() {
        spend("Tickets", FRIDAY, 5000, marco, ines, sara);

        assertThat(balanceOf(marco)).isEqualTo(5000);
        assertThat(balanceOf(sara)).isEqualTo(-2500);
    }

    @Test
    void aPaymentClosesADebt() {
        spend("Tickets", FRIDAY, 5000, marco, ines, sara);

        service.pay(porto, new Transfer(ines, marco, 2500));

        assertThat(balanceOf(ines)).isZero();
        assertThat(trip().transfers()).containsExactly(new Transfer(sara, marco, 2500));
    }

    @Test
    void theNewestDayComesFirst() {
        spend("Lunch", FRIDAY, 4000, marco, marco, ines);
        spend("Museum", FRIDAY, 2000, marco, marco, ines);
        spend("Breakfast", FRIDAY.plusDays(1), 1000, marco, marco, ines);

        assertThat(trip().expenses())
                .extracting(ExpenseView::title)
                .containsExactly("Breakfast", "Lunch", "Museum");
    }

    @Test
    void whoLeavesIsNoLongerInTheTrip() {
        service.leave(porto, ugo);

        assertThat(trip().members()).extracting(Member::name).containsExactly("Marco", "Ines", "Sara");
    }

    @Test
    void whoOwesMoneyCannotLeave() {
        spend("Tickets", FRIDAY, 5000, marco, ines, sara);

        assertThatThrownBy(() -> service.leave(porto, sara)).isInstanceOf(ConflictException.class);
    }

    @Test
    void whoHasToGetMoneyBackCannotLeave() {
        spend("Tickets", FRIDAY, 5000, marco, ines, sara);

        assertThatThrownBy(() -> service.leave(porto, marco)).isInstanceOf(ConflictException.class);
    }

    @Test
    void onlyThePeopleOfTheTripShareAnExpense() {
        int stranger = people.save(new Person("Tom")).getId();

        assertThatThrownBy(() -> spend("Dinner", FRIDAY, 9000, marco, marco, stranger))
                .isInstanceOf(ConflictException.class);
    }
}
