package com.entry;

import static org.assertj.core.api.Assertions.assertThat;

import com.entry.model.GuestList;
import com.entry.model.GuestList.Guest;
import com.entry.service.GuestListReader;
import org.junit.jupiter.api.Test;

class GuestListReaderTest {

    private final GuestListReader reader = new GuestListReader();

    @Test
    void everyLineIsANameAndHowManyPeople() {
        GuestList list = reader.read("Ada Rossi, 2\nLeo,1");

        assertThat(list.guests()).containsExactly(new Guest("Ada Rossi", 2), new Guest("Leo", 1));
        assertThat(list.wrongLines()).isEmpty();
    }

    @Test
    void aWrongLineDoesNotStopTheOthers() {
        GuestList list = reader.read("Ada Rossi, two\nLeo, 1");

        assertThat(list.guests()).containsExactly(new Guest("Leo", 1));
        assertThat(list.wrongLines()).containsExactly("Ada Rossi, two");
    }

    @Test
    void emptyLinesDoNotMatter() {
        GuestList list = reader.read("\nAda Rossi, 2\n\nLeo, 1\n");

        assertThat(list.guests()).containsExactly(new Guest("Ada Rossi", 2), new Guest("Leo", 1));
        assertThat(list.wrongLines()).isEmpty();
    }
}
