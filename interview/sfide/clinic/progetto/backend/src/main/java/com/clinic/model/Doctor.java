package com.clinic.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Entity
@Table(name = "doctors")
public class Doctor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private LocalTime opensAt;
    private LocalTime closesAt;

    /** An appointment taken away from this list is deleted. */
    @OneToMany(mappedBy = "doctor", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Appointment> appointments = new ArrayList<>();

    protected Doctor() {
    }

    public Doctor(String name, LocalTime opensAt, LocalTime closesAt) {
        this.name = name;
        this.opensAt = opensAt;
        this.closesAt = closesAt;
    }

    /** The visits of a day, from the first to the last. */
    public List<Appointment> visitsOn(LocalDate day) {
        return appointments.stream()
                .filter(visit -> visit.isOn(day))
                .sorted(Comparator.comparing(Appointment::getStart))
                .toList();
    }

    /** Takes away all the visits of a day and returns them, so that somebody can call the patients. */
    public List<Appointment> clear(LocalDate day) {
        List<Appointment> removed = new ArrayList<>();
        for (Appointment visit : appointments) {
            if (visit.isOn(day)) {
                removed.add(visit);
                appointments.remove(visit);
            }
        }
        return removed;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public LocalTime getOpensAt() {
        return opensAt;
    }

    public LocalTime getClosesAt() {
        return closesAt;
    }

    public List<Appointment> getAppointments() {
        return appointments;
    }
}
