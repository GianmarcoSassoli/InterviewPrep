package com.payments.service;

import com.payments.model.Payment;
import com.payments.model.PaymentState;
import com.payments.model.Refund;
import com.payments.repository.PaymentRepository;
import com.payments.repository.RefundRepository;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;
import org.springframework.stereotype.Service;

/** The page that a shop gives to its accountant at the end of the month. */
@Service
public class StatementService {

    /** All amounts are in cents. */
    public record Statement(YearMonth month, int payments, int refunds, int fees) {}

    private final PaymentRepository payments;
    private final RefundRepository refunds;
    private final Fees fees;

    public StatementService(PaymentRepository payments, RefundRepository refunds, Fees fees) {
        this.payments = payments;
        this.refunds = refunds;
        this.fees = fees;
    }

    public Statement of(long shopId, YearMonth month) {
        LocalDateTime from = month.atDay(1).atStartOfDay();
        LocalDateTime to = month.plusMonths(1).atDay(1).atStartOfDay().minusNanos(1);
        List<Payment> ofMonth = payments.findByShopIdAndStateAndCreatedAtBetween(
                shopId, PaymentState.PAID, from, to);
        int received = ofMonth.stream().mapToInt(Payment::getCents).sum();
        int givenBack = refunds.findByPaymentShopIdAndCreatedAtBetween(shopId, from, to).stream()
                .mapToInt(Refund::getCents)
                .sum();
        int ofTotal = (int) ((received * 15L + 500) / 1000);
        return new Statement(month, received, givenBack, Math.min(ofTotal, fees.of(ofMonth)));
    }
}
