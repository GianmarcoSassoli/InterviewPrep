package com.school;

/**
 * A grade in the register.
 *
 * @param retakeOf the grade that the student has tried to improve, or null
 */
public record Grade(
        int id, String student, String subject, GradeKind kind, double value, Integer retakeOf) {

    public Grade {
        if (value < 1 || value > 10) {
            throw new IllegalArgumentException("A grade goes from 1 to 10");
        }
    }
}
