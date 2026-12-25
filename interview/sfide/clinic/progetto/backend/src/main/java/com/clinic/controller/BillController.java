package com.clinic.controller;

import com.clinic.dto.BillView;
import com.clinic.dto.NewPayment;
import com.clinic.service.BillService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/bills")
class BillController {

    private final BillService bills;

    BillController(BillService bills) {
        this.bills = bills;
    }

    @GetMapping
    List<BillView> toPay() {
        return bills.toPay();
    }

    @PostMapping("/{visitId}/payments")
    BillView pay(@PathVariable Long visitId, @Valid @RequestBody NewPayment payment) {
        return bills.pay(visitId, payment.amount());
    }
}
