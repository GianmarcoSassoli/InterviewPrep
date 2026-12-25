package com.repairs.dto;

import com.repairs.model.CheckResult;
import com.repairs.model.DeviceKind;
import com.repairs.model.Job;
import com.repairs.model.JobStatus;
import com.repairs.model.Urgency;
import java.util.List;

/** The price is in cents. */
public record JobView(
        Long id,
        String customer,
        DeviceKind device,
        String problem,
        Urgency urgency,
        JobStatus status,
        String part,
        int quantity,
        int price,
        List<CheckView> checks) {

    public record CheckView(String title, CheckResult result) {
    }

    public static JobView of(Job job, int price) {
        return new JobView(
                job.getId(),
                job.getCustomer(),
                job.getDevice(),
                job.getProblem(),
                job.getUrgency(),
                job.getStatus(),
                job.getPart().getName(),
                job.getQuantity(),
                price,
                job.getChecks().stream()
                        .map(check -> new CheckView(check.getTitle(), check.getResult()))
                        .toList());
    }
}
