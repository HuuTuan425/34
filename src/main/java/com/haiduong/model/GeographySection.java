package com.haiduong.model;

import jakarta.persistence.*;

/** Một mục nội dung địa lý (vị trí, địa hình, khí hậu, ...). */
@Entity
@Table(name = "geography_sections")
public class GeographySection {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(length = 3000)
    private String content;

    private String icon;

    private int sortOrder;

    protected GeographySection() {
    }

    public GeographySection(String title, String content, String icon, int sortOrder) {
        this.title = title;
        this.content = content;
        this.icon = icon;
        this.sortOrder = sortOrder;
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getContent() { return content; }
    public String getIcon() { return icon; }
    public int getSortOrder() { return sortOrder; }
}
