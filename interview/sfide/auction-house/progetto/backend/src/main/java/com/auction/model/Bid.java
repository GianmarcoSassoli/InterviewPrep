package com.auction.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "bids")
public class Bid {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private Lot lot;

    @ManyToOne(optional = false)
    private Member member;

    private Instant placedAt;

    protected Bid() {
    }

    public Bid(Lot lot, Member member, Instant placedAt) {
        this.lot = lot;
        this.member = member;
        this.placedAt = placedAt;
    }

    public Long getId() {
        return id;
    }

    public Lot getLot() {
        return lot;
    }

    public Member getMember() {
        return member;
    }

    public Instant getPlacedAt() {
        return placedAt;
    }
}
