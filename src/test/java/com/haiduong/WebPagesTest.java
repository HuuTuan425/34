package com.haiduong;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class WebPagesTest {

    @Autowired
    MockMvc mvc;

    @Test
    void allPagesRender() throws Exception {
        String[] urls = {"/", "/tong-quan", "/dia-ly", "/lich-su", "/huyen", "/huyen/chi-linh",
                "/dac-san", "/du-lich", "/nhan-vat", "/truong-hoc", "/truong-hoc?level=THCS",
                "/truong-hoc?level=TIEU_HOC&huyen=binh-giang", "/truong-hoc?q=chuy%C3%AAn", "/dang-nhap"};
        for (String url : urls) {
            mvc.perform(get(url)).andExpect(status().isOk());
        }
    }

    @Test
    void geographyPageShowsProvinceMap() throws Exception {
        mvc.perform(get("/dia-ly"))
                .andExpect(content().string(containsString("id=\"hd-map\"")))
                .andExpect(content().string(containsString("/vendor/leaflet/leaflet.js")))
                .andExpect(content().string(containsString("href=\"/huyen/chi-linh\"")))
                .andExpect(content().string(containsString("data-lat=\"21.1087\"")));
        mvc.perform(get("/data/hai-duong.geojson")).andExpect(status().isOk());
        mvc.perform(get("/vendor/leaflet/leaflet.js")).andExpect(status().isOk());
    }

    @Test
    void everyDistrictPageHasMapWithBoundary() throws Exception {
        String[] slugs = {"tp-hai-duong", "chi-linh", "kinh-mon", "binh-giang", "cam-giang", "gia-loc",
                "kim-thanh", "nam-sach", "ninh-giang", "thanh-ha", "thanh-mien", "tu-ky"};
        for (String slug : slugs) {
            mvc.perform(get("/huyen/" + slug))
                    .andExpect(content().string(containsString("id=\"district-map\"")))
                    .andExpect(content().string(containsString("/data/huyen/" + slug + ".geojson")))
                    .andExpect(content().string(containsString("/js/district-map.js")));
            mvc.perform(get("/data/huyen/" + slug + ".geojson"))
                    .andExpect(status().isOk())
                    .andExpect(content().string(containsString("\"Polygon\"")));
        }
    }

    @Test
    void searchFiltersByKeyword() throws Exception {
        mvc.perform(get("/truong-hoc").param("q", "Nguyễn Trãi"))
                .andExpect(content().string(containsString("THPT Chuyên Nguyễn Trãi")))
                .andExpect(content().string(org.hamcrest.Matchers.not(containsString("THPT Hồng Quang"))));
    }

    @Test
    void unknownDistrictIs404() throws Exception {
        mvc.perform(get("/huyen/khong-ton-tai")).andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void addSchool() throws Exception {
        mvc.perform(post("/truong-hoc/them").with(csrf())
                        .param("name", "THCS Thử Nghiệm")
                        .param("level", "THCS")
                        .param("districtId", "1")
                        .param("ownership", "Công lập"))
                .andExpect(status().is3xxRedirection());
        mvc.perform(get("/truong-hoc").param("level", "THCS"))
                .andExpect(content().string(containsString("THCS Thử Nghiệm")));

        mvc.perform(post("/truong-hoc/them").with(csrf()).param("name", ""))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Vui lòng nhập tên trường")));
    }
}
