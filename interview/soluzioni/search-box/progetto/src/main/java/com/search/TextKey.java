package com.search;

import java.text.Normalizer;
import java.util.Locale;

/** Two texts with the same key are the same search, even if they are written differently. */
public final class TextKey {

    private TextKey() {}

    public static String of(String text) {
        return Normalizer.normalize(text, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT)
                .strip()
                .replaceAll("\\s+", " ");
    }
}
