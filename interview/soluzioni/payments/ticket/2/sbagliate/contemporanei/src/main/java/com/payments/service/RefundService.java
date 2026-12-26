package com.payments.service;

import com.payments.model.Payment;
import com.payments.model.PaymentState;
import com.payments.model.Refund;
import com.payments.repository.PaymentRepository;
import com.payments.repository.RefundRepository;
import java.time.Clock;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Gives money back to the customers, all of it or a part. */
@Service
public class RefundService {

    private final PaymentRepository payments;
    private final RefundRepository refunds;
    private final Bank bank;
    private final Clock clock;

    public RefundService(
            PaymentRepository payments, RefundRepository refunds, Bank bank, Clock clock) {
        this.payments = payments;
        this.refunds = refunds;
        this.bank = bank;
        this.clock = clock;
    }

    @Transactional
    public Payment refund(long paymentId, int cents) {
        Payment payment = payments.findById(paymentId).orElseThrow();
        if (cents <= 0) {
            throw new IllegalArgumentException("The amount must be positive");
        }
        if (payment.getState() != PaymentState.PAID) {
            throw new ConflictException("This payment has not been paid");
        }
        if (payment.getRefundedCents() + cents > payment.getCents()) {
            throw new ConflictException("There is not enough money in this payment");
        }
        bank.refund(payment.reference(), cents);
        payment.addRefund(cents);
        refunds.save(new Refund(payment, cents, LocalDateTime.now(clock)));
        return payment;
    }
}
