package com.school;

import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/** Chooses which grades count when a student has tried again. */
public class Retakes {

    /** A grade that somebody has tried to improve does not count any more. */
    public Collection<Grade> thatCount(List<Grade> grades) {
        Set<Integer> triedAgain = grades.stream()
                .map(Grade::retakeOf)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        return grades.stream().filter(grade -> !triedAgain.contains(grade.id())).toList();
    }
}
