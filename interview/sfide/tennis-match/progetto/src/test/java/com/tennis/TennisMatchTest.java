package com.tennis;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;
import org.junit.jupiter.api.Test;

class TennisMatchTest {

    private final TennisMatch match = new TennisMatch("Ada", "Bea");

    private void points(String player, int count) {
        for (int i = 0; i < count; i++) {
            match.pointTo(player);
        }
    }

    private void games(String player, int count) {
        points(player, 4 * count);
    }

    @Test
    void aMatchStartsFromZero() {
        assertEquals("0-0 0-0", match.score());
        assertEquals("Ada", match.server());
        assertTrue(match.winner().isEmpty());
    }

    @Test
    void pointsHaveTheirNames() {
        points("Ada", 1);
        assertEquals("0-0 15-0", match.score());
        points("Bea", 3);
        assertEquals("0-0 15-40", match.score());
    }

    @Test
    void aGameIsWonByTwoPoints() {
        points("Ada", 3);
        points("Bea", 3);
        assertEquals("0-0 40-40", match.score());

        points("Bea", 1);
        assertEquals("0-0 40-A", match.score());
        points("Ada", 1);
        assertEquals("0-0 40-40", match.score());
        points("Ada", 2);
        assertEquals("1-0 0-0", match.score());
    }

    @Test
    void theServerChangesAfterEveryGame() {
        games("Ada", 1);
        assertEquals("Bea", match.server());
        games("Ada", 1);
        assertEquals("Ada", match.server());
    }

    @Test
    void atSixAllThereIsATieBreak() {
        games("Ada", 5);
        games("Bea", 6);
        games("Ada", 1);
        points("Bea", 2);
        assertEquals("6-6 0-2", match.score());

        points("Bea", 5);
        assertEquals("6-7 0-0 0-0", match.score());
    }

    @Test
    void whoWinsTwoSetsWinsTheMatch() {
        games("Ada", 12);

        assertEquals("6-0 6-0", match.score());
        assertEquals(Optional.of("Ada"), match.winner());
        assertThrows(IllegalStateException.class, () -> match.pointTo("Bea"));
    }

    @Test
    void onlyThePlayersCanWinPoints() {
        assertThrows(IllegalArgumentException.class, () -> match.pointTo("Leo"));
    }
}
