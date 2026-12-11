package com.haiduong.model;

import jakarta.persistence.*;

/** Đơn vị hành chính cấp xã: phường, thị trấn, xã. */
@Entity
@Table(name = "communes")
public class Commune {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Mã đơn vị hành chính (Tổng cục Thống kê). */
    @Column(nullable = false, unique = true, length = 10)
    private String code;

    /** Phường / Thị trấn / Xã */
    @Column(nullable = false, length = 20)
    private String type;

    @Column(nullable = false)
    private String name;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "district_id")
    private District district;

    private int sortOrder;

    // ----- Thông tin thêm (trước sáp nhập 2025) – nạp từ data/commune-info.tsv, quản trị viên sửa được -----

    /** Diện tích (km²). */
    private Double areaKm2;

    /** Dân số và năm của số liệu dân số. */
    private Integer population;
    private Integer populationYear;

    /** Vị trí gần đúng (trung tâm xã) để ghim trên bản đồ. */
    private Double lat;
    private Double lng;

    @Lob
    private String history;

    @Lob
    private String culture;

    @Lob
    private String economy;

    /** Nguồn: tên bài Wikipedia tiếng Việt và mã phiên bản đã dùng (để ghi công, giấy phép CC BY-SA). */
    private String wikiTitle;
    private Long wikiRevId;

    public Commune() {
    }

    public Commune(String code, String type, String name, District district, int sortOrder) {
        this.code = code;
        this.type = type;
        this.name = name;
        this.district = district;
        this.sortOrder = sortOrder;
    }

    public void update(String type, String name, District district, int sortOrder) {
        this.type = type;
        this.name = name;
        this.district = district;
        this.sortOrder = sortOrder;
    }

    public String getFullName() {
        return type + " " + name;
    }

    public Long getId() { return id; }
    public String getCode() { return code; }
    public String getType() { return type; }
    public String getName() { return name; }
    public District getDistrict() { return district; }
    public int getSortOrder() { return sortOrder; }

    public Double getAreaKm2() { return areaKm2; }
    public void setAreaKm2(Double areaKm2) { this.areaKm2 = areaKm2; }
    public Integer getPopulation() { return population; }
    public void setPopulation(Integer population) { this.population = population; }
    public Integer getPopulationYear() { return populationYear; }
    public void setPopulationYear(Integer populationYear) { this.populationYear = populationYear; }
    public Double getLat() { return lat; }
    public void setLat(Double lat) { this.lat = lat; }
    public Double getLng() { return lng; }
    public void setLng(Double lng) { this.lng = lng; }
    public String getHistory() { return history; }
    public void setHistory(String history) { this.history = blankToNull(history); }
    public String getCulture() { return culture; }
    public void setCulture(String culture) { this.culture = blankToNull(culture); }
    public String getEconomy() { return economy; }
    public void setEconomy(String economy) { this.economy = blankToNull(economy); }
    public String getWikiTitle() { return wikiTitle; }
    public void setWikiTitle(String wikiTitle) { this.wikiTitle = blankToNull(wikiTitle); }
    public Long getWikiRevId() { return wikiRevId; }
    public void setWikiRevId(Long wikiRevId) { this.wikiRevId = wikiRevId; }

    /** Mật độ dân số (người/km²), null nếu thiếu số liệu. */
    public Long getDensity() {
        return areaKm2 != null && areaKm2 > 0 && population != null ? Math.round(population / areaKm2) : null;
    }

    /** Đoạn văn (tách theo dòng) để hiển thị. */
    public java.util.List<String> getHistoryParagraphs() { return paragraphs(history); }
    public java.util.List<String> getCultureParagraphs() { return paragraphs(culture); }
    public java.util.List<String> getEconomyParagraphs() { return paragraphs(economy); }

    /** Đường dẫn tới đúng phiên bản bài Wikipedia đã lấy nội dung. */
    public String getWikiUrl() {
        if (wikiTitle == null) {
            return null;
        }
        String t = java.net.URLEncoder.encode(wikiTitle.replace(' ', '_'), java.nio.charset.StandardCharsets.UTF_8);
        return "https://vi.wikipedia.org/w/index.php?title=" + t + (wikiRevId != null ? "&oldid=" + wikiRevId : "");
    }

    private static java.util.List<String> paragraphs(String s) {
        return s == null ? java.util.List.of() : s.lines().map(String::strip).filter(x -> !x.isEmpty()).toList();
    }

    private static String blankToNull(String s) {
        return s == null || s.isBlank() ? null : s.strip();
    }
}
