package com.photos.model;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OrderColumn;
import java.util.ArrayList;
import java.util.List;

/** Tells an author who likes a photo. More people can be in the same notice. */
@Entity
public class Notice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private Photo photo;

    @ManyToMany(fetch = FetchType.EAGER)
    @OrderColumn
    private List<Person> people = new ArrayList<>();

    private boolean alreadyRead;

    protected Notice() {}

    public Notice(Photo photo) {
        this.photo = photo;
    }

    public void add(Person person) {
        people.add(person);
    }

    public void remove(Person person) {
        people.removeIf(other -> other.is(person));
    }

    public boolean isAbout(Person person) {
        return people.stream().anyMatch(other -> other.is(person));
    }

    public boolean isEmpty() {
        return people.isEmpty();
    }

    public String text() {
        String first = people.getFirst().getName();
        int others = people.size() - 1;
        String who = switch (others) {
            case 0 -> first + " likes";
            case 1 -> first + " and 1 other like";
            default -> first + " and " + others + " others like";
        };
        return who + " your photo " + photo.getCaption();
    }

    public boolean isAlreadyRead() {
        return alreadyRead;
    }

    public void setAlreadyRead(boolean alreadyRead) {
        this.alreadyRead = alreadyRead;
    }
}
