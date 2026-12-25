package com.expenses.service;

import com.expenses.dto.ExpenseView;
import com.expenses.dto.NewExpense;
import com.expenses.dto.Transfer;
import com.expenses.dto.TripName;
import com.expenses.dto.TripView;
import com.expenses.dto.TripView.Member;
import com.expenses.error.ConflictException;
import com.expenses.error.NotFoundException;
import com.expenses.model.Expense;
import com.expenses.model.Payment;
import com.expenses.model.Person;
import com.expenses.model.Trip;
import com.expenses.repository.ExpenseRepository;
import com.expenses.repository.PaymentRepository;
import com.expenses.repository.PersonRepository;
import com.expenses.repository.TripRepository;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class TripService {

    private static final Logger log = LoggerFactory.getLogger(TripService.class);

    private final TripRepository trips;
    private final PersonRepository people;
    private final ExpenseRepository expenses;
    private final PaymentRepository payments;
    private final BalanceService balances;
    private final SettlementService settlement;

    public TripService(
            TripRepository trips,
            PersonRepository people,
            ExpenseRepository expenses,
            PaymentRepository payments,
            BalanceService balances,
            SettlementService settlement) {
        this.trips = trips;
        this.people = people;
        this.expenses = expenses;
        this.payments = payments;
        this.balances = balances;
        this.settlement = settlement;
    }

    public List<TripName> all() {
        return trips.findAll().stream().map(trip -> new TripName(trip.getId(), trip.getName())).toList();
    }

    public TripView view(int tripId) {
        Trip trip = find(tripId);
        Map<Integer, String> names =
                people.findAll().stream().collect(Collectors.toMap(Person::getId, Person::getName));
        Map<Integer, Integer> balance = balances.of(trip);

        List<Member> members = trip.getMemberIds().stream()
                .map(id -> new Member(id, names.get(id), balance.get(id)))
                .toList();
        List<ExpenseView> list = expenses.findByTripId(tripId).stream()
                .sorted(newestDayFirst())
                .map(expense -> view(expense, names))
                .toList();
        return new TripView(trip.getId(), trip.getName(), members, list, settlement.settle(balance));
    }

    /** The expenses of the same day stay in the order in which they were written. */
    private Comparator<Expense> newestDayFirst() {
        return Comparator.comparing(Expense::getDay).reversed().thenComparing(Expense::getId);
    }

    private ExpenseView view(Expense expense, Map<Integer, String> names) {
        return new ExpenseView(
                expense.getId(),
                expense.getTitle(),
                expense.getDay(),
                expense.getAmount(),
                names.get(expense.getPayerId()),
                expense.getSharedBy().stream().map(names::get).toList());
    }

    public void addExpense(int tripId, NewExpense request) {
        Trip trip = find(tripId);
        if (request.amount() <= 0 || request.sharedBy().isEmpty()) {
            throw new IllegalArgumentException("An expense needs an amount and at least one person");
        }
        if (!trip.hasMembers(request.sharedBy()) || !trip.hasMembers(List.of(request.payerId()))) {
            throw new ConflictException("Only the people of the trip can share an expense");
        }

        expenses.save(new Expense(
                trip,
                request.title(),
                request.day(),
                request.amount(),
                request.payerId(),
                request.sharedBy()));
        log.info("{}: new expense \"{}\", {} cents", trip.getName(), request.title(), request.amount());
    }

    public void pay(int tripId, Transfer transfer) {
        Trip trip = find(tripId);
        payments.save(new Payment(trip, transfer.fromId(), transfer.toId(), transfer.amount()));
        log.info("{}: {} pays {} cents to {}",
                trip.getName(), transfer.fromId(), transfer.amount(), transfer.toId());
    }

    public void leave(int tripId, int personId) {
        Trip trip = find(tripId);
        Integer balance = balances.of(trip).get(personId);
        if (balance == null) {
            throw new NotFoundException("Person", personId);
        }
        if (balance != 0) {
            throw new ConflictException("You can leave the trip only when you are even");
        }

        trip.removeMember(personId);
        log.info("{}: {} leaves", trip.getName(), personId);
    }

    private Trip find(int tripId) {
        return trips.findById(tripId).orElseThrow(() -> new NotFoundException("Trip", tripId));
    }
}
