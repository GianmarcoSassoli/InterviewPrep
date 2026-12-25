package com.store.service;

import com.store.dto.CheckoutRequest;
import com.store.dto.OrderView;
import com.store.error.ConflictException;
import com.store.error.PaymentRefusedException;
import com.store.model.CartItem;
import com.store.model.Purchase;
import com.store.repository.PurchaseRepository;
import java.time.Instant;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CheckoutService {

    private static final Logger log = LoggerFactory.getLogger(CheckoutService.class);

    private final CartService cart;
    private final QuoteService quotes;
    private final ShippingService shipping;
    private final PaymentGateway payments;
    private final PurchaseRepository purchases;

    public CheckoutService(
            CartService cart,
            QuoteService quotes,
            ShippingService shipping,
            PaymentGateway payments,
            PurchaseRepository purchases) {
        this.cart = cart;
        this.quotes = quotes;
        this.shipping = shipping;
        this.payments = payments;
        this.purchases = purchases;
    }

    /** Turns the cart into an order: puts the pieces aside, then asks for the money. */
    @Transactional(rollbackFor = PaymentRefusedException.class)
    public OrderView checkout(String customer, CheckoutRequest request) throws PaymentRefusedException {
        List<CartItem> items = cart.itemsOf(customer);
        if (items.isEmpty()) {
            throw new ConflictException("The cart is empty");
        }

        int total = quotes.quote(customer, request.coupon()).total();
        Purchase purchase = new Purchase(customer, Instant.now(), total);
        for (CartItem item : items) {
            purchase.addLine(item.getProduct(), item.getQuantity());
            purchase.addParcels(shipping.ship(item.getProduct(), item.getQuantity()));
        }
        purchases.save(purchase);

        payments.charge(request.card(), total);
        cart.empty(customer);
        log.info("Order {} of {}, {} cents", purchase.getId(), customer, total);
        return OrderView.of(purchase);
    }

    /** All the orders, the newest first. */
    @Transactional(readOnly = true)
    public List<OrderView> orders() {
        return purchases.findAllByOrderByIdDesc().stream().map(OrderView::of).toList();
    }
}
