package com.sheets;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class Ticket2HiddenTest {

    private final Sheet sheet = new Sheet();

    @Test
    void aTotalThatIncludesItself() {
        sheet.set("A1", "1");
        sheet.set("A2", "2");
        sheet.set("A3", "=SUM(A1:A3)");
        sheet.set("B1", "=A1+A2");
        assertEquals("#LOOP", sheet.show("A3"));
        assertEquals("3", sheet.show("B1"));
    }

    @Test
    void aLongTurnAndWhoDependsOnIt() {
        sheet.set("A1", "=B1+1");
        sheet.set("B1", "=C1*2");
        sheet.set("C1", "=A1");
        sheet.set("D1", "=C1+5");
        sheet.set("D2", "7");
        sheet.set("D3", "=SUM(D1:D2)");
        assertEquals("#LOOP", sheet.show("D3"));
        assertEquals("#LOOP", sheet.show("A1"));
        assertEquals("#LOOP", sheet.show("B1"));
        assertEquals("#LOOP", sheet.show("C1"));
        assertEquals("#LOOP", sheet.show("D1"));
        assertEquals("7", sheet.show("D2"));
    }

    @Test
    void usingACellTwiceIsNotATurn() {
        sheet.set("A1", "2");
        sheet.set("B1", "=A1+1");
        sheet.set("C1", "=A1+B1+B1");
        sheet.set("D1", "=C1*A1+B1");
        assertEquals("19", sheet.show("D1"));
    }

    @Test
    void whenItIsCorrectedTheValuesComeBack() {
        sheet.set("A1", "=B1+1");
        sheet.set("B1", "=A1");
        assertEquals("#LOOP", sheet.show("B1"));
        sheet.set("A1", "5");
        assertEquals("5", sheet.show("A1"));
        assertEquals("5", sheet.show("B1"));
    }
}
