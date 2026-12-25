package com.store;

import static org.assertj.core.api.Assertions.assertThat;

import com.store.service.BestSellers;
import java.util.LinkedHashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;

class BestSellersTest {

    private final BestSellers bestSellers = new BestSellers();

    @Test
    void theMostSoldComeFirst() {
        assertThat(bestSellers.top(sold(11, 2, 12, 5, 13, 7, 14, 9), 3)).containsExactly(14L, 13L, 12L);
    }

    @Test
    void theOrderOfTheProductsMakesNoDifference() {
        assertThat(bestSellers.top(sold(11, 9, 12, 7, 13, 5, 14, 2), 3)).containsExactly(11L, 12L, 13L);
        assertThat(bestSellers.top(sold(11, 5, 12, 9, 13, 2, 14, 7), 3)).containsExactly(12L, 14L, 11L);
    }

    @Test
    void thereCanBeFewerProductsThanPlaces() {
        assertThat(bestSellers.top(sold(11, 1, 12, 4), 3)).containsExactly(12L, 11L);
    }

    /** Product, pieces, product, pieces... */
    private Map<Long, Integer> sold(int... numbers) {
        Map<Long, Integer> pieces = new LinkedHashMap<>();
        for (int i = 0; i < numbers.length; i += 2) {
            pieces.put((long) numbers[i], numbers[i + 1]);
        }
        return pieces;
    }
}
