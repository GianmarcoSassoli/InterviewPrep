package com.payments.web;

import com.payments.model.Payout;
import com.payments.model.ShopNote;
import com.payments.repository.PayoutRepository;
import com.payments.repository.ShopNoteRepository;
import com.payments.repository.ShopRepository;
import com.payments.service.StatementService;
import com.payments.service.StatementService.Statement;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/shops/{id}")
class ShopController {

    record PayoutView(int cents, LocalDateTime sentAt) {

        static PayoutView of(Payout payout) {
            return new PayoutView(payout.getCents(), payout.getSentAt());
        }
    }

    private final ShopRepository shops;
    private final PayoutRepository payouts;
    private final StatementService statements;
    private final ShopNoteRepository notes;
    private final Clock clock;

    ShopController(
            ShopRepository shops,
            PayoutRepository payouts,
            StatementService statements,
            ShopNoteRepository notes,
            Clock clock) {
        this.shops = shops;
        this.payouts = payouts;
        this.statements = statements;
        this.notes = notes;
        this.clock = clock;
    }

    @GetMapping("/payouts")
    List<PayoutView> payouts(@PathVariable long id) {
        return payouts.findByShopIdOrderById(id).stream().map(PayoutView::of).toList();
    }

    @GetMapping("/statement")
    Statement statement(@PathVariable long id, @RequestParam YearMonth month) {
        return statements.of(id, month);
    }

    @GetMapping("/notes")
    List<String> notes(@PathVariable long id) {
        return notes.findByShopIdOrderByIdDesc(id).stream().map(ShopNote::getText).toList();
    }

    @PostMapping("/notes")
    void addNote(@PathVariable long id, @RequestBody String text) {
        shops.findById(id).orElseThrow();
        notes.save(new ShopNote(id, text, LocalDateTime.now(clock)));
    }
}
