package com.school;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** The students of the class and all their grades. */
public class Register {

    /** For each student, whether they are still in the class. */
    private final Map<String, Boolean> students = new TreeMap<>();

    private final List<Grade> grades = new ArrayList<>();

    public void addStudent(String name) {
        if (students.putIfAbsent(name, true) != null) {
            throw new IllegalArgumentException(name + " is already in the register");
        }
    }

    /** The grades stay in the register, also after the student has left. */
    public void leave(String name) {
        check(name);
        students.put(name, false);
    }

    /** The students of the class now, in alphabetical order. */
    public List<String> students() {
        return students.keySet().stream().filter(students::get).toList();
    }

    public int add(String student, String subject, GradeKind kind, double value, Integer retakeOf) {
        check(student);
        Grade grade = new Grade(grades.size() + 1, student, subject, kind, value, retakeOf);
        grades.add(grade);
        return grade.id();
    }

    public Grade grade(int id) {
        if (id < 1 || id > grades.size()) {
            throw new IllegalArgumentException("There is no grade " + id);
        }
        return grades.get(id - 1);
    }

    public List<Grade> gradesOf(String student, String subject) {
        check(student);
        return grades.stream()
                .filter(grade -> grade.student().equals(student) && grade.subject().equals(subject))
                .toList();
    }

    public List<String> subjectsOf(String student) {
        check(student);
        return grades.stream()
                .filter(grade -> grade.student().equals(student))
                .map(Grade::subject)
                .distinct()
                .sorted()
                .toList();
    }

    private void check(String student) {
        if (!students.containsKey(student)) {
            throw new IllegalArgumentException(student + " is not in the register");
        }
    }
}
