package com.haiduong;

import com.haiduong.model.SchoolLevel;
import com.haiduong.repository.FeedbackRepository;
import com.haiduong.repository.SchoolRepository;
import com.haiduong.repository.SpecialtyRepository;
import com.haiduong.service.MergerService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Base64;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class NewFeaturesTest {

    /** PNG 1×1 điểm ảnh hợp lệ. */
    static final byte[] PNG = Base64.getDecoder().decode(
            "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mP8z8BQDwAEhQGAhKmMIQAAAABJRU5ErkJggg==");

    @Autowired MockMvc mvc;
    @Autowired MergerService mergerService;
    @Autowired FeedbackRepository feedbackRepository;
    @Autowired SpecialtyRepository specialtyRepository;
    @Autowired SchoolRepository schoolRepository;
    @Autowired com.haiduong.repository.DistrictRepository districtRepository;
    @Autowired com.haiduong.repository.CommuneRepository communeRepository;

    @Test
    void mergerTableCoversAllOldCommunes() throws Exception {
        var groups = mergerService.getGroups();
        assertThat(groups).hasSize(65);
        // mọi xã cũ đều có trong bảng
        long linked = groups.stream().flatMap(g -> g.parts().stream()).map(l -> l.commune().getCode()).distinct().count();
        assertThat(linked).isEqualTo(207);
        mvc.perform(get("/sap-nhap")).andExpect(status().isOk())
                .andExpect(content().string(containsString("Phường Thành Đông")))
                .andExpect(content().string(containsString("href=\"/xa/10507\"")));
    }

    @Test
    void communeDetailShowsNewUnit() throws Exception {
        mvc.perform(get("/xa/10507")).andExpect(status().isOk())
                .andExpect(content().string(containsString("Phường Cẩm Thượng")))
                .andExpect(content().string(containsString("Phường Thành Đông")))
                .andExpect(content().string(containsString("Phường Bình Hàn"))); // cùng nhập vào Thành Đông
        mvc.perform(get("/xa/99999")).andExpect(status().isNotFound());
        mvc.perform(get("/huyen/tp-hai-duong")).andExpect(content().string(containsString("href=\"/xa/10507\"")));
        mvc.perform(get("/tim-kiem").param("q", "thanh dong"))
                .andExpect(content().string(containsString("/sap-nhap#dv-10507")));
    }

    @Test
    void festivalsGalleryEnglishPages() throws Exception {
        mvc.perform(get("/le-hoi")).andExpect(status().isOk())
                .andExpect(content().string(containsString("Lễ hội mùa xuân Côn Sơn – Kiếp Bạc")))
                .andExpect(content().string(containsString("Tháng Tám (âm lịch)")));
        mvc.perform(get("/thu-vien-anh")).andExpect(status().isOk())
                .andExpect(content().string(containsString("/img/anh/site-con-son.jpg")))
                .andExpect(content().string(containsString("id=\"lightbox\"")));
        mvc.perform(get("/en")).andExpect(status().isOk())
                .andExpect(content().string(containsString("lang=\"en\"")))
                .andExpect(content().string(containsString("Côn Sơn – Kiếp Bạc Relic Complex")))
                .andExpect(content().string(containsString("aria-label=\"Chuyển sang tiếng Việt\">VI</a>")));
        mvc.perform(get("/")).andExpect(content().string(containsString("aria-label=\"Switch to English\">EN</a>")));
        mvc.perform(get("/sitemap.xml")).andExpect(content().string(containsString("/xa/10507</loc>")));
    }

    @Test
    void newImagesAndCoordinatesAreFilled() {
        var gai = specialtyRepository.findAll().stream().filter(s -> s.getName().equals("Bánh gai Ninh Giang")).findFirst().orElseThrow();
        assertThat(gai.getImageUrl()).isEqualTo("/img/anh/spec-banh-gai.jpg");
        assertThat(gai.getImageCredit()).contains("CC BY-SA 2.0").doesNotContain("Phó Nháy");
    }

    @Test
    void visitorCanSendFeedbackAndBotsAreIgnored() throws Exception {
        long before = feedbackRepository.count();
        mvc.perform(post("/gop-y").with(csrf()).param("message", "ngắn")).andExpect(status().isOk())
                .andExpect(content().string(containsString("Nội dung từ 10 đến 2000 ký tự")));
        mvc.perform(post("/gop-y").with(csrf()).param("message", "Spam spam spam spam").param("website", "http://x"))
                .andExpect(status().is3xxRedirection());
        mvc.perform(post("/gop-y").with(csrf())
                        .param("message", "Diện tích huyện Thanh Hà chưa đúng.")
                        .param("pageUrl", "javascript:alert(1)"))
                .andExpect(status().is3xxRedirection());
        assertThat(feedbackRepository.count()).isEqualTo(before + 1);
        var saved = feedbackRepository.findAll().stream().filter(f -> f.getMessage().startsWith("Diện tích")).findFirst().orElseThrow();
        assertThat(saved.getPageUrl()).isNull(); // link lạ bị bỏ
        mvc.perform(get("/admin/gop-y")).andExpect(status().is3xxRedirection()); // khách không xem được
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminSeesFeedback() throws Exception {
        mvc.perform(get("/admin/gop-y")).andExpect(status().isOk());
        mvc.perform(get("/admin")).andExpect(content().string(containsString("/admin/le-hoi")));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminCanUploadImage() throws Exception {
        var s = specialtyRepository.findAll().stream().filter(x -> x.getName().equals("Cà rốt Cẩm Giàng")).findFirst().orElseThrow();
        mvc.perform(multipart("/admin/dac-san/{id}/sua", s.getId())
                        .file(new MockMultipartFile("imageFile", "ca-rot.png", "image/png", PNG))
                        .param("name", s.getName()).with(csrf()))
                .andExpect(status().is3xxRedirection());
        String url = specialtyRepository.findById(s.getId()).orElseThrow().getImageUrl();
        assertThat(url).startsWith("/anh/");
        mvc.perform(get(url)).andExpect(status().isOk())
                .andExpect(content().contentType("image/png"))
                .andExpect(content().bytes(PNG));

        // file không phải ảnh → báo lỗi, không đổi ảnh cũ
        mvc.perform(multipart("/admin/dac-san/{id}/sua", s.getId())
                        .file(new MockMultipartFile("imageFile", "virus.png", "image/png", "<script>alert(1)</script>".getBytes()))
                        .param("name", s.getName()).with(csrf()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Chỉ nhận ảnh JPG, PNG, WebP hoặc GIF.")));
        assertThat(specialtyRepository.findById(s.getId()).orElseThrow().getImageUrl()).isEqualTo(url);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminCanImportPrimarySchools() throws Exception {
        String data = "huyen,ten\nThanh Hà, Tiểu học Thử Nghiệm A\nTP Hải Dương, Tiểu học Thử Nghiệm B, Tư thục\n"
                + "Huyện Không Có, Tiểu học C\nThanh Hà, Tiểu học Thử Nghiệm A";
        mvc.perform(post("/admin/truong-hoc/nhap").with(csrf()).param("level", "TIEU_HOC").param("data", data))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Đã thêm <strong>2</strong>")))
                .andExpect(content().string(containsString("không nhận ra huyện")));
        var b = schoolRepository.findFirstByNameAndLevel("Tiểu học Thử Nghiệm B", SchoolLevel.TIEU_HOC).orElseThrow();
        assertThat(b.getDistrict().getSlug()).isEqualTo("tp-hai-duong");
        assertThat(b.getOwnership()).isEqualTo("Tư thục");
        assertThat(b.isLocked()).isTrue();
    }

    @Test
    void guestCannotImportOrUpload() throws Exception {
        mvc.perform(post("/admin/truong-hoc/nhap").with(csrf()).param("level", "TIEU_HOC").param("data", "Thanh Hà, X"))
                .andExpect(status().is3xxRedirection());
        assertThat(schoolRepository.findFirstByNameAndLevel("X", SchoolLevel.TIEU_HOC)).isEmpty();
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminCanEditDistrictCultureButNotDeleteDistricts() throws Exception {
        var d = districtRepository.findBySlug("tu-ky").orElseThrow();
        mvc.perform(get("/admin/huyen"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Huyện Tứ Kỳ")))
                .andExpect(content().string(org.hamcrest.Matchers.not(containsString("+ Thêm mới"))));
        mvc.perform(post("/admin/huyen/{id}/sua", d.getId()).with(csrf())
                        .param("name", "Tứ Kỳ")
                        .param("culture", "Lễ hội thử :: Nội dung lễ hội thử nghiệm."))
                .andExpect(status().is3xxRedirection());
        mvc.perform(get("/huyen/tu-ky"))
                .andExpect(content().string(containsString("Lễ hội thử")))
                .andExpect(content().string(containsString("Nội dung lễ hội thử nghiệm.")));
        mvc.perform(post("/admin/huyen/{id}/xoa", d.getId()).with(csrf()))
                .andExpect(status().isMethodNotAllowed());
        assertThat(districtRepository.findBySlug("tu-ky")).isPresent();
    }

    @Test
    void festivalsHaveMonthCalendarAndDistrictFilter() throws Exception {
        mvc.perform(get("/le-hoi"))
                .andExpect(content().string(containsString("month-cal")))
                .andExpect(content().string(containsString("Lễ hội chùa Thanh Mai")))
                .andExpect(content().string(containsString("href=\"/le-hoi?huyen=ninh-giang\"")));
        mvc.perform(get("/le-hoi").param("huyen", "ninh-giang"))
                .andExpect(content().string(containsString("Lễ hội đền Tranh")))
                .andExpect(content().string(containsString("Lễ hội truyền thống đình Trịnh Xuyên")))
                .andExpect(content().string(org.hamcrest.Matchers.not(containsString("Lễ hội chùa Thanh Mai"))));
    }

    @Test
    void englishPagesForDistrictsPeopleAndHistory() throws Exception {
        mvc.perform(get("/en/districts")).andExpect(status().isOk())
                .andExpect(content().string(containsString("Chí Linh City")))
                .andExpect(content().string(containsString("href=\"/en/districts/nam-sach\"")));
        mvc.perform(get("/en/districts/nam-sach")).andExpect(status().isOk())
                .andExpect(content().string(containsString("Chu Đậu ceramics")))
                .andExpect(content().string(containsString("href=\"/huyen/nam-sach\"")));
        mvc.perform(get("/en/districts/khong-co")).andExpect(status().isNotFound());
        mvc.perform(get("/en/people")).andExpect(status().isOk())
                .andExpect(content().string(containsString("Teacher of all ages")));
        mvc.perform(get("/en/history")).andExpect(status().isOk())
                .andExpect(content().string(containsString("The name Hải Dương appears")));
        // Nút EN trên trang huyện tiếng Việt dẫn tới đúng trang tiếng Anh
        mvc.perform(get("/huyen/nam-sach")).andExpect(content().string(containsString("href=\"/en/districts/nam-sach\"")));
    }

    @Test
    void communePageShowsStatsMapAndWikipediaSource() throws Exception {
        var c = communeRepository.findByCode("10510").orElseThrow(); // Phường Bình Hàn
        assertThat(c.getAreaKm2()).isNotNull();
        assertThat(c.getPopulation()).isNotNull();
        assertThat(c.getHistory()).isNotBlank();
        mvc.perform(get("/xa/10510")).andExpect(status().isOk())
                .andExpect(content().string(containsString("id=\"district-map\"")))
                .andExpect(content().string(containsString("Mật độ dân số")))
                .andExpect(content().string(containsString("Wikipedia tiếng Việt")))
                .andExpect(content().string(containsString("CC BY-SA 4.0")));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminCanAddCommuneCultureAndEconomy() throws Exception {
        var c = communeRepository.findByCode("10747").orElseThrow();
        mvc.perform(post("/admin/xa/{id}/sua", c.getId()).with(csrf())
                        .param("culture", "Đình làng thử nghiệm thờ Thành hoàng.")
                        .param("economy", "Kinh tế thử nghiệm: trồng lúa, chăn nuôi."))
                .andExpect(status().is3xxRedirection());
        mvc.perform(get("/xa/10747"))
                .andExpect(content().string(containsString("Đình làng thử nghiệm thờ Thành hoàng.")))
                .andExpect(content().string(containsString("Kinh tế thử nghiệm: trồng lúa, chăn nuôi.")));
        mvc.perform(get("/admin/xa")).andExpect(status().isOk())
                .andExpect(content().string(containsString("Xã Minh Hòa")));
    }
}
