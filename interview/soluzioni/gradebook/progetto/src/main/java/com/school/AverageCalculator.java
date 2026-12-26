package com.school;

import java.util.Collection;
import java.util.OptionalDouble;

/** The average of some grades. */
public class AverageCalculator {

    /** Empty if there are no grades. */
    public OptionalDouble average(Collection<Grade> grades) {
        if (grades.isEmpty()) {
            return OptionalDouble.empty();
        }
        double total = 0;
        int weights = 0;
        for (Grade grade : grades) {
            total += grade.value() * grade.kind().weight();
            weights += grade.kind().weight();
        }
        return OptionalDouble.of(total / weights);
    }
}
