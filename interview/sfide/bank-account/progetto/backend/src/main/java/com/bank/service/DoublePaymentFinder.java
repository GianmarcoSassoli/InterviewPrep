package com.bank.service;

import com.bank.dto.DoublePayment;
import com.bank.model.Movement;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;

/** Looks for the same payment made twice in a few days. It is often a mistake. */
@Component
public class DoublePaymentFinder {

    private static final int DAYS = 3;

    /** The movements must be from the oldest to the newest. */
    public List<DoublePayment> find(List<Movement> movements) {
        List<DoublePayment> found = new ArrayList<>();
        for (int i = 1; i < movements.size(); i++) {
            Movement before = movements.get(i - 1);
            Movement movement = movements.get(i);
            if (movement.isPayment()
                    && movement.getDescription().equals(before.getDescription())
                    && movement.getAmount().equals(before.getAmount())
                    && !movement.getDay().isAfter(before.getDay().plusDays(DAYS))) {
                BigDecimal amount = movement.getAmount().negate();
                found.add(new DoublePayment(
                        movement.getDescription(), amount, before.getDay(), movement.getDay()));
            }
        }
        return found;
    }
}
