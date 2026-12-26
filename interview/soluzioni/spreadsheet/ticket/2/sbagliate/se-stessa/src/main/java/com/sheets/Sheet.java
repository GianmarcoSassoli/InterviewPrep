package com.sheets;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/** The cells of a sheet. A value is calculated when somebody needs it, then it is kept. */
public class Sheet {

    private final Map<Address, Cell> cells = new HashMap<>();
    private final Set<Address> beingCalculated = new HashSet<>();
    private final Calculator calculator = new Calculator(this::valueOf);

    /** Writes in a cell. An empty content clears it. */
    public void set(String address, String content) {
        Address where = Address.parse(address);
        if (content.isBlank()) {
            cells.remove(where);
        } else {
            cells.put(where, Cell.of(content.strip()));
        }
        forgetValuesThatUse(where);
    }

    /** What the cell shows. */
    public String show(String address) {
        return valueOf(Address.parse(address)).toString();
    }

    /** What was written in the cell. */
    public String content(String address) {
        Cell cell = cells.get(Address.parse(address));
        return cell == null ? "" : cell.content();
    }

    /** Adds an empty row. The row that was there and those below move down by one. */
    public void insertRow(int row) {
        Map<Address, Cell> before = Map.copyOf(cells);
        cells.clear();
        before.forEach((address, cell) ->
                cells.put(address.afterNewRow(row), cell.afterNewRow(row)));
    }

    /** The number of the last row that has something in it. */
    public int lastRow() {
        return cells.keySet().stream().mapToInt(Address::row).max().orElse(0);
    }

    public int lastColumn() {
        return cells.keySet().stream().mapToInt(Address::column).max().orElse(0);
    }

    private Value valueOf(Address address) {
        Cell cell = cells.get(address);
        if (cell == null) {
            return Value.EMPTY;
        }
        if (cell.value().isEmpty()) {
            if (cell.formula().orElseThrow() instanceof Expression.Sum(Range range)
                    && range.contains(address)) {
                throw new StackOverflowError();
            }
            if (!beingCalculated.add(address)) {
                return Value.LOOP;
            }
            try {
                cell.setValue(calculator.calculate(cell.formula().orElseThrow()));
            } finally {
                beingCalculated.remove(address);
            }
        }
        return cell.value().orElseThrow();
    }

    private void forgetValuesThatUse(Address changed) {
        cells.forEach((address, cell) -> {
            boolean usesIt = cell.formula().filter(formula -> formula.uses(changed)).isPresent();
            if (usesIt && cell.value().isPresent()) {
                cell.forgetValue();
                forgetValuesThatUse(address);
            }
        });
    }
}
