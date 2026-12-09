package com.haiduong.model;

import jakarta.persistence.*;

/** Đơn vị hành chính cấp huyện (huyện, thị xã, thành phố). */
@Entity
@Table(name = "districts")
public class District {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String slug;

    @Column(nullable = false)
    private String name;

    /** Thành phố / Thị xã / Huyện */
    @Column(nullable = false)
    private String type;

    private String center;

    @Column(length = 1000)
    private String summary;

    @Lob
    private String history;

    @Column(length = 2000)
    private String highlights;

    private int sortOrder;

    protected District() {
    }

    public District(String slug, String name, String type, String center,
                    String summary, String history, String highlights, int sortOrder) {
        this.slug = slug;
        this.name = name;
        this.type = type;
        this.center = center;
        this.summary = summary;
        this.history = history;
        this.highlights = highlights;
        this.sortOrder = sortOrder;
    }

    public String getFullName() {
        return type + " " + name;
    }

    public Long getId() { return id; }
    public String getSlug() { return slug; }
    public String getName() { return name; }
    public String getType() { return type; }
    public String getCenter() { return center; }
    public String getSummary() { return summary; }
    public String getHistory() { return history; }
    public String getHighlights() { return highlights; }
    public int getSortOrder() { return sortOrder; }
}
