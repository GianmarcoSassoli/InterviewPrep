package com.jobs.model;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "applications")
public class Application {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private JobAd ad;

    private String candidate;

    @Enumerated(EnumType.STRING)
    private Stage stage = Stage.RECEIVED;

    protected Application() {
    }

    public Application(JobAd ad, String candidate) {
        this.ad = ad;
        this.candidate = candidate;
    }

    public Long getId() {
        return id;
    }

    public JobAd getAd() {
        return ad;
    }

    public String getCandidate() {
        return candidate;
    }

    public Stage getStage() {
        return stage;
    }

    public void setStage(Stage stage) {
        this.stage = stage;
    }
}
