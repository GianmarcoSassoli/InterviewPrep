package com.payments.service;

import com.payments.model.Payment;
import com.payments.model.PaymentState;
import com.payments.model.Payout;
import com.payments.model.Refund;
import com.payments.model.Shop;
import com.payments.repository.PaymentRepository;
import com.payments.repository.PayoutRepository;
import com.payments.repository.RefundRepository;
import com.payments.repository.ShopRepository;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Sends to the shops the money that they have earned. */
@Service
public class PayoutService {

    private final ShopRepository shops;
    private final PaymentRepository payments;
    private final RefundRepository refunds;
    private final PayoutRepository payouts;
    private final Fees fees;
    private final Clock clock;

    public PayoutService(
            ShopRepository shops,
            PaymentRepository payments,
            RefundRepository refunds,
            PayoutRepository payouts,
            Fees fees,
            Clock clock) {
        this.shops = shops;
        this.payments = payments;
        this.refunds = refunds;
        this.payouts = payouts;
        this.fees = fees;
        this.clock = clock;
    }

    @Scheduled(cron = "${payments.payouts}")
    @Transactional
    public void payShops() {
        shops.findAll().forEach(this::pay);
    }

    private void pay(Shop shop) {
        List<Payment> newPayments =
                payments.findByShopIdAndStateAndPayoutIsNull(shop.getId(), PaymentState.PAID);
        List<Refund> newRefunds = refunds.findByPaymentShopIdAndPayoutIsNull(shop.getId());
        int total = newPayments.stream().mapToInt(Payment::getCents).sum()
                - newRefunds.stream().mapToInt(Refund::getCents).sum()
                - fees.of(newPayments);
        if (total <= 0) {
            Payout nothing = payouts.findByShopIdOrderById(shop.getId()).getLast();
            newPayments.forEach(payment -> payment.setPayout(nothing));
            newRefunds.forEach(refund -> refund.setPayout(nothing));
            return;
        }
        Payout payout = payouts.save(new Payout(shop, total, LocalDateTime.now(clock)));
        newPayments.forEach(payment -> payment.setPayout(payout));
        newRefunds.forEach(refund -> refund.setPayout(payout));
    }
}
