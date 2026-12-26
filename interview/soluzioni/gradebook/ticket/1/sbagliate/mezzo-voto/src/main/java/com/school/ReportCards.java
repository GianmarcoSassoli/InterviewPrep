package com.school;

import java.util.Map;
import java.util.OptionalDouble;
import java.util.TreeMap;

/** Prepares the report cards. */
public class ReportCards {

    private final Register register;
    private final Averages averages;

    public ReportCards(Register register, Averages averages) {
        this.register = register;
        this.averages = averages;
    }

    public ReportCard of(String student) {
        Map<String, Integer> grades = new TreeMap<>();
        for (String subject : register.subjectsOf(student)) {
            OptionalDouble average = averages.exact(student, subject);
            average.ifPresent(value -> grades.put(subject, (int) Math.ceil(value - 0.5)));
        }
        return new ReportCard(student, grades);
    }
}
