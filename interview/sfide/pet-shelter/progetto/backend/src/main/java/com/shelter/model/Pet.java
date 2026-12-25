package com.shelter.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;

@Entity
@Table(name = "pets")
public class Pet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @Enumerated(EnumType.STRING)
    private Species species;

    @Enumerated(EnumType.STRING)
    @Column(name = "pet_size")
    private Size size;

    private LocalDate birthday;
    private LocalDate arrivedOn;

    /** Null while the pet lives in the shelter. */
    private String adoptedBy;

    protected Pet() {
    }

    public Pet(String name, Species species, Size size, LocalDate birthday, LocalDate arrivedOn) {
        this.name = name;
        this.species = species;
        this.size = size;
        this.birthday = birthday;
        this.arrivedOn = arrivedOn;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Species getSpecies() {
        return species;
    }

    public Size getSize() {
        return size;
    }

    public LocalDate getBirthday() {
        return birthday;
    }

    public LocalDate getArrivedOn() {
        return arrivedOn;
    }

    public String getAdoptedBy() {
        return adoptedBy;
    }

    public void setAdoptedBy(String adoptedBy) {
        this.adoptedBy = adoptedBy;
    }
}
