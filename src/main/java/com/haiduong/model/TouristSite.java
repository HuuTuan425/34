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

    /** Ảnh minh hoạ: đường dẫn trong /img/... hoặc link https. */
    @Column(length = 500)
    private String imageUrl;

    /** Ghi công tác giả / giấy phép ảnh (bắt buộc với ảnh CC BY, CC BY-SA). */
    @Column(length = 500)
    private String imageCredit;

    /** Toạ độ để đặt điểm trên bản đồ (có thể trống). */
    private Double lat;
    private Double lng;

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

    public String getImageUrl() { return imageUrl; }
    public String getImageCredit() { return imageCredit; }
    public void setImageUrl(String imageUrl) { this.imageUrl = blankToNull(imageUrl); }
    public void setImageCredit(String imageCredit) { this.imageCredit = blankToNull(imageCredit); }

    private static String blankToNull(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }

    public Double getLat() { return lat; }
    public Double getLng() { return lng; }
    public void setLat(Double lat) { this.lat = lat; }
    public void setLng(Double lng) { this.lng = lng; }
    public void setName(String name) { this.name = name; }
    public void setLocation(String location) { this.location = location; }
    public void setCategory(String category) { this.category = category; }
    public void setDescription(String description) { this.description = description; }
}
