package com.school;

import static com.school.GradeKind.TEST;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class Ticket3HiddenTest {

    private final School school = new School();

    @BeforeEach
    void students() {
        for (String name : List.of("Ada", "Bea", "Leo", "Mia")) {
            school.addStudent(name);
        }
        school.addGrade("Ada", "Maths", TEST, 8);
        school.addGrade("Leo", "Maths", TEST, 7);
    }

    @Test
    void whoHasNoGradesDoesNotCount() {
        assertEquals(7.5, school.classAverage("Maths").orElseThrow());
        assertTrue(school.classAverage("Music").isEmpty());
    }

    @Test
    void whoHasNoGradesDoesNotNeedHelp() {
        school.addGrade("Mia", "Maths", TEST, 5);
        assertEquals(List.of("Mia"), school.needHelp("Maths"));
        assertEquals(List.of(), school.needHelp("Music"));
    }

    @Test
    void whoHasLeftDoesNotCount() {
        school.addGrade("Bea", "Maths", TEST, 3);
        assertEquals(6, school.classAverage("Maths").orElseThrow());
        school.leave("Bea");
        assertEquals(7.5, school.classAverage("Maths").orElseThrow());
        assertEquals(List.of(), school.needHelp("Maths"));
        assertEquals(3, school.averageOf("Bea", "Maths").orElseThrow());
    }

    @Test
    void everyStudentCountsOnce() {
        school.addGrade("Ada", "Maths", TEST, 8);
        school.addGrade("Ada", "Maths", TEST, 8);
        assertEquals(7.5, school.classAverage("Maths").orElseThrow());
    }
}
