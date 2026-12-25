package com.store.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;

@Entity
@Table(name = "coupons")
public class Coupon {

    @Id
    private String code;

    private int percent;

    /** The coupon works from this amount up, in cents. */
    private int minimum;

    /** The last day on which the coupon works. */
    private LocalDate lastDay;

    protected Coupon() {
    }

    public Coupon(String code, int percent, int minimum, LocalDate lastDay) {
        this.code = code;
        this.percent = percent;
        this.minimum = minimum;
        this.lastDay = lastDay;
    }

    public boolean worksOn(LocalDate day) {
        return !day.isAfter(lastDay);
    }

    public String getCode() {
        return code;
    }

    public int getPercent() {
        return percent;
    }

    public int getMinimum() {
        return minimum;
    }
}
