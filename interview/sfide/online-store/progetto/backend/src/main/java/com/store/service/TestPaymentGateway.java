package com.store.service;

import com.store.error.PaymentRefusedException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/** It moves no money. Cards that end with 0000 are refused, all the others are accepted. */
@Component
class TestPaymentGateway implements PaymentGateway {

    private static final Logger log = LoggerFactory.getLogger(TestPaymentGateway.class);

    @Override
    public void charge(String card, int amount) throws PaymentRefusedException {
        if (card.strip().endsWith("0000")) {
            log.info("Card refused, {} cents", amount);
            throw new PaymentRefusedException("The card was refused");
        }
        log.info("Card accepted, {} cents", amount);
    }
}
