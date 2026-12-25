package com.expenses;

import com.expenses.model.Expense;
import com.expenses.model.Payment;
import com.expenses.model.Person;
import com.expenses.model.Trip;
import com.expenses.repository.ExpenseRepository;
import com.expenses.repository.PaymentRepository;
import com.expenses.repository.PersonRepository;
import com.expenses.repository.TripRepository;
import java.time.LocalDate;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/** Fills the in-memory database every time the application starts. */
@Component
@ConditionalOnProperty("expenses.sample-data")
class SampleData implements CommandLineRunner {

    private final PersonRepository people;
    private final TripRepository trips;
    private final ExpenseRepository expenses;
    private final PaymentRepository payments;

    SampleData(
            PersonRepository people,
            TripRepository trips,
            ExpenseRepository expenses,
            PaymentRepository payments) {
        this.people = people;
        this.trips = trips;
        this.expenses = expenses;
        this.payments = payments;
    }

    @Override
    public void run(String... args) {
        int marco = person("Marco");
        int ines = person("Ines");
        int ugo = person("Ugo");
        int sara = person("Sara");
        int tom = person("Tom");

        Trip porto = trips.save(new Trip("Porto", List.of(marco, ines, ugo, sara, tom)));
        expense(porto, 6, "Flat for the weekend", 36000, marco, marco, ines, sara, tom);
        expense(porto, 6, "Dinner by the river", 12000, marco, marco, ines, ugo, sara, tom);
        expense(porto, 5, "Boat tour", 9000, ines, marco, ines, sara);
        expense(porto, 5, "Museum", 2000, tom, ines, sara, tom);
        expense(porto, 4, "Taxi to the airport", 3100, sara, marco, ines, sara, tom);
        payments.save(new Payment(porto, ugo, marco, 2400));

        Trip mountains = trips.save(new Trip("Mountains", List.of(ines, tom, ugo)));
        expense(mountains, 1, "Cabin", 21000, tom, ines, tom, ugo);
        expense(mountains, 1, "Groceries", 4650, ines, ines, tom, ugo);
    }

    private int person(String name) {
        return people.save(new Person(name)).getId();
    }

    private void expense(Trip trip, int daysAgo, String title, int amount, int payer, Integer... sharedBy) {
        LocalDate day = LocalDate.now().minusDays(daysAgo);
        expenses.save(new Expense(trip, title, day, amount, payer, List.of(sharedBy)));
    }
}
