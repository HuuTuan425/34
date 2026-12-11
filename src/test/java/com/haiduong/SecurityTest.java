package com.haiduong;

import com.haiduong.model.School;
import com.haiduong.model.SchoolLevel;
import com.haiduong.repository.SchoolRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {"app.admin.username=quantri", "app.admin.password=MatKhauTest123"})
@DirtiesContext
class SecurityTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    SchoolRepository schoolRepository;

    // ---------- Khách ----------

    @Test
    void guestCanViewPagesButSeesNoAdminButtons() throws Exception {
        mvc.perform(get("/truong-hoc"))
                .andExpect(status().isOk())
                .andExpect(content().string(not(containsString("+ Thêm trường"))))
                .andExpect(content().string(not(containsString(">Xoá<"))))
                .andExpect(content().string(not(containsString("admin-bar"))));
    }

    @Test
    void guestIsRedirectedToLoginForAdminPages() throws Exception {
        for (String url : new String[]{"/admin", "/admin/doi-mat-khau", "/truong-hoc/them"}) {
            mvc.perform(get(url))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrl("/dang-nhap"));
        }
    }

    @Test
    void guestCannotAddOrDeleteSchools() throws Exception {
        long before = schoolRepository.count();
        mvc.perform(post("/truong-hoc/them").with(csrf())
                        .param("name", "THCS Hacker").param("level", "THCS").param("districtId", "1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/dang-nhap"));
        School any = schoolRepository.findAll().getFirst();
        mvc.perform(post("/truong-hoc/{id}/xoa", any.getId()).with(csrf()))
                .andExpect(redirectedUrl("/dang-nhap"));
        assertThat(schoolRepository.count()).isEqualTo(before);
        assertThat(schoolRepository.findById(any.getId())).isPresent();
    }

    @Test
    void postWithoutCsrfTokenIsRejected() throws Exception {
        mvc.perform(post("/truong-hoc/them").with(user("quantri").roles("ADMIN"))
                        .param("name", "THCS X").param("level", "THCS").param("districtId", "1"))
                .andExpect(status().isForbidden());
    }

    // ---------- Đăng nhập ----------

    @Test
    void loginWithCorrectPassword() throws Exception {
        mvc.perform(formLogin("/dang-nhap").user("quantri").password("MatKhauTest123"))
                .andExpect(authenticated().withRoles("ADMIN"))
                .andExpect(redirectedUrl("/admin"));
    }

    @Test
    void loginWithWrongPasswordFails() throws Exception {
        mvc.perform(formLogin("/dang-nhap").user("quantri").password("sai-mat-khau"))
                .andExpect(unauthenticated())
                .andExpect(redirectedUrl("/dang-nhap?loi"));
    }

    // ---------- Quản trị viên ----------

    @Test
    @WithMockUser(username = "quantri", roles = "ADMIN")
    void adminSeesAdminBarAndButtons() throws Exception {
        mvc.perform(get("/truong-hoc"))
                .andExpect(content().string(containsString("admin-bar")))
                .andExpect(content().string(containsString("+ Thêm trường")))
                .andExpect(content().string(containsString(">Xoá<")));
        mvc.perform(get("/admin")).andExpect(status().isOk())
                .andExpect(content().string(containsString("Bảng quản trị")));
    }

    @Test
    @WithMockUser(username = "quantri", roles = "ADMIN")
    void adminCanDeleteSchool() throws Exception {
        School s = schoolRepository.save(new School("Tiểu học Để Xoá", SchoolLevel.TIEU_HOC,
                schoolRepository.findAll().getFirst().getDistrict(), "Công lập", null, null));
        mvc.perform(post("/truong-hoc/{id}/xoa", s.getId()).with(csrf()))
                .andExpect(status().is3xxRedirection());
        // Xoá = ẩn (giữ lại để bước đồng bộ dữ liệu không thêm lại), không còn hiện trên trang
        assertThat(schoolRepository.findById(s.getId())).get().matches(School::isHidden);
        mvc.perform(get("/truong-hoc").param("level", "TIEU_HOC").param("q", "Để Xoá"))
                .andExpect(content().string(not(containsString("Tiểu học Để Xoá"))));
    }

    @Test
    void changePasswordFlow() throws Exception {
        var admin = user("quantri").roles("ADMIN");
        // sai mật khẩu hiện tại
        mvc.perform(post("/admin/doi-mat-khau").with(admin).with(csrf())
                        .param("currentPassword", "sai").param("newPassword", "MatKhauMoi456")
                        .param("confirmPassword", "MatKhauMoi456"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Mật khẩu hiện tại không đúng")));
        // nhập lại không khớp
        mvc.perform(post("/admin/doi-mat-khau").with(admin).with(csrf())
                        .param("currentPassword", "MatKhauTest123").param("newPassword", "MatKhauMoi456")
                        .param("confirmPassword", "khac"))
                .andExpect(content().string(containsString("Mật khẩu nhập lại không khớp")));
        // thành công → đăng nhập được bằng mật khẩu mới, mật khẩu cũ hết hiệu lực
        mvc.perform(post("/admin/doi-mat-khau").with(admin).with(csrf())
                        .param("currentPassword", "MatKhauTest123").param("newPassword", "MatKhauMoi456")
                        .param("confirmPassword", "MatKhauMoi456"))
                .andExpect(redirectedUrl("/admin"));
        mvc.perform(formLogin("/dang-nhap").user("quantri").password("MatKhauMoi456")).andExpect(authenticated());
        mvc.perform(formLogin("/dang-nhap").user("quantri").password("MatKhauTest123")).andExpect(unauthenticated());
    }

    @Test
    void tooManyFailedLoginsLockTheIp() throws Exception {
        org.springframework.test.web.servlet.request.RequestPostProcessor ip = r -> {
            r.setRemoteAddr("10.99.99.99");
            return r;
        };
        for (int i = 0; i < 4; i++) {
            mvc.perform(post("/dang-nhap").param("username", "khongco").param("password", "sai").with(csrf()).with(ip))
                    .andExpect(redirectedUrl("/dang-nhap?loi"));
        }
        mvc.perform(post("/dang-nhap").param("username", "khongco").param("password", "sai").with(csrf()).with(ip))
                .andExpect(redirectedUrl("/dang-nhap?khoa"));
        // Đúng mật khẩu nhưng IP đang bị khoá → vẫn không đăng nhập được
        mvc.perform(post("/dang-nhap").param("username", "quantri").param("password", "MatKhauTest123").with(csrf()).with(ip))
                .andExpect(redirectedUrl("/dang-nhap?khoa"))
                .andExpect(unauthenticated());
        mvc.perform(get("/dang-nhap").param("khoa", ""))
                .andExpect(content().string(containsString("tạm khoá 15 phút")));
    }
}
