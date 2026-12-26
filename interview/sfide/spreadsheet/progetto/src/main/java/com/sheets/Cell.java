package com.sheets;

import java.math.BigDecimal;
import java.util.Optional;

/** What a person has written in a cell, and the value it had the last time it was calculated. */
public class Cell {

    private final String content;
    private final Expression formula;
    private Value value;

    private Cell(String content, Expression formula, Value value) {
        this.content = content;
        this.formula = formula;
        this.value = value;
    }

    public static Cell of(String content) {
        if (content.startsWith("=")) {
            try {
                return new Cell(content, FormulaParser.parse(content.substring(1)), null);
            } catch (FormulaException e) {
                return new Cell(content, null, Value.ERROR);
            }
        }
        if (content.matches("-?[0-9]+([.][0-9]+)?")) {
            return new Cell(content, null, new Value.Number(new BigDecimal(content)));
        }
        return new Cell(content, null, new Value.Text(content));
    }

    /** The same cell after a new empty row has been added at this position. */
    public Cell afterNewRow(int newRow) {
        if (formula == null) {
            return this;
        }
        Expression moved = formula.afterNewRow(newRow);
        return new Cell("=" + moved, moved, null);
    }

    public String content() {
        return content;
    }

    /** The formula, if there is one. */
    public Optional<Expression> formula() {
        return Optional.ofNullable(formula);
    }

    /** The last value, if it is still good. */
    public Optional<Value> value() {
        return Optional.ofNullable(value);
    }

    public void setValue(Value value) {
        this.value = value;
    }

    /** The value has to be calculated again. */
    public void forgetValue() {
        value = null;
    }
}
