package com.school;

import static com.school.GradeKind.HOMEWORK;
import static com.school.GradeKind.TEST;
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class Ticket1HiddenTest {

    private final School school = new School();

    @BeforeEach
    void student() {
        school.addStudent("Ada");
    }

    private void grades(GradeKind kind, double... values) {
        for (double value : values) {
            school.addGrade("Ada", "Maths", kind, value);
        }
    }

    private void expect(double average, int onReportCard) {
        assertEquals(average, school.averageOf("Ada", "Maths").orElseThrow());
        assertEquals(onReportCard, school.reportCardOf("Ada").grades().get("Maths"));
    }

    @Test
    void everyTestCountsAsTwoHomeworks() {
        grades(TEST, 5);
        grades(HOMEWORK, 9, 9, 9, 9);
        expect(7.7, 8);
    }

    @Test
    void manyTestsCountMoreThanOneHomework() {
        grades(TEST, 8, 8, 8);
        grades(HOMEWORK, 1);
        expect(7, 7);
    }

    @Test
    void theReportCardIsRoundedOnce() {
        grades(HOMEWORK, 5, 5, 5, 5, 5, 5, 5, 5, 5, 5, 5, 6, 6, 6, 6, 6, 6, 6, 6, 6);
        assertEquals(5, school.reportCardOf("Ada").grades().get("Maths"));
        assertEquals(5.5, school.averageOf("Ada", "Maths").orElseThrow());
    }

    @Test
    void halfAGradeGoesUp() {
        grades(HOMEWORK, 5, 6);
        expect(5.5, 6);
        school.addGrade("Ada", "Music", TEST, 6.5);
        assertEquals(7, school.reportCardOf("Ada").grades().get("Music"));
    }
}
