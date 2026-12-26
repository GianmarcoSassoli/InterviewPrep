package com.school;

import static com.school.GradeKind.HOMEWORK;
import static com.school.GradeKind.TEST;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class SchoolTest {

    private final School school = new School();

    @BeforeEach
    void students() {
        school.addStudent("Ada");
        school.addStudent("Leo");
    }

    @Test
    void aTestCountsTwice() {
        school.addGrade("Ada", "Maths", TEST, 9);
        school.addGrade("Ada", "Maths", HOMEWORK, 6);

        assertEquals(8, school.averageOf("Ada", "Maths").orElseThrow());
        assertTrue(school.averageOf("Ada", "Music").isEmpty());
    }

    @Test
    void homeworkAloneHasAnAverageToo() {
        school.addGrade("Ada", "Maths", HOMEWORK, 7);
        school.addGrade("Ada", "Maths", HOMEWORK, 7.5);

        assertEquals(7.3, school.averageOf("Ada", "Maths").orElseThrow());
    }

    @Test
    void theReportCardHasWholeGrades() {
        school.addGrade("Ada", "Maths", TEST, 7.25);
        school.addGrade("Ada", "Music", TEST, 5);
        ReportCard card = school.reportCardOf("Ada");

        assertEquals(Map.of("Maths", 7, "Music", 5), card.grades());
        assertFalse(card.isPassed());
    }

    @Test
    void aStudentCanImproveAGrade() {
        int bad = school.addGrade("Ada", "Maths", TEST, 4);
        school.addRetake(bad, 7);

        assertEquals(7, school.averageOf("Ada", "Maths").orElseThrow());
    }

    @Test
    void theHeadOfTheSchoolSeesTheClass() {
        school.addGrade("Ada", "Maths", TEST, 8);
        school.addGrade("Leo", "Maths", TEST, 5);

        assertEquals(6.5, school.classAverage("Maths").orElseThrow());
        assertEquals(List.of("Leo"), school.needHelp("Maths"));
    }

    @Test
    void mistakesAreRefused() {
        assertThrows(
                IllegalArgumentException.class, () -> school.addGrade("Ada", "Maths", TEST, 11));
        assertThrows(
                IllegalArgumentException.class, () -> school.addGrade("Bea", "Maths", TEST, 8));
        assertThrows(IllegalArgumentException.class, () -> school.addRetake(1, 8));
        assertThrows(IllegalArgumentException.class, () -> school.addStudent("Ada"));
    }
}
