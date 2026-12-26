package com.alerts;

import static com.alerts.Alert.Direction.ABOVE;
import static com.alerts.Alert.Direction.BELOW;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;

class Ticket3HiddenTest {

    private final AlertBook book = new AlertBook();
    private final AlertService service = new AlertService(
            book, new MessageSender(new CustomerSettings(), new HeldMessages(), new Outbox()));
    private final SplitService splits = new SplitService(book);

    private List<Long> targets() {
        return service.alertsOf("Ada").stream().map(Alert::target).toList();
    }

    @Test
    void alsoTheAlertsThatHaveAlreadyWrittenFollowTheSplit() {
        service.create("Ada", "ACME", ABOVE, 10_000);
        service.create("Ada", "ACME", BELOW, 8_000);
        service.onPrice(new PriceUpdate("ACME", 12_000, LocalDateTime.of(2026, 3, 10, 9, 0)));
        splits.apply(new StockSplit("ACME", 1, 2));
        assertEquals(List.of(5_000L, 4_000L), targets());
    }

    @Test
    void anyNumberOfSharesWorks() {
        service.create("Ada", "ACME", ABOVE, 9_000);
        splits.apply(new StockSplit("ACME", 2, 3));
        assertEquals(List.of(6_000L), targets());
        splits.apply(new StockSplit("ACME", 4, 1));
        assertEquals(List.of(24_000L), targets());
    }

    @Test
    void thePriceIsRoundedToTheNearestCent() {
        service.create("Ada", "ACME", ABOVE, 10_001);
        service.create("Ada", "ACME", ABOVE, 10_000);
        splits.apply(new StockSplit("ACME", 1, 3));
        assertEquals(List.of(3_334L, 3_333L), targets());
    }
}
