package com.clinic.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "appointments")
public class Appointment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private Doctor doctor;

    @Column(name = "start_time")
    private LocalDateTime start;

    private int minutes;
    private boolean urgent;
    private String patient;
    private String phone;

    @Column(precision = 8, scale = 2)
    private BigDecimal price;

    @Column(precision = 8, scale = 2)
    private BigDecimal paid = BigDecimal.ZERO;

    protected Appointment() {
    }

    public Appointment(
            Doctor doctor,
            LocalDateTime start,
            int minutes,
            boolean urgent,
            String patient,
            String phone,
            BigDecimal price) {
        this.doctor = doctor;
        this.start = start;
        this.minutes = minutes;
        this.urgent = urgent;
        this.patient = patient;
        this.phone = phone;
        this.price = price;
    }

    public boolean isOn(LocalDate day) {
        return start.toLocalDate().equals(day);
    }

    public LocalDateTime end() {
        return start.plusMinutes(minutes);
    }

    public void pay(BigDecimal amount) {
        paid = paid.add(amount);
    }

    /** What the patient still has to pay. */
    public BigDecimal due() {
        return price.subtract(paid);
    }

    public boolean isPaid() {
        return due().equals(BigDecimal.ZERO);
    }

    public Long getId() {
        return id;
    }

    public Doctor getDoctor() {
        return doctor;
    }

    public LocalDateTime getStart() {
        return start;
    }

    public int getMinutes() {
        return minutes;
    }

    public boolean isUrgent() {
        return urgent;
    }

    public String getPatient() {
        return patient;
    }

    public String getPhone() {
        return phone;
    }

    public BigDecimal getPrice() {
        return price;
    }
}
