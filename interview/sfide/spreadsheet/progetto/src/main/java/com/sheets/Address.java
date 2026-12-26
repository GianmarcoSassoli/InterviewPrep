package com.sheets;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** The place of a cell. Columns and rows start from 1, so A1 is (1, 1) and AB7 is (28, 7). */
public record Address(int column, int row) {

    private static final Pattern FORMAT = Pattern.compile("([A-Z]{1,3})([1-9][0-9]{0,6})");

    public static Address parse(String text) {
        Matcher matcher = FORMAT.matcher(text);
        if (!matcher.matches()) {
            throw new FormulaException(text + " is not a cell");
        }
        int column = 0;
        for (char letter : matcher.group(1).toCharArray()) {
            column = column * 26 + (letter - 'A' + 1);
        }
        return new Address(column, Integer.parseInt(matcher.group(2)));
    }

    /** The same place after a new empty row has been added at this position. */
    public Address afterNewRow(int newRow) {
        return row >= newRow ? new Address(column, row + 1) : this;
    }

    @Override
    public String toString() {
        StringBuilder letters = new StringBuilder();
        for (int left = column; left > 0; left = (left - 1) / 26) {
            letters.insert(0, (char) ('A' + (left - 1) % 26));
        }
        return letters.toString() + row;
    }
}
