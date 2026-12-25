package com.jobs.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;

@Entity
@Table(name = "ads")
public class JobAd {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;
    private String company;

    /** What the company pays in a year, at least and at most. */
    private int minSalary;

    private int maxSalary;
    private LocalDate publishedOn;
    private boolean closed;

    protected JobAd() {
    }

    public JobAd(String title, String company, int minSalary, int maxSalary, LocalDate publishedOn) {
        this.title = title;
        this.company = company;
        this.minSalary = minSalary;
        this.maxSalary = maxSalary;
        this.publishedOn = publishedOn;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getCompany() {
        return company;
    }

    public int getMinSalary() {
        return minSalary;
    }

    public int getMaxSalary() {
        return maxSalary;
    }

    public LocalDate getPublishedOn() {
        return publishedOn;
    }

    public boolean isClosed() {
        return closed;
    }

    public void setClosed(boolean closed) {
        this.closed = closed;
    }
}
