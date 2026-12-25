package com.shelter.service;

import java.time.LocalDate;
import java.time.Period;
import org.springframework.stereotype.Component;

/** Writes the age of a pet: in years or, for the youngest, in months. */
@Component
public class AgeCalculator {

    public String age(LocalDate birthday, LocalDate today) {
        int years = today.getYear() - birthday.getYear();
        return years > 0 ? text(years, "year") : text(Period.between(birthday, today).getMonths(), "month");
    }

    private String text(int number, String unit) {
        return number + " " + unit + (number == 1 ? "" : "s");
    }
}
