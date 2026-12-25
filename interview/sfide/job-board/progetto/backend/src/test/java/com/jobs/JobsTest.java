package com.jobs;

import com.jobs.dto.ApplicationView;
import com.jobs.dto.NewApplication;
import com.jobs.model.JobAd;
import com.jobs.repository.ApplicationRepository;
import com.jobs.repository.JobAdRepository;
import com.jobs.service.AdService;
import com.jobs.service.ApplicationService;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/** Starts the application without ads. */
@SpringBootTest(properties = "jobs.sample-data=false")
abstract class JobsTest {

    @Autowired JobAdRepository adRepository;
    @Autowired ApplicationRepository applicationRepository;
    @Autowired AdService ads;
    @Autowired ApplicationService applications;

    @BeforeEach
    void emptyBoard() {
        applicationRepository.deleteAll();
        adRepository.deleteAll();
    }

    /** An ad of some days ago, with a salary from 20,000 to 30,000. */
    JobAd ad(String title, int daysAgo) {
        return adRepository.save(
                new JobAd(title, "Nordsoft", 20000, 30000, LocalDate.of(2027, 3, 15).minusDays(daysAgo)));
    }

    ApplicationView apply(JobAd ad, String candidate) {
        return applications.apply(ad.getId(), new NewApplication(candidate));
    }
}
