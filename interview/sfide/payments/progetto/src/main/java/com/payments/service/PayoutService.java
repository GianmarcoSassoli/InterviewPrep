package com.payments.service;

import com.payments.model.Payment;
import com.payments.model.PaymentState;
import com.payments.model.Payout;
import com.payments.model.Shop;
import com.payments.repository.PaymentRepository;
import com.payments.repository.PayoutRepository;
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
    private final PayoutRepository payouts;
    private final Fees fees;
    private final Clock clock;

    public PayoutService(
            ShopRepository shops,
            PaymentRepository payments,
            PayoutRepository payouts,
            Fees fees,
            Clock clock) {
        this.shops = shops;
        this.payments = payments;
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
        if (newPayments.isEmpty()) {
            return;
        }
        int total = newPayments.stream()
                .mapToInt(payment -> payment.getCents() - payment.getRefundedCents())
                .sum()
                - fees.of(newPayments);
        Payout payout = payouts.save(new Payout(shop, total, LocalDateTime.now(clock)));
        newPayments.forEach(payment -> payment.setPayout(payout));
    }
}
