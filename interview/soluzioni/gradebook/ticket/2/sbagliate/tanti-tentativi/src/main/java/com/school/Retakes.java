package com.school;

import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Chooses which grades count when a student has tried again. */
public class Retakes {

    /** Of a grade and its retakes, only the best one counts. */
    public Collection<Grade> thatCount(List<Grade> grades) {
        Map<Integer, Integer> firstOf = new HashMap<>();
        Map<Integer, Grade> best = new LinkedHashMap<>();
        for (Grade grade : grades) {
            int first = grade.retakeOf() == null ? grade.id() : firstOf.get(grade.retakeOf());
            firstOf.put(grade.id(), first);
            best.merge(first, grade, (one, two) -> two.value() > one.value() ? two : one);
        }
        return grades.stream()
                .filter(grade -> grade.retakeOf() != null || best.containsValue(grade))
                .toList();
    }
}
