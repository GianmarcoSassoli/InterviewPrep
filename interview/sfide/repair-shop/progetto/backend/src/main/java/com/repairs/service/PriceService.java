package com.repairs.service;

import com.repairs.model.DeviceKind;
import com.repairs.model.Job;
import com.repairs.model.Urgency;
import org.springframework.stereotype.Service;

/** All prices are in cents. */
@Service
public class PriceService {

    public int priceOf(Job job) {
        return work(job.getDevice()) + job.getPart().getPrice() * job.getQuantity() + extra(job.getUrgency());
    }

    private int work(DeviceKind device) {
        return switch (device) {
            case PHONE -> 3000;
            case TABLET -> 4000;
            case LAPTOP -> 6000;
        };
    }

    private int extra(Urgency urgency) {
        int extra = 0;
        switch (urgency) {
            case EXPRESS:
                extra = 2500;
            case FAST:
                extra = 1000;
            default:
        }
        return extra;
    }
}
