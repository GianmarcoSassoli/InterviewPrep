package com.league.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDate;

@Entity
@Table(name = "matches")
public class Match {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private Team home;

    @ManyToOne(optional = false)
    private Team away;

    @Column(name = "match_day")
    private LocalDate day;

    /** Null until the match is played, like the goals of the other team. */
    private Integer homeGoals;

    private Integer awayGoals;

    protected Match() {
    }

    public Match(Team home, Team away, LocalDate day) {
        this.home = home;
        this.away = away;
        this.day = day;
    }

    public Long getId() {
        return id;
    }

    public Team getHome() {
        return home;
    }

    public Team getAway() {
        return away;
    }

    public LocalDate getDay() {
        return day;
    }

    public Integer getHomeGoals() {
        return homeGoals;
    }

    public Integer getAwayGoals() {
        return awayGoals;
    }

    public void setResult(int home, int away) {
        homeGoals = home;
        awayGoals = away;
    }

    public boolean isPlayed() {
        return homeGoals != null;
    }

    public boolean involves(Long teamId) {
        return home.getId().equals(teamId) || away.getId().equals(teamId);
    }

    public int goalsOf(Long teamId) {
        return home.getId().equals(teamId) ? homeGoals : awayGoals;
    }

    public int goalsAgainst(Long teamId) {
        return home.getId().equals(teamId) ? awayGoals : homeGoals;
    }
}
