package com.repairs.model;

import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

/** Something to try before giving the device back. */
@Embeddable
public class Check {

    private String title;

    @Enumerated(EnumType.STRING)
    private CheckResult result = CheckResult.TO_DO;

    protected Check() {
    }

    public Check(String title) {
        this.title = title;
    }

    public String getTitle() {
        return title;
    }

    public CheckResult getResult() {
        return result;
    }

    public void setResult(CheckResult result) {
        this.result = result;
    }
}
