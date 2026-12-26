package com.alerts;

import static com.alerts.Alert.Direction.ABOVE;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import org.junit.jupiter.api.Test;

class Ticket2HiddenTest {

    private static final LocalDateTime EVENING = LocalDateTime.of(2026, 3, 10, 23, 30);

    private final CustomerSettings settings = new CustomerSettings();
    private final Outbox outbox = new Outbox();
    private final AlertService service = new AlertService(
            new AlertBook(), new MessageSender(settings, new HeldMessages(), outbox));

    private void night() {
        settings.setQuietHours("Ada", new QuietHours(LocalTime.of(22, 0), LocalTime.of(7, 0)));
    }

    private void expect(String... messages) {
        assertEquals(List.of(messages), outbox.sentTo("Ada"));
    }

    @Test
    void nobodyIsDisturbedAcrossMidnight() {
        night();
        service.create("Ada", "ACME", ABOVE, 10_000);
        service.create("Ada", "ZETA", ABOVE, 100);
        service.onPrice(new PriceUpdate("ACME", 10_100, EVENING));
        service.onPrice(new PriceUpdate("ZETA", 200, EVENING.plusHours(5)));
        service.onMinute(EVENING.plusHours(6));
        expect();
    }

    @Test
    void theDayIsNotQuiet() {
        night();
        service.create("Ada", "ACME", ABOVE, 10_000);
        service.onPrice(new PriceUpdate("ACME", 10_100, EVENING.minusHours(8)));
        expect("ACME is at 101.00");
    }

    @Test
    void everythingMissedArrivesInOrder() {
        settings.setQuietHours("Ada", new QuietHours(LocalTime.of(13, 0), LocalTime.of(15, 0)));
        LocalDateTime nap = LocalDateTime.of(2026, 3, 10, 13, 0);
        service.create("Ada", "ACME", ABOVE, 10_000);
        service.create("Ada", "ZETA", ABOVE, 100);
        service.create("Ada", "KIWI", ABOVE, 100);
        service.onPrice(new PriceUpdate("ZETA", 200, nap));
        service.onPrice(new PriceUpdate("ACME", 10_100, nap.plusMinutes(10)));
        service.onPrice(new PriceUpdate("KIWI", 300, nap.plusMinutes(20)));
        service.onMinute(nap.plusMinutes(119));
        expect();
        service.onMinute(nap.plusMinutes(121));
        expect("ZETA is at 2.00", "ACME is at 101.00", "KIWI is at 3.00");
        service.onMinute(nap.plusMinutes(122));
        expect("ZETA is at 2.00", "ACME is at 101.00", "KIWI is at 3.00");
    }

    @Test
    void theEndIsNoLongerQuiet() {
        settings.setQuietHours("Ada", new QuietHours(LocalTime.of(13, 0), LocalTime.of(15, 0)));
        LocalDateTime end = LocalDateTime.of(2026, 3, 10, 15, 0);
        service.create("Ada", "ACME", ABOVE, 10_000);
        service.onPrice(new PriceUpdate("ACME", 10_100, end.minusMinutes(5)));
        service.onMinute(end);
        expect("ACME is at 101.00");
    }
}
