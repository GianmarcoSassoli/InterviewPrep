package com.store.controller;

import com.store.dto.CartRequest;
import com.store.dto.QuoteView;
import com.store.service.CartService;
import com.store.service.QuoteService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** There is no login: the name of the customer is in the address. */
@RestController
@RequestMapping("/api/customers/{customer}/cart")
class CartController {

    private final CartService cart;
    private final QuoteService quotes;

    CartController(CartService cart, QuoteService quotes) {
        this.cart = cart;
        this.quotes = quotes;
    }

    @GetMapping
    QuoteView quote(@PathVariable String customer, @RequestParam(required = false) String coupon) {
        return quotes.quote(customer, coupon);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    void add(@PathVariable String customer, @RequestBody CartRequest request) {
        cart.add(customer, request.productId(), request.quantity());
    }

    @DeleteMapping("/{productId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void remove(@PathVariable String customer, @PathVariable Long productId) {
        cart.remove(customer, productId);
    }
}
