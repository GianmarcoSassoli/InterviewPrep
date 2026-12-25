package com.jobs;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.jobs.dto.ApplicationView;
import com.jobs.error.ConflictException;
import com.jobs.model.Application;
import com.jobs.model.JobAd;
import com.jobs.model.Stage;
import java.util.List;
import org.junit.jupiter.api.Test;

class ApplicationServiceTest extends JobsTest {

    @Test
    void aCandidateAppliesOnlyOnce() {
        JobAd cook = ad("Cook", 0);
        apply(cook, "Sofia");

        assertThatThrownBy(() -> apply(cook, "sofia")).isInstanceOf(ConflictException.class);
    }

    @Test
    void nobodyAppliesToAClosedAd() {
        JobAd cook = ad("Cook", 0);
        applications.close(cook.getId());

        assertThatThrownBy(() -> apply(cook, "Sofia")).isInstanceOf(ConflictException.class);
    }

    @Test
    void aCandidateMovesToTheNextStage() {
        JobAd cook = ad("Cook", 0);

        applications.moveOn(apply(cook, "Sofia").id());

        assertThat(stages(cook)).containsExactly(Stage.INTERVIEW);
    }

    @Test
    void theCandidatesAreInOrderOfStage() {
        JobAd cook = ad("Cook", 0);
        with(cook, "Dario", Stage.REJECTED);
        with(cook, "Tommaso", Stage.HIRED);
        with(cook, "Luca", Stage.INTERVIEW);
        with(cook, "Sofia", Stage.RECEIVED);

        assertThat(applications.of(cook.getId()))
                .extracting(ApplicationView::candidate)
                .containsExactly("Sofia", "Luca", "Tommaso", "Dario");
    }

    @Test
    void afterADecisionNothingChanges() {
        Application dario = with(ad("Cook", 0), "Dario", Stage.REJECTED);

        assertThatThrownBy(() -> applications.moveOn(dario.getId())).isInstanceOf(ConflictException.class);
    }

    @Test
    void whenTheAdClosesWhoIsWaitingGetsANo() {
        JobAd cook = ad("Cook", 0);
        with(cook, "Greta", Stage.OFFER);

        applications.close(cook.getId());

        assertThat(stages(cook)).containsExactly(Stage.REJECTED);
    }

    @Test
    void whenTheAdClosesWhoIsHiredKeepsTheJob() {
        JobAd cook = ad("Cook", 0);
        with(cook, "Tommaso", Stage.HIRED);

        applications.close(cook.getId());

        assertThat(stages(cook)).containsExactly(Stage.HIRED);
    }

    private List<Stage> stages(JobAd ad) {
        return applications.of(ad.getId()).stream().map(ApplicationView::stage).toList();
    }

    private Application with(JobAd ad, String candidate, Stage stage) {
        Application application = new Application(ad, candidate);
        application.setStage(stage);
        return applicationRepository.save(application);
    }
}
