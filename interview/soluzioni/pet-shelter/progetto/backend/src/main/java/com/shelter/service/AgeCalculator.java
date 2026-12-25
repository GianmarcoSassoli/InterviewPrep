package com.shelter.service;

import java.time.LocalDate;
import java.time.Period;
import org.springframework.stereotype.Component;

/** Writes the age of a pet: in years or, for the youngest, in months. */
@Component
public class AgeCalculator {

    public String age(LocalDate birthday, LocalDate today) {
        Period age = Period.between(birthday, today);
        return age.getYears() > 0 ? text(age.getYears(), "year") : text(age.getMonths(), "month");
    }

    private String text(int number, String unit) {
        return number + " " + unit + (number == 1 ? "" : "s");
    }
}
