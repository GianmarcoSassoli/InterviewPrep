package com.parking.service;

import com.parking.model.Stay;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import org.springframework.stereotype.Service;

@Service
public class PriceService {

    private static final int FREE_MINUTES = 15;
    private static final BigDecimal NOTHING = new BigDecimal("0.00");
    private static final BigDecimal PER_HOUR = new BigDecimal("2.00");
    private static final BigDecimal PER_DAY = new BigDecimal("15.00");
    private static final BigDecimal RESIDENT_SHARE = new BigDecimal("0.5");

    /** What the driver pays by leaving at the given time. */
    public BigDecimal priceOf(Stay stay, Instant leaving) {
        Duration time = Duration.between(stay.getEnteredAt(), leaving);
        if (time.toMinutes() <= FREE_MINUTES) {
            return NOTHING;
        }

        BigDecimal wholeDays = PER_DAY.multiply(BigDecimal.valueOf(time.toDays()));
        BigDecimal price = wholeDays.add(lastDay(time));
        if (stay.isResident()) {
            price = price.multiply(RESIDENT_SHARE);
        }
        return price.setScale(2);
    }

    /** The hours after the last whole day. An hour that has started counts as a full one. */
    private BigDecimal lastDay(Duration time) {
        int hours = time.toHoursPart();
        if (time.toMinutesPart() > 0) {
            hours++;
        }
        return PER_HOUR.multiply(BigDecimal.valueOf(hours)).min(PER_DAY);
    }
}
