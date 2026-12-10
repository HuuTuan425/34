package com.haiduong.dto;

import com.haiduong.model.SchoolLevel;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Dữ liệu form thêm trường học. */
public class SchoolForm {

    @NotBlank(message = "Vui lòng nhập tên trường")
    @Size(max = 200)
    private String name;

    @NotNull(message = "Vui lòng chọn cấp học")
    private SchoolLevel level;

    @NotNull(message = "Vui lòng chọn huyện/thị/thành")
    private Long districtId;

    private String ownership = "Công lập";

    @Size(max = 255)
    private String address;

    @Size(max = 1000)
    private String note;

    public static SchoolForm from(com.haiduong.model.School s) {
        SchoolForm f = new SchoolForm();
        f.name = s.getName();
        f.level = s.getLevel();
        f.districtId = s.getDistrict().getId();
        f.ownership = s.getOwnership();
        f.address = s.getAddress();
        f.note = s.getNote();
        return f;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public SchoolLevel getLevel() { return level; }
    public void setLevel(SchoolLevel level) { this.level = level; }
    public Long getDistrictId() { return districtId; }
    public void setDistrictId(Long districtId) { this.districtId = districtId; }
    public String getOwnership() { return ownership; }
    public void setOwnership(String ownership) { this.ownership = ownership; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
}
