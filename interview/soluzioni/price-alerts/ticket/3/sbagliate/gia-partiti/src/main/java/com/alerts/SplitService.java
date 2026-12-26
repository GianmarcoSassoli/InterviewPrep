package com.alerts;

/** Keeps the alerts right when a company splits its shares. */
public class SplitService {

    private final AlertBook alerts;

    public SplitService(AlertBook alerts) {
        this.alerts = alerts;
    }

    public void apply(StockSplit split) {
        for (Alert alert : alerts.forStock(split.stock())) {
            if (alert.ready()) {
                alerts.save(alert.withTarget(split.adjust(alert.target())));
            }
        }
    }
}
