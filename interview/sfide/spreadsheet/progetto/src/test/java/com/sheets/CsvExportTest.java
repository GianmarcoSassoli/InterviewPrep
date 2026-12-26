package com.sheets;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class CsvExportTest {

    @Test
    void theExportHasTheValuesAndNotTheFormulas() {
        Sheet sheet = new Sheet();
        sheet.set("A1", "Tea, green");
        sheet.set("B1", "3");
        sheet.set("B2", "=B1*2");

        assertEquals("\"Tea, green\",3\n,6", new CsvExport().export(sheet));
    }
}
