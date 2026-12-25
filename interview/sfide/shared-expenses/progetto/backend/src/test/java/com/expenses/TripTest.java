package com.expenses;

import com.expenses.dto.NewExpense;
import com.expenses.dto.TripView;
import com.expenses.dto.TripView.Member;
import com.expenses.model.Person;
import com.expenses.model.Trip;
import com.expenses.repository.ExpenseRepository;
import com.expenses.repository.PaymentRepository;
import com.expenses.repository.PersonRepository;
import com.expenses.repository.TripRepository;
import com.expenses.service.TripService;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/** Starts the application with four people on a trip and no expenses. */
@SpringBootTest(properties = "expenses.sample-data=false")
abstract class TripTest {

    static final LocalDate FRIDAY = LocalDate.of(2026, 10, 2);

    @Autowired PersonRepository people;
    @Autowired TripRepository trips;
    @Autowired ExpenseRepository expenses;
    @Autowired PaymentRepository payments;
    @Autowired TripService service;

    int marco;
    int ines;
    int ugo;
    int sara;
    int porto;

    @BeforeEach
    void newTrip() {
        payments.deleteAll();
        expenses.deleteAll();
        trips.deleteAll();
        people.deleteAll();
        marco = people.save(new Person("Marco")).getId();
        ines = people.save(new Person("Ines")).getId();
        ugo = people.save(new Person("Ugo")).getId();
        sara = people.save(new Person("Sara")).getId();
        porto = trips.save(new Trip("Porto", List.of(marco, ines, ugo, sara))).getId();
    }

    void spend(String title, LocalDate day, int amount, int payer, Integer... sharedBy) {
        service.addExpense(porto, new NewExpense(title, day, amount, payer, List.of(sharedBy)));
    }

    TripView trip() {
        return service.view(porto);
    }

    int balanceOf(int person) {
        return trip().members().stream()
                .filter(member -> member.id() == person)
                .mapToInt(Member::balance)
                .findFirst()
                .orElseThrow();
    }
}
