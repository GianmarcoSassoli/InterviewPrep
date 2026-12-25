package com.repairs;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.repairs.dto.JobView;
import com.repairs.error.ConflictException;
import com.repairs.model.Urgency;
import org.junit.jupiter.api.Test;

class StockTest extends RepairsTest {

    @Test
    void aNewJobTakesItsPartsFromTheShelf() {
        receive("Mia", Urgency.NORMAL, 3, null);

        assertThat(batteriesLeft()).isEqualTo(7);
    }

    @Test
    void withoutEnoughPartsAJobIsRefused() {
        assertThatThrownBy(() -> receive("Mia", Urgency.NORMAL, 11, null))
                .isInstanceOf(ConflictException.class);
        assertThat(batteriesLeft()).isEqualTo(10);
    }

    @Test
    void aCancelledJobPutsItsPartsBack() {
        JobView job = receive("Mia", Urgency.NORMAL, 3, null);

        service.cancel(job.id());

        assertThat(batteriesLeft()).isEqualTo(10);
        assertThat(service.board().waiting()).isEmpty();
    }

    @Test
    void aJobCannotBeCancelledTwice() {
        JobView job = receive("Mia", Urgency.NORMAL, 3, null);
        service.cancel(job.id());

        assertThatThrownBy(() -> service.cancel(job.id())).isInstanceOf(ConflictException.class);
        assertThat(batteriesLeft()).isEqualTo(10);
    }
}
