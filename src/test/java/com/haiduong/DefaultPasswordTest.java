package com.haiduong;

import com.haiduong.config.AdminInitializer;
import com.haiduong.repository.AppUserRepository;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Không đặt ADMIN_PASSWORD: dùng mật khẩu mặc định và bắt buộc đổi; đặt lại bằng ADMIN_RESET_PASSWORD. */
@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {"spring.datasource.url=jdbc:h2:mem:pwtest", "app.admin.password="})
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class DefaultPasswordTest {

    @Autowired MockMvc mvc;
    @Autowired AppUserRepository userRepository;
    @Autowired PasswordEncoder passwordEncoder;

    static SecurityMockMvcRequestPostProcessors.UserRequestPostProcessor admin() {
        return SecurityMockMvcRequestPostProcessors.user("admin").roles("ADMIN");
    }

    @Test
    @Order(1)
    void defaultPasswordMustBeChangedBeforeUsingAdmin() throws Exception {
        mvc.perform(formLogin("/dang-nhap").user("admin").password(AdminInitializer.DEFAULT_PASSWORD))
                .andExpect(redirectedUrl("/admin"));

        // Mọi trang quản trị chuyển sang trang đổi mật khẩu
        mvc.perform(get("/admin").with(admin())).andExpect(redirectedUrl("/admin/doi-mat-khau"));
        mvc.perform(get("/admin/dac-san").with(admin())).andExpect(redirectedUrl("/admin/doi-mat-khau"));
        mvc.perform(get("/admin/doi-mat-khau").with(admin())).andExpect(status().isOk())
                .andExpect(content().string(containsString("mật khẩu mặc định")));

        // Không được đặt lại đúng mật khẩu mặc định
        mvc.perform(post("/admin/doi-mat-khau").with(admin()).with(csrf())
                        .param("currentPassword", AdminInitializer.DEFAULT_PASSWORD)
                        .param("newPassword", AdminInitializer.DEFAULT_PASSWORD)
                        .param("confirmPassword", AdminInitializer.DEFAULT_PASSWORD))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Không được dùng lại mật khẩu mặc định")));

        mvc.perform(post("/admin/doi-mat-khau").with(admin()).with(csrf())
                        .param("currentPassword", AdminInitializer.DEFAULT_PASSWORD)
                        .param("newPassword", "MatKhauMoi-2026")
                        .param("confirmPassword", "MatKhauMoi-2026"))
                .andExpect(redirectedUrl("/admin"));
        mvc.perform(get("/admin").with(admin())).andExpect(status().isOk());
        mvc.perform(formLogin("/dang-nhap").user("admin").password(AdminInitializer.DEFAULT_PASSWORD))
                .andExpect(redirectedUrl("/dang-nhap?loi"));
    }

    @Test
    @Order(2)
    void resetPasswordFromEnvironment() throws Exception {
        // Giống khởi động lại với ADMIN_RESET_PASSWORD=DatLai-12345
        new AdminInitializer(userRepository, passwordEncoder, "admin", "", "DatLai-12345").run();

        var user = userRepository.findByUsername("admin").orElseThrow();
        assertThat(user.isMustChangePassword()).isTrue();
        mvc.perform(formLogin("/dang-nhap").user("admin").password("DatLai-12345")).andExpect(redirectedUrl("/admin"));
        mvc.perform(get("/admin").with(admin())).andExpect(redirectedUrl("/admin/doi-mat-khau"));

        // Khởi động lại lần nữa (chưa xoá biến) không làm gì thêm vì mật khẩu vẫn là giá trị đó
        String hash = user.getPasswordHash();
        new AdminInitializer(userRepository, passwordEncoder, "admin", "", "DatLai-12345").run();
        assertThat(userRepository.findByUsername("admin").orElseThrow().getPasswordHash()).isEqualTo(hash);
    }
}
