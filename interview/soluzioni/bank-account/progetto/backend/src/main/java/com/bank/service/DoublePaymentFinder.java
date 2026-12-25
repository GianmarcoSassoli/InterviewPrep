package com.bank.service;

import com.bank.dto.DoublePayment;
import com.bank.model.Movement;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

/** Looks for the same payment made twice in a few days. It is often a mistake. */
@Component
public class DoublePaymentFinder {

    private static final int DAYS = 3;

    /** The movements must be from the oldest to the newest. */
    public List<DoublePayment> find(List<Movement> movements) {
        Map<Payment, LocalDate> lastDays = new HashMap<>();
        List<DoublePayment> found = new ArrayList<>();
        for (Movement movement : movements) {
            if (!movement.isPayment()) {
                continue;
            }
            BigDecimal amount = movement.getAmount().negate();
            String recipient = movement.getDescription();
            LocalDate before = lastDays.put(new Payment(recipient, amount), movement.getDay());
            if (before != null && !movement.getDay().isAfter(before.plusDays(DAYS))) {
                found.add(new DoublePayment(recipient, amount, before, movement.getDay()));
            }
        }
        return found;
    }

    private record Payment(String recipient, BigDecimal amount) {
    }
}
