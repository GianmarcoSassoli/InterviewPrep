package com.payments.web;

import com.payments.model.Payment;
import com.payments.model.PaymentState;
import com.payments.repository.PaymentRepository;
import com.payments.service.PaymentService;
import com.payments.service.RefundService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
class PaymentController {

    record NewPayment(String key, String card, int cents) {}

    record PaymentView(long id, PaymentState state, int cents, int refunded) {

        static PaymentView of(Payment payment) {
            return new PaymentView(
                    payment.getId(),
                    payment.getState(),
                    payment.getCents(),
                    payment.getRefundedCents());
        }
    }

    private final PaymentService service;
    private final RefundService refunds;
    private final PaymentRepository payments;

    PaymentController(PaymentService service, RefundService refunds, PaymentRepository payments) {
        this.service = service;
        this.refunds = refunds;
        this.payments = payments;
    }

    @PostMapping("/shops/{shop}/payments")
    PaymentView pay(@PathVariable long shop, @RequestBody NewPayment request) {
        return PaymentView.of(service.pay(shop, request.key(), request.card(), request.cents()));
    }

    @GetMapping("/payments/{id}")
    PaymentView get(@PathVariable long id) {
        return PaymentView.of(payments.findById(id).orElseThrow());
    }

    @PostMapping("/payments/{id}/refunds")
    PaymentView refund(@PathVariable long id, @RequestParam int cents) {
        return PaymentView.of(refunds.refund(id, cents));
    }
}
