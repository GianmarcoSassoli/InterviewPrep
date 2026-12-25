package com.bank.service;

import com.bank.dto.NewPayment;
import com.bank.error.ConflictException;
import com.bank.model.Account;
import com.bank.model.Movement;
import com.bank.repository.MovementRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PaymentService {

    private final AccountService accounts;
    private final MovementRepository movements;
    private final CashMachine cashMachine;

    PaymentService(AccountService accounts, MovementRepository movements, CashMachine cashMachine) {
        this.accounts = accounts;
        this.movements = movements;
        this.cashMachine = cashMachine;
    }

    /** Pays somebody today. */
    @Transactional
    public void pay(long accountId, NewPayment request) {
        if (request.amount().signum() <= 0) {
            throw new IllegalArgumentException("Write how much you want to pay");
        }
        takeOut(accountId, request.recipient().strip(), request.amount());
    }

    /** Takes some cash. The answer has the notes that come out of the machine. */
    @Transactional
    public List<Integer> withdraw(long accountId, int amount) {
        List<Integer> notes = cashMachine.notesFor(amount);
        if (notes.isEmpty()) {
            throw new ConflictException("The machine cannot give this amount");
        }
        takeOut(accountId, "Cash machine", BigDecimal.valueOf(amount));
        return notes;
    }

    private void takeOut(long accountId, String description, BigDecimal amount) {
        Account account = accounts.find(accountId);
        if (accounts.balance(accountId).compareTo(amount) < 0) {
            throw new ConflictException("There is not enough money on the account");
        }
        if (accounts.spentThisMonth(accountId).add(amount).compareTo(account.getMonthlyLimit()) > 0) {
            throw new ConflictException("This is over the limit of the month");
        }
        movements.save(new Movement(account, LocalDate.now(), description, amount.negate()));
    }
}
