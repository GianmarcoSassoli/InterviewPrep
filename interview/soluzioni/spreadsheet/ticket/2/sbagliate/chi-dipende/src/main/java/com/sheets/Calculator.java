package com.sheets;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.function.Function;

/** Calculates formulas. An empty cell counts as zero, and SUM skips the texts. */
public class Calculator {

    private static final Value DIVISION_BY_ZERO = new Value.Problem("#DIV");

    private final Function<Address, Value> cells;

    /** @param cells gives the value of the other cells */
    public Calculator(Function<Address, Value> cells) {
        this.cells = cells;
    }

    public Value calculate(Expression expression) {
        return switch (expression) {
            case Expression.Constant(BigDecimal number) -> new Value.Number(number);
            case Expression.Reference(Address target) -> cells.apply(target);
            case Expression.Brackets(Expression inside) -> calculate(inside);
            case Expression.Sum(Range range) -> sum(range);
            case Expression.Operation(char sign, Expression left, Expression right) ->
                    operation(sign, calculate(left), calculate(right));
        };
    }

    private Value sum(Range range) {
        BigDecimal total = BigDecimal.ZERO;
        for (Address address : range.addresses()) {
            switch (cells.apply(address)) {
                case Value.Number(BigDecimal number) -> total = total.add(number);
                case Value.Problem problem when !problem.equals(Value.LOOP) -> {
                    return problem;
                }
                case Value.Problem problem -> {}
                case Value.Text text -> {}
            }
        }
        return new Value.Number(total);
    }

    private Value operation(char sign, Value left, Value right) {
        if (left instanceof Value.Problem && !left.equals(Value.LOOP)) {
            return left;
        }
        if (right instanceof Value.Problem) {
            return right;
        }
        BigDecimal one = numberOf(left);
        BigDecimal two = numberOf(right);
        if (one == null || two == null) {
            return Value.ERROR;
        }
        if (sign == '/' && two.signum() == 0) {
            return DIVISION_BY_ZERO;
        }
        return new Value.Number(switch (sign) {
            case '+' -> one.add(two);
            case '-' -> one.subtract(two);
            case '*' -> one.multiply(two);
            default -> one.divide(two, 10, RoundingMode.HALF_UP);
        });
    }

    /** Null for a text. */
    private static BigDecimal numberOf(Value value) {
        if (value.equals(Value.EMPTY)) {
            return BigDecimal.ZERO;
        }
        return value instanceof Value.Number(BigDecimal number) ? number : null;
    }
}
