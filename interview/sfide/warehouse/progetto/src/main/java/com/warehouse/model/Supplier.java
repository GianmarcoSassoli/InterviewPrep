package com.warehouse.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

/** Who we call when something is missing. */
@Entity
public class Supplier {

    @Id
    private String name;

    private String phone;

    protected Supplier() {}

    public Supplier(String name, String phone) {
        this.name = name;
        this.phone = phone;
    }

    public String getName() {
        return name;
    }

    public String getPhone() {
        return phone;
    }
}
