package com.expenses.service;

import com.expenses.model.Expense;
import com.expenses.model.Payment;
import com.expenses.model.Trip;
import com.expenses.repository.ExpenseRepository;
import com.expenses.repository.PaymentRepository;
import java.util.HashMap;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class BalanceService {

    private final ExpenseRepository expenses;
    private final PaymentRepository payments;
    private final SplitService splitter;

    public BalanceService(ExpenseRepository expenses, PaymentRepository payments, SplitService splitter) {
        this.expenses = expenses;
        this.payments = payments;
        this.splitter = splitter;
    }

    /** What every member has paid for the others, minus what the others have paid for them. */
    public Map<Integer, Integer> of(Trip trip) {
        Map<Integer, Integer> balances = new HashMap<>();
        trip.getMemberIds().forEach(member -> balances.put(member, 0));

        for (Expense expense : expenses.findByTripId(trip.getId())) {
            balances.merge(expense.getPayerId(), expense.getAmount(), Integer::sum);
            splitter.split(expense.getAmount(), expense.getSharedBy())
                    .forEach((person, share) -> balances.merge(person, -share, Integer::sum));
        }
        for (Payment payment : payments.findByTripId(trip.getId())) {
            balances.merge(payment.getFromId(), payment.getAmount(), Integer::sum);
            balances.merge(payment.getToId(), -payment.getAmount(), Integer::sum);
        }
        return balances;
    }
}
