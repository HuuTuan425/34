package com.haiduong.model;

import jakarta.persistence.*;

/** Khu du lịch, di tích, làng nghề. */
@Entity
@Table(name = "tourist_sites")
public class TouristSite {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    private String location;

    /** Di tích lịch sử / Tâm linh / Sinh thái / Làng nghề ... */
    private String category;

    @Column(length = 2000)
    private String description;

    protected TouristSite() {
    }

    public TouristSite(String name, String location, String category, String description) {
        this.name = name;
        this.location = location;
        this.category = category;
        this.description = description;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getLocation() { return location; }
    public String getCategory() { return category; }
    public String getDescription() { return description; }
}
