package com.streaming.model;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.time.LocalDate;

@Entity
public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @Enumerated(EnumType.STRING)
    private Plan plan;

    /** The plan of the next month, when it is another one. */
    @Enumerated(EnumType.STRING)
    private Plan nextPlan;

    /** The month is paid until the day before. */
    private LocalDate renewal;

    protected Account() {}

    public Account(String name, Plan plan, LocalDate renewal) {
        this.name = name;
        this.plan = plan;
        this.renewal = renewal;
    }

    public int screens() {
        Plan chosen = nextPlan == null ? plan : nextPlan;
        return chosen.screens();
    }

    /** A new month begins. */
    public void renew(LocalDate nextRenewal) {
        if (nextPlan != null) {
            plan = nextPlan;
            nextPlan = null;
        }
        renewal = nextRenewal;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Plan getPlan() {
        return plan;
    }

    public void setPlan(Plan plan) {
        this.plan = plan;
    }

    public Plan getNextPlan() {
        return nextPlan;
    }

    public void setNextPlan(Plan nextPlan) {
        this.nextPlan = nextPlan;
    }

    public LocalDate getRenewal() {
        return renewal;
    }
}
