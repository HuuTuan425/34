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

import java.security.SecureRandom;

/**
 * Tạo tài khoản quản trị ở lần chạy đầu tiên (khi CSDL chưa có tài khoản ADMIN nào).
 *
 * <p>Mật khẩu lấy từ biến môi trường ADMIN_PASSWORD. Nếu không đặt, hệ thống tạo mật khẩu ngẫu nhiên
 * và in ra console MỘT LẦN – hãy đăng nhập rồi đổi mật khẩu ngay.
 */
@Component
public class AdminInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminInitializer.class);
    private static final String CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnpqrstuvwxyz23456789";

    private final AppUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final String username;
    private final String password;

    public AdminInitializer(AppUserRepository userRepository, PasswordEncoder passwordEncoder,
                            @Value("${app.admin.username:admin}") String username,
                            @Value("${app.admin.password:}") String password) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.username = username;
        this.password = password;
    }

    @Override
    public void run(String... args) {
        if (userRepository.existsByRole(Role.ADMIN)) {
            return;
        }
        boolean generated = password == null || password.isBlank();
        String raw = generated ? randomPassword(16) : password;
        userRepository.save(new AppUser(username, passwordEncoder.encode(raw), Role.ADMIN));

        if (generated) {
            log.warn("""

                    ============================================================
                     ĐÃ TẠO TÀI KHOẢN QUẢN TRỊ (chỉ hiện một lần)
                       Tên đăng nhập : {}
                       Mật khẩu      : {}
                     Đăng nhập tại /dang-nhap rồi đổi mật khẩu ngay.
                    ============================================================
                    """, username, raw);
        } else {
            log.info("Đã tạo tài khoản quản trị '{}' với mật khẩu từ biến môi trường ADMIN_PASSWORD", username);
        }
    }

    private static String randomPassword(int length) {
        SecureRandom rnd = new SecureRandom();
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(CHARS.charAt(rnd.nextInt(CHARS.length())));
        }
        return sb.toString();
    }
}
