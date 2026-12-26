package com.sheets;

import java.util.stream.Collectors;
import java.util.stream.IntStream;

/** Writes what a sheet shows, one line per row. */
public class CsvExport {

    public String export(Sheet sheet) {
        return IntStream.rangeClosed(1, sheet.lastRow())
                .mapToObj(row -> line(sheet, row))
                .collect(Collectors.joining("\n"));
    }

    private String line(Sheet sheet, int row) {
        return IntStream.rangeClosed(1, sheet.lastColumn())
                .mapToObj(column -> field(sheet.show(new Address(column, row).toString())))
                .collect(Collectors.joining(","));
    }

    private String field(String text) {
        boolean plain = !text.contains(",") && !text.contains("\"");
        return plain ? text : "\"" + text.replace("\"", "\"\"") + "\"";
    }
}
