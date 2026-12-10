package com.haiduong.config;

import com.haiduong.model.AppUser;
import com.haiduong.model.Role;
import com.haiduong.repository.AppUserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Tài khoản quản trị.
 * <ul>
 *   <li>Lần chạy đầu (CSDL chưa có ADMIN): tạo tài khoản với mật khẩu từ biến ADMIN_PASSWORD; nếu không đặt thì dùng
 *       mật khẩu mặc định {@value #DEFAULT_PASSWORD} và <b>bắt buộc đổi</b> ở lần đăng nhập đầu tiên.</li>
 *   <li>Quên mật khẩu: đặt biến ADMIN_RESET_PASSWORD rồi khởi động lại – mật khẩu được đặt lại về giá trị đó
 *       (cũng bắt buộc đổi khi đăng nhập). Đổi xong nhớ xoá biến này.</li>
 * </ul>
 */
@Component
public class AdminInitializer implements CommandLineRunner {

    /** Mật khẩu mặc định (công khai trong README) – chỉ dùng tạm, hệ thống buộc đổi ngay khi đăng nhập. */
    public static final String DEFAULT_PASSWORD = "HaiDuong@2025";

    private static final Logger log = LoggerFactory.getLogger(AdminInitializer.class);

    private final AppUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final String username;
    private final String password;
    private final String resetPassword;

    public AdminInitializer(AppUserRepository userRepository, PasswordEncoder passwordEncoder,
                            @Value("${app.admin.username:admin}") String username,
                            @Value("${app.admin.password:}") String password,
                            @Value("${app.admin.reset-password:}") String resetPassword) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.username = username;
        this.password = password;
        this.resetPassword = resetPassword;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (!userRepository.existsByRole(Role.ADMIN)) {
            createAdmin();
        } else if (resetPassword != null && !resetPassword.isBlank()) {
            resetAdmin();
        }
    }

    private void createAdmin() {
        boolean useDefault = password == null || password.isBlank();
        AppUser admin = new AppUser(username, passwordEncoder.encode(useDefault ? DEFAULT_PASSWORD : password), Role.ADMIN);
        if (useDefault) {
            admin.setTemporaryPassword(admin.getPasswordHash());
            log.warn("Đã tạo tài khoản quản trị '{}' với mật khẩu mặc định {} – sẽ bắt buộc đổi ở lần đăng nhập đầu tiên.",
                    username, DEFAULT_PASSWORD);
        } else {
            log.info("Đã tạo tài khoản quản trị '{}' với mật khẩu từ biến môi trường ADMIN_PASSWORD", username);
        }
        userRepository.save(admin);
    }

    private void resetAdmin() {
        AppUser admin = userRepository.findByUsername(username).orElse(null);
        if (admin == null) {
            log.warn("ADMIN_RESET_PASSWORD: không tìm thấy tài khoản '{}'", username);
            return;
        }
        // Mật khẩu đang đúng bằng giá trị này rồi thì thôi (tránh đặt lại ở mỗi lần khởi động).
        if (passwordEncoder.matches(resetPassword, admin.getPasswordHash())) {
            return;
        }
        admin.setTemporaryPassword(passwordEncoder.encode(resetPassword));
        userRepository.save(admin);
        log.warn("Đã ĐẶT LẠI mật khẩu tài khoản quản trị '{}' theo biến ADMIN_RESET_PASSWORD. "
                + "Đăng nhập, đổi mật khẩu, rồi XOÁ biến ADMIN_RESET_PASSWORD.", username);
    }
}
