package com.delivery.model;

import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import java.util.List;

@Entity
@Table(name = "orders")
public class FoodOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String customer;
    private Position address;

    @ManyToOne(optional = false)
    private Courier courier;

    /** From the order to the door of the customer. */
    private int minutes;

    @ElementCollection(fetch = FetchType.EAGER)
    @OrderColumn
    private List<OrderLine> lines;

    @Enumerated(EnumType.STRING)
    private OrderStatus status = OrderStatus.PLACED;

    protected FoodOrder() {
    }

    public FoodOrder(
            String customer, Position address, Courier courier, int minutes, List<OrderLine> lines) {
        this.customer = customer;
        this.address = address;
        this.courier = courier;
        this.minutes = minutes;
        this.lines = lines;
    }

    public Long getId() {
        return id;
    }

    public String getCustomer() {
        return customer;
    }

    public Position getAddress() {
        return address;
    }

    public Courier getCourier() {
        return courier;
    }

    public int getMinutes() {
        return minutes;
    }

    public List<OrderLine> getLines() {
        return lines;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public void setStatus(OrderStatus status) {
        this.status = status;
    }
}
