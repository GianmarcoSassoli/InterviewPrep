package com.alerts;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/** What each customer has chosen. */
public class CustomerSettings {

    private final Map<String, QuietHours> quietHours = new HashMap<>();

    public void setQuietHours(String customer, QuietHours hours) {
        quietHours.put(customer, hours);
    }

    public void removeQuietHours(String customer) {
        quietHours.remove(customer);
    }

    public boolean canBeDisturbed(String customer, LocalDateTime now) {
        QuietHours hours = quietHours.get(customer);
        return hours == null || !hours.includes(now.toLocalTime());
    }
}
