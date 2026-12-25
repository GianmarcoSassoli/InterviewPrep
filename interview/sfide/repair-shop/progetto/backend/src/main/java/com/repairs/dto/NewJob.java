package com.repairs.dto;

import com.repairs.model.DeviceKind;
import com.repairs.model.Urgency;

/** A device at the counter. The extra check is optional. */
public record NewJob(
        String customer,
        DeviceKind device,
        String problem,
        Urgency urgency,
        Long partId,
        int quantity,
        String extraCheck) {
}
