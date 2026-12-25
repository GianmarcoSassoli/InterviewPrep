package com.bank.service;

import com.bank.dto.AccountView;
import com.bank.dto.DoublePayment;
import com.bank.dto.MovementView;
import com.bank.error.NotFoundException;
import com.bank.model.Account;
import com.bank.model.Movement;
import com.bank.repository.AccountRepository;
import com.bank.repository.MovementRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Month;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class AccountService {

    private final AccountRepository accounts;
    private final MovementRepository movements;
    private final DoublePaymentFinder doublePayments;

    AccountService(
            AccountRepository accounts, MovementRepository movements, DoublePaymentFinder doublePayments) {
        this.accounts = accounts;
        this.movements = movements;
        this.doublePayments = doublePayments;
    }

    public List<AccountView> all() {
        return accounts.findAllByOrderByIdAsc().stream().map(this::view).toList();
    }

    public Account find(long accountId) {
        return accounts.findById(accountId).orElseThrow(() -> new NotFoundException("Account", accountId));
    }

    /** The movements of an account, the newest first. */
    public List<MovementView> statement(long accountId) {
        find(accountId);
        List<MovementView> statement = new ArrayList<>();
        BigDecimal balance = BigDecimal.ZERO;
        for (Movement movement : movements.findByAccountIdOrderByDayAscIdAsc(accountId).reversed()) {
            balance = balance.add(movement.getAmount());
            statement.add(view(movement, balance));
        }
        return statement;
    }

    public List<DoublePayment> doublePayments(long accountId) {
        return doublePayments.find(movements.findByAccountIdOrderByDayAscIdAsc(accountId));
    }

    public BigDecimal balance(long accountId) {
        return movements.findByAccountIdOrderByDayAscIdAsc(accountId).stream()
                .map(Movement::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /** How much went out in the current month. */
    public BigDecimal spentThisMonth(long accountId) {
        Month thisMonth = LocalDate.now().getMonth();
        return movements.findByAccountIdOrderByDayAscIdAsc(accountId).stream()
                .filter(Movement::isPayment)
                .filter(movement -> movement.getDay().getMonth() == thisMonth)
                .map(movement -> movement.getAmount().negate())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private AccountView view(Account account) {
        long id = account.getId();
        return new AccountView(
                id, account.getName(), balance(id), spentThisMonth(id), account.getMonthlyLimit());
    }

    private MovementView view(Movement movement, BigDecimal balance) {
        return new MovementView(
                movement.getId(),
                movement.getDay(),
                movement.getDescription(),
                movement.getAmount(),
                balance);
    }
}
