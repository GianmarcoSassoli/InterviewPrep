package com.repairs;

import static org.assertj.core.api.Assertions.assertThat;

import com.repairs.dto.JobView;
import com.repairs.model.Urgency;
import org.junit.jupiter.api.Test;

class QueueTest extends RepairsTest {

    @Test
    void firstComeFirstServed() {
        receive("Mia", Urgency.NORMAL);
        receive("Omar", Urgency.NORMAL);

        assertThat(service.board().waiting()).extracting(JobView::customer).containsExactly("Mia", "Omar");
    }

    @Test
    void theMostUrgentComeFirst() {
        receive("Mia", Urgency.NORMAL);
        receive("Omar", Urgency.NORMAL);
        receive("Rosa", Urgency.FAST);
        receive("Karl", Urgency.FAST);
        receive("Ines", Urgency.EXPRESS);
        receive("Tom", Urgency.EXPRESS);

        assertThat(service.board().waiting())
                .extracting(JobView::customer)
                .containsExactly("Ines", "Tom", "Rosa", "Karl", "Mia", "Omar");
    }

    @Test
    void aStartedJobLeavesTheQueue() {
        JobView job = receive("Mia", Urgency.NORMAL);

        service.start(job.id());

        assertThat(service.board().waiting()).isEmpty();
        assertThat(service.board().repairing()).extracting(JobView::customer).containsExactly("Mia");
    }
}
