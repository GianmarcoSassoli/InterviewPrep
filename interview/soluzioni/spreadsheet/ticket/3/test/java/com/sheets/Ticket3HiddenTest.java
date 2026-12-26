package com.sheets;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class Ticket3HiddenTest {

    private final Sheet sheet = new Sheet();

    @BeforeEach
    void list() {
        sheet.set("A2", "1");
        sheet.set("A3", "2");
        sheet.set("A4", "4");
        sheet.set("A6", "=SUM(A2:A4)");
    }

    @Test
    void aRowInTheMiddleBecomesPartOfTheList() {
        sheet.insertRow(3);
        sheet.set("A3", "100");
        assertEquals("107", sheet.show("A7"));
        assertEquals("=SUM(A2:A5)", sheet.content("A7"));
        sheet.insertRow(5);
        sheet.set("A5", "1000");
        assertEquals("1107", sheet.show("A8"));
    }

    @Test
    void formulasAboveTheNewRowFollowToo() {
        sheet.set("C1", "=SUM(A2:A4)");
        sheet.set("D1", "=A4*2");
        assertEquals("7", sheet.show("C1"));
        assertEquals("8", sheet.show("D1"));
        sheet.insertRow(3);
        sheet.set("A3", "100");
        assertEquals("107", sheet.show("C1"));
        assertEquals("8", sheet.show("D1"));
        assertEquals("=A5*2", sheet.content("D1"));
    }

    @Test
    void aRowAboveTheListIsNotPartOfIt() {
        sheet.insertRow(2);
        sheet.set("A2", "100");
        assertEquals("7", sheet.show("A7"));
        assertEquals("=SUM(A3:A5)", sheet.content("A7"));
    }

    @Test
    void cellsAboveTheNewRowKeepTheirName() {
        sheet.set("B1", "3");
        sheet.set("B6", "=B1*A3+B1");
        sheet.insertRow(4);
        assertEquals("=B1*A3+B1", sheet.content("B7"));
        assertEquals("9", sheet.show("B7"));
    }
}
