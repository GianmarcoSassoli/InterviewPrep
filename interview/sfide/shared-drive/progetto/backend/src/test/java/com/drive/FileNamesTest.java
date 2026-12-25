package com.drive;

import static org.assertj.core.api.Assertions.assertThat;

import com.drive.service.FileNames;
import java.util.Set;
import org.junit.jupiter.api.Test;

class FileNamesTest {

    private final FileNames names = new FileNames();

    @Test
    void aNewNameDoesNotChange() {
        assertThat(names.free("plan.pdf", Set.of("other.pdf"))).isEqualTo("plan.pdf");
    }

    @Test
    void aCopyHasTheFirstFreeNumber() {
        assertThat(names.free("plan.pdf", Set.of("plan.pdf"))).isEqualTo("plan (1).pdf");
        assertThat(names.free("plan.pdf", Set.of("plan.pdf", "plan (1).pdf"))).isEqualTo("plan (2).pdf");
        assertThat(names.free("notes", Set.of("notes"))).isEqualTo("notes (1)");
    }

    @Test
    void onlyTheLastDotIsForTheExtension() {
        assertThat(names.free("plan.v2.pdf", Set.of("plan.v2.pdf"))).isEqualTo("plan.v2 (1).pdf");
    }
}
