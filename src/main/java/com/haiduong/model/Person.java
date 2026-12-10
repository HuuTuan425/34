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

    /** Ảnh minh hoạ: đường dẫn trong /img/... hoặc link https. */
    @Column(length = 500)
    private String imageUrl;

    /** Ghi công tác giả / giấy phép ảnh (bắt buộc với ảnh CC BY, CC BY-SA). */
    @Column(length = 500)
    private String imageCredit;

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

    public String getImageUrl() { return imageUrl; }
    public String getImageCredit() { return imageCredit; }
    public void setImageUrl(String imageUrl) { this.imageUrl = blankToNull(imageUrl); }
    public void setImageCredit(String imageCredit) { this.imageCredit = blankToNull(imageCredit); }

    private static String blankToNull(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }

    public void setName(String name) { this.name = name; }
    public void setLifespan(String lifespan) { this.lifespan = lifespan; }
    public void setHometown(String hometown) { this.hometown = hometown; }
    public void setTitle(String title) { this.title = title; }
    public void setBiography(String biography) { this.biography = biography; }
    public void setSortOrder(int sortOrder) { this.sortOrder = sortOrder; }
}
