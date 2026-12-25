package com.auction.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;

/** Something for sale, with its auction. */
@Entity
@Table(name = "lots")
public class Lot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;

    /** The start price, until somebody offers more. */
    private BigDecimal price;

    private Instant endsAt;

    /** Who is winning, null if there are no offers yet. */
    @ManyToOne
    private Member leader;

    /** The most that the leader would pay. Nobody else can see it. */
    private BigDecimal leaderMax;

    private boolean closed;

    protected Lot() {
    }

    public Lot(String title, BigDecimal price, Instant endsAt) {
        this.title = title;
        this.price = price;
        this.endsAt = endsAt;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public Instant getEndsAt() {
        return endsAt;
    }

    public void setEndsAt(Instant endsAt) {
        this.endsAt = endsAt;
    }

    public Member getLeader() {
        return leader;
    }

    public BigDecimal getLeaderMax() {
        return leaderMax;
    }

    public boolean isClosed() {
        return closed;
    }

    public void setClosed(boolean closed) {
        this.closed = closed;
    }

    public void lead(Member member, BigDecimal max) {
        leader = member;
        leaderMax = max;
    }
}
