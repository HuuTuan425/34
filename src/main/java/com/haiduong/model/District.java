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

    /**
     * Lịch sử – văn hoá: mỗi mục một dòng, dạng "Tiêu đề :: nội dung".
     */
    @Lob
    private String culture;

    private int sortOrder;

    public District() {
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
    public void setName(String name) { this.name = name; }
    public void setCenter(String center) { this.center = center; }
    public void setSummary(String summary) { this.summary = summary; }
    public void setHistory(String history) { this.history = history; }
    public void setHighlights(String highlights) { this.highlights = highlights; }
    public String getCulture() { return culture; }
    public void setCulture(String culture) { this.culture = culture; }

    /** Một mục trong phần lịch sử – văn hoá. */
    public record CultureSection(String title, String body) {}

    public java.util.List<CultureSection> getCultureSections() {
        if (culture == null || culture.isBlank()) {
            return java.util.List.of();
        }
        return culture.lines()
                .map(String::strip)
                .filter(l -> l.contains("::"))
                .map(l -> new CultureSection(l.substring(0, l.indexOf("::")).strip(),
                        l.substring(l.indexOf("::") + 2).strip()))
                .toList();
    }
}
