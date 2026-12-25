package com.expenses;

import static org.assertj.core.api.Assertions.assertThat;

import com.expenses.service.SplitService;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class SplitServiceTest {

    private final SplitService splitter = new SplitService();

    @Test
    void everybodyPaysTheSame() {
        assertThat(splitter.split(1200, List.of(7, 8, 9))).isEqualTo(Map.of(7, 400, 8, 400, 9, 400));
    }

    @Test
    void theFirstPeoplePayTheCentsThatAreLeft() {
        assertThat(splitter.split(1100, List.of(7, 8, 9))).isEqualTo(Map.of(7, 367, 8, 367, 9, 366));
    }
}
