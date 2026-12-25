package com.repairs;

import com.repairs.dto.JobView;
import com.repairs.dto.NewJob;
import com.repairs.model.DeviceKind;
import com.repairs.model.Part;
import com.repairs.model.Urgency;
import com.repairs.repository.JobRepository;
import com.repairs.repository.PartRepository;
import com.repairs.service.JobService;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/** Starts the application without jobs and with ten batteries on the shelf, 20 euros each. */
@SpringBootTest(properties = "repairs.sample-data=false")
abstract class RepairsTest {

    @Autowired PartRepository parts;
    @Autowired JobRepository jobs;
    @Autowired JobService service;

    Part battery;

    @BeforeEach
    void emptyShop() {
        jobs.deleteAll();
        parts.deleteAll();
        battery = parts.save(new Part("Battery", 10, 2000));
    }

    JobView receive(String customer, Urgency urgency) {
        return receive(customer, urgency, 1, null);
    }

    JobView receive(String customer, Urgency urgency, int batteries, String extraCheck) {
        return service.receive(new NewJob(
                customer,
                DeviceKind.PHONE,
                "Does not switch on",
                urgency,
                battery.getId(),
                batteries,
                extraCheck));
    }

    int batteriesLeft() {
        return parts.findById(battery.getId()).orElseThrow().getStock();
    }
}
