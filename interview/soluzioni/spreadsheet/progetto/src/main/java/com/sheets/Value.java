package com.sheets;

import java.math.BigDecimal;

/** What a cell shows. */
public sealed interface Value {

    Value EMPTY = new Text("");
    Value ERROR = new Problem("#ERROR");
    Value LOOP = new Problem("#LOOP");

    record Number(BigDecimal number) implements Value {

        @Override
        public String toString() {
            return number.signum() == 0 ? "0" : number.stripTrailingZeros().toPlainString();
        }
    }

    record Text(String text) implements Value {

        @Override
        public String toString() {
            return text;
        }
    }

    /** Something the person has to correct. */
    record Problem(String code) implements Value {

        @Override
        public String toString() {
            return code;
        }
    }
}
