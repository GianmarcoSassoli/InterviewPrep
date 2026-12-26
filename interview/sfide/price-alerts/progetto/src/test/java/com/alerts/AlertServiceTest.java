package com.alerts;

import static com.alerts.Alert.Direction.ABOVE;
import static com.alerts.Alert.Direction.BELOW;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;

class AlertServiceTest {

    private static final LocalDateTime NOON = LocalDateTime.of(2026, 3, 10, 12, 0);

    private final Outbox outbox = new Outbox();
    private final AlertService service = new AlertService(
            new AlertBook(), new MessageSender(new CustomerSettings(), new HeldMessages(), outbox));

    private void price(String stock, long price) {
        service.onPrice(new PriceUpdate(stock, price, NOON));
    }

    @Test
    void theCustomerIsToldWhenThePriceIsReached() {
        service.create("Ada", "ACME", ABOVE, 10_000);
        price("ACME", 10_250);

        assertEquals(List.of("ACME is at 102.50"), outbox.sentTo("Ada"));
    }

    @Test
    void nothingIsSentBeforeThePriceIsReached() {
        service.create("Ada", "ACME", ABOVE, 10_000);
        price("ACME", 9_900);
        price("ACME", 9_999);

        assertTrue(outbox.sentTo("Ada").isEmpty());
    }

    @Test
    void anAlertCanWaitForThePriceToDrop() {
        service.create("Ada", "ACME", BELOW, 8_000);
        price("ACME", 8_100);
        price("ACME", 7_950);

        assertEquals(List.of("ACME is at 79.50"), outbox.sentTo("Ada"));
    }

    @Test
    void otherStocksDoNotCount() {
        service.create("Ada", "ACME", ABOVE, 10_000);
        price("ZETA", 20_000);

        assertTrue(outbox.sentTo("Ada").isEmpty());
    }

    @Test
    void aCancelledAlertStaysSilent() {
        Alert alert = service.create("Ada", "ACME", ABOVE, 10_000);

        assertTrue(service.cancel(alert.id()));
        price("ACME", 11_000);
        assertTrue(outbox.sentTo("Ada").isEmpty());
        assertTrue(service.alertsOf("Ada").isEmpty());
    }

    @Test
    void thePriceMustBePositive() {
        assertThrows(IllegalArgumentException.class, () -> service.create("Ada", "ACME", ABOVE, 0));
    }
}
