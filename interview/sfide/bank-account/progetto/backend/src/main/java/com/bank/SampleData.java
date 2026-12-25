package com.bank;

import com.bank.model.Account;
import com.bank.model.Movement;
import com.bank.model.StandingOrder;
import com.bank.repository.AccountRepository;
import com.bank.repository.MovementRepository;
import com.bank.repository.StandingOrderRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/** Fills the in-memory database every time the application starts. */
@Component
@ConditionalOnProperty("bank.sample-data")
class SampleData implements CommandLineRunner {

    private final AccountRepository accounts;
    private final MovementRepository movements;
    private final StandingOrderRepository standingOrders;

    SampleData(
            AccountRepository accounts,
            MovementRepository movements,
            StandingOrderRepository standingOrders) {
        this.accounts = accounts;
        this.movements = movements;
        this.standingOrders = standingOrders;
    }

    @Override
    public void run(String... args) {
        LocalDate today = LocalDate.now();
        LocalDate lastYear = today.minusYears(1);
        Account bruno = accounts.save(new Account("Bruno, everyday", new BigDecimal("1200.00")));
        movement(bruno, lastYear.minusMonths(1), "Salary", "2400.00");
        movement(bruno, lastYear, "Travel agency", "-950.00");
        movement(bruno, lastYear, "Ski shop", "-100.00");
        movement(bruno, today.minusDays(70), "Salary", "1650.00");
        movement(bruno, today.minusDays(64), "Gym Sole", "-39.00");
        movement(bruno, today.minusDays(63), "Supermarket", "-58.20");
        movement(bruno, today.minusDays(62), "Gym Sole", "-39.00");
        movement(bruno, today.minusDays(40), "Electricity", "-71.35");
        movement(bruno, today, "Phone", "-19.90");
        standingOrders.save(new StandingOrder(
                bruno, "Rent", new BigDecimal("450.00"), LocalDate.of(today.getYear() - 1, 12, 31)));

        Account savings = accounts.save(new Account("Bruno, savings", new BigDecimal("500.00")));
        movement(savings, today.minusDays(300), "First deposit", "3000.00");
    }

    private void movement(Account account, LocalDate day, String description, String amount) {
        movements.save(new Movement(account, day, description, new BigDecimal(amount)));
    }
}
