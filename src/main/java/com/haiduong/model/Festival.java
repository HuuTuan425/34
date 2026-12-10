package com.haiduong.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Lễ hội truyền thống / sự kiện trong năm. */
@Entity
@Table(name = "festivals")
public class Festival {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    /** Thời gian diễn ra, ghi theo âm lịch như nguồn, VD: "14 – 23 tháng Giêng (âm lịch)". */
    private String timeLabel;

    /** Tháng âm lịch chính (1–12) để xếp theo lịch trong năm. */
    private Integer lunarMonth;

    /** Nơi tổ chức. */
    private String location;

    @Column(length = 3000)
    private String description;

    /** Liên kết tới điểm du lịch liên quan (đường dẫn trong web), có thể trống. */
    @Column(length = 300)
    private String siteUrl;

    @Column(length = 500)
    private String imageUrl;

    @Column(length = 500)
    private String imageCredit;

    /** Nguồn tham khảo về thời gian tổ chức. */
    @Column(length = 500)
    private String source;

    public Festival() {
    }

    public Festival(String name, String timeLabel, Integer lunarMonth, String location, String description) {
        this.name = name;
        this.timeLabel = timeLabel;
        this.lunarMonth = lunarMonth;
        this.location = location;
        this.description = description;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getTimeLabel() { return timeLabel; }
    public Integer getLunarMonth() { return lunarMonth; }
    public String getLocation() { return location; }
    public String getDescription() { return description; }
    public String getSiteUrl() { return siteUrl; }
    public String getImageUrl() { return imageUrl; }
    public String getImageCredit() { return imageCredit; }
    public String getSource() { return source; }

    public void setName(String name) { this.name = name; }
    public void setTimeLabel(String timeLabel) { this.timeLabel = timeLabel; }
    public void setLunarMonth(Integer lunarMonth) { this.lunarMonth = lunarMonth; }
    public void setLocation(String location) { this.location = location; }
    public void setDescription(String description) { this.description = description; }
    public void setSiteUrl(String siteUrl) { this.siteUrl = blankToNull(siteUrl); }
    public void setImageUrl(String imageUrl) { this.imageUrl = blankToNull(imageUrl); }
    public void setImageCredit(String imageCredit) { this.imageCredit = blankToNull(imageCredit); }
    public void setSource(String source) { this.source = blankToNull(source); }

    private static String blankToNull(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }
}
