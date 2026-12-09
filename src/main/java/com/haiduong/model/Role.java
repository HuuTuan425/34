package com.haiduong.model;

/** Vai trò người dùng. Khách xem trang không cần tài khoản. */
public enum Role {
    ADMIN("Quản trị viên");

    private final String label;

    Role(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
