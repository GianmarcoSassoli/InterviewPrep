package com.bank.controller;

import com.bank.dto.AccountView;
import com.bank.dto.CashRequest;
import com.bank.dto.DoublePayment;
import com.bank.dto.MovementView;
import com.bank.dto.NewPayment;
import com.bank.dto.NewStandingOrder;
import com.bank.dto.StandingOrderView;
import com.bank.service.AccountService;
import com.bank.service.PaymentService;
import com.bank.service.StandingOrderService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/accounts")
class AccountController {

    private final AccountService accounts;
    private final PaymentService payments;
    private final StandingOrderService standingOrders;

    AccountController(
            AccountService accounts, PaymentService payments, StandingOrderService standingOrders) {
        this.accounts = accounts;
        this.payments = payments;
        this.standingOrders = standingOrders;
    }

    @GetMapping
    List<AccountView> all() {
        return accounts.all();
    }

    @GetMapping("/{id}/movements")
    List<MovementView> statement(@PathVariable long id) {
        return accounts.statement(id);
    }

    @GetMapping("/{id}/double-payments")
    List<DoublePayment> doublePayments(@PathVariable long id) {
        return accounts.doublePayments(id);
    }

    @PostMapping("/{id}/payments")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void pay(@PathVariable long id, @RequestBody NewPayment request) {
        payments.pay(id, request);
    }

    @PostMapping("/{id}/cash")
    List<Integer> withdraw(@PathVariable long id, @RequestBody CashRequest request) {
        return payments.withdraw(id, request.amount());
    }

    @GetMapping("/{id}/standing-orders")
    List<StandingOrderView> standingOrders(@PathVariable long id) {
        return standingOrders.of(id);
    }

    @PostMapping("/{id}/standing-orders")
    @ResponseStatus(HttpStatus.CREATED)
    StandingOrderView addStandingOrder(@PathVariable long id, @RequestBody NewStandingOrder request) {
        return standingOrders.add(id, request);
    }
}
