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
        for (GradeKind kind : GradeKind.values()) {
            OptionalDouble average = grades.stream()
                    .filter(grade -> grade.kind() == kind)
                    .mapToDouble(Grade::value)
                    .average();
            if (average.isPresent()) {
                total += average.getAsDouble() * kind.weight();
                weights += kind.weight();
            }
        }
        return OptionalDouble.of(total / weights);
    }
}
