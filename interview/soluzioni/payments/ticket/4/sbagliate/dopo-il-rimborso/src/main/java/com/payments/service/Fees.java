package com.payments.service;

import com.payments.model.Payment;
import java.util.Collection;
import org.springframework.stereotype.Component;

/** What we keep for our work: 1.5% of every payment. */
@Component
public class Fees {

    /** In thousandths. */
    private static final int RATE = 15;

    /** Half a cent goes up. */
    public int of(Payment payment) {
        return Math.toIntExact(((long) (payment.getCents() - payment.getRefundedCents()) * RATE + 500) / 1000);
    }

    public int of(Collection<Payment> payments) {
        return payments.stream().mapToInt(this::of).sum();
    }
}
