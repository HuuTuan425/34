package com.haiduong.model;

import jakarta.persistence.*;

/** Tài khoản đăng nhập trang quản trị. Mật khẩu lưu dạng mã hoá BCrypt. */
@Entity
@Table(name = "app_users")
public class AppUser {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String username;

    @Column(nullable = false, length = 100)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Role role;

    private boolean enabled = true;

    /** Phải đổi mật khẩu ở lần đăng nhập tới (đang dùng mật khẩu mặc định hoặc vừa được đặt lại). */
    private Boolean mustChangePassword;

    protected AppUser() {
    }

    public AppUser(String username, String passwordHash, Role role) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.role = role;
    }

    /** Người dùng tự đổi mật khẩu: bỏ yêu cầu đổi mật khẩu. */
    public void changePassword(String newHash) {
        this.passwordHash = newHash;
        this.mustChangePassword = false;
    }

    /** Đặt mật khẩu tạm (mặc định / đặt lại): bắt buộc đổi ở lần đăng nhập tới. */
    public void setTemporaryPassword(String newHash) {
        this.passwordHash = newHash;
        this.mustChangePassword = true;
    }

    public boolean isMustChangePassword() { return Boolean.TRUE.equals(mustChangePassword); }

    public Long getId() { return id; }
    public String getUsername() { return username; }
    public String getPasswordHash() { return passwordHash; }
    public Role getRole() { return role; }
    public boolean isEnabled() { return enabled; }
}
