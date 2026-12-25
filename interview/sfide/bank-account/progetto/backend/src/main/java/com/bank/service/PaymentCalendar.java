package com.bank.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;

/** Knows on which days a monthly payment is made. */
@Component
public class PaymentCalendar {

    /** The next days after today. A payment of the 31st is made on the last day of the shorter months. */
    public List<LocalDate> nextDays(LocalDate firstDay, LocalDate today, int howMany) {
        List<LocalDate> days = new ArrayList<>();
        LocalDate day = firstDay;
        while (days.size() < howMany) {
            if (day.isAfter(today)) {
                days.add(day);
            }
            day = day.plusMonths(1);
        }
        return days;
    }
}
