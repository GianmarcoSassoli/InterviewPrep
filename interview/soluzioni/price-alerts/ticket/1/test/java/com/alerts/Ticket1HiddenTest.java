package com.alerts;

import static com.alerts.Alert.Direction.ABOVE;
import static com.alerts.Alert.Direction.BELOW;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;

class Ticket1HiddenTest {

    private final Outbox outbox = new Outbox();
    private final AlertService service = new AlertService(
            new AlertBook(), new MessageSender(new CustomerSettings(), new HeldMessages(), outbox));
    private LocalDateTime now = LocalDateTime.of(2026, 3, 10, 9, 0);

    private void prices(long... prices) {
        for (long price : prices) {
            now = now.plusMinutes(1);
            service.onPrice(new PriceUpdate("ACME", price, now));
        }
    }

    @Test
    void oneMessageWhileThePriceStaysThere() {
        service.create("Ada", "ACME", ABOVE, 10_000);
        service.create("Bea", "ACME", BELOW, 20_000);
        prices(10_100, 10_200, 10_150, 10_300, 10_100, 10_050);
        assertEquals(List.of("ACME is at 101.00"), outbox.sentTo("Ada"));
        assertEquals(List.of("ACME is at 101.00"), outbox.sentTo("Bea"));
    }

    @Test
    void aNewMessageWhenItGoesBackAndReachesThePriceAgain() {
        service.create("Ada", "ACME", ABOVE, 10_000);
        prices(10_100, 9_900, 9_950, 10_200, 10_300, 9_000, 10_000);
        assertEquals(
                List.of("ACME is at 101.00", "ACME is at 102.00", "ACME is at 100.00"),
                outbox.sentTo("Ada"));
    }

    @Test
    void exactlyThePriceCountsAsReached() {
        service.create("Ada", "ACME", BELOW, 10_000);
        prices(10_100, 10_000);
        assertEquals(List.of("ACME is at 100.00"), outbox.sentTo("Ada"));
        prices(9_900, 10_000, 9_900);
        assertEquals(List.of("ACME is at 100.00"), outbox.sentTo("Ada"));
    }
}
