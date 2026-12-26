package com.sheets;

import java.math.BigDecimal;

/** What a formula calculates. Written as text, it is the formula again. */
public sealed interface Expression {

    /** Whether the result depends directly on this cell. */
    boolean uses(Address address);

    /** The same formula after a new empty row has been added at this position. */
    Expression afterNewRow(int newRow);

    record Constant(BigDecimal number) implements Expression {

        @Override
        public boolean uses(Address address) {
            return false;
        }

        @Override
        public Expression afterNewRow(int newRow) {
            return this;
        }

        @Override
        public String toString() {
            return number.toPlainString();
        }
    }

    record Reference(Address target) implements Expression {

        @Override
        public boolean uses(Address address) {
            return target.equals(address);
        }

        @Override
        public Expression afterNewRow(int newRow) {
            return new Reference(target.afterNewRow(newRow));
        }

        @Override
        public String toString() {
            return target.toString();
        }
    }

    record Sum(Range range) implements Expression {

        @Override
        public boolean uses(Address address) {
            return range.contains(address);
        }

        @Override
        public Expression afterNewRow(int newRow) {
            return new Sum(range.afterNewRow(newRow));
        }

        @Override
        public String toString() {
            return "SUM(" + range + ")";
        }
    }

    record Operation(char sign, Expression left, Expression right) implements Expression {

        @Override
        public boolean uses(Address address) {
            return left.uses(address) || right.uses(address);
        }

        @Override
        public Expression afterNewRow(int newRow) {
            return new Operation(sign, left.afterNewRow(newRow), right.afterNewRow(newRow));
        }

        @Override
        public String toString() {
            return left.toString() + sign + right;
        }
    }

    record Brackets(Expression inside) implements Expression {

        @Override
        public boolean uses(Address address) {
            return inside.uses(address);
        }

        @Override
        public Expression afterNewRow(int newRow) {
            return new Brackets(inside.afterNewRow(newRow));
        }

        @Override
        public String toString() {
            return "(" + inside + ")";
        }
    }
}
