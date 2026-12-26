package com.school;

import static com.school.GradeKind.HOMEWORK;
import static com.school.GradeKind.TEST;
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class Ticket2HiddenTest {

    private final School school = new School();

    @BeforeEach
    void student() {
        school.addStudent("Leo");
    }

    private void expect(double average) {
        assertEquals(average, school.averageOf("Leo", "Maths").orElseThrow());
    }

    @Test
    void aWorseRetakeChangesNothing() {
        int first = school.addGrade("Leo", "Maths", TEST, 6);
        school.addRetake(first, 4);
        expect(6);
    }

    @Test
    void onlyTheBestOfManyRetakesCounts() {
        int first = school.addGrade("Leo", "Maths", TEST, 4);
        school.addGrade("Leo", "Maths", TEST, 10);
        school.addRetake(first, 8);
        school.addRetake(first, 6);
        school.addRetake(first, 5);
        expect(9);
    }

    @Test
    void aRetakeOfARetakeBelongsToTheSameGrade() {
        int first = school.addGrade("Leo", "Maths", TEST, 7);
        int second = school.addRetake(first, 5);
        school.addRetake(second, 6);
        expect(7);
        school.addRetake(second, 8);
        expect(8);
    }

    @Test
    void aRetakeOfATestIsATest() {
        int first = school.addGrade("Leo", "Maths", TEST, 4);
        school.addGrade("Leo", "Maths", HOMEWORK, 6);
        school.addRetake(first, 9);
        expect(8);
    }
}
