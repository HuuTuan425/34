package com.haiduong;

import com.haiduong.config.ThptSchoolSync;
import com.haiduong.model.SchoolLevel;
import com.haiduong.repository.SchoolRepository;
import com.haiduong.repository.SpecialtyRepository;
import com.haiduong.repository.TouristSiteRepository;
import com.haiduong.service.SearchService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class FeaturesTest {

    @Autowired MockMvc mvc;
    @Autowired SpecialtyRepository specialtyRepository;
    @Autowired TouristSiteRepository siteRepository;
    @Autowired SchoolRepository schoolRepository;
    @Autowired ThptSchoolSync thptSchoolSync;

    @Test
    void detailPagesShowImageCreditAndShareTags() throws Exception {
        var vai = specialtyRepository.findAll().stream().filter(s -> s.getName().equals("Vải thiều Thanh Hà")).findFirst().orElseThrow();
        mvc.perform(get("/dac-san/{id}", vai.getId())).andExpect(status().isOk())
                .andExpect(content().string(containsString("/img/anh/spec-vai-thieu.jpg")))
                .andExpect(content().string(containsString("Wikimedia Commons")))
                .andExpect(content().string(containsString("property=\"og:image\"")))
                .andExpect(content().string(containsString("class=\"breadcrumb\"")));
        var conSon = siteRepository.findAll().stream().filter(s -> s.getName().startsWith("Khu di tích Côn Sơn")).findFirst().orElseThrow();
        assertThat(conSon.getLat()).isNotNull();
        mvc.perform(get("/du-lich/{id}", conSon.getId())).andExpect(status().isOk())
                .andExpect(content().string(containsString("id=\"sites-map\"")));
        mvc.perform(get("/du-lich")).andExpect(content().string(containsString("id=\"sites-points\"")));
        mvc.perform(get("/nhan-vat")).andExpect(content().string(containsString("/nhan-vat/")));
    }

    @Test
    void missingPagesShowVietnamese404() throws Exception {
        mvc.perform(get("/khong-co-trang-nay")).andExpect(status().isNotFound());
        mvc.perform(get("/dac-san/999999")).andExpect(status().isNotFound());
        // MockMvc không chạy trang lỗi của Tomcat; kiểm tra trực tiếp view lỗi được render đúng
        mvc.perform(get("/error").requestAttr("jakarta.servlet.error.status_code", 404)
                        .accept(org.springframework.http.MediaType.TEXT_HTML))
                .andExpect(content().string(containsString("Không tìm thấy trang")));
    }

    @Test
    void searchIgnoresDiacritics() throws Exception {
        assertThat(SearchService.normalize("Hải Dương  ĐỀN")).isEqualTo("hai duong den");
        mvc.perform(get("/tim-kiem").param("q", "con son"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Khu di tích Côn Sơn – Kiếp Bạc")));
        mvc.perform(get("/tim-kiem").param("q", "nam sach"))
                .andExpect(content().string(containsString("Huyện Nam Sách")))
                .andExpect(content().string(containsString("THPT Nam Sách")));
    }

    @Test
    void schoolListIsPaginated() throws Exception {
        mvc.perform(get("/truong-hoc").param("level", "THCS"))
                .andExpect(content().string(containsString("class=\"pagination\"")))
                .andExpect(content().string(containsString("trang <span>1</span>/<span>9</span>")));
        mvc.perform(get("/truong-hoc").param("level", "THCS").param("page", "9")).andExpect(status().isOk());
    }

    @Test
    void sitemapAndRobots() throws Exception {
        mvc.perform(get("/sitemap.xml")).andExpect(status().isOk())
                .andExpect(content().string(containsString("/huyen/nam-sach</loc>")))
                .andExpect(content().string(containsString("/dac-san/")));
        mvc.perform(get("/robots.txt")).andExpect(content().string(containsString("Sitemap:")));
    }

    @Test
    void guestCannotUseContentAdmin() throws Exception {
        mvc.perform(get("/admin/dac-san")).andExpect(status().is3xxRedirection());
        mvc.perform(post("/admin/dac-san/moi").with(csrf()).param("name", "X")).andExpect(status().is3xxRedirection());
        assertThat(specialtyRepository.findAll()).noneMatch(s -> "X".equals(s.getName()));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminCanCreateEditDeleteSpecialty() throws Exception {
        mvc.perform(post("/admin/dac-san/moi").with(csrf())
                        .param("name", "Bánh đa Kinh Môn").param("origin", "Thị xã Kinh Môn").param("description", "Giòn, thơm"))
                .andExpect(status().is3xxRedirection());
        var s = specialtyRepository.findAll().stream().filter(x -> x.getName().equals("Bánh đa Kinh Môn")).findFirst().orElseThrow();

        // bỏ trống tên → báo lỗi, không lưu
        mvc.perform(post("/admin/dac-san/{id}/sua", s.getId()).with(csrf()).param("name", " "))
                .andExpect(status().isOk()).andExpect(content().string(containsString("Không được để trống")));

        mvc.perform(post("/admin/dac-san/{id}/sua", s.getId()).with(csrf())
                        .param("name", "Bánh đa Kinh Môn").param("description", "Mô tả mới")
                        .param("id", "99999")) // không cho đổi id
                .andExpect(status().is3xxRedirection());
        assertThat(specialtyRepository.findById(s.getId()).orElseThrow().getDescription()).isEqualTo("Mô tả mới");
        assertThat(specialtyRepository.findById(s.getId()).orElseThrow().getOrigin()).isEqualTo("Thị xã Kinh Môn");

        mvc.perform(post("/admin/dac-san/{id}/xoa", s.getId()).with(csrf())).andExpect(status().is3xxRedirection());
        assertThat(specialtyRepository.findById(s.getId())).isEmpty();
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminEditOfSyncedSchoolSurvivesRestartSync() throws Exception {
        var s = schoolRepository.findFirstByNameAndLevel("THPT Nguyễn Du", SchoolLevel.THPT).orElseThrow();
        mvc.perform(get("/truong-hoc/{id}/sua", s.getId())).andExpect(status().isOk())
                .andExpect(content().string(containsString("Sửa trường học")));
        mvc.perform(post("/truong-hoc/{id}/sua", s.getId()).with(csrf())
                        .param("name", "THPT Nguyễn Du").param("level", "THPT")
                        .param("districtId", s.getDistrict().getId().toString())
                        .param("ownership", "Công lập").param("note", "Ghi chú do quản trị viên sửa"))
                .andExpect(status().is3xxRedirection());

        thptSchoolSync.sync(); // giống lần khởi động lại

        assertThat(schoolRepository.findById(s.getId()).orElseThrow().getNote()).isEqualTo("Ghi chú do quản trị viên sửa");
    }

    @Test
    void homePageLinksToDetailPages() throws Exception {
        mvc.perform(get("/"))
                .andExpect(content().string(containsString("href=\"/dac-san/")))
                .andExpect(content().string(containsString("href=\"/du-lich/")))
                .andExpect(content().string(containsString("id=\"to-top\"")))
                .andExpect(content().string(not(containsString("Whitelabel"))));
    }
}
