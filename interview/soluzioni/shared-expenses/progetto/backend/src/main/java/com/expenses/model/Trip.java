package com.expenses.model;

import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/** Some people who share their expenses. */
@Entity
@Table(name = "trips")
public class Trip {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String name;

    @ElementCollection(fetch = FetchType.EAGER)
    @OrderColumn
    private List<Integer> memberIds = new ArrayList<>();

    protected Trip() {
    }

    public Trip(String name, List<Integer> memberIds) {
        this.name = name;
        this.memberIds.addAll(memberIds);
    }

    public boolean hasMembers(Collection<Integer> personIds) {
        return memberIds.containsAll(personIds);
    }

    public void removeMember(int personId) {
        memberIds.remove(Integer.valueOf(personId));
    }

    public Integer getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public List<Integer> getMemberIds() {
        return memberIds;
    }
}
