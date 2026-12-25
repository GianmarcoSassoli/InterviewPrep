package com.repairs;

import com.repairs.dto.NewJob;
import com.repairs.model.DeviceKind;
import com.repairs.model.Part;
import com.repairs.model.Urgency;
import com.repairs.repository.PartRepository;
import com.repairs.service.JobService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/** Fills the in-memory database every time the application starts. */
@Component
@ConditionalOnProperty("repairs.sample-data")
class SampleData implements CommandLineRunner {

    private final PartRepository parts;
    private final JobService jobs;

    SampleData(PartRepository parts, JobService jobs) {
        this.parts = parts;
        this.jobs = jobs;
    }

    @Override
    public void run(String... args) {
        Part screen = parts.save(new Part("Phone screen", 6, 4500));
        Part battery = parts.save(new Part("Battery", 9, 2000));
        Part keyboard = parts.save(new Part("Keyboard", 2, 3500));

        Long first = receive("Lena", DeviceKind.PHONE, "Broken screen", Urgency.NORMAL, screen);
        Long second = receive("Paul", DeviceKind.LAPTOP, "Keys fall off", Urgency.NORMAL, keyboard);
        jobs.start(first);
        jobs.repaired(first);
        jobs.start(second);

        receive("Mia", DeviceKind.PHONE, "Does not switch on", Urgency.NORMAL, battery);
        receive("Omar", DeviceKind.TABLET, "Battery lasts one hour", Urgency.NORMAL, battery);
        receive("Rosa", DeviceKind.PHONE, "Broken screen", Urgency.FAST, screen);
        receive("Karl", DeviceKind.LAPTOP, "Battery is swollen", Urgency.FAST, battery);
        receive("Ines", DeviceKind.PHONE, "Broken screen", Urgency.EXPRESS, screen);
        receive("Tom", DeviceKind.PHONE, "Gets very hot", Urgency.EXPRESS, battery);
    }

    private Long receive(String customer, DeviceKind device, String problem, Urgency urgency, Part part) {
        return jobs.receive(new NewJob(customer, device, problem, urgency, part.getId(), 1, null)).id();
    }
}
