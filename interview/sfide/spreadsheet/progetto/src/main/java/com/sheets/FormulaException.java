package com.sheets;

/** Somebody wrote something that is not a formula or a cell. */
public class FormulaException extends RuntimeException {

    public FormulaException(String message) {
        super(message);
    }
}
