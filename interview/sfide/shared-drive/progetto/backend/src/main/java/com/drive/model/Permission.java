package com.drive.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/** What a person can do in a folder and in everything inside. */
@Entity
@Table(name = "permissions")
public class Permission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private Folder folder;

    @ManyToOne(optional = false)
    private Person person;

    @Enumerated(EnumType.STRING)
    @Column(name = "access_level")
    private Level level;

    protected Permission() {
    }

    public Permission(Folder folder, Person person, Level level) {
        this.folder = folder;
        this.person = person;
        this.level = level;
    }

    public Long getId() {
        return id;
    }

    public Folder getFolder() {
        return folder;
    }

    public Person getPerson() {
        return person;
    }

    public Level getLevel() {
        return level;
    }
}
