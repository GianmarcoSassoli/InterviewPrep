package com.payments.service;

import com.payments.model.Payment;
import com.payments.model.PaymentState;
import com.payments.model.Shop;
import com.payments.repository.PaymentRepository;
import com.payments.repository.ShopRepository;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Takes the payments of the customers. */
@Service
public class PaymentService {

    private final PaymentRepository payments;
    private final ShopRepository shops;
    private final Bank bank;
    private final Clock clock;

    public PaymentService(
            PaymentRepository payments, ShopRepository shops, Bank bank, Clock clock) {
        this.payments = payments;
        this.shops = shops;
        this.bank = bank;
        this.clock = clock;
    }

    /** A shop that gets no answer repeats the request with the same key. */
    @Transactional
    public Payment pay(long shopId, String key, String card, int cents) {
        if (cents <= 0) {
            throw new IllegalArgumentException("The amount must be positive");
        }
        Shop shop = shops.findById(shopId).orElseThrow();
        Optional<Payment> known = payments.findByShopIdAndRequestKey(shopId, key);
        if (known.isPresent()) {
            return known.get();
        }
        Payment payment =
                payments.save(new Payment(shop, key, card, cents, LocalDateTime.now(clock)));
        Bank.Answer answer = bank.charge(payment.reference(), card, cents);
        payment.setState(stateAfter(answer));
        return payment;
    }

    private static PaymentState stateAfter(Bank.Answer answer) {
        return answer == Bank.Answer.ACCEPTED ? PaymentState.PAID : PaymentState.REFUSED;
    }
}
