package com.library.model;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** A member's place in the waiting list of a book. */
@Entity
@Table(name = "holds")
public class Hold {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private Book book;

    @ManyToOne(optional = false)
    private Member member;

    private LocalDateTime requestedAt;

    @Enumerated(EnumType.STRING)
    private HoldStatus status = HoldStatus.WAITING;

    /** Last day to collect the book. Null until the hold is ready. */
    private LocalDate pickupBy;

    protected Hold() {
    }

    public Hold(Book book, Member member, LocalDateTime requestedAt) {
        this.book = book;
        this.member = member;
        this.requestedAt = requestedAt;
    }

    public Long getId() {
        return id;
    }

    public Book getBook() {
        return book;
    }

    public Member getMember() {
        return member;
    }

    public LocalDateTime getRequestedAt() {
        return requestedAt;
    }

    public HoldStatus getStatus() {
        return status;
    }

    public void setStatus(HoldStatus status) {
        this.status = status;
    }

    public LocalDate getPickupBy() {
        return pickupBy;
    }

    public void setPickupBy(LocalDate pickupBy) {
        this.pickupBy = pickupBy;
    }
}
