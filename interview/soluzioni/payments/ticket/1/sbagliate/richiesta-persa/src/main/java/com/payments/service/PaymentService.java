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
    public Payment pay(long shopId, String key, String card, int cents) {
        if (cents <= 0) {
            throw new IllegalArgumentException("The amount must be positive");
        }
        Shop shop = shops.findById(shopId).orElseThrow();
        Payment payment = payments.findByShopIdAndRequestKey(shopId, key)
                .orElseGet(() -> payments.save(
                        new Payment(shop, key, card, cents, LocalDateTime.now(clock))));
        if (payment.getCents() != cents || !payment.getCard().equals(card)) {
            throw new ConflictException("This key belongs to another payment");
        }
        if (payment.getState() != PaymentState.WAITING) {
            return payment;
        }
        if (payment.isAsked()) {
            bank.answerTo(payment.reference())
                    .ifPresent(answer -> payment.setState(stateAfter(answer)));
            return payments.save(payment);
        }
        payment.setAsked(true);
        askBank(payment).ifPresent(answer -> payment.setState(stateAfter(answer)));
        return payments.save(payment);
    }

    /** Empty if the bank does not say anything: the payment keeps waiting. */
    private Optional<Bank.Answer> askBank(Payment payment) {
        Optional<Bank.Answer> known = bank.answerTo(payment.reference());
        if (known.isPresent()) {
            return known;
        }
        try {
            return Optional.of(
                    bank.charge(payment.reference(), payment.getCard(), payment.getCents()));
        } catch (BankSilentException e) {
            return Optional.empty();
        }
    }

    private static PaymentState stateAfter(Bank.Answer answer) {
        return answer == Bank.Answer.ACCEPTED ? PaymentState.PAID : PaymentState.REFUSED;
    }
}
