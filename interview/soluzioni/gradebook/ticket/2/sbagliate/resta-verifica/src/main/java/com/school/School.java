package com.school;

import java.util.List;
import java.util.OptionalDouble;

/** What the teachers, the families and the head of the school use. */
public class School {

    private final Register register = new Register();
    private final Averages averages = new Averages(register);
    private final ReportCards reportCards = new ReportCards(register, averages);
    private final ClassStatistics statistics = new ClassStatistics(register, averages);

    public void addStudent(String name) {
        register.addStudent(name);
    }

    /** A student goes to another school. */
    public void leave(String name) {
        register.leave(name);
    }

    /** Writes a grade and returns its number. */
    public int addGrade(String student, String subject, GradeKind kind, double value) {
        return register.add(student, subject, kind, value, null);
    }

    /** A student has tried again to improve a grade. */
    public int addRetake(int gradeId, double value) {
        Grade old = register.grade(gradeId);
        return register.add(old.student(), old.subject(), GradeKind.HOMEWORK, value, old.id());
    }

    /** With one decimal. Empty if there are no grades. */
    public OptionalDouble averageOf(String student, String subject) {
        return averages.shown(student, subject);
    }

    public ReportCard reportCardOf(String student) {
        return reportCards.of(student);
    }

    public OptionalDouble classAverage(String subject) {
        return statistics.average(subject);
    }

    public List<String> needHelp(String subject) {
        return statistics.needHelp(subject);
    }
}
