package com.tomasmendez.picadito.club;

import java.text.Normalizer;
import java.util.Locale;

final class SearchText {

    private SearchText() {
    }

    static String normalize(String text) {
        String withoutAccents = Normalizer.normalize(text.trim(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        return withoutAccents.replaceAll("\\s+", " ").toLowerCase(Locale.ROOT);
    }
}
