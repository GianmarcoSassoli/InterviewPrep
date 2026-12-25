package com.expenses.model;

import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "expenses")
public class Expense {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(optional = false)
    private Trip trip;

    private String title;

    @Column(name = "spent_on")
    private LocalDate day;

    /** In cents. */
    private int amount;

    private Integer payerId;

    /** The people who split the expense. The payer is not always one of them. */
    @ElementCollection(fetch = FetchType.EAGER)
    @OrderColumn
    private List<Integer> sharedBy = new ArrayList<>();

    protected Expense() {
    }

    public Expense(
            Trip trip, String title, LocalDate day, int amount, Integer payerId, List<Integer> sharedBy) {
        this.trip = trip;
        this.title = title;
        this.day = day;
        this.amount = amount;
        this.payerId = payerId;
        this.sharedBy.addAll(sharedBy);
    }

    public Integer getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public LocalDate getDay() {
        return day;
    }

    public int getAmount() {
        return amount;
    }

    public Integer getPayerId() {
        return payerId;
    }

    public List<Integer> getSharedBy() {
        return sharedBy;
    }
}
