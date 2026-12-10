package com.haiduong.model;

import jakarta.persistence.*;

@Entity
@Table(name = "schools")
public class School {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SchoolLevel level;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "district_id")
    private District district;

    /** Công lập / Tư thục / Chuyên ... */
    private String ownership;

    private String address;

    @Column(length = 1000)
    private String note;

    /** true: quản trị viên đã sửa/xoá → bước đồng bộ dữ liệu khi khởi động sẽ không ghi đè. */
    private Boolean locked;

    /** true: đã bị quản trị viên xoá (ẩn, giữ lại để đồng bộ không thêm lại). */
    private Boolean hidden;

    protected School() {
    }

    public School(String name, SchoolLevel level, District district,
                  String ownership, String address, String note) {
        this.name = name;
        this.level = level;
        this.district = district;
        this.ownership = ownership;
        this.address = address;
        this.note = note;
    }

    /** Cập nhật thông tin khi đồng bộ dữ liệu. */
    public void update(String name, District district, String ownership, String note) {
        this.name = name;
        this.district = district;
        this.ownership = ownership;
        this.note = note;
    }

    /** Quản trị viên sửa toàn bộ thông tin. */
    public void edit(String name, SchoolLevel level, District district, String ownership, String address, String note) {
        this.name = name;
        this.level = level;
        this.district = district;
        this.ownership = ownership;
        this.address = address;
        this.note = note;
        this.locked = true;
    }

    /** Quản trị viên xoá: ẩn khỏi trang web và khoá lại. */
    public void hide() {
        this.hidden = true;
        this.locked = true;
    }

    public boolean isLocked() { return Boolean.TRUE.equals(locked); }
    public boolean isHidden() { return Boolean.TRUE.equals(hidden); }

    public Long getId() { return id; }
    public String getName() { return name; }
    public SchoolLevel getLevel() { return level; }
    public District getDistrict() { return district; }
    public String getOwnership() { return ownership; }
    public String getAddress() { return address; }
    public String getNote() { return note; }
}
