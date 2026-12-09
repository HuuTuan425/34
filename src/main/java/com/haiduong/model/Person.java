package com.haiduong.model;

import jakarta.persistence.*;

/** Nhân vật tiêu biểu. */
@Entity
@Table(name = "people")
public class Person {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    private String lifespan;

    private String hometown;

    private String title;

    @Column(length = 3000)
    private String biography;

    private int sortOrder;

    protected Person() {
    }

    public Person(String name, String lifespan, String hometown, String title,
                  String biography, int sortOrder) {
        this.name = name;
        this.lifespan = lifespan;
        this.hometown = hometown;
        this.title = title;
        this.biography = biography;
        this.sortOrder = sortOrder;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getLifespan() { return lifespan; }
    public String getHometown() { return hometown; }
    public String getTitle() { return title; }
    public String getBiography() { return biography; }
    public int getSortOrder() { return sortOrder; }
}
