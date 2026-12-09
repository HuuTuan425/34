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

    protected Commune() {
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
}
