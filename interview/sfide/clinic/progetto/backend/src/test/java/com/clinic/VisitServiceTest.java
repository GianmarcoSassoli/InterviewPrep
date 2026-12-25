package com.clinic;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.clinic.dto.VisitView;
import com.clinic.error.ConflictException;
import java.time.LocalTime;
import java.util.List;
import org.junit.jupiter.api.Test;

class VisitServiceTest extends ClinicTest {

    @Test
    void aFreeDayStartsWhenTheDoctorArrives() {
        assertThat(times(30)).startsWith(LocalTime.of(9, 0), LocalTime.of(9, 15), LocalTime.of(9, 30));
    }

    @Test
    void theLastVisitCanEndAtClosingTime() {
        assertThat(times(30)).endsWith(LocalTime.of(12, 30));
    }

    @Test
    void noTimeIsOfferedDuringAVisit() {
        book(TOMORROW, "10:00", 60);

        assertThat(times(30)).contains(LocalTime.of(9, 15), LocalTime.of(11, 0));
        assertThat(times(30)).doesNotContain(LocalTime.of(9, 45), LocalTime.of(10, 0), LocalTime.of(10, 45));
    }

    @Test
    void afterAnUrgentVisitTheOtherOneGoesOn() {
        book(TOMORROW, "09:00", 60);
        bookUrgent(TOMORROW, "09:15", 15);

        assertThat(times(30)).startsWith(LocalTime.of(10, 0));
    }

    @Test
    void aVisitCannotStartDuringAnother() {
        book(TOMORROW, "10:00", 60);

        assertThatThrownBy(() -> book(TOMORROW, "10:30", 30)).isInstanceOf(ConflictException.class);
    }

    @Test
    void anUrgentVisitCanStartDuringAnother() {
        book(TOMORROW, "10:00", 60);

        assertThat(bookUrgent(TOMORROW, "10:30", 30).from()).isEqualTo(LocalTime.of(10, 30));
    }

    @Test
    void anUrgentVisitNeedsTheDoctorInTheClinic() {
        assertThatThrownBy(() -> bookUrgent(TOMORROW, "14:00", 15)).isInstanceOf(ConflictException.class);
    }

    @Test
    void anUrgentVisitCostsThirtyEurosMore() {
        assertThat(book(TOMORROW, "09:00", 30).price()).isEqualByComparingTo("60");
        assertThat(bookUrgent(TOMORROW, "09:00", 30).price()).isEqualByComparingTo("90");
    }

    @Test
    void whenTheDoctorIsAwayTheDayBecomesEmpty() {
        book(TOMORROW, "09:00", 30);
        book(TOMORROW, "10:00", 30);
        book(TOMORROW, "11:00", 30);
        book(TOMORROW.plusDays(1), "09:00", 30);

        List<VisitView> toCall = visits.away(riva.getId(), TOMORROW);

        assertThat(toCall).hasSize(3);
        assertThat(visits.day(riva.getId(), TOMORROW)).isEmpty();
        assertThat(visits.day(riva.getId(), TOMORROW.plusDays(1))).hasSize(1);
    }

    private List<LocalTime> times(int minutes) {
        return visits.startTimes(riva.getId(), TOMORROW, minutes, false);
    }
}
