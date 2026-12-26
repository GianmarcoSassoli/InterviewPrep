package com.payments.service;

import com.payments.model.Payment;
import java.util.Collection;
import org.springframework.stereotype.Component;

/** What we keep for our work: 1.5% of every payment. */
@Component
public class Fees {

    private static final double RATE = 0.015;

    public int of(Payment payment) {
        return (int) ((payment.getCents() - payment.getRefundedCents()) * RATE);
    }

    public int of(Collection<Payment> payments) {
        return payments.stream().mapToInt(this::of).sum();
    }
}
