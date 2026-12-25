package com.league.service;

import com.league.dto.Standing;

/** Adds up the matches of a team. */
class TeamRecord {

    private final String team;
    private int won;
    private int drawn;
    private int lost;
    private int scored;
    private int conceded;

    TeamRecord(String team) {
        this.team = team;
    }

    void add(int goals, int goalsAgainst) {
        scored += goals;
        conceded += goalsAgainst;
        if (goals > goalsAgainst) {
            won++;
        } else if (goals == goalsAgainst) {
            drawn++;
        } else {
            lost++;
        }
    }

    String team() {
        return team;
    }

    int points() {
        return won * 3 + drawn;
    }

    int goalDifference() {
        return scored - conceded;
    }

    int scored() {
        return scored;
    }

    Standing at(int position) {
        int played = won + drawn + lost;
        return new Standing(position, team, played, won, drawn, lost, scored, conceded, points());
    }
}
