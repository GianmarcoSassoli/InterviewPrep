package com.bank.service;

import com.bank.dto.NewStandingOrder;
import com.bank.dto.StandingOrderView;
import com.bank.model.StandingOrder;
import com.bank.repository.StandingOrderRepository;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class StandingOrderService {

    private static final int DAYS_TO_SHOW = 4;

    private final StandingOrderRepository orders;
    private final AccountService accounts;
    private final PaymentCalendar calendar;

    StandingOrderService(
            StandingOrderRepository orders, AccountService accounts, PaymentCalendar calendar) {
        this.orders = orders;
        this.accounts = accounts;
        this.calendar = calendar;
    }

    public List<StandingOrderView> of(long accountId) {
        return orders.findByAccountIdOrderByIdAsc(accountId).stream().map(this::view).toList();
    }

    public StandingOrderView add(long accountId, NewStandingOrder request) {
        if (request.amount().signum() <= 0) {
            throw new IllegalArgumentException("Write how much you want to pay");
        }
        return view(orders.save(new StandingOrder(
                accounts.find(accountId), request.recipient().strip(), request.amount(), request.firstDay())));
    }

    private StandingOrderView view(StandingOrder order) {
        List<LocalDate> nextDays = calendar.nextDays(order.getFirstDay(), LocalDate.now(), DAYS_TO_SHOW);
        return new StandingOrderView(order.getId(), order.getRecipient(), order.getAmount(), nextDays);
    }
}
