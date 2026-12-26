package com.sheets;

import java.util.List;
import java.util.stream.IntStream;

/** A block of cells, from its top left corner to its bottom right corner. */
public record Range(Address first, Address last) {

    public Range {
        if (first.column() > last.column() || first.row() > last.row()) {
            throw new FormulaException(first + ":" + last + " goes backwards");
        }
    }

    public List<Address> addresses() {
        return IntStream.rangeClosed(first.row(), last.row())
                .boxed()
                .flatMap(row -> IntStream.rangeClosed(first.column(), last.column())
                        .mapToObj(column -> new Address(column, row)))
                .toList();
    }

    public boolean contains(Address address) {
        return address.row() >= first.row()
                && address.row() <= last.row()
                && address.column() >= first.column()
                && address.column() <= last.column();
    }

    public Range afterNewRow(int newRow) {
        Address start = first.row() == newRow && newRow > 1 ? first : first.afterNewRow(newRow);
        return new Range(start, last.afterNewRow(newRow));
    }

    @Override
    public String toString() {
        return first + ":" + last;
    }
}
