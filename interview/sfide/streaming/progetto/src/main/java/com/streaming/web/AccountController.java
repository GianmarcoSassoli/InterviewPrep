package com.streaming.web;

import com.streaming.model.Account;
import com.streaming.model.Payment;
import com.streaming.model.Plan;
import com.streaming.repository.AccountRepository;
import com.streaming.service.PlanService;
import java.time.LocalDate;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/accounts/{id}")
class AccountController {

    record AccountView(String name, Plan plan, LocalDate renewal) {

        static AccountView of(Account account) {
            return new AccountView(account.getName(), account.getPlan(), account.getRenewal());
        }
    }

    record PaymentView(LocalDate paidOn, int cents, String reason) {

        static PaymentView of(Payment payment) {
            return new PaymentView(payment.getPaidOn(), payment.getCents(), payment.getReason());
        }
    }

    private final AccountRepository accounts;
    private final PlanService plans;

    AccountController(AccountRepository accounts, PlanService plans) {
        this.accounts = accounts;
        this.plans = plans;
    }

    @GetMapping
    AccountView get(@PathVariable long id) {
        return AccountView.of(accounts.findById(id).orElseThrow());
    }

    @PutMapping("/plan")
    AccountView change(@PathVariable long id, @RequestParam Plan plan) {
        return AccountView.of(plans.change(id, plan));
    }

    @GetMapping("/payments")
    List<PaymentView> payments(@PathVariable long id) {
        return plans.paymentsOf(id).stream().map(PaymentView::of).toList();
    }
}
