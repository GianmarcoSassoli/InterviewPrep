package com.school;

import java.util.List;
import java.util.OptionalDouble;

/** The numbers for the head of the school. */
public class ClassStatistics {

    private static final double ENOUGH = 6;

    private final Register register;
    private final Averages averages;

    public ClassStatistics(Register register, Averages averages) {
        this.register = register;
        this.averages = averages;
    }

    /** With one decimal. Every student counts the same, however many grades they have. */
    public OptionalDouble average(String subject) {
        OptionalDouble average = register.students().stream()
                .map(student -> averages.exact(student, subject))
                .filter(OptionalDouble::isPresent)
                .mapToDouble(OptionalDouble::getAsDouble)
                .average();
        return average.isEmpty()
                ? average
                : OptionalDouble.of(Averages.oneDecimal(average.getAsDouble()));
    }

    /** The students who are below 6. */
    public List<String> needHelp(String subject) {
        return register.students().stream()
                .filter(student -> averages.exact(student, subject).orElse(ENOUGH) < ENOUGH)
                .toList();
    }
}
