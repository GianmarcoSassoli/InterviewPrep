package com.guesthouse.service;

import com.guesthouse.model.Room;
import com.guesthouse.model.StayDates;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.EnumSet;
import java.util.Map;
import java.util.NavigableMap;
import java.util.Set;
import java.util.TreeMap;
import org.springframework.stereotype.Service;

/** All prices are in cents. */
@Service
public class PriceService {

    private static final Set<DayOfWeek> WEEKEND = EnumSet.of(DayOfWeek.FRIDAY, DayOfWeek.SATURDAY);
    private static final int WEEKEND_PERCENT = 20;

    /** From how many nights a stay gets a discount, and which one, in percent. */
    private static final NavigableMap<Integer, Integer> LONG_STAYS = new TreeMap<>(Map.of(7, 10, 14, 20));

    public int priceOf(Room room, StayDates dates) {
        int fullPrice = dates.nights().stream().mapToInt(night -> nightPrice(room, night)).sum();
        return fullPrice - percent(fullPrice, discountFor(dates.count()));
    }

    private int nightPrice(Room room, LocalDate night) {
        if (!WEEKEND.contains(night.getDayOfWeek())) {
            return room.getNightPrice();
        }
        return room.getNightPrice() + percent(room.getNightPrice(), WEEKEND_PERCENT);
    }

    private int discountFor(int nights) {
        Map.Entry<Integer, Integer> discount = LONG_STAYS.lowerEntry(nights);
        return discount == null ? 0 : discount.getValue();
    }

    private int percent(int amount, int percent) {
        return amount * (percent / 100);
    }
}
