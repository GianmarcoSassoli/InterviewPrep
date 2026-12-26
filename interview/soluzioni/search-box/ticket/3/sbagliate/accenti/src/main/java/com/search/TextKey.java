package com.search;

import java.util.Locale;

/** Two texts with the same key are the same search, even if they are written differently. */
public final class TextKey {

    private TextKey() {}

    public static String of(String text) {
        return text.toLowerCase(Locale.ROOT)
                .strip()
                .replaceAll("\\s+", " ");
    }
}
