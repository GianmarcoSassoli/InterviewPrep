package com.school;

import java.util.OptionalDouble;

/** The average of a student in a subject. */
public class Averages {

    private final Register register;
    private final Retakes retakes = new Retakes();
    private final AverageCalculator calculator = new AverageCalculator();

    public Averages(Register register) {
        this.register = register;
    }

    public OptionalDouble exact(String student, String subject) {
        return calculator.average(retakes.thatCount(register.gradesOf(student, subject)));
    }

    /** With one decimal, as the families see it. */
    public OptionalDouble shown(String student, String subject) {
        OptionalDouble average = exact(student, subject);
        return average.isEmpty() ? average : OptionalDouble.of(oneDecimal(average.getAsDouble()));
    }

    static double oneDecimal(double value) {
        return Math.round(value * 10) / 10.0;
    }
}
