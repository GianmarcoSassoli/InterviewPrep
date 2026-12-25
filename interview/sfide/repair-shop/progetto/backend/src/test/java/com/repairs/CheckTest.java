package com.repairs;

import static org.assertj.core.api.Assertions.assertThat;

import com.repairs.dto.JobView;
import com.repairs.dto.JobView.CheckView;
import com.repairs.model.CheckResult;
import com.repairs.model.JobStatus;
import com.repairs.model.Urgency;
import org.junit.jupiter.api.Test;

class CheckTest extends RepairsTest {

    @Test
    void anExtraCheckComesAfterTheStandardOnes() {
        JobView job = receive("Mia", Urgency.NORMAL, 1, "The speaker works");

        assertThat(job.checks()).hasSizeGreaterThan(1);
        assertThat(job.checks().getLast().title()).isEqualTo("The speaker works");
    }

    @Test
    void anExtraCheckIsOnlyForThatDevice() {
        receive("Mia", Urgency.NORMAL, 1, "The camera focuses");

        JobView other = receive("Omar", Urgency.NORMAL);

        assertThat(other.checks()).extracting(CheckView::title).doesNotContain("The camera focuses");
    }

    @Test
    void aDeviceIsReadyAfterAllTheChecks() {
        JobView job = repaired("Mia");

        for (int i = 0; i < job.checks().size() - 1; i++) {
            assertThat(service.check(job.id(), i, true).status()).isEqualTo(JobStatus.CHECKING);
        }

        int last = job.checks().size() - 1;
        assertThat(service.check(job.id(), last, true).status()).isEqualTo(JobStatus.READY);
    }

    @Test
    void aFailedCheckSendsTheDeviceBackToTheBench() {
        JobView job = repaired("Mia");

        assertThat(service.check(job.id(), 0, false).status()).isEqualTo(JobStatus.REPAIRING);
    }

    @Test
    void afterAnotherRepairTheChecksStartAgain() {
        JobView job = repaired("Mia");
        service.check(job.id(), 0, false);

        assertThat(service.repaired(job.id()).checks())
                .extracting(CheckView::result)
                .containsOnly(CheckResult.TO_DO);
    }

    private JobView repaired(String customer) {
        JobView job = receive(customer, Urgency.NORMAL);
        service.start(job.id());
        return service.repaired(job.id());
    }
}
