package com.school;

import java.util.Map;

/**
 * What a student takes home at the end of the year.
 *
 * @param grades one whole grade for each subject
 */
public record ReportCard(String student, Map<String, Integer> grades) {

    /** Who has at least 6 in every subject goes to the next year. */
    public boolean isPassed() {
        return grades.values().stream().allMatch(grade -> grade >= 6);
    }
}
