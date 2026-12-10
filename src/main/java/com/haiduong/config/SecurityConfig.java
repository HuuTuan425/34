package com.haiduong.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Phân quyền:
 * <ul>
 *   <li>Khách: xem mọi trang (không cần đăng nhập).</li>
 *   <li>ADMIN: thêm / xoá trường học, các trang /admin/**.</li>
 * </ul>
 */
@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        // Chức năng quản trị
                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        .requestMatchers("/truong-hoc/them", "/truong-hoc/*/sua").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/truong-hoc/**").hasRole("ADMIN")
                        // Mọi trang còn lại: ai cũng xem được
                        .anyRequest().permitAll())
                .formLogin(form -> form
                        .loginPage("/dang-nhap")
                        .loginProcessingUrl("/dang-nhap")
                        .defaultSuccessUrl("/admin", false)
                        .failureUrl("/dang-nhap?loi")
                        .permitAll())
                .logout(logout -> logout
                        .logoutUrl("/dang-xuat")
                        .logoutSuccessUrl("/?da-dang-xuat")
                        .permitAll());
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
