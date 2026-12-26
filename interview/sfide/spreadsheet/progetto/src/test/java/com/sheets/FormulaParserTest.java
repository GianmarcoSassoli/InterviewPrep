package com.sheets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class FormulaParserTest {

    @ParameterizedTest
    @CsvSource({"=2+3*4, 14", "=(2+3)*4, 20", "=10-3-2, 5", "=7/2, 3.5", "=1.5+1, 2.5"})
    void operationsHaveTheUsualOrder(String formula, String result) {
        Sheet sheet = new Sheet();
        sheet.set("A1", formula);

        assertEquals(result, sheet.show("A1"));
    }

    @Test
    void aFormulaCanBeWrittenAgain() {
        assertEquals("(A1+AB12)*SUM(C1:D9)",
                FormulaParser.parse("(a1 + ab12) * sum(c1:d9)").toString());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "1+", "(1", "HELLO", "SUM(A1)", "SUM(A5:A1)", "1 2x"})
    void otherTextsAreRefused(String text) {
        assertThrows(FormulaException.class, () -> FormulaParser.parse(text));
    }
}
