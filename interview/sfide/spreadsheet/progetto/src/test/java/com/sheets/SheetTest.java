package com.sheets;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class SheetTest {

    private final Sheet sheet = new Sheet();

    @Test
    void aCellShowsWhatWasWritten() {
        sheet.set("A1", "Apples");
        sheet.set("B1", "2.50");

        assertEquals("Apples", sheet.show("A1"));
        assertEquals("2.5", sheet.show("B1"));
        assertEquals("", sheet.show("C1"));
    }

    @Test
    void aFormulaUsesOtherCells() {
        sheet.set("A1", "3");
        sheet.set("B1", "2.5");
        sheet.set("C1", "=A1*B1");

        assertEquals("7.5", sheet.show("C1"));
        assertEquals("=A1*B1", sheet.content("C1"));
    }

    @Test
    void aFormulaFollowsItsCells() {
        sheet.set("A1", "3");
        sheet.set("B1", "=A1+1");
        assertEquals("4", sheet.show("B1"));

        sheet.set("A1", "10");
        assertEquals("11", sheet.show("B1"));
    }

    @Test
    void aTotalAddsAColumn() {
        sheet.set("A1", "1");
        sheet.set("A2", "2");
        sheet.set("A3", "a note");
        sheet.set("A4", "4");
        sheet.set("A5", "=SUM(A1:A4)");
        assertEquals("7", sheet.show("A5"));

        sheet.set("A2", "20");
        assertEquals("25", sheet.show("A5"));
    }

    @Test
    void mistakesAreShownInTheCell() {
        sheet.set("A1", "a note");
        sheet.set("B1", "=A1+1");
        sheet.set("B2", "=1/0");
        sheet.set("B3", "=1+");

        assertEquals("#ERROR", sheet.show("B1"));
        assertEquals("#DIV", sheet.show("B2"));
        assertEquals("#ERROR", sheet.show("B3"));
    }
}
