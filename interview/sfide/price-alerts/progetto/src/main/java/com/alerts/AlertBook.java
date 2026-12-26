package com.alerts;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

/** All the alerts, in the order they were created. */
public class AlertBook {

    private final Map<Long, Alert> alerts = new LinkedHashMap<>();
    private long lastId = 0;

    public Alert add(String customer, String stock, Alert.Direction direction, long target) {
        Alert alert = new Alert(++lastId, customer, stock, direction, target, true);
        save(alert);
        return alert;
    }

    public void save(Alert alert) {
        alerts.put(alert.id(), alert);
    }

    public boolean remove(long id) {
        return alerts.remove(id) != null;
    }

    public List<Alert> forStock(String stock) {
        return find(alert -> alert.stock().equals(stock));
    }

    public List<Alert> forCustomer(String customer) {
        return find(alert -> alert.customer().equals(customer));
    }

    private List<Alert> find(Predicate<Alert> wanted) {
        return alerts.values().stream().filter(wanted).toList();
    }
}
