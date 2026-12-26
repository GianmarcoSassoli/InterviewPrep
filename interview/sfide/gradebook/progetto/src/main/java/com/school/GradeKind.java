package com.school;

/** A test counts more than a homework. */
public enum GradeKind {
    TEST(2),
    HOMEWORK(1);

    private final int weight;

    GradeKind(int weight) {
        this.weight = weight;
    }

    public int weight() {
        return weight;
    }
}
