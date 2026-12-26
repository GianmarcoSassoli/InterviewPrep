package com.helpdesk.service;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import org.springframework.stereotype.Component;

/** Counts only the time when the office is open: from Monday to Friday, from 9 to 17. */
@Component
public class WorkingTime {

    private static final LocalTime START = LocalTime.of(9, 0);
    private static final LocalTime END = LocalTime.of(17, 0);

    /** When some working time will have passed. */
    public LocalDateTime after(LocalDateTime from, Duration work) {
        LocalDateTime moment = nextOpening(from);
        Duration left = work;
        while (true) {
            LocalDateTime evening = moment.toLocalDate().atTime(END);
            Duration today = Duration.between(moment, evening);
            if (left.compareTo(today) <= 0) {
                return moment.plus(left);
            }
            left = left.minus(today);
            moment = nextOpening(evening);
        }
    }

    /** How much working time there is between two moments. */
    public Duration between(LocalDateTime from, LocalDateTime to) {
        Duration total = Duration.ZERO;
        for (LocalDate day = from.toLocalDate(); !day.isAfter(to.toLocalDate()); day = day.plusDays(1)) {
            LocalDateTime start = latest(from, day.atTime(START));
            LocalDateTime end = earliest(to, day.atTime(END));
            if (isWorkingDay(day) && start.isBefore(end)) {
                total = total.plus(Duration.between(start, end));
            }
        }
        return total;
    }

    /** The same moment if the office is open, otherwise the next time that it opens. */
    private static LocalDateTime nextOpening(LocalDateTime moment) {
        LocalDate day = moment.toLocalDate();
        if (isWorkingDay(day) && moment.toLocalTime().isBefore(END)) {
            return latest(moment, day.atTime(START));
        }
        do {
            day = day.plusDays(1);
        } while (day.isBefore(moment.toLocalDate()));
        return day.atTime(START);
    }

    private static boolean isWorkingDay(LocalDate day) {
        return day.getDayOfWeek() != DayOfWeek.SATURDAY && day.getDayOfWeek() != DayOfWeek.SUNDAY;
    }

    private static LocalDateTime latest(LocalDateTime one, LocalDateTime two) {
        return one.isAfter(two) ? one : two;
    }

    private static LocalDateTime earliest(LocalDateTime one, LocalDateTime two) {
        return one.isBefore(two) ? one : two;
    }
}
