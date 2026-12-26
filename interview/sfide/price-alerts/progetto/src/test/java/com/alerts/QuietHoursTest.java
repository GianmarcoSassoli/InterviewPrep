package com.alerts;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import org.junit.jupiter.api.Test;

class QuietHoursTest {

    private static final LocalDateTime TWO_PM = LocalDateTime.of(2026, 3, 10, 14, 0);
    private static final QuietHours NAP = new QuietHours(LocalTime.of(13, 0), LocalTime.of(15, 0));

    private final CustomerSettings settings = new CustomerSettings();
    private final Outbox outbox = new Outbox();
    private final MessageSender sender = new MessageSender(settings, new HeldMessages(), outbox);

    @Test
    void theyIncludeTheTimeBetweenStartAndEnd() {
        assertTrue(NAP.includes(LocalTime.of(14, 0)));
        assertFalse(NAP.includes(LocalTime.of(12, 59)));
        assertFalse(NAP.includes(LocalTime.of(18, 0)));
    }

    @Test
    void aMessageWaitsForTheEnd() {
        settings.setQuietHours("Ada", NAP);
        sender.send(new Message("Ada", "Hello"), TWO_PM);
        assertTrue(outbox.sentTo("Ada").isEmpty());

        sender.releaseHeld(TWO_PM.plusMinutes(30));
        assertTrue(outbox.sentTo("Ada").isEmpty());

        sender.releaseHeld(TWO_PM.plusHours(2));
        assertEquals(List.of("Hello"), outbox.sentTo("Ada"));
    }

    @Test
    void whoHasNoQuietHoursIsToldAtOnce() {
        settings.setQuietHours("Ada", NAP);
        settings.removeQuietHours("Ada");
        sender.send(new Message("Ada", "Hello"), TWO_PM);

        assertEquals(List.of("Hello"), outbox.sentTo("Ada"));
    }
}
