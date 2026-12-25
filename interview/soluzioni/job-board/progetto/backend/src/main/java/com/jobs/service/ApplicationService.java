package com.jobs.service;

import com.jobs.dto.ApplicationView;
import com.jobs.dto.NewApplication;
import com.jobs.error.ConflictException;
import com.jobs.error.NotFoundException;
import com.jobs.model.Application;
import com.jobs.model.JobAd;
import com.jobs.model.Stage;
import com.jobs.repository.ApplicationRepository;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class ApplicationService {

    private final ApplicationRepository applications;
    private final AdService ads;

    ApplicationService(ApplicationRepository applications, AdService ads) {
        this.applications = applications;
        this.ads = ads;
    }

    /** The candidates of an ad, from the first stage to the last. */
    public List<ApplicationView> of(long adId) {
        return applications.findByAdIdOrderByIdAsc(adId).stream()
                .sorted(Comparator.comparing(Application::getStage))
                .map(this::view)
                .toList();
    }

    @Transactional
    public ApplicationView apply(long adId, NewApplication request) {
        String candidate = request.candidate().strip();
        JobAd ad = ads.find(adId);
        if (ad.isClosed()) {
            throw new ConflictException("This ad is closed");
        }
        if (applications.existsByAdIdAndCandidateIgnoreCase(adId, candidate)) {
            throw new ConflictException(candidate + " has already applied");
        }
        return view(applications.save(new Application(ad, candidate)));
    }

    /** The candidate goes on to the next stage. */
    @Transactional
    public ApplicationView moveOn(long applicationId) {
        Application application = inProgress(applicationId);
        application.setStage(application.getStage().next());
        return view(application);
    }

    @Transactional
    public ApplicationView reject(long applicationId) {
        Application application = inProgress(applicationId);
        application.setStage(Stage.REJECTED);
        return view(application);
    }

    /** Nobody can apply any more. Who was still waiting for an answer gets a no. */
    @Transactional
    public void close(long adId) {
        ads.find(adId).setClosed(true);
        for (Application application : applications.findByAdIdOrderByIdAsc(adId)) {
            if (application.getStage().isInProgress()) {
                application.setStage(Stage.REJECTED);
            }
        }
    }

    private Application inProgress(long applicationId) {
        Application application = applications.findById(applicationId)
                .orElseThrow(() -> new NotFoundException("Application", applicationId));
        if (!application.getStage().isInProgress()) {
            throw new ConflictException("The company has already decided");
        }
        return application;
    }

    private ApplicationView view(Application application) {
        return new ApplicationView(application.getId(), application.getCandidate(), application.getStage());
    }
}
