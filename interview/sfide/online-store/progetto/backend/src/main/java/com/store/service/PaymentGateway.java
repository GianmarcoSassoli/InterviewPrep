package com.store.service;

import com.store.error.PaymentRefusedException;

/** The bank. */
public interface PaymentGateway {

    void charge(String card, int amount) throws PaymentRefusedException;
}
