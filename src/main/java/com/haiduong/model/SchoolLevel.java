package com.haiduong.model;

/** Cấp học. */
public enum SchoolLevel {
    THPT("Trung học phổ thông"),
    THCS("Trung học cơ sở"),
    TIEU_HOC("Tiểu học");

    private final String label;

    SchoolLevel(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
