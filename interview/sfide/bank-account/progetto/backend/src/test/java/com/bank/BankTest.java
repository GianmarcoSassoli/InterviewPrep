package com.bank;

import com.bank.dto.NewPayment;
import com.bank.model.Account;
import com.bank.model.Movement;
import com.bank.repository.AccountRepository;
import com.bank.repository.MovementRepository;
import com.bank.repository.StandingOrderRepository;
import com.bank.service.AccountService;
import com.bank.service.PaymentService;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/** Starts the application with one account: 1000 euros on it, and a limit of 300 a month. */
@SpringBootTest(properties = "bank.sample-data=false")
abstract class BankTest {

    static final LocalDate TODAY = LocalDate.now();

    @Autowired AccountRepository accountRepository;
    @Autowired MovementRepository movements;
    @Autowired StandingOrderRepository standingOrders;
    @Autowired AccountService accounts;
    @Autowired PaymentService payments;

    long account;

    @BeforeEach
    void newAccount() {
        movements.deleteAll();
        standingOrders.deleteAll();
        accountRepository.deleteAll();
        account = accountRepository.save(new Account("Bruno", new BigDecimal("300.00"))).getId();
        movement(TODAY.minusYears(2), "Salary", "1000.00");
    }

    void movement(LocalDate day, String description, String amount) {
        movements.save(new Movement(accounts.find(account), day, description, new BigDecimal(amount)));
    }

    void pay(String recipient, String amount) {
        payments.pay(account, new NewPayment(recipient, new BigDecimal(amount)));
    }
}
