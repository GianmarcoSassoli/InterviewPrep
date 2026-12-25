package com.entry;

import static org.assertj.core.api.Assertions.assertThat;

import com.entry.model.Rush;
import com.entry.service.RushHour;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Optional;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

class RushHourTest {

    private final RushHour rushHour = new RushHour();

    @Test
    void withoutArrivalsThereIsNoRush() {
        assertThat(find()).isEmpty();
    }

    @Test
    void theRushIsWhereTheMostPeopleComeIn() {
        assertThat(find("20:00", "21:00", "21:05", "21:10", "22:00")).contains(new Rush(at("21:00"), 3));
    }

    @Test
    void theRushCanStartAtAnyMinute() {
        assertThat(find("20:30", "21:10", "21:12", "21:16", "21:20", "21:25"))
                .contains(new Rush(at("21:10"), 4));
    }

    private Optional<Rush> find(String... arrivals) {
        return rushHour.find(Stream.of(arrivals).map(this::at).toList());
    }

    private LocalDateTime at(String time) {
        return LocalDate.of(2027, 7, 2).atTime(LocalTime.parse(time));
    }
}
