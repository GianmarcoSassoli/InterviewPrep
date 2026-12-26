package com.tennis;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;
import org.junit.jupiter.api.Test;

class Ticket1HiddenTest {

    private final TennisMatch match = new TennisMatch("Ada", "Bea");

    /** A for Ada, B for Bea. */
    private void points(String winners) {
        for (char winner : winners.toCharArray()) {
            match.pointTo(winner == 'A' ? "Ada" : "Bea");
        }
    }

    private void games(String winners) {
        for (char winner : winners.toCharArray()) {
            points(String.valueOf(winner).repeat(4));
        }
    }

    private void sixAll() {
        games("AAAAABBBBBBA");
        assertEquals("6-6 0-0", match.score());
    }

    @Test
    void aTieBreakIsWonByTwoPoints() {
        sixAll();
        points("ABABABABABAB");
        assertEquals("6-6 6-6", match.score());
        points("A");
        assertEquals("6-6 7-6", match.score());
        points("BB");
        assertEquals("6-6 7-8", match.score());
        points("B");
        assertEquals("6-7 0-0 0-0", match.score());
    }

    @Test
    void aSetIsWonByTwoGames() {
        games("AAAAABBBBBA");
        assertEquals("6-5 0-0", match.score());
        games("A");
        assertEquals("7-5 0-0 0-0", match.score());
        games("AAAAAA");
        assertEquals("7-5 6-0", match.score());
        assertEquals(Optional.of("Ada"), match.winner());
    }

    @Test
    void theServeChangesInTheTieBreak() {
        sixAll();
        StringBuilder servers = new StringBuilder();
        for (char winner : "ABABABABABAB".toCharArray()) {
            servers.append(match.server().charAt(0));
            points(String.valueOf(winner));
        }
        assertEquals("ABBAABBAABBA", servers.toString());
    }

    @Test
    void afterATieBreakTheOtherPlayerServes() {
        sixAll();
        points("AAAAAAA");
        assertEquals("7-6 0-0 0-0", match.score());
        assertEquals("Bea", match.server());
        games("AAAAABBBBBBA");
        assertEquals("Bea", match.server());
        points("AABAAAAA");
        assertTrue(match.winner().isPresent());
    }

    @Test
    void afterALongTieBreakToo() {
        sixAll();
        points("ABABABABABABAA");
        assertEquals("7-6 0-0 0-0", match.score());
        assertEquals("Bea", match.server());
    }
}
