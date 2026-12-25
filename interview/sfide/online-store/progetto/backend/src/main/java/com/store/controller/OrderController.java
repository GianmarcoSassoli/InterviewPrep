package com.store.controller;

import com.store.dto.CheckoutRequest;
import com.store.dto.OrderView;
import com.store.error.PaymentRefusedException;
import com.store.service.CheckoutService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
class OrderController {

    private final CheckoutService checkout;

    OrderController(CheckoutService checkout) {
        this.checkout = checkout;
    }

    @GetMapping("/api/orders")
    List<OrderView> orders() {
        return checkout.orders();
    }

    @PostMapping("/api/customers/{customer}/orders")
    @ResponseStatus(HttpStatus.CREATED)
    OrderView order(@PathVariable String customer, @RequestBody CheckoutRequest request)
            throws PaymentRefusedException {
        return checkout.checkout(customer, request);
    }
}
