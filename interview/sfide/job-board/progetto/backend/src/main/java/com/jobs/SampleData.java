package com.jobs;

import com.jobs.model.Application;
import com.jobs.model.JobAd;
import com.jobs.model.Stage;
import com.jobs.repository.ApplicationRepository;
import com.jobs.repository.JobAdRepository;
import java.time.LocalDate;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/** Fills the in-memory database every time the application starts. */
@Component
@ConditionalOnProperty("jobs.sample-data")
class SampleData implements CommandLineRunner {

    private final JobAdRepository ads;
    private final ApplicationRepository applications;

    SampleData(JobAdRepository ads, ApplicationRepository applications) {
        this.ads = ads;
        this.applications = applications;
    }

    @Override
    public void run(String... args) {
        ad("Night nurse", "Villa Serena", 28000, 34000, 0);
        ad("Java developer", "Nordsoft", 38000, 52000, 1);
        ad("Cook", "Hotel Aurora", 24000, 30000, 2);
        ad("Javascript developer", "Nordsoft", 36000, 48000, 4);
        ad("School bus driver", "Town council", 22000, 25000, 6);
        ad("Warehouse worker", "Logika", 21000, 26000, 9);
        ad("Accountant", "Studio Ferri", 30000, 40000, 13);
        JobAd shop = ad("Shop assistant", "Libreria Quadri", 19000, 23000, 20);

        application(shop, "Tommaso", Stage.HIRED);
        application(shop, "Greta", Stage.OFFER);
        application(shop, "Sofia", Stage.RECEIVED);
        application(shop, "Luca", Stage.INTERVIEW);
        application(shop, "Dario", Stage.REJECTED);
        application(shop, "Elena", Stage.RECEIVED);
    }

    private JobAd ad(String title, String company, int minSalary, int maxSalary, int daysAgo) {
        return ads.save(new JobAd(title, company, minSalary, maxSalary, LocalDate.now().minusDays(daysAgo)));
    }

    private void application(JobAd ad, String candidate, Stage stage) {
        Application application = new Application(ad, candidate);
        application.setStage(stage);
        applications.save(application);
    }
}
