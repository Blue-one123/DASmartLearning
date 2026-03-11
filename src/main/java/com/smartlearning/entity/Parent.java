package com.smartlearning.entity;

import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "parents")
public class Parent extends User {
    
    @Column(length = 100)
    private String occupation; // Nghề nghiệp
    
    @OneToMany(mappedBy = "parent", cascade = CascadeType.ALL)
    private Set<Student> children = new HashSet<>();

    // Constructors
    public Parent() {
        super();
    }

    public Parent(String occupation, Set<Student> children) {
        this.occupation = occupation;
        this.children = children;
    }

    // Getters and Setters
    public String getOccupation() {
        return occupation;
    }

    public void setOccupation(String occupation) {
        this.occupation = occupation;
    }

    public Set<Student> getChildren() {
        return children;
    }

    public void setChildren(Set<Student> children) {
        this.children = children;
    }
}
