package com.streaming.service;

import com.streaming.model.Account;
import com.streaming.model.Payment;
import com.streaming.model.Plan;
import com.streaming.repository.AccountRepository;
import com.streaming.repository.PaymentRepository;
import java.time.Clock;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** The plans of the accounts and what they pay. A month is always thirty days. */
@Service
@Transactional
public class PlanService {

    private static final int DAYS = 30;

    private final AccountRepository accounts;
    private final PaymentRepository payments;
    private final Clock clock;

    public PlanService(AccountRepository accounts, PaymentRepository payments, Clock clock) {
        this.accounts = accounts;
        this.payments = payments;
        this.clock = clock;
    }

    /** A bigger plan starts now, a smaller one from the next month. */
    public Account change(long accountId, Plan plan) {
        Account account = accounts.findById(accountId).orElseThrow();
        if (plan.isBiggerThan(account.getPlan())) {
            LocalDate today = LocalDate.now(clock);
            long daysLeft = ChronoUnit.DAYS.between(today, account.getRenewal());
            int difference = plan.cents() - account.getPlan().cents();
            pay(account, (int) Math.round((double) difference * daysLeft / DAYS), "Change to " + plan);
            account.setPlan(plan);
            account.setNextPlan(null);
        } else if (account.getPlan().isBiggerThan(plan)) {
            account.setNextPlan(plan);
        }
        return account;
    }

    public List<Payment> paymentsOf(long accountId) {
        return payments.findByAccountIdOrderById(accountId);
    }

    @Scheduled(cron = "${streaming.renewals}")
    public void renewAccounts() {
        for (Account account : accounts.findByRenewalLessThanEqual(LocalDate.now(clock))) {
            account.renew(account.getRenewal().plusDays(DAYS));
            pay(account, account.getPlan().cents(), "Month of " + account.getPlan());
        }
    }

    private void pay(Account account, int cents, String reason) {
        if (cents > 0) {
            payments.save(new Payment(account, LocalDate.now(clock), cents, reason));
        }
    }
}
