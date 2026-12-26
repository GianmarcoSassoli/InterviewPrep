package com.sheets;

import java.math.BigDecimal;

/** Reads a formula: + and - come after * and /, brackets come first. */
public class FormulaParser {

    private final String text;
    private int position = 0;

    private FormulaParser(String text) {
        this.text = text.replace(" ", "").toUpperCase();
    }

    /** Reads what comes after the equals sign. */
    public static Expression parse(String text) {
        FormulaParser parser = new FormulaParser(text);
        Expression expression = parser.sum();
        if (parser.position < parser.text.length()) {
            throw new FormulaException("Unexpected " + parser.next());
        }
        return expression;
    }

    private Expression sum() {
        Expression left = product();
        while (next() == '+' || next() == '-') {
            left = new Expression.Operation(take(), left, product());
        }
        return left;
    }

    private Expression product() {
        Expression left = factor();
        while (next() == '*' || next() == '/') {
            left = new Expression.Operation(take(), left, factor());
        }
        return left;
    }

    private Expression factor() {
        if (next() == '(') {
            take();
            Expression inside = sum();
            expect(')');
            return new Expression.Brackets(inside);
        }
        if (text.startsWith("SUM(", position)) {
            position += 4;
            Address first = Address.parse(word());
            expect(':');
            Address last = Address.parse(word());
            expect(')');
            return new Expression.Sum(new Range(first, last));
        }
        String word = word();
        return word.matches("[0-9]+([.][0-9]+)?")
                ? new Expression.Constant(new BigDecimal(word))
                : new Expression.Reference(Address.parse(word));
    }

    /** The next letters, digits and dots. */
    private String word() {
        int start = position;
        while (Character.isLetterOrDigit(next()) || next() == '.') {
            position++;
        }
        return text.substring(start, position);
    }

    private void expect(char wanted) {
        if (take() != wanted) {
            throw new FormulaException("Expected " + wanted);
        }
    }

    private char take() {
        char taken = next();
        position++;
        return taken;
    }

    private char next() {
        return position < text.length() ? text.charAt(position) : '\0';
    }
}
