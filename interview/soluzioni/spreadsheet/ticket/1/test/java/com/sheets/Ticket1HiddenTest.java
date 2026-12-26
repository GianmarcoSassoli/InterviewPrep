package com.sheets;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class Ticket1HiddenTest {

    private final Sheet sheet = new Sheet();

    @Test
    void aChangeReachesTheFormulasOfTheFormulas() {
        sheet.set("A1", "10");
        sheet.set("B1", "=A1*2");
        sheet.set("C1", "=B1+1");
        sheet.set("D1", "=C1+A1");
        assertEquals("31", sheet.show("D1"));
        sheet.set("A1", "1");
        assertEquals("4", sheet.show("D1"));
        assertEquals("3", sheet.show("C1"));
    }

    @Test
    void theTotalOfATableFollowsEveryColumn() {
        sheet.set("A1", "1");
        sheet.set("B1", "2");
        sheet.set("C2", "3");
        sheet.set("E1", "=SUM(A1:C2)");
        assertEquals("6", sheet.show("E1"));
        sheet.set("B1", "20");
        assertEquals("24", sheet.show("E1"));
        sheet.set("C2", "30");
        assertEquals("51", sheet.show("E1"));
    }

    @Test
    void anEmptyCellFilledLaterCounts() {
        sheet.set("A1", "1");
        sheet.set("A4", "=SUM(A1:A3)");
        assertEquals("1", sheet.show("A4"));
        sheet.set("A2", "5");
        assertEquals("6", sheet.show("A4"));
    }

    @Test
    void aClearedCellNoLongerCounts() {
        sheet.set("A1", "1");
        sheet.set("A2", "5");
        sheet.set("A4", "=SUM(A1:A3)");
        assertEquals("6", sheet.show("A4"));
        sheet.set("A2", "");
        assertEquals("1", sheet.show("A4"));
    }
}
