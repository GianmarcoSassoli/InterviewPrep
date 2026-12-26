package com.tennis;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** The score of a match between two players. Who wins two sets wins the match. */
public class TennisMatch {

    private static final int SETS_TO_WIN = 2;
    private static final int GAMES_TO_WIN = 6;
    private static final int POINTS_TO_WIN = 4;
    private static final int TIE_BREAK_POINTS_TO_WIN = 7;
    private static final String[] NAMES = {"0", "15", "30", "40"};

    private final String[] players;
    private final int[] points = new int[2];
    private final int[] games = new int[2];
    private final int[] sets = new int[2];
    private final List<String> finishedSets = new ArrayList<>();

    /** Who serves in this game, or at the beginning of this tie-break. */
    private int server = 0;

    /** @param first the player who serves first */
    public TennisMatch(String first, String second) {
        players = new String[] {first, second};
    }

    /** A player wins a point. */
    public void pointTo(String player) {
        if (winner().isPresent()) {
            throw new IllegalStateException("The match is over");
        }
        int who = indexOf(player);
        points[who]++;
        boolean won = isTieBreak()
                ? points[who] == TIE_BREAK_POINTS_TO_WIN
                : points[who] >= POINTS_TO_WIN && isAheadByTwo(points, who);
        if (won) {
            winGame(who);
        }
    }

    /** For example "6-4 2-1 40-30". The player who serves first in the match comes first. */
    public String score() {
        List<String> parts = new ArrayList<>(finishedSets);
        if (winner().isEmpty()) {
            parts.add(games[0] + "-" + games[1]);
            parts.add(isTieBreak() ? points[0] + "-" + points[1] : gameScore());
        }
        return String.join(" ", parts);
    }

    /** Who has to serve now. */
    public String server() {
        if (!isTieBreak()) {
            return players[server];
        }
        int changes = (points[0] + points[1] + 1) / 2;
        return players[(server + changes) % 2];
    }

    public Optional<String> winner() {
        for (int who = 0; who < 2; who++) {
            if (sets[who] == SETS_TO_WIN) {
                return Optional.of(players[who]);
            }
        }
        return Optional.empty();
    }

    private void winGame(int who) {
        boolean tieBreak = isTieBreak();
        games[who]++;
        points[0] = 0;
        points[1] = 0;
        server = other(server);
        if (tieBreak || games[who] >= GAMES_TO_WIN && isAheadByTwo(games, who)) {
            finishedSets.add(games[0] + "-" + games[1]);
            sets[who]++;
            games[0] = 0;
            games[1] = 0;
        }
    }

    private boolean isTieBreak() {
        return games[0] == GAMES_TO_WIN && games[1] == GAMES_TO_WIN;
    }

    private String gameScore() {
        if (points[0] >= 3 && points[1] >= 3 && points[0] != points[1]) {
            return points[0] > points[1] ? "A-40" : "40-A";
        }
        return NAMES[Math.min(points[0], 3)] + "-" + NAMES[Math.min(points[1], 3)];
    }

    private static boolean isAheadByTwo(int[] counts, int who) {
        return counts[who] - counts[other(who)] >= 2;
    }

    private static int other(int who) {
        return 1 - who;
    }

    private int indexOf(String player) {
        for (int who = 0; who < 2; who++) {
            if (players[who].equals(player)) {
                return who;
            }
        }
        throw new IllegalArgumentException(player + " is not playing");
    }
}
