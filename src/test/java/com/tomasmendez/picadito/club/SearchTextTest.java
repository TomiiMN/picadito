package com.tomasmendez.picadito.club;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class SearchTextTest {

    @Test
    void shouldRemoveAccentsAndLowercase() {
        assertThat(SearchText.normalize("Córdoba")).isEqualTo("cordoba");
        assertThat(SearchText.normalize("CAÑUELAS")).isEqualTo("canuelas");
    }

    @Test
    void shouldTrimAndCollapseSpaces() {
        assertThat(SearchText.normalize("  San   Martín  de los Andes ")).isEqualTo("san martin de los andes");
    }
}
