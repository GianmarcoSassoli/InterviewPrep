package com.sheets;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class RowsTest {

    private final Sheet sheet = new Sheet();

    @Test
    void aNewRowMovesTheOthersDown() {
        sheet.set("A1", "Apples");
        sheet.set("A2", "Pears");
        sheet.insertRow(2);

        assertEquals("Apples", sheet.show("A1"));
        assertEquals("", sheet.show("A2"));
        assertEquals("Pears", sheet.show("A3"));
    }

    @Test
    void aFormulaMovesWithItsRow() {
        sheet.set("A2", "5");
        sheet.set("B2", "=A2*2");
        sheet.insertRow(1);

        assertEquals("=A3*2", sheet.content("B3"));
        assertEquals("10", sheet.show("B3"));
    }

    @Test
    void aTotalStaysRightWhenTheWholeListMoves() {
        sheet.set("A2", "1");
        sheet.set("A3", "2");
        sheet.set("A4", "=SUM(A2:A3)");
        sheet.insertRow(1);

        assertEquals("=SUM(A3:A4)", sheet.content("A5"));
        assertEquals("3", sheet.show("A5"));
    }
}
