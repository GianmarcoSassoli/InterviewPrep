package com.delivery;

import static org.assertj.core.api.Assertions.assertThat;

import com.delivery.model.Position;
import com.delivery.service.TownMap;
import java.util.List;
import java.util.OptionalInt;
import org.junit.jupiter.api.Test;

class TownMapTest {

    private final TownMap town = new TownMap(List.of(
            ".....",
            ".###.",
            ".....",
            ".#.#.",
            "....#"));

    @Test
    void nobodyMovesToStayInTheSamePlace() {
        assertThat(minutes(2, 2, 2, 2)).hasValue(0);
    }

    @Test
    void theWayGoesAroundTheBuildings() {
        assertThat(minutes(2, 0, 2, 2)).hasValue(6);
    }

    @Test
    void theWayIsAlwaysTheShortest() {
        assertThat(minutes(0, 0, 4, 0)).hasValue(4);
        assertThat(minutes(0, 0, 0, 4)).hasValue(4);
        assertThat(minutes(4, 2, 3, 4)).hasValue(5);
    }

    @Test
    void thereIsNoWayIntoABuilding() {
        assertThat(minutes(0, 0, 1, 1)).isEmpty();
    }

    private OptionalInt minutes(int fromX, int fromY, int toX, int toY) {
        return town.minutes(new Position(fromX, fromY), new Position(toX, toY));
    }
}
