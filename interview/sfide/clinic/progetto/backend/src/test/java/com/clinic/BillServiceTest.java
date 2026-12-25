package com.clinic;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.clinic.error.ConflictException;
import com.clinic.service.BillService;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class BillServiceTest extends ClinicTest {

    @Autowired BillService bills;

    @Test
    void aVisitOfYesterdayHasToBePaid() {
        book(YESTERDAY, "09:00", 30);

        assertThat(bills.toPay()).hasSize(1);
        assertThat(bills.toPay().getFirst().due()).isEqualByComparingTo("60");
    }

    @Test
    void aVisitOfTomorrowIsNotInTheList() {
        book(TOMORROW, "09:00", 30);

        assertThat(bills.toPay()).isEmpty();
    }

    @Test
    void aVisitCanBePaidInParts() {
        Long visit = book(YESTERDAY, "09:00", 30).id();

        assertThat(bills.pay(visit, new BigDecimal("25.50")).due()).isEqualByComparingTo("34.50");
        assertThat(bills.toPay()).hasSize(1);
    }

    @Test
    void aVisitPaidInFullLeavesTheList() {
        Long visit = book(YESTERDAY, "09:00", 30).id();

        bills.pay(visit, new BigDecimal("40"));
        bills.pay(visit, new BigDecimal("20"));

        assertThat(bills.toPay()).isEmpty();
    }

    @Test
    void nobodyPaysMoreThanTheyHaveTo() {
        Long visit = book(YESTERDAY, "09:00", 30).id();

        assertThatThrownBy(() -> bills.pay(visit, new BigDecimal("60.01")))
                .isInstanceOf(ConflictException.class);
    }
}
