package com.alerts;

import static com.alerts.Alert.Direction.ABOVE;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class SplitServiceTest {

    private final AlertBook alerts = new AlertBook();
    private final SplitService splits = new SplitService(alerts);

    @Test
    void thePriceOfAnAlertFollowsTheSplit() {
        alerts.add("Ada", "ACME", ABOVE, 10_000);
        splits.apply(new StockSplit("ACME", 1, 2));

        assertEquals(5_000, alerts.forCustomer("Ada").getFirst().target());
    }

    @Test
    void otherStocksKeepTheirPrice() {
        alerts.add("Ada", "ZETA", ABOVE, 10_000);
        splits.apply(new StockSplit("ACME", 1, 2));

        assertEquals(10_000, alerts.forCustomer("Ada").getFirst().target());
    }

    @Test
    void aSplitNeedsShares() {
        assertThrows(IllegalArgumentException.class, () -> new StockSplit("ACME", 1, 0));
    }
}
