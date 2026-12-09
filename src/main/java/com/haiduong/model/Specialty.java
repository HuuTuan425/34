package com.haiduong.model;

import jakarta.persistence.*;

/** Đặc sản địa phương. */
@Entity
@Table(name = "specialties")
public class Specialty {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    private String origin;

    @Column(length = 2000)
    private String description;

    private String icon;

    protected Specialty() {
    }

    public Specialty(String name, String origin, String description, String icon) {
        this.name = name;
        this.origin = origin;
        this.description = description;
        this.icon = icon;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getOrigin() { return origin; }
    public String getDescription() { return description; }
    public String getIcon() { return icon; }
}
