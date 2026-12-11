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

    /** Ảnh minh hoạ: đường dẫn trong /img/... hoặc link https. */
    @Column(length = 500)
    private String imageUrl;

    /** Ghi công tác giả / giấy phép ảnh (bắt buộc với ảnh CC BY, CC BY-SA). */
    @Column(length = 500)
    private String imageCredit;

    /** true: đặc sản mua về làm quà; false: món ngon thưởng thức tại chỗ. */
    private Boolean souvenir;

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

    public String getImageUrl() { return imageUrl; }
    public String getImageCredit() { return imageCredit; }
    public void setImageUrl(String imageUrl) { this.imageUrl = blankToNull(imageUrl); }
    public void setImageCredit(String imageCredit) { this.imageCredit = blankToNull(imageCredit); }

    private static String blankToNull(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }

    public void setName(String name) { this.name = name; }
    public void setOrigin(String origin) { this.origin = origin; }
    public void setDescription(String description) { this.description = description; }
    public void setIcon(String icon) { this.icon = icon; }

    public Boolean getSouvenir() { return souvenir; }
    public void setSouvenir(Boolean souvenir) { this.souvenir = souvenir; }
    /** Mặc định (chưa phân loại) coi là quà mang về. */
    public boolean isGift() { return souvenir == null || souvenir; }
}
